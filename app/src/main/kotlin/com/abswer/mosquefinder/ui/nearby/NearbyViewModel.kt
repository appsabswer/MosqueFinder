package com.abswer.mosquefinder.ui.nearby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.LocationRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.MosqueSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExplorerStats(
  val syncedDistricts: Int = 0,
  val savedMosques: Int = 0,
  val favoriteCount: Int = 0,
)

data class NearbyUiState(
  val selectedRadiusKm: Int = 5,
  val selectedDistrictCode: String = "BD-13",
  val userLat: Double? = null,
  val userLng: Double? = null,
  val userAccuracyMeters: Float? = null,
  val userLocalityHint: String = "",
  val isCustomAnchor: Boolean = false,
  val hasLocationPermission: Boolean = false,
  val isSyncing: Boolean = false,
  val syncError: String? = null,
  val statusMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NearbyViewModel @Inject constructor(
  private val mosqueRepository: MosqueRepository,
  private val locationRepository: LocationRepository,
  private val prefs: UserPreferencesDataStore,
  private val bdLocationProvider: BdLocationProvider,
) : ViewModel() {

  val radiusOptionsKm = listOf(1, 3, 5, 10, 25)
  val allDistricts: List<BdDistrict> = bdLocationProvider.allDistricts()

  private val _uiState = MutableStateFlow(NearbyUiState())
  val uiState: StateFlow<NearbyUiState> = _uiState.asStateFlow()
  private var syncJob: Job? = null

  val mosques: StateFlow<List<MosqueSummary>> =
    _uiState
      .flatMapLatest { state ->
        val fallbackDistrict = bdLocationProvider.findDistrictByCode(state.selectedDistrictCode)
        val anchorLat = state.userLat ?: fallbackDistrict?.lat ?: 23.8103
        val anchorLng = state.userLng ?: fallbackDistrict?.lng ?: 90.4125
        mosqueRepository.observeNearbyMosques(
          lat = anchorLat,
          lng = anchorLng,
          radiusKm = state.selectedRadiusKm.toDouble(),
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val syncedCountForDistrict: StateFlow<Int> =
    combine(mosqueRepository.observeSyncedDistricts(), _uiState) { synced, state ->
      synced.firstOrNull { it.districtCode == state.selectedDistrictCode }?.mosqueCount ?: 0
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val explorerStats: StateFlow<ExplorerStats> =
    combine(
      mosqueRepository.observeSyncedDistricts(),
      mosqueRepository.observeAllMosques(),
      mosqueRepository.observeFavoriteIds(),
    ) { synced, allMosques, favIds ->
      ExplorerStats(
        syncedDistricts = synced.count { it.mosqueCount > 0 },
        savedMosques = allMosques.size,
        favoriteCount = favIds.size,
      )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExplorerStats())

  init {
    viewModelScope.launch {
      locationRepository.customAnchor.collect { anchor ->
        if (anchor != null) {
          val nearest = bdLocationProvider.nearestDistrict(anchor.lat, anchor.lng)
          val code = nearest?.code ?: _uiState.value.selectedDistrictCode
          prefs.setSelectedDistrict(code)
          _uiState.value =
            _uiState.value.copy(
              userLat = anchor.lat,
              userLng = anchor.lng,
              userAccuracyMeters = anchor.accuracyMeters,
              userLocalityHint = anchor.localityHint,
              isCustomAnchor = true,
              selectedDistrictCode = code,
            )
          mosqueRepository.syncDistrictIfNeeded(code)
        }
      }
    }
    refreshLocationAndSync(forceCatalogCheck = false)
  }

  fun refreshLocationAndSync(forceCatalogCheck: Boolean, clearCustomAnchor: Boolean = false) {
    syncJob?.cancel()
    syncJob =
      viewModelScope.launch {
        _uiState.value = _uiState.value.copy(isSyncing = true, syncError = null)
        if (clearCustomAnchor) {
          locationRepository.clearCustomAnchor()
        }
        val activeAnchor = locationRepository.customAnchor.value
        val pref = prefs.current()
        val hasPerm = locationRepository.hasForegroundLocationPermission()
        val loc =
          activeAnchor ?: if (hasPerm) locationRepository.getCurrentLocation(highAccuracy = true) else null
        val targetDistrictCode =
          if (loc != null) {
            bdLocationProvider.nearestDistrict(loc.lat, loc.lng)?.code ?: pref.selectedDistrictCode
          } else {
            pref.selectedDistrictCode
          }

        if (targetDistrictCode != pref.selectedDistrictCode) {
          prefs.setSelectedDistrict(targetDistrictCode)
        }

        _uiState.value =
          _uiState.value.copy(
            hasLocationPermission = hasPerm,
            userLat = loc?.lat,
            userLng = loc?.lng,
            userAccuracyMeters = loc?.accuracyMeters,
            userLocalityHint = loc?.localityHint.orEmpty(),
            isCustomAnchor = activeAnchor != null,
            selectedDistrictCode = targetDistrictCode,
          )

        val syncRes = mosqueRepository.syncDistrictIfNeeded(targetDistrictCode, force = forceCatalogCheck)
        _uiState.value =
          _uiState.value.copy(
            isSyncing = false,
            syncError = syncRes.exceptionOrNull()?.toBanglaMessage("তথ্য সিঙ্ক করা যায়নি।"),
            statusMessage =
              if (forceCatalogCheck && syncRes.isSuccess) {
                "সিঙ্ক সম্পন্ন (${syncRes.getOrDefault(0)}টি মসজিদ)"
              } else {
                null
              },
          )
      }
  }

  fun clearStatusMessages() {
    _uiState.value = _uiState.value.copy(statusMessage = null, syncError = null)
  }

  fun selectRadius(radiusKm: Int) {
    _uiState.value = _uiState.value.copy(selectedRadiusKm = radiusKm)
  }

  fun selectDistrict(districtCode: String) {
    syncJob?.cancel()
    syncJob =
      viewModelScope.launch {
        prefs.setSelectedDistrict(districtCode)
        _uiState.value =
          _uiState.value.copy(
            selectedDistrictCode = districtCode,
            isSyncing = true,
            syncError = null,
          )
        val res = mosqueRepository.syncDistrictIfNeeded(districtCode, force = false)
        _uiState.value =
          _uiState.value.copy(
            isSyncing = false,
            syncError = res.exceptionOrNull()?.toBanglaMessage("তথ্য সিঙ্ক করা যায়নি।"),
          )
      }
  }
}
