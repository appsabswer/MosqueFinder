package com.abswer.mosquefinder.ui.add

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abswer.mosquefinder.data.local.AdminMediaHostStore
import com.abswer.mosquefinder.data.local.BdLocationProvider
import com.abswer.mosquefinder.data.local.UserPreferencesDataStore
import com.abswer.mosquefinder.data.remote.toBanglaMessage
import com.abswer.mosquefinder.data.repository.AdminRepository
import com.abswer.mosquefinder.data.repository.AuthRepository
import com.abswer.mosquefinder.data.repository.DeviceLocation
import com.abswer.mosquefinder.data.repository.LocationRepository
import com.abswer.mosquefinder.data.repository.MosqueRepository
import com.abswer.mosquefinder.data.repository.SubmissionRepository
import com.abswer.mosquefinder.domain.model.AhleSunnatIndicators
import com.abswer.mosquefinder.domain.model.BdDistrict
import com.abswer.mosquefinder.domain.model.BdDivision
import com.abswer.mosquefinder.domain.model.FacilityState
import com.abswer.mosquefinder.domain.model.JamatTimes
import com.abswer.mosquefinder.domain.model.MosqueDetail
import com.abswer.mosquefinder.domain.model.MosqueFacilities
import com.abswer.mosquefinder.domain.model.MosqueInstitutions
import com.abswer.mosquefinder.domain.model.MosqueOfficials
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.domain.model.UserRole
import com.abswer.mosquefinder.util.ImageCompressor
import com.abswer.mosquefinder.util.MapsUrlParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AddMosqueFormState(
  val step: Int = 1,
  val existingSubmissionId: String? = null,
  val targetMosqueId: String? = null,
  val isDirectAdminEdit: Boolean = false,
  val isLoadingExisting: Boolean = false,
  val originalDistrictCode: String = "",
  val originalSubmittedBy: String = "",
  val originalHadPhoto: Boolean = false,
  val photoChanged: Boolean = false,
  val photoRemoved: Boolean = false,
  val selectedTrustBadge: TrustBadge = TrustBadge.APPROVED,
  val lat: Double = 23.8103,
  val lng: Double = 90.4125,
  val gpsAccuracyMeters: Float? = null,
  val hasUserPickedCoords: Boolean = false,
  val mapsLinkInput: String = "",
  val linkStatusMsg: String? = null,
  val isResolvingLocation: Boolean = false,
  val divisionNameBn: String = "ঢাকা",
  val districtCode: String = "BD-13",
  val districtNameBn: String = "ঢাকা",
  val upazila: String = "ধানমন্ডি",
  val villageOrArea: String = "",
  val unionOrWard: String = "",
  val road: String = "",
  val postCode: String = "",
  val nearestStation: String = "",
  val landmark: String = "",
  val entranceNote: String = "",
  val nameBn: String = "",
  val nameEn: String = "",
  val nickname: String = "",
  val type: MosqueType = MosqueType.JAME,
  val establishedYear: String = "",
  val history: String = "",
  val indicators: AhleSunnatIndicators = AhleSunnatIndicators(),
  val officials: MosqueOfficials = MosqueOfficials(),
  val jamatTimes: JamatTimes = JamatTimes(),
  val maghribOffsetText: String = "",
  val facilities: MosqueFacilities = MosqueFacilities(),
  val capacityText: String = "",
  val institutions: MosqueInstitutions = MosqueInstitutions(),
  val compressedPhotoBytes: ByteArray? = null,
  val previewPhotoBitmap: ImageBitmap? = null,
  val maxPhotoLimitKb: Int = ImageCompressor.MAX_PHOTO_BYTES / 1024,
  val isCompressingPhoto: Boolean = false,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val submittedId: String? = null,
  val submittedDirectly: Boolean = false,
)

