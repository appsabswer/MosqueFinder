package com.abswer.mosquefinder.data.remote

import com.abswer.mosquefinder.domain.model.AhleSunnatIndicators
import com.abswer.mosquefinder.domain.model.FacilityState
import com.abswer.mosquefinder.domain.model.JamatTimes
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueFacilities
import com.abswer.mosquefinder.domain.model.MosqueInstitutions
import com.abswer.mosquefinder.domain.model.MosqueOfficials
import com.abswer.mosquefinder.domain.model.MosqueSubmission
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.ReportItem
import com.abswer.mosquefinder.domain.model.ReportReason
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.SubmissionStatus
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.domain.model.UserProfile
import com.abswer.mosquefinder.domain.model.UserRole
import com.google.firebase.FirebaseException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CatalogDistrictEntry(
  val districtCode: String,
  val districtNameBn: String,
  val version: Long,
  val count: Int,
)

object FirestoreMapper {
  fun parseCatalog(doc: DocumentSnapshot): Map<String, CatalogDistrictEntry> {
    val rawMap = doc.get("districts") as? Map<*, *> ?: return emptyMap()
    val result = mutableMapOf<String, CatalogDistrictEntry>()
    for ((k, v) in rawMap) {
      val code = k as? String ?: continue
      val entry = v as? Map<*, *> ?: continue
      result[code] =
        CatalogDistrictEntry(
          districtCode = code,
          districtNameBn = entry["districtNameBn"] as? String ?: code,
          version = (entry["version"] as? Number)?.toLong() ?: 0L,
          count = (entry["count"] as? Number)?.toInt() ?: 0,
        )
    }
    return result
  }

