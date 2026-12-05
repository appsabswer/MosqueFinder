package com.abswer.mosquefinder.data.repository

import android.util.Log
import com.abswer.mosquefinder.data.remote.FirestoreMapper
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueSubmission
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json

@Singleton
class SubmissionRepository @Inject constructor(
  private val firestore: FirebaseFirestore,
  private val firebaseAuth: FirebaseAuth,
  private val authRepository: AuthRepository,
  private val json: Json,
) {
  companion object {
    private const val TAG = "SubmissionRepository"
    // 5s safety margin beyond the 2-minute Firestore rule to account for clock drift
    const val COOLDOWN_MS = 125L * 1000L
    const val MAX_PHOTO_BYTES = 50 * 1024
  }

  suspend fun remainingCooldownSeconds(): Long {
    val uid = firebaseAuth.currentUser?.uid ?: return 0L
    val doc =
      runCatching { firestore.collection("users").document(uid).get(Source.SERVER).await() }
        .recoverCatching { firestore.collection("users").document(uid).get().await() }
        .getOrNull() ?: return 0L
    val lastTs = doc.get("lastSubmissionAt") as? Timestamp ?: return 0L
    val elapsed = System.currentTimeMillis() - lastTs.toDate().time
    return if (elapsed < COOLDOWN_MS) (COOLDOWN_MS - elapsed + 999L) / 1000L else 0L
  }

  suspend fun submitMosque(
    detail: MosqueDetail,
    photoBytes: ByteArray?,
    existingSubmissionId: String? = null,
  ): Result<String> = runCatching {
    val user = firebaseAuth.currentUser ?: error("সাইন-ইন করা নেই।")
    val userDocRef = firestore.collection("users").document(user.uid)
    val userSnap = authRepository.ensureUserDocument(user)
    if (userSnap.getBoolean("isBlocked") == true) {
      error("আপনার অ্যাকাউন্ট থেকে সাবমিশন সাময়িকভাবে বন্ধ আছে।")
    }
    val lastTs = userSnap.get("lastSubmissionAt") as? Timestamp
    if (lastTs != null && System.currentTimeMillis() - lastTs.toDate().time < COOLDOWN_MS) {
      val waitSec = ((COOLDOWN_MS - (System.currentTimeMillis() - lastTs.toDate().time) + 999L) / 1000L)
        .coerceAtLeast(1L)
      error("অনুগ্রহ করে দুটি সাবমিশনের মাঝে অন্তত ২ মিনিট অপেক্ষা করুন (আরও ${waitSec} সেকেন্ড)।")
    }

    if (photoBytes != null && photoBytes.size > MAX_PHOTO_BYTES) {
      error("ছবির আকার ৫০ KB-এর বেশি হতে পারবে না।")
    }
    require(detail.districtCode.isNotBlank()) { "সঠিক জেলা নির্বাচন করুন।" }
    require(detail.nameBn.trim().isNotBlank()) { "মসজিদের বাংলা নাম লিখুন।" }
    require(detail.lat in -90.0..90.0 && detail.lng in -180.0..180.0) { "ম্যাপের স্থানাঙ্ক সঠিক নয়।" }

    val subRef =
      if (!existingSubmissionId.isNullOrBlank()) {
        firestore.collection("submissions").document(existingSubmissionId)
      } else {
        firestore.collection("submissions").document()
      }

    val sanitizedDetail =
      detail.copy(
        id = detail.id.ifBlank { subRef.id },
        nameBn = detail.nameBn.trim().take(200),
        nameEn = detail.nameEn.trim().take(200),
        nickname = detail.nickname.trim().take(150),
        history = detail.history.trim().take(2000),
        division = detail.division.trim().take(64),
        districtCode = detail.districtCode.trim().take(16),
        districtNameBn = detail.districtNameBn.trim().take(64),
        upazila = detail.upazila.trim().take(80),
        villageOrArea = detail.villageOrArea.trim().take(160),
        unionOrWard = detail.unionOrWard.trim().take(120),
        road = detail.road.trim().take(160),
        postCode = detail.postCode.trim().take(16),
        nearestStation = detail.nearestStation.trim().take(160),
        landmark = detail.landmark.trim().take(200),
        entranceNote = detail.entranceNote.trim().take(300),
        submittedBy = user.uid,
      )

    val hasPhoto = photoBytes != null && photoBytes.isNotEmpty()
    val submission =
      MosqueSubmission(
        id = subRef.id,
        targetMosqueId = detail.id.takeIf { it.isNotBlank() },
        detail = sanitizedDetail,
        hasPhoto = hasPhoto,
        submittedBy = user.uid,
        submittedByName = (user.displayName ?: "ব্যবহারকারী").trim().ifBlank { "ব্যবহারকারী" }.take(200),
      )

    val batch = firestore.batch()
    val subMap =
      FirestoreMapper.submissionToMap(
        submission = submission,
        json = json,
        isCreate = existingSubmissionId.isNullOrBlank(),
      )
    if (existingSubmissionId.isNullOrBlank()) {
      batch.set(subRef, subMap)
    } else {
      batch.update(subRef, subMap)
    }

    if (photoBytes != null && photoBytes.isNotEmpty()) {
      val photoRef = firestore.collection("submissionPhotos").document(subRef.id)
      batch.set(
        photoRef,
        mapOf(
          "submissionId" to subRef.id,
          "submittedBy" to user.uid,
          "districtCode" to sanitizedDetail.districtCode,
          "webpBytes" to Blob.fromBytes(photoBytes),
          "sizeBytes" to photoBytes.size.toLong(),
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }

    batch.update(
      userDocRef,
      mapOf(
        "lastSubmissionAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )

    batch.commit().await()
    if (!existingSubmissionId.isNullOrBlank() && !hasPhoto) {
      runCatching {
        firestore.collection("submissionPhotos").document(subRef.id).delete().await()
      }
    }
    subRef.id
  }.onFailure { err ->
    Log.e(TAG, "submitMosque failed", err)
  }

  suspend fun fetchMySubmissions(): Result<List<MosqueSubmission>> = runCatching {
    val uid = firebaseAuth.currentUser?.uid ?: return@runCatching emptyList()
    // Avoid composite index dependency so user submissions always load reliably
    val snap =
      firestore
        .collection("submissions")
        .whereEqualTo("submittedBy", uid)
        .limit(100)
        .get()
        .await()
    snap.documents
      .mapNotNull { FirestoreMapper.submissionFromDoc(it, json) }
      .sortedByDescending { it.createdAtEpochMs }
  }.onFailure { err ->
    Log.e(TAG, "fetchMySubmissions failed", err)
  }

  suspend fun loadSubmissionPhoto(submissionId: String): Result<ByteArray?> = runCatching {
    val doc = firestore.collection("submissionPhotos").document(submissionId).get().await()
    if (!doc.exists()) return@runCatching null
    doc.getBlob("webpBytes")?.toBytes()
  }
}
