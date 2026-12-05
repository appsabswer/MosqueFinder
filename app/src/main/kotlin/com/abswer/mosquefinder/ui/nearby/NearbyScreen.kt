package com.abswer.mosquefinder.ui.nearby

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.ui.components.AnimatedEmptyStateView
import com.abswer.mosquefinder.ui.components.AnimatedNumericText
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.BottomMihrabWatermark
import com.abswer.mosquefinder.ui.components.ContributionStreakCard
import com.abswer.mosquefinder.ui.components.EmptyIllustrationKind
import com.abswer.mosquefinder.ui.components.GlassChipSurface
import com.abswer.mosquefinder.ui.components.HeroAmbientGlowOverlay
import com.abswer.mosquefinder.ui.components.HeroMosqueSkylineOverlay
import com.abswer.mosquefinder.ui.components.IslamicArchFlourishDivider
import com.abswer.mosquefinder.ui.components.IslamicGeometricOverlay
import com.abswer.mosquefinder.ui.components.MosqueEmblemCanvas
import com.abswer.mosquefinder.ui.components.MosqueSummaryCard
import com.abswer.mosquefinder.ui.components.RadialFabAction
import com.abswer.mosquefinder.ui.components.RadialQuickActionsFab
import com.abswer.mosquefinder.ui.components.ShimmerMosqueList
import com.abswer.mosquefinder.ui.components.SmartSearchTriggerBar
import com.abswer.mosquefinder.ui.components.StaggeredAnimatedItem
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.VisualButtonTone
import com.abswer.mosquefinder.ui.components.VisualPrimaryActionButton
import com.abswer.mosquefinder.ui.components.VisualQuickTile
import com.abswer.mosquefinder.ui.components.VisualTonalActionButton
import com.abswer.mosquefinder.ui.components.VisualTonalTone
import com.abswer.mosquefinder.ui.components.animatedAuroraBackground
import com.abswer.mosquefinder.ui.components.localTimeGreetingBn
import com.abswer.mosquefinder.ui.components.openGoogleMapsDirections
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyScreen(
  viewModel: NearbyViewModel,
  onOpenMosqueDetail: (String) -> Unit,
  onOpenBrowseSearch: () -> Unit,
  onOpenAddMosque: () -> Unit,
  onOpenMap: () -> Unit,
  onOpenFavorites: () -> Unit,
  onOpenProfile: () -> Unit,
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val mosques by viewModel.mosques.collectAsStateWithLifecycle()
  val syncedCount by viewModel.syncedCountForDistrict.collectAsStateWithLifecycle()
  val explorerStats by viewModel.explorerStats.collectAsStateWithLifecycle()
  var showDistrictSheet by rememberSaveable { mutableStateOf(false) }

  val listState = rememberLazyListState()
  val gpsLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { perms ->
      val granted =
        perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      if (granted) {
        viewModel.refreshLocationAndSync(forceCatalogCheck = true, clearCustomAnchor = true)
      }
    }
  val isHeaderCollapsed by remember {
    derivedStateOf {
      listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 72
    }
  }
  val pullRefreshState = rememberPullToRefreshState()

  val currentDistrict =
    remember(uiState.selectedDistrictCode) {
      viewModel.allDistricts.firstOrNull { it.code == uiState.selectedDistrictCode }
    }

  val statusChip: AnimatedStatusChipData? =
    remember(uiState.syncError, uiState.statusMessage) {
      when {
        uiState.syncError != null ->
          AnimatedStatusChipData(
            message = uiState.syncError.orEmpty(),
            tone = StatusChipTone.ERROR,
          )
        uiState.statusMessage != null ->
          AnimatedStatusChipData(
            message = BanglaNumberFormatter.toBangla(uiState.statusMessage.orEmpty()),
            tone = StatusChipTone.SUCCESS,
          )
        else -> null
      }
    }

  val smartHints =
    remember {
      listOf(
        "জামে মসজিদ বা মহল্লার নাম লিখুন…",
        "মহিলাদের নামাজের স্থান খুঁজুন…",
        "কাছাকাছি মাদরাসা ও খানকাহ খুঁজুন…",
        "জুমার জামাতের সময় দেখুন…",
      )
    }

  Scaffold { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(bottom = innerPadding.calculateBottomPadding()),
    ) {
      BottomMihrabWatermark(modifier = Modifier.align(Alignment.BottomCenter))

      Column(modifier = Modifier.fillMaxSize()) {
        // Collapsible Sanctuary Hero Header with mosque skyline, crescent & straddling search pill
        val heroShape = if (isHeaderCollapsed) shapes.heroCompactBottom else shapes.heroArchBottom
        Box(modifier = Modifier.fillMaxWidth()) {
          Box(
            modifier =
              Modifier
                .matchParentSize()
                .padding(bottom = if (isHeaderCollapsed) dimens.none else dimens.searchStraddleHalf)
                .clip(heroShape)
                .animatedAuroraBackground(),
          ) {
            IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
            if (!isHeaderCollapsed) {
              HeroMosqueSkylineOverlay(modifier = Modifier.matchParentSize())
            }
            HeroAmbientGlowOverlay(modifier = Modifier.matchParentSize())
          }

          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                  start = dimens.screenPadding,
                  end = dimens.screenPadding,
                  top = dimens.spaceMd,
                  bottom = if (isHeaderCollapsed) dimens.spaceLg else dimens.space2xs,
                ),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            AnimatedVisibility(
              visible = !isHeaderCollapsed,
              enter = fadeIn(motion.tweenFast()) + expandVertically(),
              exit = fadeOut(motion.tweenFast()) + shrinkVertically(),
            ) {
              Text(
                text = localTimeGreetingBn(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onHeroMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = dimens.spaceSm)) {
                Text(
                  text = stringResource(R.string.nearby_title),
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onHero,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                AnimatedVisibility(
                  visible = !isHeaderCollapsed,
                  enter = fadeIn(motion.tweenFast()) + expandVertically(),
                  exit = fadeOut(motion.tweenFast()) + shrinkVertically(),
                ) {
                  val accMeters = uiState.userAccuracyMeters
                  val locText =
                    when {
                      uiState.isCustomAnchor ->
                        "পিক করা ম্যাপ পয়েন্ট সক্রিয় • GPS-এ ফিরতে ট্যাপ"
                      uiState.userLat != null && accMeters != null && accMeters > 0f ->
                        "${stringResource(R.string.nearby_synced_count, syncedCount)} • GPS ±${accMeters.roundToInt()} মি."
                      uiState.hasLocationPermission ->
                        stringResource(R.string.nearby_synced_count, syncedCount)
                      else ->
                        "${stringResource(R.string.nearby_synced_count, syncedCount)} • GPS দিন"
                    }
                  Text(
                    text = BanglaNumberFormatter.toBangla(locText),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onHeroMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                      Modifier
                        .clickable {
                          if (uiState.hasLocationPermission) {
                            viewModel.refreshLocationAndSync(
                              forceCatalogCheck = true,
                              clearCustomAnchor = uiState.isCustomAnchor,
                            )
                          } else {
                            gpsLauncher.launch(
                              arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                              ),
                            )
                          }
                        }
                        .padding(vertical = dimens.spaceXs),
                  )
                }
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                GlassChipSurface(
                  onClick = { showDistrictSheet = true },
                  containerColor = colors.onHeroSurface,
                  contentColor = colors.onHero,
                  borderColor = colors.onHeroBorder,
                  contentPadding =
                    PaddingValues(
                      horizontal = dimens.chipPadH,
                      vertical = dimens.chipPadV,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colors.goldAccent,
                    modifier = Modifier.size(dimens.iconXs),
                  )
                  Spacer(modifier = Modifier.width(dimens.spaceXs))
                  Text(
                    text = currentDistrict?.nameBn ?: uiState.selectedDistrictCode,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onHero,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = colors.onHero,
                    modifier = Modifier.size(dimens.iconMd),
                  )
                }

                IconButton(
                  onClick = { viewModel.refreshLocationAndSync(forceCatalogCheck = true) },
                  modifier = Modifier.size(dimens.minTouchTarget),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(dimens.buttonHeightSmall)
                        .clip(shapes.circle)
                        .background(colors.onHeroSurface),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Refresh,
                      contentDescription = stringResource(R.string.btn_refresh),
                      tint = colors.onHero,
                      modifier = Modifier.size(dimens.iconMd),
                    )
                  }
                }
              }
            }

            AnimatedVisibility(
              visible = !isHeaderCollapsed,
              enter = fadeIn(motion.tweenFast()) + expandVertically(),
              exit = fadeOut(motion.tweenFast()) + shrinkVertically(),
            ) {
              SmartSearchTriggerBar(
                animatedPlaceholders = smartHints,
                onClick = onOpenBrowseSearch,
              )
            }
          }
        }

        // Radius Chips Row (emerald active pill with location pin + raised ivory pills)
        LazyRow(
          contentPadding =
            PaddingValues(horizontal = dimens.screenPadding, vertical = dimens.spaceMd),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
          items(viewModel.radiusOptionsKm, key = { it }) { km ->
            val selected = uiState.selectedRadiusKm == km
            val chipShape = shapes.pill
            val chipModifier =
              Modifier
                .shadow(
                  elevation = if (selected) dimens.elevationCard else dimens.elevationLow,
                  shape = chipShape,
                  clip = false,
                )
                .clip(chipShape)
                .background(
                  if (selected) {
                    Brush.horizontalGradient(listOf(colors.ctaEmeraldStart, colors.ctaEmeraldEnd))
                  } else {
                    Brush.horizontalGradient(
                      listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface),
                    )
                  },
                )
                .clickable { viewModel.selectRadius(km) }

            Surface(
              color = colors.transparent,
              shape = chipShape,
              border =
                BorderStroke(
                  dimens.hairline,
                  if (selected) colors.ctaEmeraldRim else colors.cardBorder,
                ),
              modifier = chipModifier,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceXs),
                modifier =
                  Modifier.padding(
                    horizontal = dimens.chipPadH,
                    vertical = dimens.chipPadV + dimens.space2xs,
                  ),
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colors.onCtaEmerald,
                    modifier = Modifier.size(dimens.iconXs),
                  )
                }
                Text(
                  text = BanglaNumberFormatter.toBangla(stringResource(R.string.nearby_radius_km, km)),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) colors.onCtaEmerald else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  softWrap = false,
                )
              }
            }
          }
        }

        PullToRefreshBox(
          isRefreshing = uiState.isSyncing,
          onRefresh = { viewModel.refreshLocationAndSync(forceCatalogCheck = true) },
          state = pullRefreshState,
          indicator = {
            PullToRefreshDefaults.Indicator(
              state = pullRefreshState,
              isRefreshing = uiState.isSyncing,
              containerColor = MaterialTheme.colorScheme.surface,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.align(Alignment.TopCenter),
            )
          },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          when {
            uiState.isSyncing && mosques.isEmpty() -> {
              Box(
                modifier = Modifier.fillMaxSize().padding(horizontal = dimens.screenPadding),
              ) {
                ShimmerMosqueList(count = 3)
              }
            }
            mosques.isEmpty() -> {
              LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                  PaddingValues(
                    horizontal = dimens.screenPadding,
                    vertical = dimens.spaceMd,
                  ),
                verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
              ) {
                item(key = "quick_actions") {
                  NearbyQuickActionsRow(
                    onOpenMap = onOpenMap,
                    onOpenBrowseSearch = onOpenBrowseSearch,
                    onOpenFavorites = onOpenFavorites,
                    onOpenAddMosque = onOpenAddMosque,
                  )
                }
                item(key = "streak") {
                  ContributionStreakCard(
                    syncedDistrictCount = explorerStats.syncedDistricts,
                    approvedContributions = explorerStats.favoriteCount,
                    totalContributions = explorerStats.savedMosques,
                    onClick = onOpenProfile,
                  )
                }
                item(key = "empty") {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = dimens.spaceLg),
                    verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                  ) {
                    AnimatedEmptyStateView(
                      kind = EmptyIllustrationKind.MOSQUE_NEARBY,
                      message =
                        if (syncedCount == 0) {
                          "${currentDistrict?.nameBn ?: ""} জেলায় এখনো কোনো মসজিদ প্রকাশ হয়নি"
                        } else {
                          stringResource(R.string.nearby_empty_hint)
                        },
                      subtitle =
                        if (syncedCount == 0) {
                          stringResource(R.string.nearby_no_district_pack)
                        } else {
                          stringResource(R.string.nearby_empty_sub)
                        },
                      modifier = Modifier.fillMaxWidth(),
                    )
                    IslamicArchFlourishDivider()
                    Column(
                      modifier = Modifier.fillMaxWidth(),
                      verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                    ) {
                      if (syncedCount > 0 && uiState.selectedRadiusKm < 25) {
                        VisualTonalActionButton(
                          label = BanglaNumberFormatter.toBangla("২৫ কিমি পর্যন্ত দেখুন"),
                          subtitle = "আশেপাশের আরও বৃহত্তর এলাকায় অনুসন্ধান করুন",
                          icon = Icons.Default.Radar,
                          accentColor = MaterialTheme.colorScheme.primary,
                          tone = VisualTonalTone.MINT,
                          shape = shapes.actionPill,
                          useCircleBadge = true,
                          onClick = { viewModel.selectRadius(25) },
                        )
                      } else {
                        VisualTonalActionButton(
                          label = stringResource(R.string.btn_refresh),
                          subtitle = "সর্বশেষ মসজিদ তালিকা পুনরায় সিঙ্ক করুন",
                          icon = Icons.Default.Refresh,
                          accentColor = MaterialTheme.colorScheme.primary,
                          tone = VisualTonalTone.MINT,
                          shape = shapes.actionPill,
                          useCircleBadge = true,
                          onClick = { viewModel.refreshLocationAndSync(forceCatalogCheck = true) },
                        )
                      }
                      VisualPrimaryActionButton(
                        label = stringResource(R.string.add_title),
                        subtitle = "মহল্লার সুন্নি মসজিদ যুক্ত করে খিদমতে অংশ নিন",
                        icon = Icons.Default.AddBusiness,
                        tone = VisualButtonTone.GOLD,
                        shape = shapes.actionPill,
                        useCircleBadge = true,
                        onClick = onOpenAddMosque,
                      )
                    }
                  }
                }
              }
            }
            else -> {
              LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                  PaddingValues(
                    start = dimens.screenPadding,
                    end = dimens.screenPadding,
                    top = dimens.spaceXs,
                    bottom = dimens.fabSize + dimens.space3xl,
                  ),
                verticalArrangement = Arrangement.spacedBy(dimens.listSpacing),
              ) {
                item(key = "quick_actions") {
                  NearbyQuickActionsRow(
                    onOpenMap = onOpenMap,
                    onOpenBrowseSearch = onOpenBrowseSearch,
                    onOpenFavorites = onOpenFavorites,
                    onOpenAddMosque = onOpenAddMosque,
                  )
                }
                item(key = "streak") {
                  ContributionStreakCard(
                    syncedDistrictCount = explorerStats.syncedDistricts,
                    approvedContributions = explorerStats.favoriteCount,
                    totalContributions = explorerStats.savedMosques,
                    onClick = onOpenProfile,
                  )
                }
                item(key = "count") {
                  AnimatedNumericText(
                    text = BanglaNumberFormatter.toBangla("কাছাকাছি ${mosques.size}টি মসজিদ পাওয়া গেছে"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = dimens.space2xs),
                  )
                }
                itemsIndexed(mosques, key = { _, item -> item.id }) { idx, mosque ->
                  StaggeredAnimatedItem(index = idx) {
                    MosqueSummaryCard(
                      mosque = mosque,
                      onClick = { onOpenMosqueDetail(mosque.id) },
                      onDirectionsClick = { openGoogleMapsDirections(context, mosque.lat, mosque.lng) },
                    )
                  }
                }
              }
            }
          }
        }
      }

      AnimatedVisibility(
        visible = mosques.isNotEmpty(),
        enter = fadeIn(motion.tweenFast()) + scaleIn(animationSpec = motion.floatSpringBouncy()),
        exit = fadeOut(motion.tweenFast()) + scaleOut(),
        modifier =
          Modifier
            .align(Alignment.BottomEnd)
            .padding(end = dimens.screenPadding, bottom = dimens.screenPadding),
      ) {
        RadialQuickActionsFab(
          contentDescription = stringResource(R.string.nav_add),
          actions =
            listOf(
              RadialFabAction(
                label = "মসজিদ খুঁজুন",
                icon = Icons.Default.Search,
                onClick = onOpenBrowseSearch,
              ),
              RadialFabAction(
                label = "ম্যাপে দেখুন",
                icon = Icons.Default.Map,
                onClick = onOpenMap,
              ),
              RadialFabAction(
                label = "নতুন মসজিদ",
                icon = Icons.Default.AddBusiness,
                onClick = onOpenAddMosque,
              ),
            ),
        )
      }

      AnimatedStatusChipOverlay(
        chip = statusChip,
        onDismiss = viewModel::clearStatusMessages,
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
      )
    }
  }

  if (showDistrictSheet) {
    ModalBottomSheet(
      onDismissRequest = { showDistrictSheet = false },
      shape = shapes.sheetTop,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = dimens.space3xl),
      ) {
        Text(
          text = stringResource(R.string.nearby_select_district),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = dimens.space2xl, vertical = dimens.spaceMd),
        )
        LazyColumn(modifier = Modifier.height(dimens.sheetListHeight)) {
          items(viewModel.allDistricts, key = { it.code }) { d ->
            val isSelected = d.code == uiState.selectedDistrictCode
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable {
                    showDistrictSheet = false
                    viewModel.selectDistrict(d.code)
                  }
                  .padding(horizontal = dimens.space2xl, vertical = dimens.cardPaddingCompact),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${d.nameBn} (${d.nameEn})",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NearbyQuickActionsRow(
  onOpenMap: () -> Unit,
  onOpenBrowseSearch: () -> Unit,
  onOpenFavorites: () -> Unit,
  onOpenAddMosque: () -> Unit,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
  ) {
    VisualQuickTile(
      label = stringResource(R.string.nav_map),
      icon = Icons.Default.Map,
      accentColor = colors.tileMapAccent,
      containerColor = colors.tileMapBgStart,
      gradientEndColor = colors.tileMapBgEnd,
      borderColor = colors.tileMapBorder,
      useSoftHalo = true,
      customBadgeContent = {
        MosqueEmblemCanvas(
          domeColor = colors.tileMapAccent,
          accentColor = colors.goldAccent,
          modifier = Modifier.size(dimens.emblemSm),
        )
      },
      onClick = onOpenMap,
      modifier = Modifier.weight(1f),
    )
    VisualQuickTile(
      label = "খুঁজুন",
      icon = Icons.Default.Search,
      accentColor = colors.tileSearchAccent,
      containerColor = colors.tileSearchBgStart,
      gradientEndColor = colors.tileSearchBgEnd,
      borderColor = colors.tileSearchBorder,
      useSoftHalo = true,
      onClick = onOpenBrowseSearch,
      modifier = Modifier.weight(1f),
    )
    VisualQuickTile(
      label = stringResource(R.string.nav_favorites),
      icon = Icons.Default.Favorite,
      accentColor = colors.tileFavoriteAccent,
      containerColor = colors.tileFavoriteBgStart,
      gradientEndColor = colors.tileFavoriteBgEnd,
      borderColor = colors.tileFavoriteBorder,
      useSoftHalo = true,
      onClick = onOpenFavorites,
      modifier = Modifier.weight(1f),
    )
    VisualQuickTile(
      label = stringResource(R.string.nav_add),
      icon = Icons.Default.AddLocationAlt,
      accentColor = colors.tileAddAccent,
      containerColor = colors.tileAddBgStart,
      gradientEndColor = colors.tileAddBgEnd,
      borderColor = colors.tileAddBorder,
      useSoftHalo = true,
      onClick = onOpenAddMosque,
      modifier = Modifier.weight(1f),
    )
  }
}
