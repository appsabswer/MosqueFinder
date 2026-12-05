package com.abswer.mosquefinder.ui.detail

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.AuthRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.ReportReason
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MosqueDetailUiState(
  val isLoading: Boolean = true,
  val detail: MosqueDetail? = null,
  val errorMessage: String? = null,
  val isPhotoLoading: Boolean = false,
  val photoBitmap: ImageBitmap? = null,
  val photoLoadedAttempted: Boolean = false,
  val reportSubmitting: Boolean = false,
  val reportMessage: String? = null,
)

@HiltViewModel
class MosqueDetailViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val mosqueRepository: MosqueRepository,
  authRepository: AuthRepository,
) : ViewModel() {

  private val mosqueId: String = savedStateHandle.get<String>("mosqueId")?.trim().orEmpty()

  private val _uiState = MutableStateFlow(MosqueDetailUiState())
  val uiState: StateFlow<MosqueDetailUiState> = _uiState.asStateFlow()

  val canDirectEdit: StateFlow<Boolean> =
    combine(authRepository.roleInfo, _uiState) { roleInfo, state ->
        val code = state.detail?.districtCode.orEmpty()
        code.isNotBlank() && roleInfo.canModerateDistrict(code)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  val isFavorite: StateFlow<Boolean> =
    mosqueRepository
      .observeIsFavorite(mosqueId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  init {
    loadDetail(forceRefresh = false)
  }

  fun loadDetail(forceRefresh: Boolean) {
    if (mosqueId.isBlank()) {
      _uiState.value =
        _uiState.value.copy(
          isLoading = false,
          errorMessage = "মসজিদের তথ্য পাওয়া যায়নি।",
        )
      return
    }
    viewModelScope.launch {
      _uiState.value =
        _uiState.value.copy(
          isLoading = true,
          errorMessage = null,
          photoBitmap = if (forceRefresh) null else _uiState.value.photoBitmap,
          photoLoadedAttempted = if (forceRefresh) false else _uiState.value.photoLoadedAttempted,
        )
      val res = mosqueRepository.getMosqueDetail(mosqueId, forceRefresh = forceRefresh)
      res.fold(
        onSuccess = { detail ->
          _uiState.value = _uiState.value.copy(isLoading = false, detail = detail)
          if (
            detail.hasPhoto &&
              (detail.photoUrl.isNotBlank() || detail.photoMirrorUrl.isNotBlank())
          ) {
            loadPhotoInternal(detail)
          }
        },
        onFailure = { err ->
          _uiState.value =
            _uiState.value.copy(
              isLoading = false,
              errorMessage = err.toBanglaMessage("তথ্য লোড করা যায়নি।"),
            )
        },
      )
    }
  }

  fun loadPhotoOnDemand() {
    val detail = _uiState.value.detail ?: return
    loadPhotoInternal(detail)
  }

  private fun loadPhotoInternal(detail: MosqueDetail) {
    if (_uiState.value.isPhotoLoading || _uiState.value.photoBitmap != null || mosqueId.isBlank()) return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isPhotoLoading = true)
      val fileRes =
        mosqueRepository.loadMosquePhotoFile(
          mosqueId = mosqueId,
          photoUrl = detail.photoUrl,
          photoMirrorUrl = detail.photoMirrorUrl,
        )
      val bitmap =
        withContext(Dispatchers.IO) {
          fileRes.getOrNull()?.let { file -> decodeSampledFile(file.absolutePath, maxDim = 1280) }
        }
      _uiState.value =
        _uiState.value.copy(
          isPhotoLoading = false,
          photoBitmap = bitmap,
          photoLoadedAttempted = true,
        )
    }
  }

  private fun decodeSampledFile(path: String, maxDim: Int): ImageBitmap? =
    runCatching {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(path, bounds)
      var sample = 1
      while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
      }
      val opts = BitmapFactory.Options().apply { inSampleSize = sample }
      BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
    }.getOrNull()

  fun toggleFavorite() {
    viewModelScope.launch {
      mosqueRepository.toggleFavorite(mosqueId, isFavorite.value)
    }
  }

  fun submitReport(reason: ReportReason, details: String) {
    val detail = _uiState.value.detail ?: return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(reportSubmitting = true, reportMessage = null)
      val res =
        mosqueRepository.submitReport(
          mosqueId = detail.id,
          mosqueNameBn = detail.nameBn,
          districtCode = detail.districtCode,
          reason = reason,
          details = details,
        )
      _uiState.value =
        _uiState.value.copy(
          reportSubmitting = false,
          reportMessage =
            res.fold(
              onSuccess = { "আপনার রিপোর্ট জমা হয়েছে। অ্যাডমিন যাচাই করে ব্যবস্থা নেবেন।" },
              onFailure = { err -> err.toBanglaMessage("রিপোর্ট পাঠানো যায়নি।") },
            ),
        )
    }
  }

  fun clearReportMessage() {
    _uiState.value = _uiState.value.copy(reportMessage = null)
  }
}
