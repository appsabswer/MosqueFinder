package com.abswer.mosquefinder.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.DeviceLocation
import com.abswer.mosquefinder.data.repository.LocationRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.TrustBadge
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class MapFilterState(
  val onlyWomenPrayer: Boolean = false,
  val onlyParking: Boolean = false,
  val onlyMusafir: Boolean = false,
  val onlyFieldVerified: Boolean = false,
  val selectedMosque: MosqueSummary? = null,
  val initialLat: Double = 23.8103,
  val initialLng: Double = 90.4125,
  val hasResolvedInitialCenter: Boolean = false,
  val userLat: Double? = null,
  val userLng: Double? = null,
  val userAccuracyMeters: Float? = null,
  val hasLocationPermission: Boolean = false,
  val isLocatingUser: Boolean = false,
  val pickedLat: Double? = null,
  val pickedLng: Double? = null,
  val hasCustomAnchor: Boolean = false,
  val statusMessage: String? = null,
  val isSyncingArea: Boolean = false,
)

@HiltViewModel
class MapViewModel @Inject constructor(
  private val mosqueRepository: MosqueRepository,
  private val locationRepository: LocationRepository,
  private val bdLocationProvider: BdLocationProvider,
  private val prefs: UserPreferencesDataStore,
) : ViewModel() {

  private val _filterState = MutableStateFlow(MapFilterState())
  val filterState: StateFlow<MapFilterState> = _filterState.asStateFlow()

  val filteredMosques: StateFlow<List<MosqueSummary>> =
    combine(mosqueRepository.observeAllMosques(), _filterState) { list, filter ->
      list.filter { m ->
        (!filter.onlyWomenPrayer || m.hasWomenPrayer) &&
          (!filter.onlyParking || m.hasParking) &&
          (!filter.onlyMusafir || m.hasMusafirStay) &&
          (!filter.onlyFieldVerified || m.trustBadge == TrustBadge.FIELD_VERIFIED)
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    viewModelScope.launch {
      locationRepository.customAnchor.collect { anchor ->
        _filterState.value = _filterState.value.copy(hasCustomAnchor = anchor != null)
      }
    }
    viewModelScope.launch {
      val pref = prefs.current()
      val hasPerm = locationRepository.hasForegroundLocationPermission()
      val anchor = locationRepository.customAnchor.value
      val loc =
        anchor ?: if (hasPerm) locationRepository.getCurrentLocation(highAccuracy = true) else null
      val district = bdLocationProvider.findDistrictByCode(pref.selectedDistrictCode)
      _filterState.value =
        _filterState.value.copy(
          hasLocationPermission = hasPerm,
          initialLat = loc?.lat ?: district?.lat ?: 23.8103,
          initialLng = loc?.lng ?: district?.lng ?: 90.4125,
          userLat = loc?.lat,
          userLng = loc?.lng,
          userAccuracyMeters = loc?.accuracyMeters,
          hasResolvedInitialCenter = true,
        )
      val syncDistrict =
        if (loc != null) {
          bdLocationProvider.nearestDistrict(loc.lat, loc.lng)?.code ?: pref.selectedDistrictCode
        } else {
          pref.selectedDistrictCode
        }
      mosqueRepository.syncDistrictIfNeeded(syncDistrict)
    }
  }

  fun toggleWomenPrayer() {
    _filterState.value =
      _filterState.value.copy(onlyWomenPrayer = !_filterState.value.onlyWomenPrayer)
  }

  fun toggleParking() {
    _filterState.value = _filterState.value.copy(onlyParking = !_filterState.value.onlyParking)
  }

  fun toggleMusafir() {
    _filterState.value = _filterState.value.copy(onlyMusafir = !_filterState.value.onlyMusafir)
  }

  fun toggleFieldVerified() {
    _filterState.value =
      _filterState.value.copy(onlyFieldVerified = !_filterState.value.onlyFieldVerified)
  }

  fun selectMosqueById(mosqueId: String?) {
    val found =
      if (mosqueId == null) null else filteredMosques.value.firstOrNull { it.id == mosqueId }
    _filterState.value =
      _filterState.value.copy(
        selectedMosque = found,
        pickedLat = if (found != null) null else _filterState.value.pickedLat,
        pickedLng = if (found != null) null else _filterState.value.pickedLng,
      )
  }

  fun onMapTappedPoint(lat: Double, lng: Double) {
    _filterState.value =
      _filterState.value.copy(
        pickedLat = lat,
        pickedLng = lng,
        selectedMosque = null,
      )
  }

  fun clearPickedPoint() {
    _filterState.value = _filterState.value.copy(pickedLat = null, pickedLng = null)
  }

  fun usePickedPointAsMyLocation() {
    val lat = _filterState.value.pickedLat ?: return
    val lng = _filterState.value.pickedLng ?: return
    viewModelScope.launch {
      locationRepository.setCustomAnchor(lat, lng)
      val nearest = bdLocationProvider.nearestDistrict(lat, lng)
      nearest?.let {
        prefs.setSelectedDistrict(it.code)
        mosqueRepository.syncDistrictIfNeeded(it.code)
      }
      _filterState.value =
        _filterState.value.copy(
          userLat = lat,
          userLng = lng,
          userAccuracyMeters = 1f,
          hasCustomAnchor = true,
          statusMessage = "পিক করা পয়েন্ট আপনার লোকেশন হিসেবে সেট হয়েছে",
        )
    }
  }

  fun resetToLiveGpsAndLocate(): Unit {
    viewModelScope.launch {
      locationRepository.clearCustomAnchor()
      fetchCurrentDeviceLocation()
    }
  }

  fun searchAreaAt(lat: Double, lng: Double) {
    viewModelScope.launch {
      val nearest = bdLocationProvider.nearestDistrict(lat, lng) ?: return@launch
      _filterState.value = _filterState.value.copy(isSyncingArea = true)
      val res = mosqueRepository.syncDistrictIfNeeded(nearest.code, force = true)
      _filterState.value =
        _filterState.value.copy(
          isSyncingArea = false,
          statusMessage =
            res.fold(
              onSuccess = { count -> "${nearest.nameBn} এলাকায় ${count}টি মসজিদ পাওয়া গেছে" },
              onFailure = { err -> err.toBanglaMessage("এলাকার তথ্য সিঙ্ক করা যায়নি।") },
            ),
        )
    }
  }

  suspend fun fetchCurrentDeviceLocation(): DeviceLocation? {
    val hasPerm = locationRepository.hasForegroundLocationPermission()
    if (!hasPerm) {
      _filterState.value =
        _filterState.value.copy(
          hasLocationPermission = false,
          statusMessage = "GPS ব্যবহারের অনুমতি দিন",
        )
      return null
    }
    _filterState.value =
      _filterState.value.copy(
        hasLocationPermission = true,
        isLocatingUser = true,
      )
    val loc = locationRepository.getCurrentLocation(highAccuracy = true)
    if (loc == null) {
      _filterState.value =
        _filterState.value.copy(
          isLocatingUser = false,
          statusMessage = "GPS সিগন্যাল পাওয়া যায়নি — ফোনের লোকেশন চালু করুন",
        )
      return null
    }
    val nearest = bdLocationProvider.nearestDistrict(loc.lat, loc.lng)
    nearest?.let { mosqueRepository.syncDistrictIfNeeded(it.code) }
    val accLabel =
      if (loc.accuracyMeters > 0f) " (±${loc.accuracyMeters.roundToInt()} মিটার)"
      else ""
    _filterState.value =
      _filterState.value.copy(
        isLocatingUser = false,
        userLat = loc.lat,
        userLng = loc.lng,
        userAccuracyMeters = loc.accuracyMeters,
        statusMessage = "আপনার সঠিক অবস্থান পাওয়া গেছে$accLabel",
      )
    return loc
  }

  fun clearStatusMessage() {
    _filterState.value = _filterState.value.copy(statusMessage = null)
  }
}
