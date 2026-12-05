package com.abswer.mosquefinder.ui.profile

import android.app.Activity
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.DarkModePreference
import com.abswer.mosquefinder.data.local.UserPreferences
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.local.entity.AreaPackMetaEntity
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.AuthRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.data.repository.SubmissionRepository
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.MosqueSubmission
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
  private val authRepository: AuthRepository,
  private val mosqueRepository: MosqueRepository,
  private val submissionRepository: SubmissionRepository,
  private val prefs: UserPreferencesDataStore,
  bdLocationProvider: BdLocationProvider,
) : ViewModel() {

  val allDistricts: List<BdDistrict> = bdLocationProvider.allDistricts()

  val userPreferences: StateFlow<UserPreferences> =
    prefs.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

  val roleInfo: StateFlow<RoleInfo> = authRepository.roleInfo
  val userProfile: StateFlow<UserProfile?> = authRepository.userProfile

  val syncedDistricts: StateFlow<List<AreaPackMetaEntity>> =
    mosqueRepository
      .observeSyncedDistricts()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _mySubmissions = MutableStateFlow<List<MosqueSubmission>>(emptyList())
  val mySubmissions: StateFlow<List<MosqueSubmission>> = _mySubmissions.asStateFlow()

  private val _isLoadingSubmissions = MutableStateFlow(false)
  val isLoadingSubmissions: StateFlow<Boolean> = _isLoadingSubmissions.asStateFlow()

  private val _submissionsError = MutableStateFlow<String?>(null)
  val submissionsError: StateFlow<String?> = _submissionsError.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _avatarBitmap = MutableStateFlow<ImageBitmap?>(null)
  val avatarBitmap: StateFlow<ImageBitmap?> = _avatarBitmap.asStateFlow()

  private var lastLoadedAvatarUrl: String? = null

  val fallbackDisplayName: String
    get() = authRepository.currentUser()?.displayName.orEmpty()

  val fallbackEmail: String
    get() = authRepository.currentUser()?.email.orEmpty()

  init {
    viewModelScope.launch {
      userProfile.collect { profile ->
        val url =
          profile?.photoUrl?.takeIf { it.isNotBlank() }
            ?: resolveCurrentUserPhotoUrl()
        if (url.isNotBlank()) {
          loadAvatarIfNeeded(url)
        }
      }
    }
    if (authRepository.currentUser() != null) {
      loadMySubmissions()
    }
  }

  private fun resolveCurrentUserPhotoUrl(): String {
    val user = authRepository.currentUser() ?: return ""
    return user.photoUrl?.toString()?.takeIf { it.isNotBlank() }
      ?: user.providerData.firstNotNullOfOrNull { it.photoUrl?.toString()?.takeIf { u -> u.isNotBlank() } }
        .orEmpty()
  }

  private suspend fun loadAvatarIfNeeded(url: String) {
    if (url == lastLoadedAvatarUrl && _avatarBitmap.value != null) return
    if (!url.startsWith("https://")) return
    val bmp =
      withContext(Dispatchers.IO) {
        runCatching {
          val conn =
            (URL(url).openConnection() as HttpURLConnection).apply {
              connectTimeout = 5000
              readTimeout = 5000
              instanceFollowRedirects = true
            }
          try {
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.use { stream ->
              val out = ByteArrayOutputStream()
              val buf = ByteArray(4096)
              var total = 0
              val maxBytes = 512 * 1024
              while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > maxBytes) return@runCatching null
                out.write(buf, 0, read)
              }
              val raw = out.toByteArray()
              BitmapFactory.decodeByteArray(raw, 0, raw.size)?.asImageBitmap()
            }
          } finally {
            conn.disconnect()
          }
        }.getOrNull()
      }
    if (bmp != null) {
      lastLoadedAvatarUrl = url
      _avatarBitmap.value = bmp
    }
  }

  fun setDarkMode(mode: DarkModePreference) {
    viewModelScope.launch { prefs.setDarkMode(mode) }
  }

  fun setLargeFont(enabled: Boolean) {
    viewModelScope.launch { prefs.setLargeFont(enabled) }
  }

  fun setDynamicColorEnabled(enabled: Boolean) {
    viewModelScope.launch { prefs.setDynamicColorEnabled(enabled) }
  }

  fun syncDistrict(districtCode: String) {
    viewModelScope.launch {
      val res = mosqueRepository.syncDistrictIfNeeded(districtCode, force = true)
      _statusMessage.value =
        res.fold(
          onSuccess = { c -> "জেলা প্যাক সিঙ্ক সম্পন্ন (${c}টি মসজিদ)" },
          onFailure = { err -> err.toBanglaMessage("সিঙ্ক ব্যর্থ হয়েছে।") },
        )
    }
  }

  fun removeOfflineDistrict(districtCode: String) {
    viewModelScope.launch { mosqueRepository.removeOfflineDistrict(districtCode) }
  }

  fun loadMySubmissions() {
    viewModelScope.launch {
      _isLoadingSubmissions.value = true
      _submissionsError.value = null
      val res = submissionRepository.fetchMySubmissions()
      res.fold(
        onSuccess = { items ->
          _mySubmissions.value = items
        },
        onFailure = { err ->
          _submissionsError.value = err.toBanglaMessage("সাবমিশন তালিকা লোড করা যায়নি।")
        },
      )
      _isLoadingSubmissions.value = false
    }
  }

  fun signOut(onSignedOut: () -> Unit) {
    viewModelScope.launch {
      authRepository.signOut()
      onSignedOut()
    }
  }

  fun deleteAccount(activity: Activity, onDeleted: () -> Unit) {
    viewModelScope.launch {
      val res = authRepository.deleteAccount(activity)
      res.fold(
        onSuccess = { onDeleted() },
        onFailure = { err ->
          _statusMessage.value = err.toBanglaMessage("অ্যাকাউন্ট মুছে ফেলা যায়নি।")
        },
      )
    }
  }

  fun refreshProfileAndRole() {
    viewModelScope.launch {
      authRepository.refreshSessionMetadata()
    }
  }

  fun clearMessage() {
    _statusMessage.value = null
  }
}
