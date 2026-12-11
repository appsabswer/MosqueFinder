package com.abswer.mosquefinder.ui.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.UserPreferences
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.AuthRepository
import com.abswer.mosquefinder.data.repository.LocationRepository
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.RoleInfo
import com.abswer.mosquefinder.domain.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
  val isSigningIn: Boolean = false,
  val termsChecked: Boolean = false,
  val errorMessage: String? = null,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
  private val authRepository: AuthRepository,
  private val locationRepository: LocationRepository,
  private val prefs: UserPreferencesDataStore,
  private val bdLocationProvider: BdLocationProvider,
) : ViewModel() {

  val currentUser: StateFlow<FirebaseUser?> =
    authRepository.authState.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      authRepository.currentUser(),
    )

  val userPreferences: StateFlow<UserPreferences> =
    prefs.preferences.stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5000),
      UserPreferences(),
    )

  val isPrefsLoaded: StateFlow<Boolean> =
    prefs.preferences
      .map { true }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  val roleInfo: StateFlow<RoleInfo> = authRepository.roleInfo
  val userProfile: StateFlow<UserProfile?> = authRepository.userProfile

  private val _uiState = MutableStateFlow(AuthUiState())
  val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

  val isPlaceholderConfig: Boolean = authRepository.isPlaceholderGoogleServices()

  init {
    viewModelScope.launch {
      authRepository.refreshSessionMetadata()
    }
  }

  fun setTermsChecked(checked: Boolean) {
    _uiState.value = _uiState.value.copy(termsChecked = checked, errorMessage = null)
  }

  fun signInWithGoogle(activity: Activity, onSignedIn: () -> Unit) {
    if (!_uiState.value.termsChecked) {
      _uiState.value = _uiState.value.copy(errorMessage = "সাইন-ইন করার আগে শর্তাবলি ও প্রাইভেসি পলিসিতে সম্মতি দিন।")
      return
    }
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSigningIn = true, errorMessage = null)
      val result = authRepository.signInWithGoogle(activity)
      _uiState.value =
        result.fold(
          onSuccess = {
            onSignedIn()
            _uiState.value.copy(isSigningIn = false)
          },
          onFailure = { err ->
            _uiState.value.copy(
              isSigningIn = false,
              errorMessage = err.toBanglaMessage("সাইন-ইন সম্পন্ন করা যায়নি।"),
            )
          },
        )
    }
  }

  fun signInWithEmail(email: String, password: String, onSignedIn: () -> Unit) {
    if (!_uiState.value.termsChecked) {
      _uiState.value = _uiState.value.copy(errorMessage = "সাইন-ইন করার আগে শর্তাবলি ও প্রাইভেসি পলিসিতে সম্মতি দিন।")
      return
    }
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSigningIn = true, errorMessage = null)
      val result = authRepository.signInWithEmail(email, password)
      _uiState.value =
        result.fold(
          onSuccess = {
            onSignedIn()
            _uiState.value.copy(isSigningIn = false)
          },
          onFailure = { err ->
            _uiState.value.copy(
              isSigningIn = false,
              errorMessage = err.toBanglaMessage("ইমেইল সাইন-ইন সম্পন্ন করা যায়নি। ইমেইল ও পাসওয়ার্ড যাচাই করুন।"),
            )
          },
        )
    }
  }

  fun allDistricts(): List<BdDistrict> = bdLocationProvider.allDistricts()

  fun onLocationPermissionGranted(onComplete: () -> Unit) {
    viewModelScope.launch {
      val loc = locationRepository.getCurrentLocation()
      if (loc != null) {
        bdLocationProvider.nearestDistrict(loc.lat, loc.lng)?.let {
          prefs.setSelectedDistrict(it.code)
        }
      }
      prefs.setLocationIntroCompleted(true)
      onComplete()
    }
  }

  fun onDistrictSelectedFallback(districtCode: String, onComplete: () -> Unit) {
    viewModelScope.launch {
      prefs.setSelectedDistrict(districtCode)
      prefs.setLocationIntroCompleted(true)
      onComplete()
    }
  }
}
