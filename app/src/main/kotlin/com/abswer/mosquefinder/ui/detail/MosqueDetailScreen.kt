package com.abswer.mosquefinder.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.domain.model.FacilityState
import com.abswer.mosquefinder.domain.model.ReportReason
import com.abswer.mosquefinder.ui.components.AnimatedBrandAuroraBrush
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipData
import com.abswer.mosquefinder.ui.components.AnimatedStatusChipOverlay
import com.abswer.mosquefinder.ui.components.BanglaNumberFormatter
import com.abswer.mosquefinder.ui.components.HeroAmbientGlowOverlay
import com.abswer.mosquefinder.ui.components.IslamicGeometricOverlay
import com.abswer.mosquefinder.ui.components.MosqueEmblemCanvas
import com.abswer.mosquefinder.ui.components.ShimmerMosqueList
import com.abswer.mosquefinder.ui.components.StatusChipTone
import com.abswer.mosquefinder.ui.components.TrustBadgePill
import com.abswer.mosquefinder.ui.components.VisualButtonTone
import com.abswer.mosquefinder.ui.components.VisualPrimaryActionButton
import com.abswer.mosquefinder.ui.components.VisualQuickTile
import com.abswer.mosquefinder.ui.components.cardBorderStroke
import com.abswer.mosquefinder.ui.components.emeraldTopAppBarColors
import com.abswer.mosquefinder.ui.components.facilityStateLabel
import com.abswer.mosquefinder.ui.components.mosqueTypeLabel
import com.abswer.mosquefinder.ui.components.openGoogleMapsDirections
import com.abswer.mosquefinder.ui.components.reportReasonLabel
import com.abswer.mosquefinder.ui.components.shareMosqueText
import com.abswer.mosquefinder.ui.theme.MasjidTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MosqueDetailScreen(
  viewModel: MosqueDetailViewModel,
  onBack: () -> Unit,
  onEditMosque: (String) -> Unit,
  wasUpdated: Boolean = false,
  onConsumeUpdated: () -> Unit = {},
) {
  val context = LocalContext.current
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
  val canDirectEdit by viewModel.canDirectEdit.collectAsStateWithLifecycle()
  var activeChip by remember { mutableStateOf<AnimatedStatusChipData?>(null) }
  var showReportDialog by remember { mutableStateOf(false) }

  val favScale by animateFloatAsState(
    targetValue = if (isFavorite) motion.activeTabScale else 1f,
    animationSpec = motion.floatSpringBouncy(),
    label = "detail_fav_scale",
  )

  LaunchedEffect(wasUpdated) {
    if (wasUpdated) {
      viewModel.loadDetail(forceRefresh = true)
      activeChip = AnimatedStatusChipData("মসজিদের তথ্য আপডেট হয়েছে।", StatusChipTone.SUCCESS)
      onConsumeUpdated()
    }
  }

  LaunchedEffect(uiState.reportMessage) {
    uiState.reportMessage?.let { msg ->
      activeChip = AnimatedStatusChipData(msg, StatusChipTone.INFO)
      viewModel.clearReportMessage()
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.detail_title), fontWeight = FontWeight.Bold) },
        colors = emeraldTopAppBarColors(),
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
          }
        },
        actions = {
          IconButton(
            onClick = viewModel::toggleFavorite,
            modifier =
              Modifier.graphicsLayer {
                scaleX = favScale
                scaleY = favScale
              },
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = null,
              tint = if (isFavorite) colors.goldAccent else colors.onHero,
            )
          }
          IconButton(onClick = { viewModel.loadDetail(forceRefresh = true) }) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.btn_refresh))
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
    ) {
      when {
        uiState.isLoading -> {
          Box(modifier = Modifier.fillMaxSize().padding(dimens.screenPadding)) {
            ShimmerMosqueList(count = 2)
          }
        }
        uiState.detail == null -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
            ) {
              Text(uiState.errorMessage ?: stringResource(R.string.empty_no_results))
              Button(
                onClick = { viewModel.loadDetail(forceRefresh = true) },
                shape = shapes.button,
              ) {
                Text(stringResource(R.string.btn_retry))
              }
            }
          }
        }
        else -> {
          val detail = uiState.detail!!
          val typeLabel = mosqueTypeLabel(detail.type)
          Column(
            modifier =
              Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(dimens.sectionSpacing),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(shapes.cardLarge)
                  .background(AnimatedBrandAuroraBrush()),
            ) {
              IslamicGeometricOverlay(modifier = Modifier.matchParentSize())
              HeroAmbientGlowOverlay(modifier = Modifier.matchParentSize())
              Column(
                modifier = Modifier.padding(dimens.cardPadding),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(dimens.emblemBox)
                        .clip(shapes.button)
                        .background(colors.onHeroSurface),
                    contentAlignment = Alignment.Center,
                  ) {
                    MosqueEmblemCanvas(modifier = Modifier.size(dimens.iconXl))
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = detail.nameBn,
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = colors.onHero,
                    )
                    if (detail.nameEn.isNotBlank()) {
                      Text(
                        text = detail.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onHeroMuted,
                      )
                    }
                  }
                }

                Row(
                  horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(color = colors.onHeroSurface, shape = shapes.pill) {
                    Text(
                      text = typeLabel,
                      style = MaterialTheme.typography.labelMedium,
                      color = colors.onHero,
                      modifier =
                        Modifier.padding(
                          horizontal = dimens.chipPadH - dimens.space2xs,
                          vertical = dimens.chipSmallPadV,
                        ),
                    )
                  }
                  TrustBadgePill(badge = detail.trustBadge)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colors.onHeroMuted,
                    modifier = Modifier.size(dimens.iconSm),
                  )
                  Spacer(modifier = Modifier.width(dimens.spaceSm))
                  Text(
                    text = detail.fullAddressBn(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onHeroMuted,
                  )
                }
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
              VisualPrimaryActionButton(
                label = stringResource(R.string.btn_directions),
                subtitle = "গুগল ম্যাপে সরাসরি লোকেশন খুলুন",
                icon = Icons.Default.Directions,
                tone = VisualButtonTone.EMERALD,
                onClick = { openGoogleMapsDirections(context, detail.lat, detail.lng) },
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
              ) {
                VisualQuickTile(
                  label = stringResource(R.string.btn_share),
                  icon = Icons.Default.Share,
                  accentColor = colors.prayerDawnTint,
                  onClick = {
                    shareMosqueText(
                      context = context,
                      nameBn = detail.nameBn,
                      typeLabel = typeLabel,
                      address = detail.fullAddressBn(),
                      lat = detail.lat,
                      lng = detail.lng,
                    )
                  },
                  modifier = Modifier.weight(1f),
                )
                VisualQuickTile(
                  label = if (canDirectEdit) "এডিট" else "সংশোধন",
                  icon = Icons.Default.Edit,
                  accentColor = colors.goldAccent,
                  onClick = { onEditMosque(detail.id) },
                  modifier = Modifier.weight(1f),
                )
                VisualQuickTile(
                  label = stringResource(R.string.btn_report),
                  icon = Icons.Default.Flag,
                  accentColor = colors.ctaDangerFg,
                  containerColor = colors.ctaDangerBg,
                  borderColor = colors.ctaDangerRim,
                  onClick = { showReportDialog = true },
                  modifier = Modifier.weight(1f),
                )
              }
            }

            SectionCard(title = stringResource(R.string.detail_jamat_section)) {
              val j = detail.jamatTimes
              val slots =
                listOf(
                  Triple(stringResource(R.string.prayer_fajr), j.fajr, Icons.Default.WbTwilight to colors.prayerDawnTint),
                  Triple(stringResource(R.string.prayer_zuhr), j.zuhr, Icons.Default.WbSunny to colors.prayerNoonTint),
                  Triple(stringResource(R.string.prayer_asr), j.asr, Icons.Default.LightMode to colors.prayerAfternoonTint),
                  Triple(
                    stringResource(R.string.prayer_maghrib),
                    j.maghribOffsetMin?.let { stringResource(R.string.prayer_maghrib_offset, it) } ?: "",
                    Icons.Default.Brightness4 to colors.prayerSunsetTint,
                  ),
                  Triple(stringResource(R.string.prayer_isha), j.isha, Icons.Default.NightsStay to colors.prayerNightTint),
                  Triple(stringResource(R.string.prayer_jumah_jamat), j.jumahJamat, Icons.Default.Mosque to colors.prayerJumahTint),
                )
              Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceMd)) {
                slots.chunked(2).forEach { pair ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                  ) {
                    pair.forEach { (label, time, iconPair) ->
                      val (slotIcon, slotTint) = iconPair
                      val hasTime = time.isNotBlank()
                      Surface(
                        modifier = Modifier.weight(1f),
                        shape = shapes.actionTile,
                        color =
                          if (hasTime) slotTint.copy(alpha = 0.12f)
                          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border =
                          BorderStroke(
                            dimens.hairline,
                            if (hasTime) slotTint.copy(alpha = 0.38f) else colors.cardBorder,
                          ),
                      ) {
                        Column(
                          modifier = Modifier.padding(dimens.cardPaddingCompact),
                          verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                        ) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                          ) {
                            Box(
                              modifier =
                                Modifier
                                  .size(dimens.iconLg + dimens.spaceXs)
                                  .clip(shapes.circle)
                                  .background(slotTint.copy(alpha = 0.16f)),
                              contentAlignment = Alignment.Center,
                            ) {
                              Icon(
                                imageVector = slotIcon,
                                contentDescription = null,
                                tint = slotTint,
                                modifier = Modifier.size(dimens.iconSm),
                              )
                            }
                            Text(
                              text = label,
                              style = MaterialTheme.typography.labelLarge,
                              fontWeight = FontWeight.SemiBold,
                              color = MaterialTheme.colorScheme.onSurface,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                            )
                          }
                          Text(
                            text =
                              if (hasTime) {
                                BanglaNumberFormatter.toBangla(time)
                              } else {
                                "নির্ধারিত নেই"
                              },
                            style =
                              if (hasTime) MaterialTheme.typography.titleMedium
                              else MaterialTheme.typography.labelMedium,
                            fontWeight = if (hasTime) FontWeight.Bold else FontWeight.Medium,
                            color =
                              if (hasTime) slotTint
                              else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                  }
                }
                if (j.jumahKhutba.isNotBlank()) {
                  InfoRow(stringResource(R.string.prayer_jumah_khutba), BanglaNumberFormatter.toBangla(j.jumahKhutba))
                }
                if (j.eidTimes.isNotBlank()) {
                  InfoRow(stringResource(R.string.prayer_eid), BanglaNumberFormatter.toBangla(j.eidTimes))
                }
                if (j.tarawihType.isNotBlank()) {
                  InfoRow(stringResource(R.string.prayer_tarawih), j.tarawihType)
                }
              }
            }

            SectionCard(title = stringResource(R.string.detail_photo_section)) {
              if (!detail.hasPhoto) {
                Text(
                  text = stringResource(R.string.detail_no_photo),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                AnimatedContent(targetState = uiState.photoBitmap, label = "photo_load") { bmp ->
                  if (bmp != null) {
                    Image(
                      bitmap = bmp,
                      contentDescription = detail.nameBn,
                      contentScale = ContentScale.Crop,
                      modifier =
                        Modifier
                          .fillMaxWidth()
                          .height(dimens.photoHeroHeight)
                          .clip(shapes.button),
                    )
                  } else if (uiState.isPhotoLoading) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                    ) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(dimens.iconSm),
                        strokeWidth = dimens.stroke,
                      )
                      Text(
                        text =
                          if (detail.photoUrl.isNotBlank()) "ছবি GitHub থেকে লোড হচ্ছে…"
                          else stringResource(R.string.loading_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  } else {
                    Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
                      Text(
                        text =
                          when {
                            uiState.photoLoadedAttempted -> "ছবিটি লোড করা যায়নি। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
                            detail.photoUrl.isNotBlank() -> "মসজিদের ছবি দেখতে নিচের বাটনে ট্যাপ করুন।"
                            else -> stringResource(R.string.detail_photo_quota_hint)
                          },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                      OutlinedButton(
                        onClick = viewModel::loadPhotoOnDemand,
                        enabled = !uiState.isPhotoLoading,
                        shape = shapes.buttonCompact,
                      ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(dimens.spaceMd))
                        Text(
                          if (uiState.photoLoadedAttempted) stringResource(R.string.btn_retry)
                          else stringResource(R.string.btn_view_photo),
                        )
                      }
                    }
                  }
                }
              }
            }

            SectionCard(title = stringResource(R.string.detail_amal_section)) {
              val ind = detail.indicators
              val activeIndicators = buildList {
                if (ind.miladQiyam) add(stringResource(R.string.amal_milad_qiyam))
                if (ind.salatSalam) add(stringResource(R.string.amal_salat_salam))
                if (ind.eidEMiladunnabi) add(stringResource(R.string.amal_eid_miladunnabi))
                if (ind.giyarviBarvi) add(stringResource(R.string.amal_giyarvi_barvi))
                if (ind.khatmeGhausia) add(stringResource(R.string.amal_khatme_ghausia))
                if (ind.weeklyDarsMahfil) add(stringResource(R.string.amal_weekly_dars))
                if (ind.verifiedImamLineage) add(stringResource(R.string.amal_imam_lineage))
              }
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
                verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
              ) {
                activeIndicators.forEach { label ->
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = shapes.buttonCompact,
                  ) {
                    Row(
                      modifier =
                        Modifier.padding(
                          horizontal = dimens.chipPadH - dimens.space2xs,
                          vertical = dimens.chipPadV,
                        ),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
                    ) {
                      Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(dimens.iconSm),
                      )
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
                  }
                }
              }
            }

            SectionCard(title = stringResource(R.string.detail_address_section)) {
              InfoRow("বিভাগ / জেলা", "${detail.division} • ${detail.districtNameBn}")
              InfoRow("উপজেলা / থানা", detail.upazila)
              InfoRow("গ্রাম / মহল্লা", detail.villageOrArea)
              if (detail.unionOrWard.isNotBlank()) InfoRow("ইউনিয়ন / ওয়ার্ড", detail.unionOrWard)
              if (detail.road.isNotBlank()) InfoRow("রাস্তা", detail.road)
              if (detail.postCode.isNotBlank()) InfoRow("পোস্ট কোড", BanglaNumberFormatter.toBangla(detail.postCode))
              if (detail.nearestStation.isNotBlank()) InfoRow("নিকটতম স্টেশন", detail.nearestStation)
              if (detail.landmark.isNotBlank()) InfoRow("ল্যান্ডমার্ক", detail.landmark)
              if (detail.entranceNote.isNotBlank()) InfoRow("প্রবেশপথ", detail.entranceNote)
            }

            SectionCard(title = stringResource(R.string.detail_facilities_section)) {
              val f = detail.facilities
              FacilityRow(stringResource(R.string.fac_women_prayer), f.womenPrayerArea)
              FacilityRow(stringResource(R.string.fac_wudu), f.wuduKhana)
              FacilityRow(stringResource(R.string.fac_toilet), f.toilet)
              FacilityRow(stringResource(R.string.fac_ghusl), f.ghuslFacility)
              FacilityRow(stringResource(R.string.fac_musafir), f.musafirStay)
              FacilityRow(stringResource(R.string.fac_parking), f.parking)
              FacilityRow(stringResource(R.string.fac_wheelchair), f.wheelchairRamp)
              FacilityRow(stringResource(R.string.fac_power_backup), f.powerBackup)
              FacilityRow(stringResource(R.string.fac_ac), f.ac)
              f.capacity?.let { cap ->
                InfoRow(stringResource(R.string.fac_capacity), "${BanglaNumberFormatter.toBangla(cap)} জন")
              }
            }

            SectionCard(title = stringResource(R.string.detail_institutions_section)) {
              val inst = detail.institutions
              FacilityRow(stringResource(R.string.inst_maktab), inst.maktab)
              FacilityRow(stringResource(R.string.inst_hifz), inst.hifzKhana)
              FacilityRow(stringResource(R.string.inst_madrasa), inst.attachedMadrasa)
              FacilityRow(stringResource(R.string.inst_janaza), inst.janazaGhusl)
              FacilityRow(stringResource(R.string.inst_library), inst.library)
              FacilityRow(stringResource(R.string.inst_iftar), inst.ramadanIftar)
            }

            val off = detail.officials
            if (
              off.imamInfo.isNotBlank() || off.khatibInfo.isNotBlank() ||
              off.muazzinInfo.isNotBlank() || (off.committeePhoneConsent && off.committeePhone.isNotBlank())
            ) {
              SectionCard(title = stringResource(R.string.detail_officials_section)) {
                if (off.imamInfo.isNotBlank()) InfoRow("ইমাম", off.imamInfo)
                if (off.khatibInfo.isNotBlank()) InfoRow("খতিব", off.khatibInfo)
                if (off.muazzinInfo.isNotBlank()) InfoRow("মুয়াজ্জিন", off.muazzinInfo)
                if (off.committeePhoneConsent && off.committeePhone.isNotBlank()) {
                  InfoRow("কমিটির নম্বর", off.committeePhone)
                }
              }
            }

            if (detail.establishedYear != null || detail.history.isNotBlank()) {
              SectionCard(title = stringResource(R.string.detail_history_section)) {
                detail.establishedYear?.let {
                  InfoRow("প্রতিষ্ঠার সাল", BanglaNumberFormatter.toBangla(it))
                }
                if (detail.history.isNotBlank()) {
                  Text(detail.history, style = MaterialTheme.typography.bodyMedium)
                }
              }
            }
          }
        }
      }

      AnimatedStatusChipOverlay(
        chip = activeChip,
        onDismiss = { activeChip = null },
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }
  }

  if (showReportDialog) {
    ReportMosqueDialog(
      isSubmitting = uiState.reportSubmitting,
      onDismiss = { showReportDialog = false },
      onSubmit = { reason, details ->
        viewModel.submitReport(reason, details)
        showReportDialog = false
      },
    )
  }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
  val dimens = MasjidTheme.dimens
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MasjidTheme.shapes.card,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
    elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationLow),
  ) {
    Column(
      modifier = Modifier.padding(dimens.cardPadding),
      verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
      content()
    }
  }
}

