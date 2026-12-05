package com.abswer.mosquefinder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import java.util.Calendar

enum class VisualButtonTone {
  EMERALD,
  GOLD,
}

enum class VisualTonalTone {
  SURFACE,
  MINT,
}

@Composable
private fun VisualActionPillBase(
  label: String,
  subtitle: String?,
  icon: ImageVector,
  onClick: () -> Unit,
  bgBrush: Brush,
  titleColor: Color,
  subtitleColor: Color,
  iconBgColor: Color,
  iconTint: Color,
  iconBorderColor: Color,
  borderColor: Color,
  chevronTint: Color,
  shape: Shape,
  useCircleBadge: Boolean,
  elevation: androidx.compose.ui.unit.Dp,
  showChevron: Boolean,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val interactionSource = remember { MutableInteractionSource() }
  val badgeShape = if (useCircleBadge) shapes.circle else shapes.medallion

  Box(
    modifier =
      modifier
        .defaultMinSize(minHeight = dimens.visualButtonHeight)
        .pressScale(interactionSource)
        .shadow(
          elevation = if (enabled) elevation else dimens.none,
          shape = shape,
          clip = false,
        )
        .clip(shape)
        .background(bgBrush)
        .border(dimens.hairline, borderColor, shape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(),
          enabled = enabled,
          onClick = onClick,
        )
        .padding(horizontal = dimens.cardPadding, vertical = dimens.spaceLg),
    contentAlignment = Alignment.CenterStart,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(dimens.spaceLg),
    ) {
      Box(
        modifier =
          Modifier
            .size(dimens.actionOrbSize)
            .clip(badgeShape)
            .background(iconBgColor)
            .border(dimens.hairline, iconBorderColor, badgeShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(dimens.iconMd),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = titleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = subtitleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (showChevron) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = chevronTint,
          modifier = Modifier.size(dimens.iconMd),
        )
      }
    }
  }
}

@Composable
fun VisualPrimaryActionButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  tone: VisualButtonTone = VisualButtonTone.EMERALD,
  shape: Shape = MasjidTheme.shapes.buttonVisual,
  useCircleBadge: Boolean = false,
  showChevron: Boolean = true,
  enabled: Boolean = true,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val (gradStart, gradEnd, contentColor, rimColor) =
    when (tone) {
      VisualButtonTone.EMERALD ->
        QuadColors(colors.ctaEmeraldStart, colors.ctaEmeraldEnd, colors.onCtaEmerald, colors.ctaEmeraldRim)
      VisualButtonTone.GOLD ->
        QuadColors(colors.ctaGoldStart, colors.ctaGoldEnd, colors.onCtaGold, colors.ctaGoldRim)
    }

  val bgBrush =
    Brush.horizontalGradient(
      colors =
        if (enabled) listOf(gradStart, gradEnd)
        else listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
    )
  val effectiveContentColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

  VisualActionPillBase(
    label = label,
    subtitle = subtitle,
    icon = icon,
    onClick = onClick,
    bgBrush = bgBrush,
    titleColor = effectiveContentColor,
    subtitleColor = effectiveContentColor.copy(alpha = 0.84f),
    iconBgColor = effectiveContentColor.copy(alpha = 0.14f),
    iconTint = effectiveContentColor,
    iconBorderColor = effectiveContentColor.copy(alpha = 0.24f),
    borderColor = if (enabled) rimColor else colors.cardBorder,
    chevronTint = effectiveContentColor.copy(alpha = 0.85f),
    shape = shape,
    useCircleBadge = useCircleBadge,
    elevation = dimens.elevationRaised,
    showChevron = showChevron,
    enabled = enabled,
    modifier = modifier,
  )
}

@Composable
fun VisualTonalActionButton(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  tone: VisualTonalTone = VisualTonalTone.SURFACE,
  shape: Shape = MasjidTheme.shapes.buttonVisual,
  useCircleBadge: Boolean = false,
  enabled: Boolean = true,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens

  val (bgBrush, titleColor, subtitleColor, borderColor, iconBg) =
    when (tone) {
      VisualTonalTone.MINT ->
        PentaStyle(
          brush = Brush.horizontalGradient(listOf(colors.ctaMintStart, colors.ctaMintEnd)),
          title = colors.onCtaMint,
          subtitle = colors.onCtaMint.copy(alpha = 0.78f),
          border = colors.ctaMintRim,
          iconBg = accentColor.copy(alpha = 0.18f),
        )
      VisualTonalTone.SURFACE ->
        PentaStyle(
          brush = Brush.verticalGradient(listOf(colors.ctaSurfaceStart, colors.ctaSurfaceEnd)),
          title = MaterialTheme.colorScheme.onSurface,
          subtitle = MaterialTheme.colorScheme.onSurfaceVariant,
          border = colors.ctaSurfaceRim,
          iconBg = accentColor.copy(alpha = 0.14f),
        )
    }

  VisualActionPillBase(
    label = label,
    subtitle = subtitle,
    icon = icon,
    onClick = onClick,
    bgBrush = bgBrush,
    titleColor = titleColor,
    subtitleColor = subtitleColor,
    iconBgColor = iconBg,
    iconTint = accentColor,
    iconBorderColor = accentColor.copy(alpha = 0.28f),
    borderColor = borderColor,
    chevronTint = if (tone == VisualTonalTone.MINT) titleColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.85f),
    shape = shape,
    useCircleBadge = useCircleBadge,
    elevation = dimens.elevationLow,
    showChevron = true,
    enabled = enabled,
    modifier = modifier,
  )
}

