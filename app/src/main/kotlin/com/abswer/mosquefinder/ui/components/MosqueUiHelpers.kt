package com.abswer.mosquefinder.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.abswer.mosquefinder.R
import com.abswer.mosquefinder.domain.model.FacilityState
import com.abswer.mosquefinder.domain.model.MosqueSummary
import com.abswer.mosquefinder.domain.model.MosqueType
import com.abswer.mosquefinder.domain.model.ReportReason
import com.abswer.mosquefinder.domain.model.SubmissionStatus
import com.abswer.mosquefinder.domain.model.TrustBadge
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import java.util.Locale
import kotlin.math.roundToInt

internal const val MAP_LIBRE_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"
internal const val DEFAULT_DHAKA_LAT = 23.8103
internal const val DEFAULT_DHAKA_LNG = 90.4125

fun openGoogleMapsDirections(context: Context, lat: Double, lng: Double) {
  val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
  val mapsIntent =
    Intent(Intent.ACTION_VIEW, uri).apply {
      setPackage("com.google.android.apps.maps")
    }
  runCatching {
    if (mapsIntent.resolveActivity(context.packageManager) != null) {
      context.startActivity(mapsIntent)
    } else {
      context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
  }.onFailure {
    Toast.makeText(context, context.getString(R.string.detail_no_maps_app), Toast.LENGTH_SHORT).show()
  }
}

fun shareMosqueText(
  context: Context,
  nameBn: String,
  typeLabel: String,
  address: String,
  lat: Double,
  lng: Double,
) {
  val text = context.getString(R.string.detail_share_template, nameBn, typeLabel, address, lat, lng)
  val intent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
  context.startActivity(Intent.createChooser(intent, context.getString(R.string.btn_share)))
}

fun openExternalUrl(context: Context, url: String) {
  runCatching {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
  }
}

@Composable
fun mosqueTypeLabel(type: MosqueType): String =
  when (type) {
    MosqueType.JAME -> stringResource(R.string.type_jame)
    MosqueType.PANJEGANA -> stringResource(R.string.type_panjegana)
    MosqueType.MADRASA -> stringResource(R.string.type_madrasa)
    MosqueType.KHANKAH_MAZAR -> stringResource(R.string.type_khankah_mazar)
  }

@Composable
fun trustBadgeLabel(badge: TrustBadge): String =
  when (badge) {
    TrustBadge.FIELD_VERIFIED -> stringResource(R.string.badge_field_verified)
    TrustBadge.COMMUNITY_CONFIRMED -> stringResource(R.string.badge_community_confirmed)
    TrustBadge.APPROVED -> stringResource(R.string.badge_approved)
    TrustBadge.NEEDS_REVERIFICATION -> stringResource(R.string.badge_needs_reverification)
  }

@Composable
fun facilityStateLabel(state: FacilityState): String =
  when (state) {
    FacilityState.YES -> stringResource(R.string.facility_yes)
    FacilityState.NO -> stringResource(R.string.facility_no)
    FacilityState.UNKNOWN -> stringResource(R.string.facility_unknown)
  }

@Composable
fun submissionStatusLabel(status: SubmissionStatus): String =
  when (status) {
    SubmissionStatus.PENDING -> stringResource(R.string.status_pending)
    SubmissionStatus.APPROVED -> stringResource(R.string.status_approved)
    SubmissionStatus.NEEDS_REVISION -> stringResource(R.string.status_needs_revision)
    SubmissionStatus.REJECTED -> stringResource(R.string.status_rejected)
  }

@Composable
fun reportReasonLabel(reason: ReportReason): String =
  when (reason) {
    ReportReason.WRONG_LOCATION -> stringResource(R.string.report_reason_wrong_location)
    ReportReason.WRONG_JAMAT -> stringResource(R.string.report_reason_wrong_jamat)
    ReportReason.AKIDA_MISMATCH -> stringResource(R.string.report_reason_akida_mismatch)
    ReportReason.DUPLICATE -> stringResource(R.string.report_reason_duplicate)
    ReportReason.OFFENSIVE -> stringResource(R.string.report_reason_offensive)
  }

fun formatDistanceBn(distanceKm: Double?): String? {
  if (distanceKm == null) return null
  val raw =
    if (distanceKm < 1.0) {
      "${(distanceKm * 1000).roundToInt()} মিটার দূরে"
    } else {
      String.format(Locale.US, "%.1f কিমি দূরে", distanceKm)
    }
  return BanglaNumberFormatter.toBangla(raw)
}

@Composable
fun cardBorderStroke(): BorderStroke =
  BorderStroke(MasjidTheme.dimens.hairline, MasjidTheme.colors.cardBorder)

@Composable
fun EmeraldHeroGradient(): Brush =
  Brush.linearGradient(
    colors =
      listOf(
        MasjidTheme.colors.heroGradientStart,
        MasjidTheme.colors.heroGradientMid,
        MasjidTheme.colors.heroGradientEnd,
      ),
  )

@Composable
fun TrustBadgePill(badge: TrustBadge, modifier: Modifier = Modifier) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val (bg, fg) =
    when (badge) {
      TrustBadge.FIELD_VERIFIED -> colors.badgeVerifiedBg to colors.badgeVerifiedFg
      TrustBadge.COMMUNITY_CONFIRMED -> colors.badgeCommunityBg to colors.badgeCommunityFg
      TrustBadge.APPROVED -> colors.badgeApprovedBg to colors.badgeApprovedFg
      TrustBadge.NEEDS_REVERIFICATION -> colors.badgeReverifyBg to colors.badgeReverifyFg
    }
  Surface(
    modifier = modifier,
    color = bg,
    shape = MasjidTheme.shapes.pill,
  ) {
    Row(
      modifier =
        Modifier.padding(
          horizontal = dimens.chipPadH - dimens.space2xs,
          vertical = dimens.chipSmallPadV,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Default.Verified,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(dimens.iconXs),
      )
      Spacer(modifier = Modifier.width(dimens.spaceXs))
      Text(
        text = trustBadgeLabel(badge),
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
      )
    }
  }
}