  fun detailToMap(detail: MosqueDetail, approvedByUid: String): Map<String, Any?> =
    mapOf(
      "id" to detail.id,
      "nameBn" to detail.nameBn,
      "nameEn" to detail.nameEn,
      "nickname" to detail.nickname,
      "type" to detail.type.wireValue,
      "establishedYear" to detail.establishedYear,
      "history" to detail.history,
      "division" to detail.division,
      "districtCode" to detail.districtCode,
      "districtNameBn" to detail.districtNameBn,
      "upazila" to detail.upazila,
      "villageOrArea" to detail.villageOrArea,
      "unionOrWard" to detail.unionOrWard,
      "road" to detail.road,
      "postCode" to detail.postCode,
      "nearestStation" to detail.nearestStation,
      "landmark" to detail.landmark,
      "entranceNote" to detail.entranceNote,
      "lat" to detail.lat,
      "lng" to detail.lng,
      "jamatTimes" to
        mapOf(
          "fajr" to detail.jamatTimes.fajr,
          "zuhr" to detail.jamatTimes.zuhr,
          "asr" to detail.jamatTimes.asr,
          "maghribOffsetMin" to detail.jamatTimes.maghribOffsetMin,
          "isha" to detail.jamatTimes.isha,
          "jumahKhutba" to detail.jamatTimes.jumahKhutba,
          "jumahJamat" to detail.jamatTimes.jumahJamat,
          "eidTimes" to detail.jamatTimes.eidTimes,
          "tarawihType" to detail.jamatTimes.tarawihType,
        ),
      "indicators" to
        mapOf(
          "miladQiyam" to detail.indicators.miladQiyam,
          "salatSalam" to detail.indicators.salatSalam,
          "eidEMiladunnabi" to detail.indicators.eidEMiladunnabi,
          "giyarviBarvi" to detail.indicators.giyarviBarvi,
          "khatmeGhausia" to detail.indicators.khatmeGhausia,
          "weeklyDarsMahfil" to detail.indicators.weeklyDarsMahfil,
          "verifiedImamLineage" to detail.indicators.verifiedImamLineage,
        ),
      "facilities" to
        mapOf(
          "womenPrayerArea" to detail.facilities.womenPrayerArea.wireValue,
          "wuduKhana" to detail.facilities.wuduKhana.wireValue,
          "toilet" to detail.facilities.toilet.wireValue,
          "ghuslFacility" to detail.facilities.ghuslFacility.wireValue,
          "musafirStay" to detail.facilities.musafirStay.wireValue,
          "parking" to detail.facilities.parking.wireValue,
          "wheelchairRamp" to detail.facilities.wheelchairRamp.wireValue,
          "powerBackup" to detail.facilities.powerBackup.wireValue,
          "ac" to detail.facilities.ac.wireValue,
          "capacity" to detail.facilities.capacity,
        ),
      "institutions" to
        mapOf(
          "maktab" to detail.institutions.maktab.wireValue,
          "hifzKhana" to detail.institutions.hifzKhana.wireValue,
          "attachedMadrasa" to detail.institutions.attachedMadrasa.wireValue,
          "janazaGhusl" to detail.institutions.janazaGhusl.wireValue,
          "library" to detail.institutions.library.wireValue,
          "ramadanIftar" to detail.institutions.ramadanIftar.wireValue,
        ),
      "officials" to
        mapOf(
          "imamInfo" to detail.officials.imamInfo,
          "khatibInfo" to detail.officials.khatibInfo,
          "muazzinInfo" to detail.officials.muazzinInfo,
          // Never publish committee phone without explicit consent
          "committeePhone" to
            if (detail.officials.committeePhoneConsent) detail.officials.committeePhone else "",
          "committeePhoneConsent" to detail.officials.committeePhoneConsent,
        ),
      "trustBadge" to detail.trustBadge.wireValue,
      "hasPhoto" to detail.hasPhoto,
      "photoUrl" to detail.photoUrl,
      "photoMirrorUrl" to detail.photoMirrorUrl,
      "submittedBy" to detail.submittedBy,
      "approvedBy" to approvedByUid,
      "lastVerifiedAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )

  fun mosqueFromDoc(doc: DocumentSnapshot): MosqueDetail? {
    val nameBn = doc.getString("nameBn") ?: return null
    val districtCode = doc.getString("districtCode") ?: return null
    val lat = doc.getDouble("lat") ?: return null
    val lng = doc.getDouble("lng") ?: return null

    val jamatMap = doc.get("jamatTimes") as? Map<*, *> ?: emptyMap<String, Any?>()
    val indMap = doc.get("indicators") as? Map<*, *> ?: emptyMap<String, Any?>()
    val facMap = doc.get("facilities") as? Map<*, *> ?: emptyMap<String, Any?>()
    val instMap = doc.get("institutions") as? Map<*, *> ?: emptyMap<String, Any?>()
    val offMap = doc.get("officials") as? Map<*, *> ?: emptyMap<String, Any?>()

    return MosqueDetail(
      id = doc.id,
      nameBn = nameBn,
      nameEn = doc.getString("nameEn").orEmpty(),
      nickname = doc.getString("nickname").orEmpty(),
      type = MosqueType.fromWire(doc.getString("type")),
      establishedYear = (doc.get("establishedYear") as? Number)?.toInt(),
      history = doc.getString("history").orEmpty(),
      division = doc.getString("division").orEmpty(),
      districtCode = districtCode,
      districtNameBn = doc.getString("districtNameBn").orEmpty(),
      upazila = doc.getString("upazila").orEmpty(),
      villageOrArea = doc.getString("villageOrArea").orEmpty(),
      unionOrWard = doc.getString("unionOrWard").orEmpty(),
      road = doc.getString("road").orEmpty(),
      postCode = doc.getString("postCode").orEmpty(),
      nearestStation = doc.getString("nearestStation").orEmpty(),
      landmark = doc.getString("landmark").orEmpty(),
      entranceNote = doc.getString("entranceNote").orEmpty(),
      lat = lat,
      lng = lng,
      jamatTimes =
        JamatTimes(
          fajr = jamatMap["fajr"] as? String ?: "",
          zuhr = jamatMap["zuhr"] as? String ?: "",
          asr = jamatMap["asr"] as? String ?: "",
          maghribOffsetMin = (jamatMap["maghribOffsetMin"] as? Number)?.toInt(),
          isha = jamatMap["isha"] as? String ?: "",
          jumahKhutba = jamatMap["jumahKhutba"] as? String ?: "",
          jumahJamat = jamatMap["jumahJamat"] as? String ?: "",
          eidTimes = jamatMap["eidTimes"] as? String ?: "",
          tarawihType = jamatMap["tarawihType"] as? String ?: "",
        ),
      indicators =
        AhleSunnatIndicators(
          miladQiyam = indMap["miladQiyam"] as? Boolean ?: false,
          salatSalam = indMap["salatSalam"] as? Boolean ?: false,
          eidEMiladunnabi = indMap["eidEMiladunnabi"] as? Boolean ?: false,
          giyarviBarvi = indMap["giyarviBarvi"] as? Boolean ?: false,
          khatmeGhausia = indMap["khatmeGhausia"] as? Boolean ?: false,
          weeklyDarsMahfil = indMap["weeklyDarsMahfil"] as? Boolean ?: false,
          verifiedImamLineage = indMap["verifiedImamLineage"] as? Boolean ?: false,
        ),
      facilities =
        MosqueFacilities(
          womenPrayerArea = FacilityState.fromWire(facMap["womenPrayerArea"] as? String),
          wuduKhana = FacilityState.fromWire(facMap["wuduKhana"] as? String),
          toilet = FacilityState.fromWire(facMap["toilet"] as? String),
          ghuslFacility = FacilityState.fromWire(facMap["ghuslFacility"] as? String),
          musafirStay = FacilityState.fromWire(facMap["musafirStay"] as? String),
          parking = FacilityState.fromWire(facMap["parking"] as? String),
          wheelchairRamp = FacilityState.fromWire(facMap["wheelchairRamp"] as? String),
          powerBackup = FacilityState.fromWire(facMap["powerBackup"] as? String),
          ac = FacilityState.fromWire(facMap["ac"] as? String),
          capacity = (facMap["capacity"] as? Number)?.toInt(),
        ),
      institutions =
        MosqueInstitutions(
          maktab = FacilityState.fromWire(instMap["maktab"] as? String),
          hifzKhana = FacilityState.fromWire(instMap["hifzKhana"] as? String),
          attachedMadrasa = FacilityState.fromWire(instMap["attachedMadrasa"] as? String),
          janazaGhusl = FacilityState.fromWire(instMap["janazaGhusl"] as? String),
          library = FacilityState.fromWire(instMap["library"] as? String),
          ramadanIftar = FacilityState.fromWire(instMap["ramadanIftar"] as? String),
        ),
      officials =
        MosqueOfficials(
          imamInfo = offMap["imamInfo"] as? String ?: "",
          khatibInfo = offMap["khatibInfo"] as? String ?: "",
          muazzinInfo = offMap["muazzinInfo"] as? String ?: "",
          committeePhone = offMap["committeePhone"] as? String ?: "",
          committeePhoneConsent = offMap["committeePhoneConsent"] as? Boolean ?: false,
        ),
      trustBadge = TrustBadge.fromWire(doc.getString("trustBadge")),
      hasPhoto = doc.getBoolean("hasPhoto") ?: false,
      photoUrl = doc.getString("photoUrl").orEmpty(),
      photoMirrorUrl = doc.getString("photoMirrorUrl").orEmpty(),
      submittedBy = doc.getString("submittedBy").orEmpty(),
      approvedBy = doc.getString("approvedBy").orEmpty(),
      lastVerifiedAtEpochMs = doc.getTimestamp("lastVerifiedAt")?.toDate()?.time ?: 0L,
      updatedAtEpochMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
    )
  }

  fun submissionToMap(
    submission: MosqueSubmission,
    json: Json,
    isCreate: Boolean,
  ): Map<String, Any?> {
    val payloadJson = json.encodeToString(submission.detail)
    val map =
      mutableMapOf<String, Any?>(
        "id" to submission.id,
        "targetMosqueId" to submission.targetMosqueId,
        "districtCode" to submission.detail.districtCode,
        "status" to SubmissionStatus.PENDING.wireValue,
        "reviewNote" to "",
        "submittedBy" to submission.submittedBy,
        "submittedByName" to submission.submittedByName,
        "reviewedBy" to "",
        "hasPhoto" to submission.hasPhoto,
        "payloadJson" to payloadJson,
        "updatedAt" to FieldValue.serverTimestamp(),
      )
    if (isCreate) {
      map["createdAt"] = FieldValue.serverTimestamp()
    }
    return map
  }

  fun submissionFromDoc(doc: DocumentSnapshot, json: Json): MosqueSubmission? {
    val payloadJson = doc.getString("payloadJson") ?: return null
    val detail = runCatching { json.decodeFromString<MosqueDetail>(payloadJson) }.getOrNull()
      ?: return null
    return MosqueSubmission(
      id = doc.id,
      targetMosqueId = doc.getString("targetMosqueId"),
      detail = detail,
      hasPhoto = doc.getBoolean("hasPhoto") ?: false,
      status = SubmissionStatus.fromWire(doc.getString("status")),
      reviewNote = doc.getString("reviewNote").orEmpty(),
      submittedBy = doc.getString("submittedBy").orEmpty(),
      submittedByName = doc.getString("submittedByName").orEmpty(),
      reviewedBy = doc.getString("reviewedBy").orEmpty(),
      createdAtEpochMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
      updatedAtEpochMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L,
    )
  }

  fun reportFromDoc(doc: DocumentSnapshot): ReportItem? {
    val mosqueId = doc.getString("mosqueId") ?: return null
    return ReportItem(
      id = doc.id,
      mosqueId = mosqueId,
      mosqueNameBn = doc.getString("mosqueNameBn").orEmpty(),
      districtCode = doc.getString("districtCode").orEmpty(),
      reason = ReportReason.fromWire(doc.getString("reason")),
      details = doc.getString("details").orEmpty(),
      reportedBy = doc.getString("reportedBy").orEmpty(),
      status = doc.getString("status") ?: "open",
      createdAtEpochMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
    )
  }

  fun roleFromDoc(doc: DocumentSnapshot): RoleInfo {
    if (!doc.exists()) return RoleInfo(uid = doc.id, role = UserRole.USER)
    val districts =
      (doc.get("assignedDistricts") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return RoleInfo(
      uid = doc.id,
      role = UserRole.fromWire(doc.getString("role")?.trim()?.lowercase()),
      assignedDistricts = districts,
    )
  }

  fun userFromDoc(doc: DocumentSnapshot): UserProfile? {
    if (!doc.exists()) return null
    val favs = (doc.get("favoriteIds") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return UserProfile(
      uid = doc.id,
      displayName = doc.getString("displayName").orEmpty(),
      email = doc.getString("email").orEmpty(),
      isBlocked = doc.getBoolean("isBlocked") ?: false,
      termsAcceptedAtEpochMs = doc.getTimestamp("termsAcceptedAt")?.toDate()?.time ?: 0L,
      lastSubmissionAtEpochMs = (doc.get("lastSubmissionAt") as? Timestamp)?.toDate()?.time ?: 0L,
      favoriteIds = favs,
    )
  }
}

fun Throwable.toBanglaMessage(fallback: String): String {
  val fsEx = this as? FirebaseFirestoreException
  if (fsEx != null) {
    return when (fsEx.code) {
      FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        "সার্ভার অনুমতি পাওয়া যায়নি (Firestore Rules অথবা অ্যাকাউন্ট যাচাই করুন)।"
      FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
        "ডাটাবেজের শর্ত বা ইনডেক্স প্রস্তুত নয়। কিছুক্ষণ পর আবার চেষ্টা করুন।"
      FirebaseFirestoreException.Code.UNAVAILABLE,
      FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
        "ইন্টারনেট সংযোগ দুর্বল বা সার্ভারের সাথে সংযোগ পাওয়া যাচ্ছে না।"
      FirebaseFirestoreException.Code.NOT_FOUND ->
        "প্রয়োজনীয় অ্যাকাউন্ট বা নথি পাওয়া যায়নি। আবার চেষ্টা করুন।"
      FirebaseFirestoreException.Code.ABORTED ->
        "একই সময়ে অন্য পরিবর্তনের কারণে কাজটি সম্পন্ন হয়নি, আবার চেষ্টা করুন।"
      FirebaseFirestoreException.Code.UNAUTHENTICATED ->
        "আপনার সেশন শেষ হয়েছে। অনুগ্রহ করে আবার সাইন-ইন করুন।"
      else -> fsEx.localizedMessage ?: fallback
    }
  }
  if (this is UnknownHostException || this is SocketTimeoutException) {
    return "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
  }
  if (this is IllegalStateException || this is IllegalArgumentException) {
    return message?.takeIf { it.isNotBlank() } ?: fallback
  }
  if (this is FirebaseException) {
    return localizedMessage ?: fallback
  }
  return localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
}
