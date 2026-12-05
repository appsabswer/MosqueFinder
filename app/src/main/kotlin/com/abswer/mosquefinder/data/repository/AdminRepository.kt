package com.abswer.mosquefinder.data.repository

import com.abswer.mosquefinder.data.local.AdminMediaHostStore
import com.abswer.mosquefinder.data.local.AppDatabase
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.entity.AreaPackMetaEntity
import com.abswer.mosquefinder.data.local.entity.MosqueDetailEntity
import com.abswer.mosquefinder.data.local.entity.MosqueSummaryEntity
import com.abswer.mosquefinder.data.remote.AreaPackCodec
import com.abswer.mosquefinder.data.remote.CatalogDistrictEntry
import com.abswer.mosquefinder.data.remote.ExternalPhotoHostClient
import com.abswer.mosquefinder.data.remote.FirestoreMapper
import com.abswer.mosquefinder.data.remote.UploadedPhotoUrls
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueSubmission
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.ReportItem
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.SubmissionStatus
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.domain.model.UserRole
import com.abswer.mosquefinder.util.DistanceCalculator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Singleton
class AdminRepository @Inject constructor(
  private val firestore: FirebaseFirestore,
  private val firebaseAuth: FirebaseAuth,
  private val database: AppDatabase,
  private val mosqueRepository: MosqueRepository,
  private val areaPackCodec: AreaPackCodec,
  private val bdLocationProvider: BdLocationProvider,
  private val mediaHostStore: AdminMediaHostStore,
  private val externalPhotoHostClient: ExternalPhotoHostClient,
  private val json: Json,
) {
  private val dao = database.mosqueDao()

  suspend fun fetchPendingSubmissions(roleInfo: RoleInfo): Result<List<MosqueSubmission>> =
    runCatching {
      if (!roleInfo.role.canModerate) error("অ্যাডমিন বা মডারেটর অনুমতি নেই।")
      val list =
        if (roleInfo.role == UserRole.DISTRICT_MODERATOR) {
          val districts = roleInfo.assignedDistricts.distinct()
          if (districts.isEmpty()) return@runCatching emptyList()
          districts.chunked(10).flatMap { chunk ->
            firestore
              .collection("submissions")
              .whereIn("districtCode", chunk)
              .limit(100)
              .get()
              .await()
              .documents
              .mapNotNull { FirestoreMapper.submissionFromDoc(it, json) }
              .filter { it.status == SubmissionStatus.PENDING }
          }
        } else {
          firestore
            .collection("submissions")
            .whereEqualTo("status", SubmissionStatus.PENDING.wireValue)
            .limit(100)
            .get()
            .await()
            .documents
            .mapNotNull { FirestoreMapper.submissionFromDoc(it, json) }
        }
      list.sortedByDescending { it.createdAtEpochMs }
    }

  suspend fun findNearbyDuplicates(
    lat: Double,
    lng: Double,
    districtCode: String,
    radiusMeters: Double = 150.0,
  ): List<MosqueSummary> {
    runCatching { mosqueRepository.syncDistrictIfNeeded(districtCode) }
    val local = dao.observeByDistrict(districtCode).first()
    return local
      .map { entity ->
        val distM = DistanceCalculator.haversineMeters(lat, lng, entity.lat, entity.lng)
        entity.toDomain(distanceKm = distM / 1000.0) to distM
      }
      .filter { it.second <= radiusMeters }
      .sortedBy { it.second }
      .map { it.first }
  }

  private sealed interface PhotoUpdateMode {
    data class Replace(val bytes: ByteArray) : PhotoUpdateMode
    data class Keep(val fallbackHasPhoto: Boolean) : PhotoUpdateMode
    data object Remove : PhotoUpdateMode
  }

  /**
   * Executes an atomic Firestore transaction writing:
   * 1. mosques/{mosqueId}
   * 2. mosquePhotos/{mosqueId} (if submission has photo)
   * 3. areaPacks/{districtCode} (recompressed gzip Blob)
   * 4. meta/catalog (incremented district version & count)
   * 5. submissions/{submissionId} (status = approved)
   * Then cleans up submissionPhotos/{submissionId}.
   */
  suspend fun approveSubmission(
    submission: MosqueSubmission,
    editedDetail: MosqueDetail,
    selectedBadge: TrustBadge,
  ): Result<String> = runCatching {
    // Load submission photo bytes beforehand if present (Firestore transactions cannot mix arbitrary post-read cleanup easily)
    val submissionPhotoBytes: ByteArray? =
      if (submission.hasPhoto) {
        val pDoc = firestore.collection("submissionPhotos").document(submission.id).get().await()
        if (pDoc.exists()) pDoc.getBlob("webpBytes")?.toBytes() else null
      } else {
        null
      }

    val mosqueId =
      submission.targetMosqueId?.takeIf { it.isNotBlank() }
        ?: firestore.collection("mosques").document().id
    val photoMode =
      when {
        submissionPhotoBytes != null && submissionPhotoBytes.isNotEmpty() ->
          PhotoUpdateMode.Replace(submissionPhotoBytes)
        !submission.targetMosqueId.isNullOrBlank() && editedDetail.hasPhoto ->
          PhotoUpdateMode.Keep(fallbackHasPhoto = true)
        else -> PhotoUpdateMode.Remove
      }

    publishMosqueInternal(
      mosqueId = mosqueId,
      editedDetail = editedDetail,
      selectedBadge = selectedBadge,
      submittedByOverride = submission.submittedBy,
      photoMode = photoMode,
      submissionToApprove = submission,
    )
  }.onFailure { err ->
    android.util.Log.e("AdminRepository", "approveSubmission failed for ${submission.id}", err)
  }

  /**
   * Directly updates an already-published mosque atomically across Firestore and Room
   * (for super_admin or district_moderator authorized for the mosque's district).
   */
  suspend fun updatePublishedMosque(
    mosqueId: String,
    editedDetail: MosqueDetail,
    selectedBadge: TrustBadge,
    newPhotoBytes: ByteArray?,
    removePhoto: Boolean,
  ): Result<String> = runCatching {
    require(mosqueId.isNotBlank()) { "মসজিদ আইডি সঠিক নয়।" }
    val photoMode =
      when {
        removePhoto -> PhotoUpdateMode.Remove
        newPhotoBytes != null && newPhotoBytes.isNotEmpty() -> PhotoUpdateMode.Replace(newPhotoBytes)
        else -> PhotoUpdateMode.Keep(fallbackHasPhoto = editedDetail.hasPhoto)
      }

    publishMosqueInternal(
      mosqueId = mosqueId,
      editedDetail = editedDetail,
      selectedBadge = selectedBadge,
      submittedByOverride = editedDetail.submittedBy,
      photoMode = photoMode,
      submissionToApprove = null,
    )
  }.onFailure { err ->
    android.util.Log.e("AdminRepository", "updatePublishedMosque failed for $mosqueId", err)
  }

  private fun sanitizeForPublish(
    mosqueId: String,
    editedDetail: MosqueDetail,
    selectedBadge: TrustBadge,
    submittedBy: String,
    adminUid: String,
    now: Long,
  ): MosqueDetail {
    val sanitizedYear = editedDetail.establishedYear?.takeIf { it in 600..2100 }
    val sanitizedMaghrib = editedDetail.jamatTimes.maghribOffsetMin?.takeIf { it in 0..180 }
    val sanitizedCapacity = editedDetail.facilities.capacity?.takeIf { it in 0..500000 }
    val rawCleanOff =
      if (editedDetail.officials.committeePhoneConsent) {
        editedDetail.officials
      } else {
        editedDetail.officials.copy(committeePhone = "")
      }
    val cleanOff =
      rawCleanOff.copy(
        imamInfo = rawCleanOff.imamInfo.trim().take(200),
        khatibInfo = rawCleanOff.khatibInfo.trim().take(200),
        muazzinInfo = rawCleanOff.muazzinInfo.trim().take(200),
        committeePhone = rawCleanOff.committeePhone.trim().take(40),
      )
    val cleanJamat =
      editedDetail.jamatTimes.copy(
        fajr = editedDetail.jamatTimes.fajr.trim().take(40),
        zuhr = editedDetail.jamatTimes.zuhr.trim().take(40),
        asr = editedDetail.jamatTimes.asr.trim().take(40),
        maghribOffsetMin = sanitizedMaghrib,
        isha = editedDetail.jamatTimes.isha.trim().take(40),
        jumahKhutba = editedDetail.jamatTimes.jumahKhutba.trim().take(40),
        jumahJamat = editedDetail.jamatTimes.jumahJamat.trim().take(40),
        eidTimes = editedDetail.jamatTimes.eidTimes.trim().take(160),
        tarawihType = editedDetail.jamatTimes.tarawihType.trim().take(80),
      )
    return editedDetail.copy(
      id = mosqueId,
      nameBn = editedDetail.nameBn.trim().take(200),
      nameEn = editedDetail.nameEn.trim().take(200),
      nickname = editedDetail.nickname.trim().take(150),
      establishedYear = sanitizedYear,
      history = editedDetail.history.trim().take(2000),
      division = editedDetail.division.trim().take(64),
      districtCode = editedDetail.districtCode.trim().take(16),
      districtNameBn = editedDetail.districtNameBn.trim().take(64),
      upazila = editedDetail.upazila.trim().take(80),
      villageOrArea = editedDetail.villageOrArea.trim().take(160),
      unionOrWard = editedDetail.unionOrWard.trim().take(120),
      road = editedDetail.road.trim().take(160),
      postCode = editedDetail.postCode.trim().take(16),
      nearestStation = editedDetail.nearestStation.trim().take(160),
      landmark = editedDetail.landmark.trim().take(200),
      entranceNote = editedDetail.entranceNote.trim().take(300),
      jamatTimes = cleanJamat,
      facilities = editedDetail.facilities.copy(capacity = sanitizedCapacity),
      officials = cleanOff,
      trustBadge = selectedBadge,
      submittedBy = submittedBy,
      approvedBy = adminUid,
      lastVerifiedAtEpochMs = now,
      updatedAtEpochMs = now,
    )
  }

  private suspend fun publishMosqueInternal(
    mosqueId: String,
    editedDetail: MosqueDetail,
    selectedBadge: TrustBadge,
    submittedByOverride: String,
    photoMode: PhotoUpdateMode,
    submissionToApprove: MosqueSubmission?,
  ): String {
    val adminUid = firebaseAuth.currentUser?.uid ?: error("সাইন-ইন প্রয়োজন।")
    require(editedDetail.nameBn.trim().isNotBlank()) { "মসজিদের নাম প্রয়োজন।" }
    require(editedDetail.districtCode.trim().isNotBlank()) { "জেলা নির্বাচন প্রয়োজন।" }

    val now = System.currentTimeMillis()
    val baseDetail =
      sanitizeForPublish(
        mosqueId = mosqueId,
        editedDetail = editedDetail,
        selectedBadge = selectedBadge,
        submittedBy = submittedByOverride,
        adminUid = adminUid,
        now = now,
      )
    val districtCode = baseDetail.districtCode
    val districtNameBn =
      baseDetail.districtNameBn.ifBlank {
        bdLocationProvider.findDistrictByCode(districtCode)?.nameBn ?: districtCode
      }

    val catalogRef = firestore.collection("meta").document("catalog")
    val packRef = firestore.collection("areaPacks").document(districtCode)
    val mosqueRef = firestore.collection("mosques").document(mosqueId)
    val photoRef = firestore.collection("mosquePhotos").document(mosqueId)
    val subRef = submissionToApprove?.let { firestore.collection("submissions").document(it.id) }

    val mediaConfig = mediaHostStore.currentConfig()
    val uploadedExternalUrls: UploadedPhotoUrls? =
      if (photoMode is PhotoUpdateMode.Replace && mediaConfig.isGitHubConfigured) {
        externalPhotoHostClient.uploadMosquePhoto(
          mosqueId = mosqueId,
          webpBytes = photoMode.bytes,
          config = mediaConfig,
        )
      } else {
        null
      }

    var finalDetail = baseDetail
    var newVersion = 1L
    var updatedSummaries = listOf(baseDetail.toSummary())
    var existingHadPhoto = false
    var oldDistrictCleanup: Triple<String, String, Pair<Long, List<MosqueSummary>>>? = null

    firestore
      .runTransaction { tx ->
        val existingMosqueDoc = tx.get(mosqueRef)
        val catalogDoc = tx.get(catalogRef)
        val packDoc = tx.get(packRef)

        val oldDistrictCode =
          existingMosqueDoc.getString("districtCode")?.takeIf { it.isNotBlank() && it != districtCode }
        val oldPackRef = oldDistrictCode?.let { firestore.collection("areaPacks").document(it) }
        val oldPackDoc = oldPackRef?.let { tx.get(it) }

        existingHadPhoto = existingMosqueDoc.exists() && existingMosqueDoc.getBoolean("hasPhoto") == true
        val existingPhotoUrl = existingMosqueDoc.getString("photoUrl").orEmpty()
        val existingMirrorUrl = existingMosqueDoc.getString("photoMirrorUrl").orEmpty()

        val resolvedHasPhoto =
          when (photoMode) {
            is PhotoUpdateMode.Replace -> true
            PhotoUpdateMode.Remove -> false
            is PhotoUpdateMode.Keep ->
              if (existingMosqueDoc.exists()) existingHadPhoto else photoMode.fallbackHasPhoto
          }
        val (resolvedPhotoUrl, resolvedMirrorUrl) =
          when (photoMode) {
            is PhotoUpdateMode.Replace ->
              if (uploadedExternalUrls != null) {
                uploadedExternalUrls.primaryUrl to uploadedExternalUrls.mirrorUrl
              } else {
                "" to ""
              }
            PhotoUpdateMode.Remove -> "" to ""
            is PhotoUpdateMode.Keep ->
              if (resolvedHasPhoto) {
                (existingPhotoUrl.ifBlank { baseDetail.photoUrl }) to
                  (existingMirrorUrl.ifBlank { baseDetail.photoMirrorUrl })
              } else {
                "" to ""
              }
          }

        val resolvedSubmittedBy =
          baseDetail.submittedBy.ifBlank { existingMosqueDoc.getString("submittedBy").orEmpty() }
        finalDetail =
          baseDetail.copy(
            hasPhoto = resolvedHasPhoto,
            photoUrl = resolvedPhotoUrl,
            photoMirrorUrl = resolvedMirrorUrl,
            submittedBy = resolvedSubmittedBy,
          )
        val summary = finalDetail.toSummary()

        val currentSummaries =
          if (packDoc.exists()) {
            val raw = packDoc.getBlob("payload")?.toBytes() ?: ByteArray(0)
            areaPackCodec.decodeGzip(raw).toMutableList()
          } else {
            mutableListOf()
          }

        currentSummaries.removeAll { it.id == mosqueId }
        currentSummaries.add(summary)
        updatedSummaries = currentSummaries

        val gzipBytes = areaPackCodec.encodeGzip(currentSummaries)
        val oldVersion = if (packDoc.exists()) (packDoc.getLong("version") ?: 0L) else 0L
        newVersion = oldVersion + 1L

        val existingDistricts =
          (catalogDoc.get("districts") as? Map<*, *>)
            ?.entries
            ?.associate { (k, v) -> k.toString() to v }
            ?.toMutableMap()
            ?: mutableMapOf()

        existingDistricts[districtCode] =
          mapOf(
            "version" to newVersion,
            "count" to currentSummaries.size,
            "districtNameBn" to districtNameBn,
          )

        if (oldDistrictCode != null && oldPackRef != null && oldPackDoc != null && oldPackDoc.exists()) {
          val oldSummaries =
            areaPackCodec
              .decodeGzip(oldPackDoc.getBlob("payload")?.toBytes() ?: ByteArray(0))
              .toMutableList()
          if (oldSummaries.removeAll { it.id == mosqueId }) {
            val oldDistrictName =
              oldPackDoc.getString("districtNameBn")
                ?: bdLocationProvider.findDistrictByCode(oldDistrictCode)?.nameBn
                ?: oldDistrictCode
            val movedPackVersion = (oldPackDoc.getLong("version") ?: 0L) + 1L
            val oldGzipBytes = areaPackCodec.encodeGzip(oldSummaries)
            tx.set(
              oldPackRef,
              mapOf(
                "districtCode" to oldDistrictCode,
                "districtNameBn" to oldDistrictName,
                "version" to movedPackVersion,
                "count" to oldSummaries.size,
                "payload" to Blob.fromBytes(oldGzipBytes),
                "updatedAt" to FieldValue.serverTimestamp(),
              ),
            )
            existingDistricts[oldDistrictCode] =
              mapOf(
                "version" to movedPackVersion,
                "count" to oldSummaries.size,
                "districtNameBn" to oldDistrictName,
              )
            oldDistrictCleanup =
              Triple(oldDistrictCode, oldDistrictName, movedPackVersion to oldSummaries)
          }
        }

        tx.set(mosqueRef, FirestoreMapper.detailToMap(finalDetail, adminUid))

        if (photoMode is PhotoUpdateMode.Replace && uploadedExternalUrls == null) {
          tx.set(
            photoRef,
            mapOf(
              "mosqueId" to mosqueId,
              "districtCode" to districtCode,
              "webpBytes" to Blob.fromBytes(photoMode.bytes),
              "sizeBytes" to photoMode.bytes.size.toLong(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }

        tx.set(
          packRef,
          mapOf(
            "districtCode" to districtCode,
            "districtNameBn" to districtNameBn,
            "version" to newVersion,
            "count" to currentSummaries.size,
            "payload" to Blob.fromBytes(gzipBytes),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )

        tx.set(
          catalogRef,
          mapOf(
            "districts" to existingDistricts,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )

        if (subRef != null) {
          tx.update(
            subRef,
            mapOf(
              "status" to SubmissionStatus.APPROVED.wireValue,
              "targetMosqueId" to mosqueId,
              "reviewedBy" to adminUid,
              "reviewNote" to "",
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
      }
      .await()

    // Clean up temporary submission photo outside transaction to stay well within Spark 1 GiB storage
    if (submissionToApprove?.hasPhoto == true) {
      runCatching {
        firestore.collection("submissionPhotos").document(submissionToApprove.id).delete().await()
      }
    }

    when (photoMode) {
      is PhotoUpdateMode.Replace -> {
        mosqueRepository.cacheLocalPhoto(
          mosqueId = mosqueId,
          bytes = photoMode.bytes,
          sourceUrl = uploadedExternalUrls?.primaryUrl.orEmpty(),
        )
        // Free Spark Firestore storage if photo was migrated to external GitHub/GitLab host
        if (uploadedExternalUrls != null && existingHadPhoto) {
          runCatching {
            firestore.collection("mosquePhotos").document(mosqueId).delete().await()
          }
        }
      }
      PhotoUpdateMode.Remove -> {
        mosqueRepository.invalidateCachedPhoto(mosqueId)
        if (existingHadPhoto) {
          runCatching {
            firestore.collection("mosquePhotos").document(mosqueId).delete().await()
          }
        }
        externalPhotoHostClient.deleteMosquePhotoBestEffort(mosqueId, mediaConfig)
      }
      is PhotoUpdateMode.Keep -> Unit
    }

    // Update local Room immediately
    oldDistrictCleanup?.let { (oldCode, oldName, verAndList) ->
      dao.replaceDistrictPack(
        meta =
          AreaPackMetaEntity(
            districtCode = oldCode,
            districtNameBn = oldName,
            version = verAndList.first,
            mosqueCount = verAndList.second.size,
            lastSyncedAtEpochMs = now,
          ),
        mosques = verAndList.second.map { MosqueSummaryEntity.fromDomain(it) },
      )
    }
    dao.replaceDistrictPack(
      meta =
        AreaPackMetaEntity(
          districtCode = districtCode,
          districtNameBn = districtNameBn,
          version = newVersion,
          mosqueCount = updatedSummaries.size,
          lastSyncedAtEpochMs = now,
        ),
      mosques = updatedSummaries.map { MosqueSummaryEntity.fromDomain(it) },
    )
    dao.upsertDetail(
      MosqueDetailEntity(
        id = mosqueId,
        jsonPayload = json.encodeToString(finalDetail),
        fetchedAtEpochMs = now,
      ),
    )

    return mosqueId
  }

  suspend fun requestRevision(submissionId: String, reason: String): Result<Unit> = runCatching {
    val cleanReason = reason.trim().take(300)
    require(cleanReason.isNotEmpty()) { "অনুগ্রহ করে সংশোধনের কারণ লিখুন।" }
    val adminUid = firebaseAuth.currentUser?.uid ?: error("সাইন-ইন প্রয়োজন।")
    firestore
      .collection("submissions")
      .document(submissionId)
      .update(
        mapOf(
          "status" to SubmissionStatus.NEEDS_REVISION.wireValue,
          "reviewNote" to cleanReason,
          "reviewedBy" to adminUid,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      .await()
  }

  suspend fun rejectSubmission(
    submissionId: String,
    reason: String,
    hasPhoto: Boolean,
  ): Result<Unit> = runCatching {
    val cleanReason = reason.trim().take(300)
    require(cleanReason.isNotEmpty()) { "অনুগ্রহ করে বাতিলের কারণ লিখুন।" }
    val adminUid = firebaseAuth.currentUser?.uid ?: error("সাইন-ইন প্রয়োজন।")
    firestore
      .collection("submissions")
      .document(submissionId)
      .update(
        mapOf(
          "status" to SubmissionStatus.REJECTED.wireValue,
          "reviewNote" to cleanReason,
          "reviewedBy" to adminUid,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      .await()

    if (hasPhoto) {
      runCatching {
        firestore.collection("submissionPhotos").document(submissionId).delete().await()
      }
    }
  }

  suspend fun fetchOpenReports(roleInfo: RoleInfo): Result<List<ReportItem>> = runCatching {
    if (!roleInfo.role.canModerate) error("অ্যাডমিন বা মডারেটর অনুমতি নেই।")
    val snap =
      firestore
        .collection("reports")
        .whereEqualTo("status", "open")
        .limit(100)
        .get()
        .await()
    val items =
      snap.documents
        .mapNotNull { FirestoreMapper.reportFromDoc(it) }
        .sortedByDescending { it.createdAtEpochMs }
    if (roleInfo.role == UserRole.DISTRICT_MODERATOR) {
      items.filter { it.districtCode in roleInfo.assignedDistricts }
    } else {
      items
    }
  }

  suspend fun resolveReport(reportId: String, resolution: String): Result<Unit> = runCatching {
    val adminUid = firebaseAuth.currentUser?.uid ?: error("সাইন-ইন প্রয়োজন।")
    firestore
      .collection("reports")
      .document(reportId)
      .update(
        mapOf(
          "status" to resolution,
          "resolvedBy" to adminUid,
          "resolvedAt" to FieldValue.serverTimestamp(),
        ),
      )
      .await()
  }

  suspend fun setUserBlocked(targetUid: String, blocked: Boolean): Result<Unit> = runCatching {
    firestore
      .collection("users")
      .document(targetUid.trim())
      .update(
        mapOf(
          "isBlocked" to blocked,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      .await()
  }

  suspend fun assignRole(
    targetUid: String,
    role: UserRole,
    assignedDistricts: List<String>,
  ): Result<Unit> = runCatching {
    val adminUid = firebaseAuth.currentUser?.uid ?: error("সাইন-ইন প্রয়োজন।")
    val cleanUid = targetUid.trim()
    require(cleanUid.isNotEmpty()) { "সঠিক UID লিখুন।" }
    if (role == UserRole.USER) {
      firestore.collection("roles").document(cleanUid).delete().await()
    } else {
      firestore
        .collection("roles")
        .document(cleanUid)
        .set(
          mapOf(
            "uid" to cleanUid,
            "role" to role.wireValue,
            "assignedDistricts" to assignedDistricts,
            "updatedBy" to adminUid,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        .await()
    }
  }

  suspend fun fetchCatalogSnapshot(): Result<Map<String, CatalogDistrictEntry>> =
    mosqueRepository.fetchCatalog(force = true)

  suspend fun exportAllCatalogMosquesAsJson(): Result<String> = runCatching {
    val catalog = mosqueRepository.fetchCatalog(force = true).getOrDefault(emptyMap())
    for (code in catalog.keys) {
      mosqueRepository.syncDistrictIfNeeded(code, force = false)
    }
    val all = dao.observeAllSummaries().first().map { it.toDomain() }
    json.encodeToString(all)
  }

  suspend fun exportAllCatalogMosquesAsCsv(): Result<String> = runCatching {
    val catalog = mosqueRepository.fetchCatalog(force = true).getOrDefault(emptyMap())
    for (code in catalog.keys) {
      mosqueRepository.syncDistrictIfNeeded(code, force = false)
    }
    val all = dao.observeAllSummaries().first().map { it.toDomain() }
    buildString {
      appendLine("id,nameBn,nameEn,type,division,districtCode,districtNameBn,upazila,villageOrArea,lat,lng,trustBadge,nextJamatPreview,hasWomenPrayer,hasParking,hasMusafirStay")
      for (m in all) {
        appendLine(
          listOf(
            m.id,
            csvEscape(m.nameBn),
            csvEscape(m.nameEn),
            m.type.wireValue,
            csvEscape(m.division),
            m.districtCode,
            csvEscape(m.districtNameBn),
            csvEscape(m.upazila),
            csvEscape(m.villageOrArea),
            m.lat.toString(),
            m.lng.toString(),
            m.trustBadge.wireValue,
            csvEscape(m.nextJamatPreview),
            m.hasWomenPrayer.toString(),
            m.hasParking.toString(),
            m.hasMusafirStay.toString(),
          ).joinToString(","),
        )
      }
    }
  }

  private fun csvEscape(value: String): String {
    val clean = value.replace("\"", "\"\"").replace("\n", " ")
    return "\"$clean\""
  }
}
