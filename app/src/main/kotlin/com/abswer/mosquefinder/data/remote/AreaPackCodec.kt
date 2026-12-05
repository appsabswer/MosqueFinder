package com.abswer.mosquefinder.data.remote

import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.TrustBadge
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AreaPackMosqueDto(
  val id: String,
  val nb: String,
  val ne: String = "",
  val tp: String = "jame",
  val dv: String = "",
  val dc: String,
  val dn: String = "",
  val up: String = "",
  val vl: String = "",
  val lt: Double,
  val ln: Double,
  val tb: String = "approved",
  val jm: String = "",
  val wp: Boolean = false,
  val pk: Boolean = false,
  val ms: Boolean = false,
  val wd: Boolean = false,
  val wc: Boolean = false,
  val ac: Boolean = false,
  val hp: Boolean = false,
  val ua: Long = 0L,
) {
  fun toSummary(): MosqueSummary =
    MosqueSummary(
      id = id,
      nameBn = nb,
      nameEn = ne,
      type = MosqueType.fromWire(tp),
      division = dv,
      districtCode = dc,
      districtNameBn = dn,
      upazila = up,
      villageOrArea = vl,
      lat = lt,
      lng = ln,
      trustBadge = TrustBadge.fromWire(tb),
      nextJamatPreview = jm,
      hasWomenPrayer = wp,
      hasParking = pk,
      hasMusafirStay = ms,
      hasWudu = wd,
      hasWheelchairRamp = wc,
      hasAc = ac,
      hasPhoto = hp,
      updatedAtEpochMs = ua,
    )

  companion object {
    fun fromSummary(summary: MosqueSummary): AreaPackMosqueDto =
      AreaPackMosqueDto(
        id = summary.id,
        nb = summary.nameBn,
        ne = summary.nameEn,
        tp = summary.type.wireValue,
        dv = summary.division,
        dc = summary.districtCode,
        dn = summary.districtNameBn,
        up = summary.upazila,
        vl = summary.villageOrArea,
        lt = summary.lat,
        ln = summary.lng,
        tb = summary.trustBadge.wireValue,
        jm = summary.nextJamatPreview,
        wp = summary.hasWomenPrayer,
        pk = summary.hasParking,
        ms = summary.hasMusafirStay,
        wd = summary.hasWudu,
        wc = summary.hasWheelchairRamp,
        ac = summary.hasAc,
        hp = summary.hasPhoto,
        ua = summary.updatedAtEpochMs,
      )
  }
}

@Singleton
class AreaPackCodec @Inject constructor(
  private val json: Json,
) {
  companion object {
    const val SOFT_LIMIT_BYTES = 750 * 1024
    const val HARD_LIMIT_BYTES = 950 * 1024
  }

  fun encodeGzip(summaries: List<MosqueSummary>): ByteArray {
    val dtos = summaries.map { AreaPackMosqueDto.fromSummary(it) }
    val rawJson = json.encodeToString(dtos)
    val bos = ByteArrayOutputStream()
    GZIPOutputStream(bos).bufferedWriter(Charsets.UTF_8).use { writer ->
      writer.write(rawJson)
    }
    val compressed = bos.toByteArray()
    require(compressed.size <= HARD_LIMIT_BYTES) {
      "জেলা প্যাক সাইজ সীমা (${HARD_LIMIT_BYTES / 1024} KB) অতিক্রম করেছে: ${compressed.size} bytes"
    }
    return compressed
  }

  fun decodeGzip(gzipBytes: ByteArray): List<MosqueSummary> {
    if (gzipBytes.isEmpty()) return emptyList()
    val jsonText =
      GZIPInputStream(ByteArrayInputStream(gzipBytes)).bufferedReader(Charsets.UTF_8).use {
        it.readText()
      }
    if (jsonText.isBlank()) return emptyList()
    return json.decodeFromString<List<AreaPackMosqueDto>>(jsonText).map { it.toSummary() }
  }
}
