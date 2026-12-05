package com.abswer.mosquefinder.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceCalculatorTest {
  @Test
  fun haversineKm_dhakaToChattogram_isReasonable() {
    val km = DistanceCalculator.haversineKm(23.8103, 90.4125, 22.3569, 91.7832)
    assertTrue("Expected ~210-220 km, got $km", km in 205.0..225.0)
  }

  @Test
  fun haversineMeters_samePoint_isZero() {
    val m = DistanceCalculator.haversineMeters(23.8103, 90.4125, 23.8103, 90.4125)
    assertEquals(0.0, m, 0.001)
  }

  @Test
  fun boundingBox_containsCenterAndRadiusPoints() {
    val box = DistanceCalculator.boundingBox(23.8103, 90.4125, 5.0)
    assertTrue(23.8103 in box.minLat..box.maxLat)
    assertTrue(90.4125 in box.minLng..box.maxLng)
  }
}
