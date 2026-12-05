package com.abswer.mosquefinder.data.local

import android.content.Context
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.BdDivision
import com.abswer.mosquefinder.domain.model.BdLocationsRoot
import com.abswer.mosquefinder.util.DistanceCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class BdLocationProvider @Inject constructor(
  @param:ApplicationContext private val context: Context,
  private val json: Json,
) {
  @Volatile private var cachedRoot: BdLocationsRoot? = null
  private val loadLock = Any()

  private fun ensureRoot(): BdLocationsRoot {
    cachedRoot?.let { return it }
    return synchronized(loadLock) {
      cachedRoot?.let { return@synchronized it }
      val raw = context.assets.open("bd_locations.json").bufferedReader().use { it.readText() }
      json.decodeFromString<BdLocationsRoot>(raw).also { cachedRoot = it }
    }
  }

  fun preload() {
    ensureRoot()
  }

  fun divisions(): List<BdDivision> = ensureRoot().divisions

  fun allDistricts(): List<BdDistrict> = ensureRoot().divisions.flatMap { it.districts }

  fun findDistrictByCode(code: String): BdDistrict? =
    allDistricts().firstOrNull { it.code == code }

  fun findDivisionForDistrict(districtCode: String): BdDivision? =
    ensureRoot().divisions.firstOrNull { div -> div.districts.any { it.code == districtCode } }

  fun nearestDistrict(lat: Double, lng: Double): BdDistrict? =
    allDistricts().minByOrNull { DistanceCalculator.haversineKm(lat, lng, it.lat, it.lng) }
}
