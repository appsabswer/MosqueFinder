package com.abswer.mosquefinder.ui.map

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.EmeraldHeroGradient
import com.abswer.mosquefinder.ui.components.GlassChipSurface
import com.abswer.mosquefinder.ui.components.MAP_LIBRE_STYLE_URL
import com.abswer.mosquefinder.ui.components.MosqueEmblemCanvas
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.TrustBadgePill
import com.abswer.mosquefinder.ui.components.VisualEmeraldCompactCta
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.openGoogleMapsDirections
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.has
import org.maplibre.compose.expressions.dsl.not
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen(
  viewModel: MapViewModel,
  onOpenMosqueDetail: (String) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val mosques by viewModel.filteredMosques.collectAsStateWithLifecycle()
  val geoJsonString = remember(mosques) { buildMosquesGeoJson(mosques) }
  val userLocGeoJson =
    remember(filterState.userLat, filterState.userLng) {
      buildSinglePointGeoJson(filterState.userLat, filterState.userLng)
    }
  val pickedPointGeoJson =
    remember(filterState.pickedLat, filterState.pickedLng) {
      buildSinglePointGeoJson(filterState.pickedLat, filterState.pickedLng)
    }
  var centeredOnce by rememberSaveable { mutableStateOf(false) }

  val clusterFill = colors.mapClusterFill
  val clusterStroke = colors.mapClusterStroke
  val labelTextColor = colors.mapLabelText
  val pinFill = colors.mapPinFill
  val pinStroke = colors.mapPinStroke
  val clusterCircleRadius = dimens.mapClusterRadius
  val pinRadius = dimens.mapPinRadius
  val strokeWidth = dimens.stroke
  val labelTextSize = dimens.mapLabelTextSize
  val userHaloColor = colors.userLocationHalo
  val userFillColor = colors.userLocationFill
  val userStrokeColor = colors.userLocationStroke
  val pickedPinColor = colors.pickedPinFill
  val userHaloRadius = dimens.userLocHaloRadius
  val userDotRadius = dimens.userLocDotRadius

  val mapState =
    rememberMapState(
      baseStyle = BaseStyle.Uri(MAP_LIBRE_STYLE_URL),
      initialCameraPosition =
        CameraPosition(
          center = Position(latitude = filterState.initialLat, longitude = filterState.initialLng),
          zoom = if (filterState.userLat != null) 15.0 else 12.0,
        ),
    ) {
      val source =
        rememberGeoJsonSource(
          data = GeoJsonData.JsonString(geoJsonString),
        ) {
          cluster = true
          clusterRadius = 50
          clusterMaxZoom = 14
        }

      val userLocSource =
        rememberGeoJsonSource(
          data = GeoJsonData.JsonString(userLocGeoJson),
        )

      val pickedPointSource =
        rememberGeoJsonSource(
          data = GeoJsonData.JsonString(pickedPointGeoJson),
        )

      CircleLayer(
        id = "mosques-clusters",
        source = source,
        filter = feature.has("point_count"),
        color = const(clusterFill),
        radius = const(clusterCircleRadius),
        strokeColor = const(clusterStroke),
        strokeWidth = const(strokeWidth),
      )

      SymbolLayer(
        id = "mosques-cluster-count",
        source = source,
        filter = feature.has("point_count"),
        textField = feature.get("point_count_abbreviated").cast(),
        textColor = const(labelTextColor),
        textSize = const(labelTextSize),
      )

      CircleLayer(
        id = "mosques-points",
        source = source,
        filter = !feature.has("point_count"),
        color = const(pinFill),
        radius = const(pinRadius),
        strokeColor = const(pinStroke),
        strokeWidth = const(strokeWidth),
        onClick = { features ->
          val clickedId =
            features.firstOrNull()?.properties?.get("id")?.toString()?.trim('"')
          if (!clickedId.isNullOrBlank()) {
            viewModel.selectMosqueById(clickedId)
            ClickResult.Consume
          } else {
            ClickResult.Pass
          }
        },
      )

      CircleLayer(
        id = "user-location-halo",
        source = userLocSource,
        color = const(userHaloColor),
        radius = const(userHaloRadius),
      )

      CircleLayer(
        id = "user-location-dot",
        source = userLocSource,
        color = const(userFillColor),
        radius = const(userDotRadius),
        strokeColor = const(userStrokeColor),
        strokeWidth = const(strokeWidth),
      )

      CircleLayer(
        id = "picked-point-halo",
        source = pickedPointSource,
        color = const(pickedPinColor.copy(alpha = 0.25f)),
        radius = const(userHaloRadius),
      )

      CircleLayer(
        id = "picked-point-dot",
        source = pickedPointSource,
        color = const(pickedPinColor),
        radius = const(pinRadius),
        strokeColor = const(userStrokeColor),
        strokeWidth = const(strokeWidth),
      )
    }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { perms ->
      val granted =
        perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        scope.launch {
          val loc = viewModel.fetchCurrentDeviceLocation() ?: return@launch
          mapState.animateCamera(
            CameraUpdate(
              center = Position(latitude = loc.lat, longitude = loc.lng),
              zoom = 16.5,
            ),
          )
        }
      }
    }

  LaunchedEffect(filterState.hasResolvedInitialCenter, filterState.initialLat, filterState.initialLng) {
    if (filterState.hasResolvedInitialCenter && !centeredOnce) {
      centeredOnce = true
      val hasUserLock = filterState.userLat != null
      mapState.animateCamera(
        CameraUpdate(
          center = Position(latitude = filterState.initialLat, longitude = filterState.initialLng),
          zoom = if (hasUserLock) 15.5 else 12.5,
        ),
      )
    }
  }

  val hasBottomCard = filterState.selectedMosque != null || filterState.pickedLat != null
  val fabBottomPadding by animateDpAsState(
    targetValue =
      if (hasBottomCard) {
        dimens.mapBottomCardOffset
      } else {
        dimens.mapBottomFabOffset
      },
    animationSpec = motion.dpSpringBouncy(),
    label = "map_fab_offset",
  )

  val activeChip =
    remember(filterState.statusMessage) {
      filterState.statusMessage?.let {
        AnimatedStatusChipData(BanglaNumberFormatter.toBangla(it), StatusChipTone.INFO)
      }
    }

  val mapInteractions =
    remember(scope, mapState) {
      MapInteractions(MapInteractions.Standard) {
        callbacks {
          click {
            onUnhandled { event ->
              val pos = event.position ?: return@onUnhandled ClickResult.Pass
              viewModel.onMapTappedPoint(pos.latitude, pos.longitude)
              ClickResult.Consume
            }
          }
          longClick {
            onEvent { event ->
              val pos = event.position ?: return@onEvent ClickResult.Pass
              viewModel.onMapTappedPoint(pos.latitude, pos.longitude)
              ClickResult.Consume
            }
          }
        }
      }
    }

  Box(modifier = Modifier.fillMaxSize()) {
    MaplibreMap(
      state = mapState,
      interactions = mapInteractions,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              listOf(
                colors.statusScrimStart,
                colors.statusScrimMid,
                colors.transparent,
              ),
            ),
          )
          .statusBarsPadding()
          .height(dimens.statusBarScrimHeight),
    )

    Column(
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(top = dimens.spaceMd),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = dimens.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        item {
          MapFilterChip(
            selected = filterState.onlyWomenPrayer,
            label = stringResource(R.string.map_filter_women),
            onClick = viewModel::toggleWomenPrayer,
          )
        }
        item {
          MapFilterChip(
            selected = filterState.onlyParking,
            label = stringResource(R.string.map_filter_parking),
            onClick = viewModel::toggleParking,
          )
        }
        item {
          MapFilterChip(
            selected = filterState.onlyMusafir,
            label = stringResource(R.string.map_filter_musafir),
            onClick = viewModel::toggleMusafir,
          )
        }
        item {
          MapFilterChip(
            selected = filterState.onlyFieldVerified,
            label = stringResource(R.string.map_filter_verified),
            onClick = viewModel::toggleFieldVerified,
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = {
            if (!filterState.isSyncingArea) {
              val pos = mapState.cameraPosition.center
              viewModel.searchAreaAt(pos.latitude, pos.longitude)
            }
          },
          color = colors.ctaGoldStart,
          contentColor = colors.onCtaGold,
          shape = shapes.pill,
          border = BorderStroke(dimens.hairline, colors.ctaGoldRim),
          shadowElevation = dimens.elevationFloating,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = dimens.chipPadH, vertical = dimens.chipPadV + dimens.spaceXs),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (filterState.isSyncingArea) {
              CircularProgressIndicator(
                modifier = Modifier.size(dimens.iconSm),
                strokeWidth = dimens.stroke,
                color = colors.onCtaGold,
              )
            } else {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(dimens.iconMd),
              )
            }
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Text(
              text = stringResource(R.string.map_search_this_area),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }

      if (filterState.userLat != null) {
        val accMeters = filterState.userAccuracyMeters
        val label =
          when {
            filterState.hasCustomAnchor -> "পিক করা পয়েন্ট সক্রিয় • GPS-এ ফিরতে রিসেট করুন"
            accMeters != null && accMeters > 0f ->
              "আপনার অবস্থান (±${accMeters.roundToInt()} মি.) • ম্যাপে ট্যাপ করে পয়েন্ট নিন"
            else -> "ম্যাপে যেকোনো স্থানে ট্যাপ করে সঠিক পয়েন্ট বাছতে পারেন"
          }
        GlassChipSurface(
          onClick = if (filterState.hasCustomAnchor) viewModel::resetToLiveGpsAndLocate else null,
          contentPadding = PaddingValues(horizontal = dimens.chipPadH, vertical = dimens.chipSmallPadV),
        ) {
          if (filterState.hasCustomAnchor) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = null,
              tint = colors.userLocationFill,
              modifier = Modifier.size(dimens.iconXs),
            )
            Spacer(modifier = Modifier.width(dimens.spaceXs))
          }
          Text(
            text = BanglaNumberFormatter.toBangla(label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (filterState.hasResolvedInitialCenter && mosques.isEmpty() && !filterState.isSyncingArea) {
        GlassChipSurface(
          contentPadding = PaddingValues(horizontal = dimens.chipPadH, vertical = dimens.chipSmallPadV),
        ) {
          Text(
            text = "ম্যাপে মসজিদ দেখতে উপরের \"এই এলাকায় খুঁজুন\" বাটনে ট্যাপ করুন",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    SmallFloatingActionButton(
      onClick = {
        if (!filterState.hasLocationPermission) {
          permissionLauncher.launch(
            arrayOf(
              Manifest.permission.ACCESS_FINE_LOCATION,
              Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
          )
        } else {
          scope.launch {
            val loc = viewModel.fetchCurrentDeviceLocation() ?: return@launch
            mapState.animateCamera(
              CameraUpdate(
                center = Position(latitude = loc.lat, longitude = loc.lng),
                zoom = 16.5,
              ),
            )
          }
        }
      },
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = colors.userLocationFill,
      shape = shapes.circle,
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(end = dimens.screenPadding, bottom = fabBottomPadding),
    ) {
      if (filterState.isLocatingUser) {
        CircularProgressIndicator(
          modifier = Modifier.size(dimens.iconMd),
          strokeWidth = dimens.stroke,
          color = colors.userLocationFill,
        )
      } else {
        Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.map_my_location))
      }
    }

    AnimatedVisibility(
      visible = filterState.selectedMosque != null,
      enter = motion.sheetCardEnter(),
      exit = motion.sheetCardExit(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      filterState.selectedMosque?.let { mosque ->
        Card(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = dimens.screenPadding, vertical = dimens.spaceXl),
          shape = shapes.cardLarge,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = cardBorderStroke(),
          elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationHigh),
        ) {
          Column(
            modifier = Modifier.padding(dimens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier
                    .size(dimens.navCenterOrb)
                    .clip(shapes.buttonCompact)
                    .background(EmeraldHeroGradient()),
                contentAlignment = Alignment.Center,
              ) {
                MosqueEmblemCanvas(modifier = Modifier.size(dimens.emblemSm))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = mosque.nameBn,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                if (mosque.nextJamatPreview.isNotBlank()) {
                  Text(
                    text = BanglaNumberFormatter.toBangla(mosque.nextJamatPreview),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
              IconButton(onClick = { viewModel.selectMosqueById(null) }) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.btn_close))
              }
            }

            TrustBadgePill(badge = mosque.trustBadge)

            Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
              Surface(
                onClick = { openGoogleMapsDirections(context, mosque.lat, mosque.lng) },
                shape = shapes.buttonCompact,
                color = colors.ctaSurfaceStart,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(dimens.hairline, colors.ctaSurfaceRim),
                shadowElevation = dimens.elevationLow,
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  modifier =
                    Modifier.padding(
                      horizontal = dimens.cardPaddingCompact,
                      vertical = dimens.spaceMd,
                    ),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = Icons.Default.Directions,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimens.iconSm),
                  )
                  Spacer(modifier = Modifier.width(dimens.spaceSm))
                  Text(
                    text = stringResource(R.string.btn_directions),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
              VisualEmeraldCompactCta(
                label = stringResource(R.string.map_view_details),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = { onOpenMosqueDetail(mosque.id) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = filterState.selectedMosque == null && filterState.pickedLat != null && filterState.pickedLng != null,
      enter = motion.sheetCardEnter(),
      exit = motion.sheetCardExit(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      val lat = filterState.pickedLat ?: 0.0
      val lng = filterState.pickedLng ?: 0.0
      Card(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.screenPadding, vertical = dimens.spaceXl),
        shape = shapes.cardLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = cardBorderStroke(),
        elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationHigh),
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
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Default.PinDrop,
                contentDescription = null,
                tint = colors.pickedPinFill,
                modifier = Modifier.size(dimens.iconMd),
              )
              Column {
                Text(
                  text = "নির্বাচিত ম্যাপ পয়েন্ট",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = BanglaNumberFormatter.toBangla("${"%.5f".format(lat)}, ${"%.5f".format(lng)}"),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            IconButton(onClick = viewModel::clearPickedPoint) {
              Icon(Icons.Default.Close, contentDescription = stringResource(R.string.btn_close))
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
            Surface(
              onClick = { viewModel.searchAreaAt(lat, lng) },
              shape = shapes.buttonCompact,
              color = colors.ctaSurfaceStart,
              contentColor = MaterialTheme.colorScheme.onSurface,
              border = BorderStroke(dimens.hairline, colors.ctaSurfaceRim),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = dimens.spaceMd, vertical = dimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(dimens.iconSm),
                )
                Spacer(modifier = Modifier.width(dimens.spaceXs))
                Text(
                  text = "এলাকা খুঁজুন",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }
            VisualEmeraldCompactCta(
              label = "আমার লোকেশন সেট",
              icon = Icons.Default.MyLocation,
              onClick = viewModel::usePickedPointAsMyLocation,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    AnimatedStatusChipOverlay(
      chip = activeChip,
      onDismiss = viewModel::clearStatusMessage,
      modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
    )
  }
}

@Composable
private fun MapFilterChip(
  selected: Boolean,
  label: String,
  onClick: () -> Unit,
) {
  val dimens = MasjidTheme.dimens
  FilterChip(
    selected = selected,
    onClick = onClick,
    shape = MasjidTheme.shapes.pill,
    label = {
      Text(
        text = label,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 1,
        softWrap = false,
      )
    },
    colors =
      FilterChipDefaults.filterChipColors(
        containerColor = MasjidTheme.colors.glassSurface,
        selectedContainerColor = MasjidTheme.colors.ctaGoldStart,
        selectedLabelColor = MasjidTheme.colors.onCtaGold,
      ),
    border =
      FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
      ),
    elevation = FilterChipDefaults.filterChipElevation(elevation = dimens.elevationRaised),
  )
}

private fun buildSinglePointGeoJson(lat: Double?, lng: Double?): String {
  val features =
    if (lat != null && lng != null) {
      buildJsonArray {
        add(
          buildJsonObject {
            put("type", JsonPrimitive("Feature"))
            put(
              "geometry",
              buildJsonObject {
                put("type", JsonPrimitive("Point"))
                put("coordinates", JsonArray(listOf(JsonPrimitive(lng), JsonPrimitive(lat))))
              },
            )
            put("properties", buildJsonObject { })
          },
        )
      }
    } else {
      buildJsonArray { }
    }
  return buildJsonObject {
    put("type", JsonPrimitive("FeatureCollection"))
    put("features", features)
  }.toString()
}

private fun buildMosquesGeoJson(mosques: List<MosqueSummary>): String {
  val features = buildJsonArray {
    for (m in mosques) {
      add(
        buildJsonObject {
          put("type", JsonPrimitive("Feature"))
          put(
            "geometry",
            buildJsonObject {
              put("type", JsonPrimitive("Point"))
              put("coordinates", JsonArray(listOf(JsonPrimitive(m.lng), JsonPrimitive(m.lat))))
            },
          )
          put(
            "properties",
            buildJsonObject {
              put("id", JsonPrimitive(m.id))
              put("nameBn", JsonPrimitive(m.nameBn))
              put("trustBadge", JsonPrimitive(m.trustBadge.wireValue))
            },
          )
        },
      )
    }
  }
  val root: JsonObject = buildJsonObject {
    put("type", JsonPrimitive("FeatureCollection"))
    put("features", features)
  }
  return root.toString()
}
