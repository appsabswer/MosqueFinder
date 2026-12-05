package com.abswer.mosquefinder.ui.add

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Villa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.data.repository.DeviceLocation
import com.abswer.mosquefinder.domain.model.FacilityState
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.IslamicGeometricOverlay
import com.abswer.mosquefinder.ui.components.MAP_LIBRE_STYLE_URL
import com.abswer.mosquefinder.ui.components.PillSelectorField
import com.abswer.mosquefinder.ui.components.StepProgressHeader
import com.abswer.mosquefinder.ui.components.VisualButtonTone
import com.abswer.mosquefinder.ui.components.VisualPrimaryActionButton
import com.abswer.mosquefinder.ui.components.animatedAuroraBackground
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.facilityStateLabel
import com.abswer.mosquefinder.ui.components.mosqueTypeLabel
import com.abswer.mosquefinder.ui.components.trustBadgeLabel
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

private enum class AddSheetType { NONE, DIVISION, DISTRICT, UPAZILA }

@Composable
fun AddMosqueScreen(
  viewModel: AddMosqueViewModel,
  onDoneNavigateToSubmissions: () -> Unit,
  onDoneDirectEdit: () -> Unit = onDoneNavigateToSubmissions,
  onBack: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  val form by viewModel.form.collectAsStateWithLifecycle()
  var showMapPicker by rememberSaveable { mutableStateOf(false) }
  val scrollState = rememberScrollState()
  val isEditingPublished = !form.targetMosqueId.isNullOrBlank() && form.existingSubmissionId.isNullOrBlank()
  val headerTitle =
    when {
      form.isDirectAdminEdit -> "মসজিদের তথ্য এডিট করুন"
      !form.existingSubmissionId.isNullOrBlank() -> "তথ্য সংশোধন ও পুনরায় জমা"
      isEditingPublished -> "তথ্য সংশোধন প্রস্তাব"
      else -> stringResource(R.string.add_title)
    }

  LaunchedEffect(form.step) {
    scrollState.scrollTo(0)
  }

  val photoPicker =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        viewModel.compressPickedPhoto(context, uri)
      }
    }

  if (form.submittedId != null) {
    val isDirectDone = form.submittedDirectly
    val finishAction = {
      viewModel.resetSubmittedFlag()
      if (isDirectDone) onDoneDirectEdit() else onDoneNavigateToSubmissions()
    }
    AlertDialog(
      onDismissRequest = finishAction,
      icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text(headerTitle) },
      text = {
        Text(
          when {
            isDirectDone -> "মসজিদের তথ্য সফলভাবে আপডেট ও প্রকাশিত হয়েছে।"
            isEditingPublished -> "ধন্যবাদ! আপনার তথ্য সংশোধনের প্রস্তাবটি অ্যাডমিন অনুমোদনের জন্য পাঠানো হয়েছে।"
            else -> stringResource(R.string.add_submit_success)
          },
        )
      },
      confirmButton = {
        Button(onClick = finishAction, shape = shapes.button) {
          Text(
            if (isDirectDone) "ঠিক আছে" else stringResource(R.string.profile_my_submissions),
          )
        }
      },
    )
  }

  Scaffold { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding()),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(shapes.heroCompactBottom)
            .animatedAuroraBackground(),
      ) {
        IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .padding(top = dimens.spaceLg, bottom = dimens.spaceMd),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dimens.cardPaddingCompact),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (onBack != null) {
                IconButton(onClick = onBack) {
                  Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = colors.onHero,
                  )
                }
              }
              Text(
                text = headerTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onHero,
                modifier = Modifier.padding(start = if (onBack == null) dimens.spaceXs else dimens.none),
              )
            }
            Surface(color = colors.onHeroSurfaceStrong, shape = shapes.pill) {
              Text(
                text = BanglaNumberFormatter.toBangla(stringResource(R.string.add_step_indicator, form.step)),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onHero,
                modifier =
                  Modifier.padding(
                    horizontal = dimens.chipPadH,
                    vertical = dimens.navPillPadV,
                  ),
              )
            }
          }
          StepProgressHeader(currentStep = form.step)
        }
      }

      if (form.isLoadingExisting) {
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else {
        Column(
          modifier =
            Modifier
              .weight(1f)
              .verticalScroll(scrollState)
              .padding(dimens.screenPadding),
          verticalArrangement = Arrangement.spacedBy(dimens.spaceLg),
        ) {
          if (form.isDirectAdminEdit || isEditingPublished) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              shape = shapes.buttonCompact,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  if (form.isDirectAdminEdit) {
                    "অ্যাডমিন এডিট মোড: যেকোনো তথ্য সংশোধন করে সেভ করলে সরাসরি প্রকাশিত হবে।"
                  } else {
                    "আপনি একটি প্রকাশিত মসজিদের সংশোধন প্রস্তাব পাঠাচ্ছেন — অ্যাডমিন যাচাইয়ের পর আপডেট হবে।"
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(dimens.spaceLg),
              )
            }
          }
          AnimatedContent(
            targetState = form.step,
            transitionSpec = {
              motion.stepContentTransform<Int>(forward = targetState >= initialState).invoke(this)
            },
            label = "add_step_transition",
          ) { currentStep ->
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceLg)) {
              when (currentStep) {
                1 -> StepLocation(
                  form = form,
                  viewModel = viewModel,
                  onOpenMapPinPicker = { showMapPicker = true },
                )
                2 -> StepIdentity(form = form, viewModel = viewModel)
                3 -> StepVerificationAndOfficials(form = form, viewModel = viewModel)
                4 -> StepJamatAndFacilities(form = form, viewModel = viewModel)
                5 -> StepPhotoAndReview(
                  form = form,
                  onSelectBadge = { badge -> viewModel.update { it.copy(selectedTrustBadge = badge) } },
                  onPickPhoto = {
                    photoPicker.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                  },
                  onRemovePhoto = viewModel::removePhoto,
                )
              }
            }
          }
        }
      }

      AnimatedVisibility(visible = form.errorMessage != null) {
        form.errorMessage?.let { err ->
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = shapes.buttonCompact,
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(horizontal = dimens.cardPaddingCompact, vertical = dimens.spaceSm),
          ) {
            Row(
              modifier = Modifier.padding(dimens.spaceLg),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
            ) {
              Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(dimens.iconMd),
              )
              Text(
                text = err,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surface,
        border = cardBorderStroke(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(dimens.cardPaddingCompact),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
        ) {
          if (form.step > 1) {
            OutlinedButton(
              onClick = viewModel::previousStep,
              shape = shapes.button,
              modifier = Modifier.weight(1f).height(dimens.buttonHeightCompact),
            ) {
              Text(stringResource(R.string.btn_previous))
            }
          }
          if (form.step < 5) {
            Button(
              onClick = viewModel::nextStep,
              enabled = !form.isLoadingExisting,
              shape = shapes.button,
              modifier = Modifier.weight(1f).height(dimens.buttonHeightCompact),
            ) {
              Text(stringResource(R.string.btn_next))
            }
          } else {
            Button(
              onClick = viewModel::submit,
              enabled = !form.isSubmitting && !form.isLoadingExisting,
              shape = shapes.button,
              modifier = Modifier.weight(1f).height(dimens.buttonHeightCompact),
            ) {
              if (form.isSubmitting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(dimens.iconMd),
                  strokeWidth = dimens.stroke,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Text(
                  when {
                    form.isDirectAdminEdit -> "আপডেট ও প্রকাশ করুন"
                    isEditingPublished -> "সংশোধন প্রস্তাব পাঠান"
                    !form.existingSubmissionId.isNullOrBlank() -> "সংশোধন করে পাঠান"
                    else -> stringResource(R.string.btn_submit)
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showMapPicker) {
    MapPinPickerDialog(
      initialLat = form.lat,
      initialLng = form.lng,
      hasInitialUserCoords = form.hasUserPickedCoords,
      onRequestMyLocation = { viewModel.fetchDeviceLocation() },
      onDismiss = { showMapPicker = false },
      onConfirm = { lat, lng ->
        viewModel.onMapPinConfirmed(lat, lng)
        showMapPicker = false
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepLocation(
  form: AddMosqueFormState,
  viewModel: AddMosqueViewModel,
  onOpenMapPinPicker: () -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  var sheetTypeName by rememberSaveable { mutableStateOf(AddSheetType.NONE.name) }
  val sheetType = AddSheetType.entries.firstOrNull { it.name == sheetTypeName } ?: AddSheetType.NONE
  val districts = remember(form.divisionNameBn) { viewModel.districtsForDivision(form.divisionNameBn) }
  val upazilas = remember(form.districtCode) { viewModel.upazilasForDistrict(form.districtCode) }
  val gpsPermLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { perms ->
      val granted =
        perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        viewModel.useCurrentGps()
      }
    }

  Text(stringResource(R.string.add_step1_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

  Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    Surface(
      onClick = {
        if (!form.isResolvingLocation) {
          if (viewModel.hasLocationPermission()) {
            viewModel.useCurrentGps()
          } else {
            gpsPermLauncher.launch(
              arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
              ),
            )
          }
        }
      },
      modifier = Modifier.weight(1f),
      shape = shapes.input,
      color = MaterialTheme.colorScheme.primaryContainer,
      border = BorderStroke(dimens.hairline, MasjidTheme.colors.ctaSurfaceRim),
    ) {
      Column(modifier = Modifier.padding(dimens.cardPaddingCompact), horizontalAlignment = Alignment.CenterHorizontally) {
        if (form.isResolvingLocation) {
          CircularProgressIndicator(modifier = Modifier.size(dimens.iconLg), strokeWidth = dimens.stroke)
        } else {
          Icon(Icons.Default.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(dimens.spaceXs))
        Text(
          text = stringResource(R.string.add_use_current_gps),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Surface(
      onClick = onOpenMapPinPicker,
      modifier = Modifier.weight(1f),
      shape = shapes.input,
      color = MaterialTheme.colorScheme.secondaryContainer,
      border = BorderStroke(dimens.hairline, MasjidTheme.colors.ctaGoldRim),
    ) {
      Column(modifier = Modifier.padding(dimens.cardPaddingCompact), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.PinDrop, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(dimens.spaceXs))
        Text(
          text = stringResource(R.string.add_pick_on_map),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = shapes.buttonCompact,
    border = cardBorderStroke(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    val accLabel =
      form.gpsAccuracyMeters?.takeIf { it > 0f }?.let { " • ±${it.roundToInt()} মিটার" }.orEmpty()
    Text(
      text = BanglaNumberFormatter.toBangla("নির্বাচিত পিন: ${"%.5f".format(form.lat)}, ${"%.5f".format(form.lng)}$accLabel"),
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(dimens.spaceLg),
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd), modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = form.mapsLinkInput,
      onValueChange = { v -> viewModel.update { it.copy(mapsLinkInput = v) } },
      label = { Text(stringResource(R.string.add_paste_maps_link)) },
      singleLine = true,
      shape = shapes.button,
      modifier = Modifier.fillMaxWidth(),
    )
    OutlinedButton(
      onClick = viewModel::parseGoogleMapsLink,
      enabled = !form.isResolvingLocation && form.mapsLinkInput.isNotBlank(),
      shape = shapes.button,
      modifier = Modifier.fillMaxWidth(),
    ) {
      if (form.isResolvingLocation) {
        CircularProgressIndicator(modifier = Modifier.size(dimens.iconSm), strokeWidth = dimens.stroke)
      } else {
        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(dimens.iconMd))
      }
      Spacer(modifier = Modifier.width(dimens.spaceMd))
      Text(stringResource(R.string.add_parse_link_btn))
    }
  }
  form.linkStatusMsg?.let { msg ->
    Text(
      text = BanglaNumberFormatter.toBangla(msg),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.secondary,
    )
  }

  PillSelectorField(
    label = stringResource(R.string.field_division_req),
    value = form.divisionNameBn,
    onClick = { sheetTypeName = AddSheetType.DIVISION.name },
  )
  PillSelectorField(
    label = stringResource(R.string.field_district_req),
    value = form.districtNameBn,
    onClick = { sheetTypeName = AddSheetType.DISTRICT.name },
  )
  PillSelectorField(
    label = stringResource(R.string.field_upazila_req),
    value = form.upazila,
    onClick = { sheetTypeName = AddSheetType.UPAZILA.name },
  )

  OutlinedTextField(
    value = form.villageOrArea,
    onValueChange = { v -> viewModel.update { it.copy(villageOrArea = v) } },
    label = { Text(stringResource(R.string.field_village_req)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.unionOrWard,
    onValueChange = { v -> viewModel.update { it.copy(unionOrWard = v) } },
    label = { Text(stringResource(R.string.field_union_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.road,
    onValueChange = { v -> viewModel.update { it.copy(road = v) } },
    label = { Text(stringResource(R.string.field_road_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    OutlinedTextField(
      value = form.postCode,
      onValueChange = { v ->
        val normalized = BanglaNumberFormatter.toEnglishDigits(v).filter(Char::isDigit).take(6)
        viewModel.update { it.copy(postCode = normalized) }
      },
      label = { Text(stringResource(R.string.field_postcode_opt)) },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
    OutlinedTextField(
      value = form.nearestStation,
      onValueChange = { v -> viewModel.update { it.copy(nearestStation = v) } },
      label = { Text(stringResource(R.string.field_station_opt)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
  }
  OutlinedTextField(
    value = form.landmark,
    onValueChange = { v -> viewModel.update { it.copy(landmark = v) } },
    label = { Text(stringResource(R.string.field_landmark_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.entranceNote,
    onValueChange = { v -> viewModel.update { it.copy(entranceNote = v) } },
    label = { Text(stringResource(R.string.field_entrance_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )

  if (sheetType != AddSheetType.NONE) {
    ModalBottomSheet(onDismissRequest = { sheetTypeName = AddSheetType.NONE.name }, shape = shapes.sheetTop) {
      LazyColumn(modifier = Modifier.height(dimens.sheetListHeight).padding(bottom = dimens.space3xl)) {
        when (sheetType) {
          AddSheetType.DIVISION ->
            items(viewModel.divisions, key = { it.code }) { div ->
              AddSheetRow(div.nameBn, form.divisionNameBn == div.nameBn) {
                val firstDist = div.districts.firstOrNull()
                viewModel.update {
                  it.copy(
                    divisionNameBn = div.nameBn,
                    districtCode = firstDist?.code ?: "",
                    districtNameBn = firstDist?.nameBn ?: "",
                    upazila = firstDist?.upazilas?.firstOrNull() ?: "",
                  )
                }
                sheetTypeName = AddSheetType.NONE.name
              }
            }
          AddSheetType.DISTRICT ->
            items(districts, key = { it.code }) { d ->
              AddSheetRow("${d.nameBn} (${d.nameEn})", form.districtCode == d.code) {
                viewModel.update {
                  it.copy(
                    districtCode = d.code,
                    districtNameBn = d.nameBn,
                    upazila = d.upazilas.firstOrNull() ?: "",
                  )
                }
                sheetTypeName = AddSheetType.NONE.name
              }
            }
          AddSheetType.UPAZILA ->
            items(upazilas, key = { it }) { u ->
              AddSheetRow(u, form.upazila == u) {
                viewModel.update { it.copy(upazila = u) }
                sheetTypeName = AddSheetType.NONE.name
              }
            }
          AddSheetType.NONE -> {}
        }
      }
    }
  }
}

@Composable
private fun AddSheetRow(label: String, selected: Boolean, onClick: () -> Unit) {
  val dimens = MasjidTheme.dimens
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
    )
    if (selected) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
  }
}

@Composable
private fun StepIdentity(form: AddMosqueFormState, viewModel: AddMosqueViewModel) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Text(stringResource(R.string.add_step2_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

  OutlinedTextField(
    value = form.nameBn,
    onValueChange = { v -> viewModel.update { it.copy(nameBn = v) } },
    label = { Text(stringResource(R.string.field_name_bn_req)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )

  Text(stringResource(R.string.field_type_req), style = MaterialTheme.typography.labelLarge)

  val typeItems: List<Pair<MosqueType, ImageVector>> =
    listOf(
      MosqueType.JAME to Icons.Default.Mosque,
      MosqueType.PANJEGANA to Icons.Default.Villa,
      MosqueType.MADRASA to Icons.Default.School,
      MosqueType.KHANKAH_MAZAR to Icons.Default.AccountBalance,
    )
  Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    typeItems.chunked(2).forEach { pair ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
        pair.forEach { (type, icon) ->
          val selected = form.type == type
          Surface(
            onClick = { viewModel.update { it.copy(type = type) } },
            modifier = Modifier.weight(1f),
            shape = shapes.input,
            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border =
              if (selected) {
                BorderStroke(dimens.stroke, MaterialTheme.colorScheme.primary)
              } else {
                cardBorderStroke()
              },
          ) {
            Column(
              modifier = Modifier.padding(dimens.cardPaddingCompact),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = mosqueTypeLabel(type),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }
    }
  }

  OutlinedTextField(
    value = form.nameEn,
    onValueChange = { v -> viewModel.update { it.copy(nameEn = v) } },
    label = { Text(stringResource(R.string.field_name_en_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.nickname,
    onValueChange = { v -> viewModel.update { it.copy(nickname = v) } },
    label = { Text(stringResource(R.string.field_nickname_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.establishedYear,
    onValueChange = { v ->
      val digits = BanglaNumberFormatter.toEnglishDigits(v).filter(Char::isDigit).take(4)
      viewModel.update { it.copy(establishedYear = digits) }
    },
    label = { Text(stringResource(R.string.field_est_year_opt)) },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = form.history,
    onValueChange = { v -> viewModel.update { it.copy(history = v.take(500)) } },
    label = { Text(stringResource(R.string.field_history_opt)) },
    maxLines = 4,
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
}

@Composable
private fun StepVerificationAndOfficials(form: AddMosqueFormState, viewModel: AddMosqueViewModel) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Text(stringResource(R.string.add_step3_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = shapes.buttonCompact) {
    Text(
      text = stringResource(R.string.field_indicator_required_hint),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
      modifier = Modifier.padding(dimens.spaceLg),
    )
  }

  val ind = form.indicators
  IndicatorCardRow(stringResource(R.string.amal_milad_qiyam), ind.miladQiyam) { c ->
    viewModel.update { it.copy(indicators = ind.copy(miladQiyam = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_salat_salam), ind.salatSalam) { c ->
    viewModel.update { it.copy(indicators = ind.copy(salatSalam = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_eid_miladunnabi), ind.eidEMiladunnabi) { c ->
    viewModel.update { it.copy(indicators = ind.copy(eidEMiladunnabi = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_giyarvi_barvi), ind.giyarviBarvi) { c ->
    viewModel.update { it.copy(indicators = ind.copy(giyarviBarvi = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_khatme_ghausia), ind.khatmeGhausia) { c ->
    viewModel.update { it.copy(indicators = ind.copy(khatmeGhausia = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_weekly_dars), ind.weeklyDarsMahfil) { c ->
    viewModel.update { it.copy(indicators = ind.copy(weeklyDarsMahfil = c)) }
  }
  IndicatorCardRow(stringResource(R.string.amal_imam_lineage), ind.verifiedImamLineage) { c ->
    viewModel.update { it.copy(indicators = ind.copy(verifiedImamLineage = c)) }
  }

  val off = form.officials
  OutlinedTextField(
    value = off.imamInfo,
    onValueChange = { v -> viewModel.update { it.copy(officials = off.copy(imamInfo = v)) } },
    label = { Text(stringResource(R.string.field_imam_name_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = off.khatibInfo,
    onValueChange = { v -> viewModel.update { it.copy(officials = off.copy(khatibInfo = v)) } },
    label = { Text(stringResource(R.string.field_khatib_name_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = off.muazzinInfo,
    onValueChange = { v -> viewModel.update { it.copy(officials = off.copy(muazzinInfo = v)) } },
    label = { Text(stringResource(R.string.field_muazzin_name_opt)) },
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  OutlinedTextField(
    value = off.committeePhone,
    onValueChange = { v -> viewModel.update { it.copy(officials = off.copy(committeePhone = v)) } },
    label = { Text(stringResource(R.string.field_committee_phone_opt)) },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )
  if (off.committeePhone.isNotBlank()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Checkbox(
        checked = off.committeePhoneConsent,
        onCheckedChange = { c ->
          viewModel.update { it.copy(officials = off.copy(committeePhoneConsent = c)) }
        },
      )
      Text(stringResource(R.string.field_phone_consent), style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
private fun IndicatorCardRow(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Surface(
    onClick = { onChanged(!checked) },
    shape = shapes.button,
    color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
    border = if (checked) BorderStroke(dimens.stroke, MaterialTheme.colorScheme.primary) else cardBorderStroke(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier =
        Modifier.padding(
          horizontal = dimens.spaceLg,
          vertical = dimens.spaceLg - dimens.space2xs,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(checked = checked, onCheckedChange = onChanged)
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
      )
    }
  }
}

@Composable
private fun StepJamatAndFacilities(form: AddMosqueFormState, viewModel: AddMosqueViewModel) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Text(stringResource(R.string.add_step4_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

  val j = form.jamatTimes
  Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    OutlinedTextField(
      value = j.fajr,
      onValueChange = { v -> viewModel.update { it.copy(jamatTimes = j.copy(fajr = v)) } },
      label = { Text(stringResource(R.string.prayer_fajr)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
    OutlinedTextField(
      value = j.zuhr,
      onValueChange = { v -> viewModel.update { it.copy(jamatTimes = j.copy(zuhr = v)) } },
      label = { Text(stringResource(R.string.prayer_zuhr)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
  }
  Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    OutlinedTextField(
      value = j.asr,
      onValueChange = { v -> viewModel.update { it.copy(jamatTimes = j.copy(asr = v)) } },
      label = { Text(stringResource(R.string.prayer_asr)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
    OutlinedTextField(
      value = form.maghribOffsetText,
      onValueChange = { v ->
        val digits = BanglaNumberFormatter.toEnglishDigits(v).filter(Char::isDigit).take(3)
        viewModel.update { it.copy(maghribOffsetText = digits) }
      },
      label = { Text("মাগরিব (+মিনিট)") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
  }
  Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
    OutlinedTextField(
      value = j.isha,
      onValueChange = { v -> viewModel.update { it.copy(jamatTimes = j.copy(isha = v)) } },
      label = { Text(stringResource(R.string.prayer_isha)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
    OutlinedTextField(
      value = j.jumahJamat,
      onValueChange = { v -> viewModel.update { it.copy(jamatTimes = j.copy(jumahJamat = v)) } },
      label = { Text(stringResource(R.string.prayer_jumah_jamat)) },
      shape = shapes.button,
      modifier = Modifier.weight(1f),
    )
  }

  Text(stringResource(R.string.detail_facilities_section), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  val f = form.facilities
  Card(
    shape = shapes.cardElevated,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPaddingCompact),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
    ) {
      CompactFacilityRow(stringResource(R.string.fac_women_prayer), f.womenPrayerArea) { s ->
        viewModel.update { it.copy(facilities = f.copy(womenPrayerArea = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_wudu), f.wuduKhana) { s ->
        viewModel.update { it.copy(facilities = f.copy(wuduKhana = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_toilet), f.toilet) { s ->
        viewModel.update { it.copy(facilities = f.copy(toilet = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_ghusl), f.ghuslFacility) { s ->
        viewModel.update { it.copy(facilities = f.copy(ghuslFacility = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_musafir), f.musafirStay) { s ->
        viewModel.update { it.copy(facilities = f.copy(musafirStay = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_parking), f.parking) { s ->
        viewModel.update { it.copy(facilities = f.copy(parking = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_wheelchair), f.wheelchairRamp) { s ->
        viewModel.update { it.copy(facilities = f.copy(wheelchairRamp = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_power_backup), f.powerBackup) { s ->
        viewModel.update { it.copy(facilities = f.copy(powerBackup = s)) }
      }
      CompactFacilityRow(stringResource(R.string.fac_ac), f.ac) { s ->
        viewModel.update { it.copy(facilities = f.copy(ac = s)) }
      }
    }
  }

  OutlinedTextField(
    value = form.capacityText,
    onValueChange = { v ->
      val digits = BanglaNumberFormatter.toEnglishDigits(v).filter(Char::isDigit).take(6)
      viewModel.update { it.copy(capacityText = digits) }
    },
    label = { Text(stringResource(R.string.fac_capacity)) },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    shape = shapes.button,
    modifier = Modifier.fillMaxWidth(),
  )

  Text(stringResource(R.string.detail_institutions_section), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
  val inst = form.institutions
  Card(
    shape = shapes.cardElevated,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPaddingCompact),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceLg - dimens.space2xs),
    ) {
      CompactFacilityRow(stringResource(R.string.inst_maktab), inst.maktab) { s ->
        viewModel.update { it.copy(institutions = inst.copy(maktab = s)) }
      }
      CompactFacilityRow(stringResource(R.string.inst_hifz), inst.hifzKhana) { s ->
        viewModel.update { it.copy(institutions = inst.copy(hifzKhana = s)) }
      }
      CompactFacilityRow(stringResource(R.string.inst_madrasa), inst.attachedMadrasa) { s ->
        viewModel.update { it.copy(institutions = inst.copy(attachedMadrasa = s)) }
      }
      CompactFacilityRow(stringResource(R.string.inst_janaza), inst.janazaGhusl) { s ->
        viewModel.update { it.copy(institutions = inst.copy(janazaGhusl = s)) }
      }
      CompactFacilityRow(stringResource(R.string.inst_library), inst.library) { s ->
        viewModel.update { it.copy(institutions = inst.copy(library = s)) }
      }
      CompactFacilityRow(stringResource(R.string.inst_iftar), inst.ramadanIftar) { s ->
        viewModel.update { it.copy(institutions = inst.copy(ramadanIftar = s)) }
      }
    }
  }
}

@Composable
private fun CompactFacilityRow(
  label: String,
  selected: FacilityState,
  onSelected: (FacilityState) -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.weight(1f),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs)) {
      FacilityState.entries.forEach { state ->
        val isSel = selected == state
        Surface(
          onClick = { onSelected(state) },
          shape = shapes.pill,
          color =
            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = facilityStateLabel(state),
            style = MaterialTheme.typography.labelMedium,
            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
              Modifier.padding(
                horizontal = dimens.chipSmallPadH,
                vertical = dimens.navPillPadV,
              ),
          )
        }
      }
    }
  }
}

@Composable
private fun StepPhotoAndReview(
  form: AddMosqueFormState,
  onSelectBadge: (TrustBadge) -> Unit,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Text(stringResource(R.string.add_step5_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

  Surface(
    onClick = { if (!form.isCompressingPhoto) onPickPhoto() },
    shape = shapes.cardElevated,
    color = MaterialTheme.colorScheme.surface,
    border = cardBorderStroke(),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
      if (form.isCompressingPhoto) {
        CircularProgressIndicator(modifier = Modifier.size(dimens.iconLg), strokeWidth = dimens.stroke)
      } else {
        Icon(
          Icons.Default.PhotoCamera,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(dimens.iconXl),
        )
      }
      Text(
        text = BanglaNumberFormatter.toBangla("গ্যালারি থেকে ছবি বাছুন (≤ ${form.maxPhotoLimitKb} KB)"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      form.compressedPhotoBytes?.let { bytes ->
        form.previewPhotoBitmap?.let { previewBmp ->
          Image(
            bitmap = previewBmp,
            contentDescription = form.nameBn,
            contentScale = ContentScale.Crop,
            modifier =
              Modifier
                .fillMaxWidth()
                .height(dimens.photoPreviewHeight)
                .clip(shapes.button),
          )
        }
        val kb = ((bytes.size + 1023) / 1024).coerceAtLeast(1)
        Text(
          text = BanglaNumberFormatter.toBangla(stringResource(R.string.add_photo_compressed_info, kb)),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
        TextButton(onClick = onRemovePhoto) {
          Text(stringResource(R.string.add_remove_photo_btn))
        }
      } ?: run {
        if (form.originalHadPhoto && !form.photoRemoved) {
          Text(
            text = "মসজিদের বিদ্যমান ছবিটি সংরক্ষিত থাকবে (নতুন ছবি দিলে প্রতিস্থাপিত হবে)।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(onClick = onRemovePhoto) {
            Text(stringResource(R.string.add_remove_photo_btn))
          }
        }
      }
    }
  }

  if (form.isDirectAdminEdit) {
    Card(
      shape = shapes.cardElevated,
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = cardBorderStroke(),
    ) {
      Column(
        modifier = Modifier.padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
      ) {
        Text(
          text = stringResource(R.string.admin_select_badge),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        listOf(
          TrustBadge.FIELD_VERIFIED,
          TrustBadge.COMMUNITY_CONFIRMED,
          TrustBadge.APPROVED,
          TrustBadge.NEEDS_REVERIFICATION,
        ).forEach { badge ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(shapes.chip)
                .clickable { onSelectBadge(badge) },
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(selected = form.selectedTrustBadge == badge, onClick = { onSelectBadge(badge) })
            Text(trustBadgeLabel(badge))
          }
        }
      }
    }
  }

  val indCount =
    listOf(
      form.indicators.miladQiyam,
      form.indicators.salatSalam,
      form.indicators.eidEMiladunnabi,
      form.indicators.giyarviBarvi,
      form.indicators.khatmeGhausia,
      form.indicators.weeklyDarsMahfil,
      form.indicators.verifiedImamLineage,
    ).count { it }

  Card(
    shape = shapes.cardElevated,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPadding),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
    ) {
      Text("মসজিদের নাম: ${form.nameBn}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text("ধরন: ${mosqueTypeLabel(form.type)}", style = MaterialTheme.typography.bodyMedium)
      Text(
        "ঠিকানা: ${form.villageOrArea}, ${form.upazila}, ${form.districtNameBn} (${form.divisionNameBn})",
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text = BanglaNumberFormatter.toBangla("পিন: ${"%.5f".format(form.lat)}, ${"%.5f".format(form.lng)}"),
        style = MaterialTheme.typography.bodyMedium,
      )
      Text(
        text = BanglaNumberFormatter.toBangla("যাচাইকৃত সুন্নি আমল সূচক: ${indCount}টি নির্বাচিত"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun MapPinPickerDialog(
  initialLat: Double,
  initialLng: Double,
  hasInitialUserCoords: Boolean,
  onRequestMyLocation: suspend () -> DeviceLocation?,
  onDismiss: () -> Unit,
  onConfirm: (Double, Double) -> Unit,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val scope = rememberCoroutineScope()
  var liveUserLoc by remember { mutableStateOf<DeviceLocation?>(null) }
  var isLocating by remember { mutableStateOf(false) }

  val userLocGeoJson =
    remember(liveUserLoc) {
      val loc = liveUserLoc
      val features =
        if (loc != null) {
          buildJsonArray {
            add(
              buildJsonObject {
                put("type", JsonPrimitive("Feature"))
                put(
                  "geometry",
                  buildJsonObject {
                    put("type", JsonPrimitive("Point"))
                    put("coordinates", JsonArray(listOf(JsonPrimitive(loc.lng), JsonPrimitive(loc.lat))))
                  },
                )
                put("properties", buildJsonObject { })
              },
            )
          }
        } else {
          buildJsonArray { }
        }
      buildJsonObject {
        put("type", JsonPrimitive("FeatureCollection"))
        put("features", features)
      }.toString()
    }

  val userHaloColor = colors.userLocationHalo
  val userFillColor = colors.userLocationFill
  val userStrokeColor = colors.userLocationStroke
  val userHaloRadius = dimens.userLocHaloRadius
  val userDotRadius = dimens.userLocDotRadius
  val strokeWidth = dimens.stroke

  val mapState =
    rememberMapState(
      baseStyle = BaseStyle.Uri(MAP_LIBRE_STYLE_URL),
      initialCameraPosition =
        CameraPosition(
          center = Position(latitude = initialLat, longitude = initialLng),
          zoom = if (hasInitialUserCoords) 16.5 else 13.5,
        ),
    ) {
      val userSource =
        rememberGeoJsonSource(
          data = GeoJsonData.JsonString(userLocGeoJson),
        )
      CircleLayer(
        id = "picker-user-halo",
        source = userSource,
        color = const(userHaloColor),
        radius = const(userHaloRadius),
      )
      CircleLayer(
        id = "picker-user-dot",
        source = userSource,
        color = const(userFillColor),
        radius = const(userDotRadius),
        strokeColor = const(userStrokeColor),
        strokeWidth = const(strokeWidth),
      )
    }

  val permLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { perms ->
      val granted =
        perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        scope.launch {
          isLocating = true
          val loc = onRequestMyLocation()
          isLocating = false
          if (loc != null) {
            liveUserLoc = loc
            mapState.animateCamera(
              CameraUpdate(
                center = Position(latitude = loc.lat, longitude = loc.lng),
                zoom = 17.5,
              ),
            )
          }
        }
      }
    }

  LaunchedEffect(Unit) {
    isLocating = true
    val loc = onRequestMyLocation()
    isLocating = false
    if (loc != null) {
      liveUserLoc = loc
      if (!hasInitialUserCoords) {
        mapState.animateCamera(
          CameraUpdate(
            center = Position(latitude = loc.lat, longitude = loc.lng),
            zoom = 17.0,
          ),
        )
      }
    }
  }

  val pickerInteractions =
    remember(scope, mapState) {
      MapInteractions(MapInteractions.Standard) {
        callbacks {
          click {
            onUnhandled { event ->
              val pos = event.position ?: return@onUnhandled ClickResult.Pass
              scope.launch {
                val currentZoom = mapState.cameraPosition.zoom
                mapState.animateCamera(
                  CameraUpdate(
                    center = pos,
                    zoom = maxOf(currentZoom, 17.0),
                  ),
                )
              }
              ClickResult.Consume
            }
          }
        }
      }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = shapes.cardLarge,
      color = MaterialTheme.colorScheme.surface,
      border = cardBorderStroke(),
      shadowElevation = dimens.elevationHigh,
      modifier = Modifier.fillMaxWidth(0.95f),
    ) {
      Column(
        modifier = Modifier.padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.add_pick_on_map),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "ম্যাপে ট্যাপ বা ড্র্যাগ করে নিখুঁত স্থানের ওপর লক্ষ্য রাখুন",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.btn_cancel))
          }
        }

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(dimens.dialogMapFullHeight)
              .clip(shapes.card)
              .border(dimens.hairline, colors.cardBorder, shapes.card),
        ) {
          MaplibreMap(
            state = mapState,
            interactions = pickerInteractions,
            modifier = Modifier.fillMaxSize(),
          )

          // Zero-parallax precision target: crosshair dot sits strictly at geometric center,
          // while pin tip points directly into the dot.
          Box(
            modifier =
              Modifier
                .align(Alignment.Center)
                .size(dimens.targetCrosshairSize)
                .clip(shapes.circle)
                .background(colors.pickedPinFill.copy(alpha = 0.25f))
                .border(dimens.stroke, colors.pickedPinFill, shapes.circle),
          )
          Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = colors.pickedPinFill,
            modifier =
              Modifier
                .align(Alignment.Center)
                .offset(y = -dimens.iconXl / 2)
                .size(dimens.iconXl),
          )

          Surface(
            color = colors.glassSurface,
            shape = shapes.chip,
            border = BorderStroke(dimens.hairline, colors.glassBorder),
            modifier = Modifier.align(Alignment.TopCenter).padding(dimens.spaceMd),
          ) {
            val pos = mapState.cameraPosition.center
            val accSuffix =
              liveUserLoc?.accuracyMeters?.takeIf { it > 0f }?.let { " • GPS ±${it.roundToInt()} মি." }.orEmpty()
            Text(
              text = BanglaNumberFormatter.toBangla("${"%.5f".format(pos.latitude)}, ${"%.5f".format(pos.longitude)}$accSuffix"),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = dimens.chipPadH, vertical = dimens.chipSmallPadV),
            )
          }

          SmallFloatingActionButton(
            onClick = {
              scope.launch {
                isLocating = true
                val loc = onRequestMyLocation()
                isLocating = false
                if (loc != null) {
                  liveUserLoc = loc
                  mapState.animateCamera(
                    CameraUpdate(
                      center = Position(latitude = loc.lat, longitude = loc.lng),
                      zoom = 17.5,
                    ),
                  )
                } else {
                  permLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_FINE_LOCATION,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                  )
                }
              }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = colors.userLocationFill,
            shape = shapes.circle,
            modifier = Modifier.align(Alignment.BottomEnd).padding(dimens.spaceMd),
          ) {
            if (isLocating) {
              CircularProgressIndicator(
                modifier = Modifier.size(dimens.iconSm),
                strokeWidth = dimens.stroke,
                color = colors.userLocationFill,
              )
            } else {
              Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.map_my_location))
            }
          }
        }

        VisualPrimaryActionButton(
          label = "এই পয়েন্ট নিশ্চিত করুন",
          subtitle = "সঠিক ম্যাপ স্থানাঙ্ক মসজিদের জন্য সেভ হবে",
          icon = Icons.Default.PinDrop,
          tone = VisualButtonTone.EMERALD,
          onClick = {
            val target = mapState.cameraPosition.center
            onConfirm(target.latitude, target.longitude)
          },
        )
      }
    }
  }
}