@Composable
fun PillSelectorField(
  label: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    shape = MasjidTheme.shapes.input,
    color = MaterialTheme.colorScheme.surface,
    border = cardBorderStroke(),
  ) {
    Row(
      modifier =
        Modifier.padding(
          horizontal = dimens.pillFieldPadH,
          vertical = dimens.pillFieldPadV,
        ),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.Default.ArrowDropDown,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MosqueSummaryCard(
  mosque: MosqueSummary,
  onClick: () -> Unit,
  onDirectionsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val interactionSource = remember { MutableInteractionSource() }
  val accentColor =
    when (mosque.trustBadge) {
      TrustBadge.FIELD_VERIFIED -> colors.badgeVerifiedFg
      TrustBadge.COMMUNITY_CONFIRMED -> colors.badgeCommunityFg
      TrustBadge.APPROVED -> colors.goldAccent
      TrustBadge.NEEDS_REVERIFICATION -> colors.badgeReverifyFg
    }

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier.fillMaxWidth().pressScale(interactionSource),
    shape = shapes.card,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
    elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationCard),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Box(
        modifier =
          Modifier
            .width(dimens.accentStripWidth)
            .fillMaxHeight()
            .background(accentColor),
      )

      Column(
        modifier = Modifier.weight(1f).padding(dimens.cardPadding),
        verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            modifier =
              Modifier
                .size(dimens.emblemBox)
                .clip(shapes.button)
                .background(EmeraldHeroGradient())
                .border(dimens.hairline, colors.onHeroBorder, shapes.button),
            contentAlignment = Alignment.Center,
          ) {
            MosqueEmblemCanvas(modifier = Modifier.size(dimens.emblemSm))
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
          ) {
            Text(
              text = mosque.nameBn,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
              verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
              itemVerticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = mosqueTypeLabel(mosque.type),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (mosque.hasPhoto) {
                Icon(
                  imageVector = Icons.Default.PhotoCamera,
                  contentDescription = null,
                  tint = colors.goldAccent,
                  modifier = Modifier.size(dimens.iconXs),
                )
              }
              TrustBadgePill(badge = mosque.trustBadge)
            }
          }
        }

        val locationLine =
          listOf(mosque.villageOrArea, mosque.upazila, mosque.districtNameBn)
            .filter { it.isNotBlank() }
            .joinToString(", ")
        if (locationLine.isNotBlank()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              modifier = Modifier.size(dimens.iconSm),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(dimens.spaceSm))
            Text(
              text = locationLine,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        val quickFacilities = buildList {
          if (mosque.hasWomenPrayer) add(stringResource(R.string.map_filter_women))
          if (mosque.hasParking) add(stringResource(R.string.map_filter_parking))
          if (mosque.hasMusafirStay) add(stringResource(R.string.map_filter_musafir))
        }
        if (quickFacilities.isNotEmpty()) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            quickFacilities.forEach { label ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = shapes.chipSmall,
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier =
                    Modifier.padding(
                      horizontal = dimens.chipSmallPadH,
                      vertical = dimens.chipSmallPadV,
                    ),
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceSm),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceXs),
            modifier = Modifier.weight(1f),
          ) {
            formatDistanceBn(mosque.distanceKm)?.let { distLabel ->
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = shapes.chip,
              ) {
                Text(
                  text = distLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  softWrap = false,
                  modifier =
                    Modifier.padding(
                      horizontal = dimens.chipSmallPadH,
                      vertical = dimens.chipSmallPadV,
                    ),
                )
              }
            }

            if (mosque.nextJamatPreview.isNotBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = shapes.chip,
              ) {
                Row(
                  modifier =
                    Modifier.padding(
                      horizontal = dimens.chipSmallPadH,
                      vertical = dimens.chipSmallPadV,
                    ),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(dimens.iconXs),
                  )
                  Spacer(modifier = Modifier.width(dimens.spaceXs))
                  Text(
                    text = BanglaNumberFormatter.toBangla(mosque.nextJamatPreview),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.width(dimens.spaceSm))

          VisualEmeraldCompactCta(
            label = stringResource(R.string.btn_directions),
            icon = Icons.Default.Directions,
            onClick = onDirectionsClick,
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStatePanel(
  icon: ImageVector,
  message: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  kind: EmptyIllustrationKind = EmptyIllustrationKind.MOSQUE_NEARBY,
  modifier: Modifier = Modifier,
) {
  AnimatedEmptyStateView(
    kind = kind,
    message = message,
    icon = icon,
    actionLabel = actionLabel,
    onAction = onAction,
    modifier = modifier,
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun emeraldTopAppBarColors(): TopAppBarColors {
  val colors = MasjidTheme.colors
  return TopAppBarDefaults.topAppBarColors(
    containerColor = colors.heroGradientStart,
    scrolledContainerColor = colors.heroGradientStart,
    titleContentColor = colors.onHero,
    navigationIconContentColor = colors.onHero,
    actionIconContentColor = colors.onHero,
  )
}
