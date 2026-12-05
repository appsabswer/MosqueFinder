package com.abswer.mosquefinder.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class DeviceLocation(
  val lat: Double,
  val lng: Double,
  val localityHint: String = "",
  val accuracyMeters: Float = 0f,
  val isHighAccuracy: Boolean = false,
)

@Singleton
class LocationRepository @Inject constructor(
  @param:ApplicationContext private val context: Context,
) {
  private val fusedClient by lazy { LocationServices.getFusedLocationProviderClient(context) }

  private val _customAnchor = MutableStateFlow<DeviceLocation?>(null)
  val customAnchor: StateFlow<DeviceLocation?> = _customAnchor.asStateFlow()

  suspend fun setCustomAnchor(lat: Double, lng: Double) {
    val hint = reverseGeocodeLocality(lat, lng)
    _customAnchor.value =
      DeviceLocation(
        lat = lat,
        lng = lng,
        localityHint = hint,
        accuracyMeters = 1f,
        isHighAccuracy = true,
      )
  }

  fun clearCustomAnchor() {
    _customAnchor.value = null
  }

  fun hasFineLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED

  fun hasForegroundLocationPermission(): Boolean {
    val fine = hasFineLocationPermission()
    val coarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  fun isDeviceLocationEnabled(): Boolean {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return true
    return runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(true)
  }

  @SuppressLint("MissingPermission")
  suspend fun getCurrentLocation(highAccuracy: Boolean = true): DeviceLocation? {
    if (!hasForegroundLocationPermission()) return null
    if (!isDeviceLocationEnabled()) {
      // System GPS toggle is disabled; check last cached location without waiting 11.5s timeout
      val cachedOnly = runCatching { fusedClient.lastLocation.await() }.getOrNull() ?: return null
      val hint = reverseGeocodeLocality(cachedOnly.latitude, cachedOnly.longitude)
      val acc = if (cachedOnly.hasAccuracy()) cachedOnly.accuracy else 0f
      return DeviceLocation(
        lat = cachedOnly.latitude,
        lng = cachedOnly.longitude,
        localityHint = hint,
        accuracyMeters = acc,
        isHighAccuracy = false,
      )
    }

    val primaryPriority =
      if (highAccuracy && hasFineLocationPermission()) {
        Priority.PRIORITY_HIGH_ACCURACY
      } else {
        Priority.PRIORITY_BALANCED_POWER_ACCURACY
      }

    var location = requestFreshLocation(primaryPriority, timeoutMs = 7000L)
    if (location == null && primaryPriority == Priority.PRIORITY_HIGH_ACCURACY) {
      location = requestFreshLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, timeoutMs = 4500L)
    }
    if (location == null) {
      location = runCatching { fusedClient.lastLocation.await() }.getOrNull()
    }
    location ?: return null

    val hint = reverseGeocodeLocality(location.latitude, location.longitude)
    val acc = if (location.hasAccuracy()) location.accuracy else 0f
    return DeviceLocation(
      lat = location.latitude,
      lng = location.longitude,
      localityHint = hint,
      accuracyMeters = acc,
      isHighAccuracy = primaryPriority == Priority.PRIORITY_HIGH_ACCURACY && (acc <= 35f || acc == 0f),
    )
  }

  @SuppressLint("MissingPermission")
  private suspend fun requestFreshLocation(priority: Int, timeoutMs: Long): android.location.Location? {
    val cts = CancellationTokenSource()
    return try {
      val req =
        CurrentLocationRequest.Builder()
          .setPriority(priority)
          .setMaxUpdateAgeMillis(0L)
          .setDurationMillis(timeoutMs)
          .build()
      fusedClient.getCurrentLocation(req, cts.token).await()
    } catch (_: Exception) {
      null
    } finally {
      cts.cancel()
    }
  }

  suspend fun reverseGeocodeLocality(lat: Double, lng: Double): String =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext ""
      val geocoder = Geocoder(context, Locale.forLanguageTag("bn-BD"))
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { cont ->
          runCatching {
            geocoder.getFromLocation(lat, lng, 1) { addresses ->
              val addr = addresses.firstOrNull()
              val text =
                listOfNotNull(addr?.subLocality, addr?.locality, addr?.subAdminArea)
                  .firstOrNull { !it.isNullOrBlank() }
                  .orEmpty()
              if (cont.isActive) cont.resume(text)
            }
          }.onFailure {
            if (cont.isActive) cont.resume("")
          }
        }
      } else {
        runCatching {
          @Suppress("DEPRECATION")
          val addr = geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
          listOfNotNull(addr?.subLocality, addr?.locality, addr?.subAdminArea)
            .firstOrNull { !it.isNullOrBlank() }
            .orEmpty()
        }.getOrDefault("")
      }
    }
}
