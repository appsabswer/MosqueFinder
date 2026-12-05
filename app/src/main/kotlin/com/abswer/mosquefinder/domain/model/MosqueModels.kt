package com.abswer.mosquefinder.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MosqueType(val wireValue: String) {
  JAME("jame"),
  PANJEGANA("panjegana"),
  MADRASA("madrasa"),
  KHANKAH_MAZAR("khankah_mazar");

  companion object {
    fun fromWire(value: String?): MosqueType =
      entries.firstOrNull { it.wireValue == value } ?: JAME
  }
}

@Serializable
enum class TrustBadge(val wireValue: String) {
  FIELD_VERIFIED("field_verified"),
  COMMUNITY_CONFIRMED("community_confirmed"),
  APPROVED("approved"),
  NEEDS_REVERIFICATION("needs_reverification");

  companion object {
    fun fromWire(value: String?): TrustBadge =
      entries.firstOrNull { it.wireValue == value } ?: APPROVED
  }
}

@Serializable
enum class FacilityState(val wireValue: String) {
  YES("yes"),
  NO("no"),
  UNKNOWN("unknown");

  companion object {
    fun fromWire(value: String?): FacilityState =
      entries.firstOrNull { it.wireValue == value } ?: UNKNOWN
  }
}

@Serializable
enum class UserRole(val wireValue: String) {
  USER("user"),
  MOSQUE_REP("mosque_rep"),
  DISTRICT_MODERATOR("district_moderator"),
  SUPER_ADMIN("super_admin");

  val canModerate: Boolean
    get() = this == DISTRICT_MODERATOR || this == SUPER_ADMIN

  companion object {
    fun fromWire(value: String?): UserRole =
      entries.firstOrNull { it.wireValue == value } ?: USER
  }
}

@Serializable
enum class SubmissionStatus(val wireValue: String) {
  PENDING("pending"),
  APPROVED("approved"),
  NEEDS_REVISION("needs_revision"),
  REJECTED("rejected");

  companion object {
    fun fromWire(value: String?): SubmissionStatus =
      entries.firstOrNull { it.wireValue == value } ?: PENDING
  }
}

@Serializable
enum class ReportReason(val wireValue: String) {
  WRONG_LOCATION("wrong_location"),
  WRONG_JAMAT("wrong_jamat"),
  AKIDA_MISMATCH("akida_mismatch"),
  DUPLICATE("duplicate"),
  OFFENSIVE("offensive");

  companion object {
    fun fromWire(value: String?): ReportReason =
      entries.firstOrNull { it.wireValue == value } ?: WRONG_LOCATION
  }
}

@Serializable
data class JamatTimes(
  val fajr: String = "",
  val zuhr: String = "",
  val asr: String = "",
  val maghribOffsetMin: Int? = null,
  val isha: String = "",
  val jumahKhutba: String = "",
  val jumahJamat: String = "",
  val eidTimes: String = "",
  val tarawihType: String = "",
) {
  fun previewText(): String {
    val parts = buildList {
      if (fajr.isNotBlank()) add("ফজর $fajr")
      if (zuhr.isNotBlank()) add("যোহর $zuhr")
      if (asr.isNotBlank()) add("আসর $asr")
      if (maghribOffsetMin != null) add("মাগরিব +${maghribOffsetMin}মি")
      if (isha.isNotBlank()) add("এশা $isha")
      if (jumahJamat.isNotBlank()) add("জুমা $jumahJamat")
    }
    return parts.firstOrNull() ?: ""
  }
}

@Serializable
data class AhleSunnatIndicators(
  val miladQiyam: Boolean = false,
  val salatSalam: Boolean = false,
  val eidEMiladunnabi: Boolean = false,
  val giyarviBarvi: Boolean = false,
  val khatmeGhausia: Boolean = false,
  val weeklyDarsMahfil: Boolean = false,
  val verifiedImamLineage: Boolean = false,
) {
  fun hasAtLeastOne(): Boolean =
    miladQiyam ||
      salatSalam ||
      eidEMiladunnabi ||
      giyarviBarvi ||
      khatmeGhausia ||
      weeklyDarsMahfil ||
      verifiedImamLineage
}

@Serializable
data class MosqueFacilities(
  val womenPrayerArea: FacilityState = FacilityState.UNKNOWN,
  val wuduKhana: FacilityState = FacilityState.UNKNOWN,
  val toilet: FacilityState = FacilityState.UNKNOWN,
  val ghuslFacility: FacilityState = FacilityState.UNKNOWN,
  val musafirStay: FacilityState = FacilityState.UNKNOWN,
  val parking: FacilityState = FacilityState.UNKNOWN,
  val wheelchairRamp: FacilityState = FacilityState.UNKNOWN,
  val powerBackup: FacilityState = FacilityState.UNKNOWN,
  val ac: FacilityState = FacilityState.UNKNOWN,
  val capacity: Int? = null,
)

@Serializable
data class MosqueInstitutions(
  val maktab: FacilityState = FacilityState.UNKNOWN,
  val hifzKhana: FacilityState = FacilityState.UNKNOWN,
  val attachedMadrasa: FacilityState = FacilityState.UNKNOWN,
  val janazaGhusl: FacilityState = FacilityState.UNKNOWN,
  val library: FacilityState = FacilityState.UNKNOWN,
  val ramadanIftar: FacilityState = FacilityState.UNKNOWN,
)

@Serializable
data class MosqueOfficials(
  val imamInfo: String = "",
  val khatibInfo: String = "",
  val muazzinInfo: String = "",
  val committeePhone: String = "",
  val committeePhoneConsent: Boolean = false,
)

