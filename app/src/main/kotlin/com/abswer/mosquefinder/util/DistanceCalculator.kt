package com.abswer.mosquefinder.util

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object DistanceCalculator {
  private const val EARTH_RADIUS_KM = 6371.0088

  fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val radLat1 = Math.toRadians(lat1)
    val radLat2 = Math.toRadians(lat2)

    val a =
      sin(dLat / 2).pow(2) +
        cos(radLat1) * cos(radLat2) * sin(dLng / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return EARTH_RADIUS_KM * c
  }

  fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double =
    haversineKm(lat1, lng1, lat2, lng2) * 1000.0

  /**
   * Computes a coarse lat/lng bounding box around (lat, lng) for fast SQL pre-filtering
   * before running exact Haversine sorting in Kotlin.
   */
  fun boundingBox(lat: Double, lng: Double, radiusKm: Double): BoundingBox {
    val latDelta = radiusKm / 111.0
    val cosLat = cos(Math.toRadians(lat)).coerceAtLeast(0.1)
    val lngDelta = radiusKm / (111.320 * cosLat)
    return BoundingBox(
      minLat = lat - latDelta,
      maxLat = lat + latDelta,
      minLng = lng - lngDelta,
      maxLng = lng + lngDelta,
    )
  }

  data class BoundingBox(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,
  )
}