@Composable
private fun InfoRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.45f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.weight(0.55f),
    )
  }
}

@Composable
private fun FacilityRow(label: String, state: FacilityState) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val (bg, fg) =
    when (state) {
      FacilityState.YES -> colors.badgeVerifiedBg to colors.badgeVerifiedFg
      FacilityState.NO -> colors.badgeReverifyBg to colors.badgeReverifyFg
      FacilityState.UNKNOWN ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).padding(end = dimens.spaceMd),
    )
    Surface(color = bg, shape = MasjidTheme.shapes.pill) {
      Text(
        text = facilityStateLabel(state),
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
        modifier =
          Modifier.padding(
            horizontal = dimens.chipPadH - dimens.space2xs,
            vertical = dimens.space2xs,
          ),
      )
    }
  }
}

@Composable
private fun ReportMosqueDialog(
  isSubmitting: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (ReportReason, String) -> Unit,
) {
  val dimens = MasjidTheme.dimens
  var selectedReason by remember { mutableStateOf(ReportReason.WRONG_LOCATION) }
  var details by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.report_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(dimens.spaceSm)) {
        ReportReason.entries.forEach { reason ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
              selected = selectedReason == reason,
              onClick = { selectedReason = reason },
            )
            Text(reportReasonLabel(reason), style = MaterialTheme.typography.bodyMedium)
          }
        }
        OutlinedTextField(
          value = details,
          onValueChange = { if (it.length <= 300) details = it },
          label = { Text(stringResource(R.string.report_details_hint)) },
          maxLines = 3,
          shape = MasjidTheme.shapes.input,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(selectedReason, details) },
        enabled = !isSubmitting,
        shape = MasjidTheme.shapes.button,
      ) {
        Text(stringResource(R.string.btn_submit))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.btn_cancel))
      }
    },
  )
}