@Serializable
data class MosqueSummary(
  val id: String,
  val nameBn: String,
  val nameEn: String = "",
  val type: MosqueType = MosqueType.JAME,
  val division: String = "",
  val districtCode: String,
  val districtNameBn: String = "",
  val upazila: String = "",
  val villageOrArea: String = "",
  val lat: Double,
  val lng: Double,
  val trustBadge: TrustBadge = TrustBadge.APPROVED,
  val nextJamatPreview: String = "",
  val hasWomenPrayer: Boolean = false,
  val hasParking: Boolean = false,
  val hasMusafirStay: Boolean = false,
  val hasWudu: Boolean = false,
  val hasWheelchairRamp: Boolean = false,
  val hasAc: Boolean = false,
  val hasPhoto: Boolean = false,
  val updatedAtEpochMs: Long = 0L,
  val distanceKm: Double? = null,
)

@Serializable
data class MosqueDetail(
  val id: String,
  val nameBn: String,
  val nameEn: String = "",
  val nickname: String = "",
  val type: MosqueType = MosqueType.JAME,
  val establishedYear: Int? = null,
  val history: String = "",
  val division: String = "",
  val districtCode: String,
  val districtNameBn: String = "",
  val upazila: String = "",
  val villageOrArea: String = "",
  val unionOrWard: String = "",
  val road: String = "",
  val postCode: String = "",
  val nearestStation: String = "",
  val landmark: String = "",
  val entranceNote: String = "",
  val lat: Double,
  val lng: Double,
  val jamatTimes: JamatTimes = JamatTimes(),
  val indicators: AhleSunnatIndicators = AhleSunnatIndicators(),
  val facilities: MosqueFacilities = MosqueFacilities(),
  val institutions: MosqueInstitutions = MosqueInstitutions(),
  val officials: MosqueOfficials = MosqueOfficials(),
  val trustBadge: TrustBadge = TrustBadge.APPROVED,
  val hasPhoto: Boolean = false,
  val photoUrl: String = "",
  val photoMirrorUrl: String = "",
  val submittedBy: String = "",
  val approvedBy: String = "",
  val lastVerifiedAtEpochMs: Long = 0L,
  val updatedAtEpochMs: Long = 0L,
) {
  fun fullAddressBn(): String =
    listOf(villageOrArea, unionOrWard, upazila, districtNameBn)
      .filter { it.isNotBlank() }
      .joinToString(", ")

  fun toSummary(): MosqueSummary =
    MosqueSummary(
      id = id,
      nameBn = nameBn,
      nameEn = nameEn,
      type = type,
      division = division,
      districtCode = districtCode,
      districtNameBn = districtNameBn,
      upazila = upazila,
      villageOrArea = villageOrArea,
      lat = lat,
      lng = lng,
      trustBadge = trustBadge,
      nextJamatPreview = jamatTimes.previewText(),
      hasWomenPrayer = facilities.womenPrayerArea == FacilityState.YES,
      hasParking = facilities.parking == FacilityState.YES,
      hasMusafirStay = facilities.musafirStay == FacilityState.YES,
      hasWudu = facilities.wuduKhana == FacilityState.YES,
      hasWheelchairRamp = facilities.wheelchairRamp == FacilityState.YES,
      hasAc = facilities.ac == FacilityState.YES,
      hasPhoto = hasPhoto,
      updatedAtEpochMs = updatedAtEpochMs,
    )
}

@Serializable
data class MosqueSubmission(
  val id: String = "",
  val targetMosqueId: String? = null,
  val detail: MosqueDetail,
  val hasPhoto: Boolean = false,
  val status: SubmissionStatus = SubmissionStatus.PENDING,
  val reviewNote: String = "",
  val submittedBy: String = "",
  val submittedByName: String = "",
  val reviewedBy: String = "",
  val createdAtEpochMs: Long = 0L,
  val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class ReportItem(
  val id: String = "",
  val mosqueId: String = "",
  val mosqueNameBn: String = "",
  val districtCode: String = "",
  val reason: ReportReason = ReportReason.WRONG_LOCATION,
  val details: String = "",
  val reportedBy: String = "",
  val status: String = "open",
  val createdAtEpochMs: Long = 0L,
)

data class RoleInfo(
  val uid: String = "",
  val role: UserRole = UserRole.USER,
  val assignedDistricts: List<String> = emptyList(),
) {
  fun canModerateDistrict(districtCode: String): Boolean =
    role == UserRole.SUPER_ADMIN ||
      (role == UserRole.DISTRICT_MODERATOR && districtCode in assignedDistricts)
}

data class UserProfile(
  val uid: String = "",
  val displayName: String = "",
  val email: String = "",
  val photoUrl: String = "",
  val isBlocked: Boolean = false,
  val termsAcceptedAtEpochMs: Long = 0L,
  val lastSubmissionAtEpochMs: Long = 0L,
  val favoriteIds: List<String> = emptyList(),
)

@Serializable
data class BdLocationsRoot(
  val divisions: List<BdDivision> = emptyList(),
)

@Serializable
data class BdDivision(
  val code: String,
  val nameBn: String,
  val nameEn: String,
  val districts: List<BdDistrict> = emptyList(),
)

@Serializable
data class BdDistrict(
  val code: String,
  val nameBn: String,
  val nameEn: String,
  val lat: Double,
  val lng: Double,
  val upazilas: List<String> = emptyList(),
)
