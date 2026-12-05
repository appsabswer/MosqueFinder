package com.abswer.mosquefinder.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.TrustBadge

@Entity(tableName = "area_pack_meta")
data class AreaPackMetaEntity(
  @PrimaryKey val districtCode: String,
  val districtNameBn: String,
  val version: Long,
  val mosqueCount: Int,
  val lastSyncedAtEpochMs: Long,
)

@Entity(
  tableName = "mosque_summaries",
  indices = [
    Index("districtCode"),
    Index("lat", "lng"),
    Index("trustBadge"),
  ],
)
data class MosqueSummaryEntity(
  @PrimaryKey val id: String,
  val nameBn: String,
  val nameEn: String,
  val type: String,
  val division: String,
  val districtCode: String,
  val districtNameBn: String,
  val upazila: String,
  val villageOrArea: String,
  val lat: Double,
  val lng: Double,
  val trustBadge: String,
  val nextJamatPreview: String,
  val hasWomenPrayer: Boolean,
  val hasParking: Boolean,
  val hasMusafirStay: Boolean,
  val hasWudu: Boolean,
  val hasWheelchairRamp: Boolean,
  val hasAc: Boolean,
  val hasPhoto: Boolean,
  val updatedAtEpochMs: Long,
) {
  fun toDomain(distanceKm: Double? = null): MosqueSummary =
    MosqueSummary(
      id = id,
      nameBn = nameBn,
      nameEn = nameEn,
      type = MosqueType.fromWire(type),
      division = division,
      districtCode = districtCode,
      districtNameBn = districtNameBn,
      upazila = upazila,
      villageOrArea = villageOrArea,
      lat = lat,
      lng = lng,
      trustBadge = TrustBadge.fromWire(trustBadge),
      nextJamatPreview = nextJamatPreview,
      hasWomenPrayer = hasWomenPrayer,
      hasParking = hasParking,
      hasMusafirStay = hasMusafirStay,
      hasWudu = hasWudu,
      hasWheelchairRamp = hasWheelchairRamp,
      hasAc = hasAc,
      hasPhoto = hasPhoto,
      updatedAtEpochMs = updatedAtEpochMs,
      distanceKm = distanceKm,
    )

  companion object {
    fun fromDomain(summary: MosqueSummary): MosqueSummaryEntity =
      MosqueSummaryEntity(
        id = summary.id,
        nameBn = summary.nameBn,
        nameEn = summary.nameEn,
        type = summary.type.wireValue,
        division = summary.division,
        districtCode = summary.districtCode,
        districtNameBn = summary.districtNameBn,
        upazila = summary.upazila,
        villageOrArea = summary.villageOrArea,
        lat = summary.lat,
        lng = summary.lng,
        trustBadge = summary.trustBadge.wireValue,
        nextJamatPreview = summary.nextJamatPreview,
        hasWomenPrayer = summary.hasWomenPrayer,
        hasParking = summary.hasParking,
        hasMusafirStay = summary.hasMusafirStay,
        hasWudu = summary.hasWudu,
        hasWheelchairRamp = summary.hasWheelchairRamp,
        hasAc = summary.hasAc,
        hasPhoto = summary.hasPhoto,
        updatedAtEpochMs = summary.updatedAtEpochMs,
      )
  }
}

@Entity(tableName = "mosque_details")
data class MosqueDetailEntity(
  @PrimaryKey val id: String,
  val jsonPayload: String,
  val fetchedAtEpochMs: Long,
)

@Entity(tableName = "mosque_photo_cache")
data class MosquePhotoCacheEntity(
  @PrimaryKey val mosqueId: String,
  val localFilePath: String,
  val sizeBytes: Int,
  val fetchedAtEpochMs: Long,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
  @PrimaryKey val mosqueId: String,
  val addedAtEpochMs: Long,
)
