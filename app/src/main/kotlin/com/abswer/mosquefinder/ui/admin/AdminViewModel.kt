package com.abswer.mosquefinder.ui.admin

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.AdminMediaHostStore
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.MediaHostConfig
import com.abswer.mosquefinder.data.remote.CatalogDistrictEntry
import com.abswer.mosquefinder.data.remote.ExternalPhotoHostClient
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.AdminRepository
import com.abswer.mosquefinder.data.repository.AuthRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.data.repository.SubmissionRepository
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueSubmission
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.ReportItem
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdminUiState(
  val isLoading: Boolean = false,
  val pendingSubmissions: List<MosqueSubmission> = emptyList(),
  val openReports: List<ReportItem> = emptyList(),
  val catalogDistricts: Map<String, CatalogDistrictEntry> = emptyMap(),
  val selectedDistrictFilter: String? = null,
  val activeReview: MosqueSubmission? = null,
  val reviewDuplicates: List<MosqueSummary> = emptyList(),
  val reviewPhoto: ImageBitmap? = null,
  val isActionInProgress: Boolean = false,
  val message: String? = null,
)

@HiltViewModel
class AdminViewModel @Inject constructor(
  private val adminRepository: AdminRepository,
  private val submissionRepository: SubmissionRepository,
  private val mosqueRepository: MosqueRepository,
  private val authRepository: AuthRepository,
  private val mediaHostStore: AdminMediaHostStore,
  private val externalPhotoHostClient: ExternalPhotoHostClient,
  bdLocationProvider: BdLocationProvider,
) : ViewModel() {

  val roleInfo: StateFlow<RoleInfo> = authRepository.roleInfo
  val allDistricts: List<BdDistrict> = bdLocationProvider.allDistricts()
  val mediaHostConfig: StateFlow<MediaHostConfig> = mediaHostStore.config

  private val _uiState = MutableStateFlow(AdminUiState())
  val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

  init {
    refreshAll()
  }

  fun refreshAll() {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true, message = null)
      val role = roleInfo.value
      val pendingRes = adminRepository.fetchPendingSubmissions(role)
      val reportsRes = adminRepository.fetchOpenReports(role)
      val catalogRes = adminRepository.fetchCatalogSnapshot()
      val errMsg =
        pendingRes.exceptionOrNull()?.toBanglaMessage("সাবমিশন লোড ব্যর্থ হয়েছে।")
          ?: reportsRes.exceptionOrNull()?.toBanglaMessage("রিপোর্ট লোড ব্যর্থ হয়েছে।")
          ?: catalogRes.exceptionOrNull()?.toBanglaMessage("ক্যাটালগ লোড ব্যর্থ হয়েছে।")
      _uiState.value =
        _uiState.value.copy(
          isLoading = false,
          pendingSubmissions = pendingRes.getOrDefault(emptyList()),
          openReports = reportsRes.getOrDefault(emptyList()),
          catalogDistricts = catalogRes.getOrDefault(emptyMap()),
          message = errMsg,
        )
    }
  }

  fun setDistrictFilter(code: String?) {
    _uiState.value = _uiState.value.copy(selectedDistrictFilter = code)
  }

  fun openReview(submissionId: String) {
    val sub = _uiState.value.pendingSubmissions.firstOrNull { it.id == submissionId } ?: return
    viewModelScope.launch {
      _uiState.value =
        _uiState.value.copy(
          activeReview = sub,
          reviewDuplicates = emptyList(),
          reviewPhoto = null,
        )
      val duplicates =
        adminRepository.findNearbyDuplicates(
          lat = sub.detail.lat,
          lng = sub.detail.lng,
          districtCode = sub.detail.districtCode,
        ).filter { it.id != sub.targetMosqueId }
      val photoBmp =
        when {
          sub.hasPhoto -> {
            val bytes = submissionRepository.loadSubmissionPhoto(sub.id).getOrNull()
            withContext(Dispatchers.IO) {
              bytes?.let { decodeSampledBytes(it, maxDim = 1280) }
            }
          }
          sub.detail.hasPhoto && !sub.targetMosqueId.isNullOrBlank() -> {
            val file =
              mosqueRepository
                .loadMosquePhotoFile(
                  mosqueId = sub.targetMosqueId,
                  photoUrl = sub.detail.photoUrl,
                  photoMirrorUrl = sub.detail.photoMirrorUrl,
                )
                .getOrNull()
            withContext(Dispatchers.IO) {
              file?.let { decodeSampledFile(it.absolutePath, maxDim = 1280) }
            }
          }
          else -> null
        }
      _uiState.value =
        _uiState.value.copy(
          reviewDuplicates = duplicates,
          reviewPhoto = photoBmp,
        )
    }
  }

  fun approveSubmission(
    submission: MosqueSubmission,
    editedDetail: MosqueDetail,
    badge: TrustBadge,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true, message = null)
      val res = adminRepository.approveSubmission(submission, editedDetail, badge)
      res.fold(
        onSuccess = {
          _uiState.value =
            _uiState.value.copy(
              isActionInProgress = false,
              activeReview = null,
              message = "মসজিদ অনুমোদিত ও প্রকাশিত হয়েছে।",
            )
          refreshAll()
          onDone()
        },
        onFailure = { err ->
          _uiState.value =
            _uiState.value.copy(
              isActionInProgress = false,
              message = err.toBanglaMessage("অনুমোদন ব্যর্থ হয়েছে।"),
            )
        },
      )
    }
  }

  fun requestRevision(submissionId: String, reason: String, onDone: () -> Unit) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true)
      val res = adminRepository.requestRevision(submissionId, reason)
      _uiState.value =
        _uiState.value.copy(
          isActionInProgress = false,
          message = res.fold(
            onSuccess = { "সংশোধন নির্দেশনা পাঠানো হয়েছে।" },
            onFailure = { it.localizedMessage ?: "ব্যর্থ হয়েছে।" },
          ),
        )
      if (res.isSuccess) {
        refreshAll()
        onDone()
      }
    }
  }

  fun rejectSubmission(submissionId: String, reason: String, hasPhoto: Boolean, onDone: () -> Unit) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true)
      val res = adminRepository.rejectSubmission(submissionId, reason, hasPhoto)
      _uiState.value =
        _uiState.value.copy(
          isActionInProgress = false,
          message = res.fold(
            onSuccess = { "সাবমিশন বাতিল করা হয়েছে।" },
            onFailure = { it.localizedMessage ?: "ব্যর্থ হয়েছে।" },
          ),
        )
      if (res.isSuccess) {
        refreshAll()
        onDone()
      }
    }
  }

  fun resolveReport(reportId: String, resolution: String) {
    viewModelScope.launch {
      val res = adminRepository.resolveReport(reportId, resolution)
      if (res.isSuccess) refreshAll()
      _uiState.value =
        _uiState.value.copy(
          message = res.fold(
            onSuccess = { "রিপোর্ট হালনাগাদ হয়েছে।" },
            onFailure = { it.localizedMessage ?: "রিপোর্ট হালনাগাদ ব্যর্থ।" },
          ),
        )
    }
  }

  fun setUserBlocked(uid: String, blocked: Boolean) {
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) {
      _uiState.value = _uiState.value.copy(message = "অনুগ্রহ করে সঠিক User UID লিখুন।")
      return
    }
    viewModelScope.launch {
      val res = adminRepository.setUserBlocked(cleanUid, blocked)
      _uiState.value =
        _uiState.value.copy(
          message = res.fold(
            onSuccess = { if (blocked) "ইউজার ব্লক করা হয়েছে।" else "ইউজার আনব্লক করা হয়েছে।" },
            onFailure = { err -> err.toBanglaMessage("ইউজার আপডেট ব্যর্থ।") },
          ),
        )
    }
  }

  fun assignDistrictModerator(uid: String, role: UserRole, districtCodes: List<String>) {
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) {
      _uiState.value = _uiState.value.copy(message = "অনুগ্রহ করে সঠিক Target User UID লিখুন।")
      return
    }
    viewModelScope.launch {
      val res = adminRepository.assignRole(cleanUid, role, districtCodes)
      _uiState.value =
        _uiState.value.copy(
          message = res.fold(
            onSuccess = { "রোল আপডেট সম্পন্ন হয়েছে।" },
            onFailure = { err -> err.toBanglaMessage("রোল আপডেট ব্যর্থ।") },
          ),
        )
    }
  }

  private fun decodeSampledBytes(bytes: ByteArray, maxDim: Int): ImageBitmap? =
    runCatching {
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
      var sample = 1
      while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
        sample *= 2
      }
      val opts = BitmapFactory.Options().apply { inSampleSize = sample }
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
    }.getOrNull()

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

  fun exportJsonToUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true)
      val res = adminRepository.exportAllCatalogMosquesAsJson()
      res.onSuccess { text ->
        withContext(Dispatchers.IO) {
          context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(text) }
        }
      }
      _uiState.value =
        _uiState.value.copy(
          isActionInProgress = false,
          message = res.fold(
            onSuccess = { "ব্যাকআপ JSON সফলভাবে সংরক্ষিত হয়েছে।" },
            onFailure = { it.localizedMessage ?: "এক্সপোর্ট ব্যর্থ হয়েছে।" },
          ),
        )
    }
  }

  fun exportCsvToUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true)
      val res = adminRepository.exportAllCatalogMosquesAsCsv()
      res.onSuccess { text ->
        withContext(Dispatchers.IO) {
          context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(text) }
        }
      }
      _uiState.value =
        _uiState.value.copy(
          isActionInProgress = false,
          message = res.fold(
            onSuccess = { "ব্যাকআপ CSV সফলভাবে সংরক্ষিত হয়েছে।" },
            onFailure = { it.localizedMessage ?: "এক্সপোর্ট ব্যর্থ হয়েছে।" },
          ),
        )
    }
  }

  fun clearMessage() {
    _uiState.value = _uiState.value.copy(message = null)
  }

  fun testAndSaveMediaHost(config: MediaHostConfig) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isActionInProgress = true, message = null)
      val testRes = externalPhotoHostClient.testConnection(config)
      testRes.fold(
        onSuccess = { summary ->
          mediaHostStore.save(config)
          _uiState.value =
            _uiState.value.copy(
              isActionInProgress = false,
              message = "$summary ও সুরক্ষিতভাবে সংরক্ষিত হয়েছে।",
            )
        },
        onFailure = { err ->
          _uiState.value =
            _uiState.value.copy(
              isActionInProgress = false,
              message = err.toBanglaMessage("GitHub/GitLab সংযোগ ব্যর্থ হয়েছে।"),
            )
        },
      )
    }
  }

  fun clearMediaHost() {
    mediaHostStore.clear()
    _uiState.value =
      _uiState.value.copy(
        message = "GitHub/GitLab মিডিয়া কনফিগারেশন মুছে ফেলা হয়েছে (Firestore মোড সক্রিয়)।",
      )
  }
}
