package com.abswer.mosquefinder.data.remote

import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.TrustBadge
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AreaPackCodecTest {
  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
  }
  private val codec = AreaPackCodec(json)

  @Test
  fun encodeAndDecode_preservesBengaliTextAndFacilities() {
    val input =
      listOf(
        MosqueSummary(
          id = "m1",
          nameBn = "বাইতুল মোকাররম জাতীয় মসজিদ",
          nameEn = "Baitul Mukarram",
          type = MosqueType.JAME,
          division = "ঢাকা",
          districtCode = "BD-13",
          districtNameBn = "ঢাকা",
          upazila = "মতিঝিল",
          villageOrArea = "পল্টন",
          lat = 23.7294,
          lng = 90.4126,
          trustBadge = TrustBadge.FIELD_VERIFIED,
          nextJamatPreview = "যোহর ১:৩০",
          hasWomenPrayer = true,
          hasParking = true,
          hasMusafirStay = false,
          hasWudu = true,
          hasWheelchairRamp = true,
          hasAc = true,
          hasPhoto = true,
          updatedAtEpochMs = 1700000000000L,
        ),
        MosqueSummary(
          id = "m2",
          nameBn = "আন্দরকিল্লা শাহী জামে মসজিদ",
          type = MosqueType.JAME,
          division = "চট্টগ্রাম",
          districtCode = "BD-10",
          districtNameBn = "চট্টগ্রাম",
          upazila = "কোতোয়ালী",
          villageOrArea = "আন্দরকিল্লা",
          lat = 22.3422,
          lng = 91.8364,
          trustBadge = TrustBadge.COMMUNITY_CONFIRMED,
        ),
      )

    val gzipBytes = codec.encodeGzip(input)
    assertTrue(gzipBytes.isNotEmpty())
    val decoded = codec.decodeGzip(gzipBytes)

    assertEquals(2, decoded.size)
    assertEquals(input[0].nameBn, decoded[0].nameBn)
    assertEquals(TrustBadge.FIELD_VERIFIED, decoded[0].trustBadge)
    assertTrue(decoded[0].hasWomenPrayer)
    assertEquals(input[1].nameBn, decoded[1].nameBn)
  }

  @Test
  fun decodeEmpty_returnsEmptyList() {
    assertEquals(emptyList<MosqueSummary>(), codec.decodeGzip(ByteArray(0)))
  }
}