@Composable
fun VisualQuickTile(
  label: String,
  icon: ImageVector,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color? = null,
  gradientEndColor: Color? = null,
  borderColor: Color? = null,
  useSoftHalo: Boolean = false,
  customBadgeContent: (@Composable () -> Unit)? = null,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val interactionSource = remember { MutableInteractionSource() }

  val surfaceBrush =
    when {
      containerColor != null && gradientEndColor != null ->
        Brush.verticalGradient(colors = listOf(containerColor, gradientEndColor))
      containerColor != null ->
        Brush.verticalGradient(colors = listOf(containerColor, containerColor))
      else ->
        Brush.verticalGradient(colors = listOf(colors.ctaSurfaceStart, colors.ctaSurfaceEnd))
    }

  Box(
    modifier =
      modifier
        .defaultMinSize(minHeight = dimens.actionTileMinHeight)
        .pressScale(interactionSource)
        .shadow(elevation = dimens.elevationCard, shape = shapes.actionTile, clip = false)
        .clip(shapes.actionTile)
        .background(surfaceBrush)
        .border(dimens.hairline, borderColor ?: colors.ctaSurfaceRim, shapes.actionTile)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(),
          onClick = onClick,
        )
        .padding(horizontal = dimens.spaceXs, vertical = dimens.spaceMd),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
    ) {
      Box(
        modifier =
          Modifier
            .size(dimens.actionOrbSize)
            .clip(shapes.circle)
            .background(
              if (useSoftHalo) accentColor.copy(alpha = 0.14f)
              else accentColor.copy(alpha = 0.15f),
            )
            .then(
              if (useSoftHalo) Modifier
              else Modifier.border(dimens.hairline, accentColor.copy(alpha = 0.36f), shapes.circle),
            ),
        contentAlignment = Alignment.Center,
      ) {
        if (customBadgeContent != null) {
          customBadgeContent()
        } else {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accentColor,
            modifier = Modifier.size(if (useSoftHalo) dimens.iconLg else dimens.iconMd),
          )
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun VisualEmeraldCompactCta(
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val interactionSource = remember { MutableInteractionSource() }

  Surface(
    onClick = onClick,
    interactionSource = interactionSource,
    modifier = modifier.pressScale(interactionSource),
    shape = shapes.buttonCompact,
    color = colors.transparent,
    border = BorderStroke(dimens.hairline, colors.ctaEmeraldRim),
    shadowElevation = dimens.elevationCard,
  ) {
    Row(
      modifier =
        Modifier
          .background(Brush.horizontalGradient(listOf(colors.ctaEmeraldStart, colors.ctaEmeraldEnd)))
          .padding(PaddingValues(horizontal = dimens.cardPaddingCompact, vertical = dimens.spaceMd)),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = colors.onCtaEmerald,
        modifier = Modifier.size(dimens.iconSm),
      )
      Spacer(modifier = Modifier.width(dimens.spaceSm))
        Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = colors.onCtaEmerald,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

fun islamicGreetingForHour(hour: Int): String =
  when (hour) {
    in 4..5 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • ফজরের বরকতময় প্রহর"
    in 6..11 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • ইশরাক ও চাশতের বরকতময় সময়"
    in 12..15 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • যোহরের ওয়াক্ত"
    in 16..17 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • আসরের ওয়াক্ত"
    in 18..19 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • মাগরিবের ওয়াক্ত"
    in 20..23 -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • এশার প্রশান্ত ওয়াক্ত"
    else -> "আসসালামু আলাইকুম ওয়ারাহমাতুল্লাহ • তাহাজ্জুদ ও দোয়ার প্রহর"
  }

fun localTimeGreetingBn(): String = islamicGreetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))

private data class QuadColors(
  val start: Color,
  val end: Color,
  val content: Color,
  val rim: Color,
)

private data class PentaStyle(
  val brush: Brush,
  val title: Color,
  val subtitle: Color,
  val border: Color,
  val iconBg: Color,
)
