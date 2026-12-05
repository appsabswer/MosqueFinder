package com.abswer.mosquefinder.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.BdDivision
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

data class BrowseFilterState(
  val query: String = "",
  val selectedDivisionCode: String? = null,
  val selectedDistrictCode: String? = null,
  val selectedUpazila: String? = null,
  val selectedBadge: TrustBadge? = null,
  val onlyWomenPrayer: Boolean = false,
  val onlyParking: Boolean = false,
  val onlyMusafir: Boolean = false,
  val isSyncing: Boolean = false,
  val syncMessage: String? = null,
)

@HiltViewModel
class BrowseSearchViewModel @Inject constructor(
  private val mosqueRepository: MosqueRepository,
  private val bdLocationProvider: BdLocationProvider,
) : ViewModel() {

  val divisions: List<BdDivision> = bdLocationProvider.divisions()

  private val _filter = MutableStateFlow(BrowseFilterState())
  val filter: StateFlow<BrowseFilterState> = _filter.asStateFlow()

  val results: StateFlow<List<MosqueSummary>> =
    combine(mosqueRepository.observeAllMosques(), _filter) { all, f ->
      val q = f.query.trim().lowercase()
      val divDistrictCodes =
        f.selectedDivisionCode?.let { divCode ->
          divisions.firstOrNull { it.code == divCode }?.districts?.map { it.code }?.toSet()
        }
      all.filter { m ->
        (q.isEmpty() ||
          m.nameBn.lowercase().contains(q) ||
          m.nameEn.lowercase().contains(q) ||
          m.villageOrArea.lowercase().contains(q) ||
          m.upazila.lowercase().contains(q)) &&
          (divDistrictCodes == null || m.districtCode in divDistrictCodes) &&
          (f.selectedDistrictCode == null || m.districtCode == f.selectedDistrictCode) &&
          (f.selectedUpazila == null || m.upazila == f.selectedUpazila) &&
          (f.selectedBadge == null || m.trustBadge == f.selectedBadge) &&
          (!f.onlyWomenPrayer || m.hasWomenPrayer) &&
          (!f.onlyParking || m.hasParking) &&
          (!f.onlyMusafir || m.hasMusafirStay)
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun setQuery(q: String) {
    _filter.value = _filter.value.copy(query = q)
  }

  fun selectDivision(code: String?) {
    _filter.value =
      _filter.value.copy(
        selectedDivisionCode = code,
        selectedDistrictCode = null,
        selectedUpazila = null,
      )
  }

  fun selectDistrict(code: String?) {
    _filter.value = _filter.value.copy(selectedDistrictCode = code, selectedUpazila = null)
    if (code != null) {
      syncSelectedDistrict(code)
    }
  }

  fun selectUpazila(upazila: String?) {
    _filter.value = _filter.value.copy(selectedUpazila = upazila)
  }

  fun selectBadge(badge: TrustBadge?) {
    _filter.value = _filter.value.copy(selectedBadge = badge)
  }

  fun toggleWomen() {
    _filter.value = _filter.value.copy(onlyWomenPrayer = !_filter.value.onlyWomenPrayer)
  }

  fun toggleParking() {
    _filter.value = _filter.value.copy(onlyParking = !_filter.value.onlyParking)
  }

  fun toggleMusafir() {
    _filter.value = _filter.value.copy(onlyMusafir = !_filter.value.onlyMusafir)
  }

  fun clearFilters() {
    _filter.value = BrowseFilterState(isSyncing = _filter.value.isSyncing)
  }

  fun districtsForCurrentDivision(): List<BdDistrict> {
    val divCode = _filter.value.selectedDivisionCode
    return if (divCode == null) {
      bdLocationProvider.allDistricts()
    } else {
      divisions.firstOrNull { it.code == divCode }?.districts ?: emptyList()
    }
  }

  fun upazilasForCurrentDistrict(): List<String> {
    val distCode = _filter.value.selectedDistrictCode ?: return emptyList()
    return bdLocationProvider.findDistrictByCode(distCode)?.upazilas ?: emptyList()
  }

  fun syncSelectedDistrict(code: String? = _filter.value.selectedDistrictCode) {
    if (code == null) return
    viewModelScope.launch {
      _filter.value = _filter.value.copy(isSyncing = true, syncMessage = null)
      val res = mosqueRepository.syncDistrictIfNeeded(code, force = true)
      _filter.value =
        _filter.value.copy(
          isSyncing = false,
          syncMessage =
            res.fold(
              onSuccess = { count -> "সিঙ্ক সম্পন্ন: ${count}টি মসজিদ" },
              onFailure = { err -> err.toBanglaMessage("সিঙ্ক করা যায়নি।") },
            ),
        )
    }
  }
}