@HiltViewModel
class AddMosqueViewModel @Inject constructor(
  savedStateHandle: SavedStateHandle,
  private val bdLocationProvider: BdLocationProvider,
  private val locationRepository: LocationRepository,
  private val submissionRepository: SubmissionRepository,
  private val mosqueRepository: MosqueRepository,
  private val adminRepository: AdminRepository,
  private val authRepository: AuthRepository,
  private val prefs: UserPreferencesDataStore,
  private val mediaHostStore: AdminMediaHostStore,
) : ViewModel() {

  private val editSubmissionId: String? = savedStateHandle["submissionId"]
  private val editMosqueId: String? = savedStateHandle["mosqueId"]
  val divisions: List<BdDivision> = bdLocationProvider.divisions()

  private val _form =
    MutableStateFlow(
      AddMosqueFormState(
        existingSubmissionId = editSubmissionId,
        targetMosqueId = editMosqueId,
        isLoadingExisting = !editSubmissionId.isNullOrBlank() || !editMosqueId.isNullOrBlank(),
      ),
    )
  val form: StateFlow<AddMosqueFormState> = _form.asStateFlow()

  init {
    when {
      !editSubmissionId.isNullOrBlank() -> loadExistingSubmission(editSubmissionId)
      !editMosqueId.isNullOrBlank() -> loadExistingMosque(editMosqueId)
      else -> initializeDefaultDistrict()
    }
  }

  private fun initializeDefaultDistrict() {
    viewModelScope.launch {
      val prefCode = prefs.current().selectedDistrictCode
      val district = bdLocationProvider.findDistrictByCode(prefCode)
      if (district != null) {
        val div = bdLocationProvider.findDivisionForDistrict(district.code)
        _form.value =
          _form.value.copy(
            lat = district.lat,
            lng = district.lng,
            divisionNameBn = div?.nameBn ?: _form.value.divisionNameBn,
            districtCode = district.code,
            districtNameBn = district.nameBn,
            upazila = district.upazilas.firstOrNull() ?: _form.value.upazila,
          )
      }
      val anchor = locationRepository.customAnchor.value
      val loc =
        anchor
          ?: if (locationRepository.hasForegroundLocationPermission()) {
            locationRepository.getCurrentLocation(highAccuracy = true)
          } else {
            null
          }
      if (loc != null && !_form.value.hasUserPickedCoords) {
        val nearest = bdLocationProvider.nearestDistrict(loc.lat, loc.lng)
        val div = nearest?.let { bdLocationProvider.findDivisionForDistrict(it.code) }
        val accSuffix =
          if (loc.accuracyMeters > 0f && anchor == null) " (±${loc.accuracyMeters.toInt()} মিটার)"
          else ""
        _form.value =
          _form.value.copy(
            lat = loc.lat,
            lng = loc.lng,
            gpsAccuracyMeters = loc.accuracyMeters,
            hasUserPickedCoords = true,
            divisionNameBn = div?.nameBn ?: _form.value.divisionNameBn,
            districtCode = nearest?.code ?: _form.value.districtCode,
            districtNameBn = nearest?.nameBn ?: _form.value.districtNameBn,
            upazila = nearest?.upazilas?.firstOrNull() ?: _form.value.upazila,
            villageOrArea = _form.value.villageOrArea.ifBlank { loc.localityHint },
            linkStatusMsg = "নিখুঁত GPS অবস্থান নেওয়া হয়েছে$accSuffix",
          )
      }
    }
  }

  private fun loadExistingSubmission(submissionId: String) {
    viewModelScope.launch {
      val list = submissionRepository.fetchMySubmissions().getOrDefault(emptyList())
      val existing = list.firstOrNull { it.id == submissionId }
      if (existing == null) {
        _form.value = _form.value.copy(isLoadingExisting = false, errorMessage = "সাবমিশন তথ্য পাওয়া যায়নি।")
        return@launch
      }
      val photoBytes =
        if (existing.hasPhoto) {
          submissionRepository.loadSubmissionPhoto(existing.id).getOrNull()
        } else {
          null
        }
      applyDetailToForm(
        d = existing.detail,
        photoBytes = photoBytes,
        existingSubmissionId = existing.id,
        targetMosqueId = existing.targetMosqueId,
        isDirectAdminEdit = false,
      )
    }
  }

  private fun loadExistingMosque(mosqueId: String) {
    viewModelScope.launch {
      val res = mosqueRepository.getMosqueDetail(mosqueId, forceRefresh = true)
      val detail = res.getOrNull()
      if (detail == null) {
        _form.value =
          _form.value.copy(
            isLoadingExisting = false,
            errorMessage = res.exceptionOrNull()?.toBanglaMessage("মসজিদের তথ্য লোড করা যায়নি।")
              ?: "মসজিদের তথ্য লোড করা যায়নি।",
          )
        return@launch
      }
      if (authRepository.roleInfo.value.role == UserRole.USER) {
        authRepository.refreshSessionMetadata()
      }
      val canDirect = authRepository.roleInfo.value.canModerateDistrict(detail.districtCode)
      val photoBytes =
        if (detail.hasPhoto) {
          val file =
            mosqueRepository
              .loadMosquePhotoFile(
                mosqueId = mosqueId,
                photoUrl = detail.photoUrl,
                photoMirrorUrl = detail.photoMirrorUrl,
              )
              .getOrNull()
          withContext(Dispatchers.IO) { file?.takeIf { it.exists() }?.readBytes() }
        } else {
          null
        }
      applyDetailToForm(
        d = detail,
        photoBytes = photoBytes,
        existingSubmissionId = null,
        targetMosqueId = detail.id,
        isDirectAdminEdit = canDirect,
      )
    }
  }

  private suspend fun applyDetailToForm(
    d: MosqueDetail,
    photoBytes: ByteArray?,
    existingSubmissionId: String?,
    targetMosqueId: String?,
    isDirectAdminEdit: Boolean,
  ) {
    val resolvedDivision =
      d.division.ifBlank { bdLocationProvider.findDivisionForDistrict(d.districtCode)?.nameBn.orEmpty() }
    val resolvedDistrictName =
      d.districtNameBn.ifBlank { bdLocationProvider.findDistrictByCode(d.districtCode)?.nameBn.orEmpty() }
    val decodedPreview =
      withContext(Dispatchers.IO) {
        photoBytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
      }
    val maxBytes =
      if (isDirectAdminEdit && mediaHostStore.currentConfig().isGitHubConfigured) {
        ImageCompressor.MAX_EXTERNAL_PHOTO_BYTES
      } else {
        ImageCompressor.MAX_PHOTO_BYTES
      }
    _form.value =
      _form.value.copy(
        existingSubmissionId = existingSubmissionId,
        targetMosqueId = targetMosqueId,
        isDirectAdminEdit = isDirectAdminEdit,
        isLoadingExisting = false,
        originalDistrictCode = d.districtCode,
        originalSubmittedBy = d.submittedBy,
        originalHadPhoto = d.hasPhoto || photoBytes != null,
        photoChanged = false,
        photoRemoved = false,
        selectedTrustBadge = d.trustBadge,
        lat = d.lat,
        lng = d.lng,
        divisionNameBn = resolvedDivision.ifBlank { _form.value.divisionNameBn },
        districtCode = d.districtCode,
        districtNameBn = resolvedDistrictName.ifBlank { _form.value.districtNameBn },
        upazila = d.upazila,
        villageOrArea = d.villageOrArea,
        unionOrWard = d.unionOrWard,
        road = d.road,
        postCode = d.postCode,
        nearestStation = d.nearestStation,
        landmark = d.landmark,
        entranceNote = d.entranceNote,
        nameBn = d.nameBn,
        nameEn = d.nameEn,
        nickname = d.nickname,
        type = d.type,
        establishedYear = d.establishedYear?.toString().orEmpty(),
        history = d.history,
        indicators = d.indicators,
        officials = d.officials,
        jamatTimes = d.jamatTimes,
        maghribOffsetText = d.jamatTimes.maghribOffsetMin?.toString().orEmpty(),
        facilities = d.facilities,
        capacityText = d.facilities.capacity?.toString().orEmpty(),
        institutions = d.institutions,
        compressedPhotoBytes = photoBytes,
        previewPhotoBitmap = decodedPreview,
        maxPhotoLimitKb = maxBytes / 1024,
      )
  }

  fun districtsForDivision(divisionNameBn: String): List<BdDistrict> =
    divisions.firstOrNull { it.nameBn == divisionNameBn }?.districts
      ?: bdLocationProvider.allDistricts()

  fun upazilasForDistrict(districtCode: String): List<String> =
    bdLocationProvider.findDistrictByCode(districtCode)?.upazilas ?: emptyList()

  fun update(transform: (AddMosqueFormState) -> AddMosqueFormState) {
    _form.value = transform(_form.value).copy(errorMessage = null)
  }

  fun useCurrentGps() {
    viewModelScope.launch {
      _form.value = _form.value.copy(isResolvingLocation = true, linkStatusMsg = null, errorMessage = null)
      val loc = locationRepository.getCurrentLocation(highAccuracy = true)
      if (loc == null) {
        _form.value =
          _form.value.copy(
            isResolvingLocation = false,
            linkStatusMsg = "GPS লোকেশন পাওয়া যায়নি। অনুমতি বা GPS চালু আছে কি না দেখুন।",
          )
        return@launch
      }
      val nearest = bdLocationProvider.nearestDistrict(loc.lat, loc.lng)
      val div = nearest?.let { bdLocationProvider.findDivisionForDistrict(it.code) }
      val accText = if (loc.accuracyMeters > 0f) " (±${loc.accuracyMeters.toInt()} মিটার)" else ""
      _form.value =
        _form.value.copy(
          isResolvingLocation = false,
          lat = loc.lat,
          lng = loc.lng,
          gpsAccuracyMeters = loc.accuracyMeters,
          hasUserPickedCoords = true,
          divisionNameBn = div?.nameBn ?: _form.value.divisionNameBn,
          districtCode = nearest?.code ?: _form.value.districtCode,
          districtNameBn = nearest?.nameBn ?: _form.value.districtNameBn,
          upazila = nearest?.upazilas?.firstOrNull() ?: _form.value.upazila,
          villageOrArea =
            _form.value.villageOrArea.ifBlank { loc.localityHint },
          linkStatusMsg = "সঠিক GPS অবস্থান যুক্ত হয়েছে$accText",
        )
    }
  }

  suspend fun fetchDeviceLocation(): DeviceLocation? =
    locationRepository.getCurrentLocation(highAccuracy = true)

  fun hasLocationPermission(): Boolean = locationRepository.hasForegroundLocationPermission()

  fun parseGoogleMapsLink() {
    val raw = _form.value.mapsLinkInput
    viewModelScope.launch {
      _form.value = _form.value.copy(isResolvingLocation = true, linkStatusMsg = null, errorMessage = null)
      val parsed = MapsUrlParser.parseOrResolve(raw)
      if (parsed == null) {
        _form.value =
          _form.value.copy(
            isResolvingLocation = false,
            linkStatusMsg = "লিংক থেকে সঠিক স্থানাঙ্ক পাওয়া যায়নি।",
          )
      } else {
        val nearest = bdLocationProvider.nearestDistrict(parsed.lat, parsed.lng)
        val div = nearest?.let { bdLocationProvider.findDivisionForDistrict(it.code) }
        _form.value =
          _form.value.copy(
            isResolvingLocation = false,
            lat = parsed.lat,
            lng = parsed.lng,
            hasUserPickedCoords = true,
            divisionNameBn = div?.nameBn ?: _form.value.divisionNameBn,
            districtCode = nearest?.code ?: _form.value.districtCode,
            districtNameBn = nearest?.nameBn ?: _form.value.districtNameBn,
            upazila = nearest?.upazilas?.firstOrNull() ?: _form.value.upazila,
            linkStatusMsg = "স্থানাঙ্ক পাওয়া গেছে: ${"%.5f".format(parsed.lat)}, ${"%.5f".format(parsed.lng)}",
          )
      }
    }
  }

  fun onMapPinConfirmed(lat: Double, lng: Double) {
    viewModelScope.launch {
      val nearest = bdLocationProvider.nearestDistrict(lat, lng)
      val div = nearest?.let { bdLocationProvider.findDivisionForDistrict(it.code) }
      val locality = locationRepository.reverseGeocodeLocality(lat, lng)
      _form.value =
        _form.value.copy(
          lat = lat,
          lng = lng,
          hasUserPickedCoords = true,
          divisionNameBn = div?.nameBn ?: _form.value.divisionNameBn,
          districtCode = nearest?.code ?: _form.value.districtCode,
          districtNameBn = nearest?.nameBn ?: _form.value.districtNameBn,
          upazila = nearest?.upazilas?.firstOrNull() ?: _form.value.upazila,
          villageOrArea = _form.value.villageOrArea.ifBlank { locality },
          linkStatusMsg = "ম্যাপ থেকে নিখুঁত পিন নির্ধারিত হয়েছে (${"%.5f".format(lat)}, ${"%.5f".format(lng)})",
        )
    }
  }

  fun compressPickedPhoto(context: Context, uri: Uri) {
    viewModelScope.launch {
      _form.value = _form.value.copy(isCompressingPhoto = true, errorMessage = null)
      val f = _form.value
      val maxBytes =
        if (f.isDirectAdminEdit && mediaHostStore.currentConfig().isGitHubConfigured) {
          ImageCompressor.MAX_EXTERNAL_PHOTO_BYTES
        } else {
          ImageCompressor.MAX_PHOTO_BYTES
        }
      val bytes = ImageCompressor.compressToWebpUnderLimit(context, uri, maxBytes = maxBytes)
      val decodedPreview =
        withContext(Dispatchers.IO) {
          bytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
        }
      _form.value =
        if (bytes != null) {
          _form.value.copy(
            isCompressingPhoto = false,
            compressedPhotoBytes = bytes,
            previewPhotoBitmap = decodedPreview,
            photoChanged = true,
            photoRemoved = false,
          )
        } else {
          _form.value.copy(
            isCompressingPhoto = false,
            errorMessage = "ছবি ${maxBytes / 1024} KB-এর নিচে সংকুচিত করা যায়নি। অন্য ছবি দিন।",
          )
        }
    }
  }

  fun removePhoto() {
    _form.value =
      _form.value.copy(
        compressedPhotoBytes = null,
        previewPhotoBitmap = null,
        photoChanged = true,
        photoRemoved = true,
        errorMessage = null,
      )
  }

  private fun validateStep(f: AddMosqueFormState, step: Int): String? =
    when (step) {
      1 ->
        when {
          f.lat !in -90.0..90.0 || f.lng !in -180.0..180.0 || (f.lat == 0.0 && f.lng == 0.0) ->
            "সঠিক ম্যাপ পিন বা GPS অবস্থান নির্ধারণ করুন।"
          f.districtCode.isBlank() -> "জেলা নির্বাচন করুন।"
          f.upazila.isBlank() -> "উপজেলা বা থানা নির্বাচন করুন।"
          f.villageOrArea.trim().isBlank() -> "গ্রাম বা মহল্লা লিখুন।"
          else -> null
        }
      2 -> {
        val year = f.establishedYear.toIntOrNull()
        when {
          f.nameBn.trim().length < 3 -> "মসজিদের বাংলা নাম কমপক্ষে ৩ অক্ষরের লিখুন।"
          f.establishedYear.isNotBlank() && (year == null || year !in 600..2100) ->
            "প্রতিষ্ঠার সাল ৬০০ থেকে ২১০০-এর মধ্যে দিন অথবা খালি রাখুন।"
          else -> null
        }
      }
      3 ->
        when {
          !f.indicators.hasAtLeastOne() -> "অন্তত একটি আহলে সুন্নাত যাচাই সূচক নির্বাচন করুন।"
          f.officials.committeePhone.isNotBlank() && !f.officials.committeePhoneConsent ->
            "নম্বর দিলে সম্মতির চেকবক্সে টিক দিন, অথবা নম্বরটি খালি রাখুন।"
          else -> null
        }
      4 -> {
        val maghribOffset = f.maghribOffsetText.toIntOrNull()
        val capacity = f.capacityText.toIntOrNull()
        when {
          f.maghribOffsetText.isNotBlank() && (maghribOffset == null || maghribOffset !in 0..180) ->
            "মাগরিবের অপেক্ষা সময় ০ থেকে ১৮০ মিনিটের মধ্যে দিন।"
          f.capacityText.isNotBlank() && (capacity == null || capacity !in 1..500000) ->
            "ধারণক্ষমতা ১ থেকে ৫০০০০০-এর মধ্যে দিন।"
          else -> null
        }
      }
      else -> null
    }

  fun nextStep() {
    val f = _form.value
    val validationError = validateStep(f, f.step)
    if (validationError != null) {
      _form.value = f.copy(errorMessage = validationError)
    } else if (f.step < 5) {
      _form.value = f.copy(step = f.step + 1, errorMessage = null)
    }
  }

  fun previousStep() {
    val f = _form.value
    if (f.step > 1) {
      _form.value = f.copy(step = f.step - 1, errorMessage = null)
    }
  }

  fun submit() {
    val f = _form.value
    if (f.isSubmitting || f.isCompressingPhoto || f.isLoadingExisting) return
    val firstInvalid = (1..4).firstNotNullOfOrNull { s -> validateStep(f, s) }
    if (firstInvalid != null) {
      _form.value = f.copy(errorMessage = firstInvalid)
      return
    }
    viewModelScope.launch {
      _form.value = f.copy(isSubmitting = true, errorMessage = null)
      val detail =
        MosqueDetail(
          id = f.targetMosqueId.orEmpty(),
          nameBn = f.nameBn.trim(),
          nameEn = f.nameEn.trim(),
          nickname = f.nickname.trim(),
          type = f.type,
          establishedYear = f.establishedYear.toIntOrNull(),
          history = f.history.trim(),
          division = f.divisionNameBn,
          districtCode = f.districtCode,
          districtNameBn = f.districtNameBn,
          upazila = f.upazila,
          villageOrArea = f.villageOrArea.trim(),
          unionOrWard = f.unionOrWard.trim(),
          road = f.road.trim(),
          postCode = f.postCode.trim(),
          nearestStation = f.nearestStation.trim(),
          landmark = f.landmark.trim(),
          entranceNote = f.entranceNote.trim(),
          lat = f.lat,
          lng = f.lng,
          jamatTimes =
            f.jamatTimes.copy(
              fajr = f.jamatTimes.fajr.trim().take(40),
              zuhr = f.jamatTimes.zuhr.trim().take(40),
              asr = f.jamatTimes.asr.trim().take(40),
              maghribOffsetMin = f.maghribOffsetText.toIntOrNull(),
              isha = f.jamatTimes.isha.trim().take(40),
              jumahKhutba = f.jamatTimes.jumahKhutba.trim().take(40),
              jumahJamat = f.jamatTimes.jumahJamat.trim().take(40),
              eidTimes = f.jamatTimes.eidTimes.trim().take(160),
              tarawihType = f.jamatTimes.tarawihType.trim().take(80),
            ),
          indicators = f.indicators,
          facilities =
            f.facilities.copy(
              capacity = f.capacityText.toIntOrNull(),
            ),
          institutions = f.institutions,
          officials =
            if (f.officials.committeePhoneConsent) {
              f.officials.copy(
                imamInfo = f.officials.imamInfo.trim().take(200),
                khatibInfo = f.officials.khatibInfo.trim().take(200),
                muazzinInfo = f.officials.muazzinInfo.trim().take(200),
                committeePhone = f.officials.committeePhone.trim().take(40),
              )
            } else {
              f.officials.copy(
                imamInfo = f.officials.imamInfo.trim().take(200),
                khatibInfo = f.officials.khatibInfo.trim().take(200),
                muazzinInfo = f.officials.muazzinInfo.trim().take(200),
                committeePhone = "",
              )
            },
          trustBadge = f.selectedTrustBadge,
          hasPhoto = !f.photoRemoved && (f.compressedPhotoBytes != null || f.originalHadPhoto),
          submittedBy = f.originalSubmittedBy,
        )

      if (f.isDirectAdminEdit && !f.targetMosqueId.isNullOrBlank()) {
        val roleInfo = authRepository.roleInfo.value
        val originalCode = f.originalDistrictCode.ifBlank { f.districtCode }
        if (!roleInfo.canModerateDistrict(originalCode) || !roleInfo.canModerateDistrict(f.districtCode)) {
          _form.value =
            _form.value.copy(
              isSubmitting = false,
              errorMessage = "আপনার নির্ধারিত জেলার বাইরের মসজিদ সরাসরি এডিট করার অনুমতি নেই।",
            )
          return@launch
        }
        val res =
          adminRepository.updatePublishedMosque(
            mosqueId = f.targetMosqueId,
            editedDetail = detail,
            selectedBadge = f.selectedTrustBadge,
            newPhotoBytes = if (f.photoChanged && !f.photoRemoved) f.compressedPhotoBytes else null,
            removePhoto = f.photoRemoved,
          )
        _form.value =
          res.fold(
            onSuccess = { id ->
              AddMosqueFormState(submittedId = id, submittedDirectly = true)
            },
            onFailure = { err ->
              _form.value.copy(
                isSubmitting = false,
                errorMessage = err.toBanglaMessage("মসজিদ আপডেট করা যায়নি। আবার চেষ্টা করুন।"),
              )
            },
          )
        return@launch
      }

      val cooldown = submissionRepository.remainingCooldownSeconds()
      if (cooldown > 0L) {
        _form.value =
          _form.value.copy(
            isSubmitting = false,
            errorMessage = "অনুগ্রহ করে আরও $cooldown সেকেন্ড পর চেষ্টা করুন।",
          )
        return@launch
      }

      val uploadPhotoBytes =
        when {
          f.photoRemoved -> null
          !f.existingSubmissionId.isNullOrBlank() -> f.compressedPhotoBytes
          !f.targetMosqueId.isNullOrBlank() ->
            if (f.photoChanged) f.compressedPhotoBytes else null
          else -> f.compressedPhotoBytes
        }

      val res =
        submissionRepository.submitMosque(
          detail = detail,
          photoBytes = uploadPhotoBytes,
          existingSubmissionId = f.existingSubmissionId,
        )

      _form.value =
        res.fold(
          onSuccess = { id ->
            AddMosqueFormState(submittedId = id, submittedDirectly = false)
          },
          onFailure = { err ->
            _form.value.copy(
              isSubmitting = false,
              errorMessage = err.toBanglaMessage("সাবমিশন পাঠানো যায়নি। আবার চেষ্টা করুন।"),
            )
          },
        )
    }
  }

  fun resetSubmittedFlag() {
    _form.value = AddMosqueFormState()
    initializeDefaultDistrict()
  }
}
