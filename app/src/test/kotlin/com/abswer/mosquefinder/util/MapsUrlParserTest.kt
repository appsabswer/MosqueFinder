package com.abswer.mosquefinder.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MapsUrlParserTest {
  @Test
  fun parseDirect_handlesAtPattern() {
    val parsed =
      MapsUrlParser.parseDirect(
        "https://www.google.com/maps/place/Dhaka/@23.810312,90.412518,17z/data=!3m1!4b1",
      )
    assertNotNull(parsed)
    assertEquals(23.810312, parsed!!.lat, 0.0001)
    assertEquals(90.412518, parsed.lng, 0.0001)
  }

  @Test
  fun parseDirect_handlesBang3d4dPattern() {
    val parsed =
      MapsUrlParser.parseDirect(
        "https://www.google.com/maps/place/Test/@23.70,90.40,15z/data=!3d22.3569!4d91.7832",
      )
    assertNotNull(parsed)
    assertEquals(22.3569, parsed!!.lat, 0.0001)
    assertEquals(91.7832, parsed.lng, 0.0001)
  }

  @Test
  fun parseDirect_handlesQueryAndGeoAndPlainPair() {
    val q = MapsUrlParser.parseDirect("https://maps.google.com/?q=24.8949,91.8687")
    assertEquals(24.8949, q!!.lat, 0.0001)
    assertEquals(91.8687, q.lng, 0.0001)

    val geo = MapsUrlParser.parseDirect("geo:23.75,90.38?q=Mosque")
    assertEquals(23.75, geo!!.lat, 0.0001)
    assertEquals(90.38, geo.lng, 0.0001)

    val pair = MapsUrlParser.parseDirect("23.8103, 90.4125")
    assertEquals(23.8103, pair!!.lat, 0.0001)
    assertEquals(90.4125, pair.lng, 0.0001)
  }

  @Test
  fun parseDirect_handlesSharedTextWithUrl() {
    val shared = "বায়তুল মোকাররম জাতীয় মসজিদ\nhttps://maps.google.com/?q=23.7289,90.4106"
    val parsed = kotlinx.coroutines.runBlocking { MapsUrlParser.parseOrResolve(shared) }
    assertNotNull(parsed)
    assertEquals(23.7289, parsed!!.lat, 0.0001)
    assertEquals(90.4106, parsed.lng, 0.0001)
  }

  @Test
  fun parseDirect_rejectsInvalidCoordinates() {
    assertNull(MapsUrlParser.parseDirect("not a link"))
    assertNull(MapsUrlParser.parseDirect("0.0,0.0"))
    assertNull(MapsUrlParser.parseDirect("https://maps.google.com/?q=123.4,90.0"))
  }
}
