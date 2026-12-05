package com.abswer.mosquefinder.util

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ParsedLatLng(val lat: Double, val lng: Double)

object MapsUrlParser {
  private val atRegex = Regex("""@(-?\d+(?:\.\d+)?),(-?\d+(?:\.\d+)?)""")
  private val queryRegex = Regex("""[?&](?:q|ll|query)=(-?\d+(?:\.\d+)?),(-?\d+(?:\.\d+)?)""")
  private val geoRegex = Regex("""^geo:(-?\d+(?:\.\d+)?),(-?\d+(?:\.\d+)?)""")
  private val bangRegex = Regex("""!3d(-?\d+(?:\.\d+)?)!4d(-?\d+(?:\.\d+)?)""")
  private val embeddedUrlRegex = Regex("""https?://\S+""")

  fun parseDirect(rawInput: String): ParsedLatLng? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return null

    // Direct lat,lng paste
    val plainPair = Regex("""^(-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)$""").find(trimmed)
    if (plainPair != null) {
      return validate(
        plainPair.groupValues[1].toDoubleOrNull(),
        plainPair.groupValues[2].toDoubleOrNull(),
      )
    }

    val candidates = listOfNotNull(
      bangRegex.find(trimmed),
      atRegex.find(trimmed),
      queryRegex.find(trimmed),
      geoRegex.find(trimmed),
    )
    for (match in candidates) {
      val parsed = validate(
        match.groupValues[1].toDoubleOrNull(),
        match.groupValues[2].toDoubleOrNull(),
      )
      if (parsed != null) return parsed
    }
    return null
  }

  /**
   * Parses direct coordinate URLs and resolves shortened Google Maps redirect headers
   * (`maps.app.goo.gl` / `goo.gl/maps`) without scraping page HTML.
   */
  suspend fun parseOrResolve(rawInput: String): ParsedLatLng? {
    parseDirect(rawInput)?.let { return it }
    val extractedUrl = embeddedUrlRegex.find(rawInput)?.value ?: rawInput.trim()
    parseDirect(extractedUrl)?.let { return it }
    if (!extractedUrl.startsWith("https://maps.app.goo.gl/") && !extractedUrl.startsWith("https://goo.gl/maps/")) {
      return null
    }
    return withContext(Dispatchers.IO) {
      var currentUrl = extractedUrl
      repeat(4) {
        val parsedNow = parseDirect(currentUrl)
        if (parsedNow != null) return@withContext parsedNow
        val connection = (URL(currentUrl).openConnection() as? HttpURLConnection) ?: return@withContext null
        try {
          connection.instanceFollowRedirects = false
          connection.requestMethod = "HEAD"
          connection.connectTimeout = 5000
          connection.readTimeout = 5000
          val code = connection.responseCode
          val location = connection.getHeaderField("Location") ?: return@withContext null
          if (code in 300..399) {
            currentUrl = location
          } else {
            return@withContext parseDirect(location)
          }
        } catch (_: Exception) {
          return@withContext null
        } finally {
          connection.disconnect()
        }
      }
      parseDirect(currentUrl)
    }
  }

  private fun validate(lat: Double?, lng: Double?): ParsedLatLng? {
    if (lat == null || lng == null) return null
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
    if (lat == 0.0 && lng == 0.0) return null
    return ParsedLatLng(lat, lng)
  }
}
