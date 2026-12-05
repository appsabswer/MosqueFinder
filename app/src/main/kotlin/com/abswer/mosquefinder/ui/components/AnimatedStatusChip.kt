package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlinx.coroutines.delay

enum class StatusChipTone {
  SUCCESS,
  INFO,
  WARNING,
  ERROR,
}

data class AnimatedStatusChipData(
  val message: String,
  val tone: StatusChipTone = StatusChipTone.INFO,
  val key: Long = System.currentTimeMillis(),
)

@Composable
fun AnimatedStatusChipOverlay(
  chip: AnimatedStatusChipData?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val motion = MasjidTheme.motion

  LaunchedEffect(chip?.key, chip?.message) {
    if (chip != null) {
      delay(motion.statusChipDismissMs)
      onDismiss()
    }
  }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = dimens.spaceXl, vertical = dimens.spaceMd),
    contentAlignment = Alignment.Center,
  ) {
    AnimatedVisibility(
      visible = chip != null,
      enter = motion.chipEnter(),
      exit = motion.chipExit(),
    ) {
      chip?.let { active ->
        val (bg, fg, icon) =
          when (active.tone) {
            StatusChipTone.SUCCESS ->
              Triple(colors.badgeVerifiedBg, colors.badgeVerifiedFg, Icons.Default.CheckCircle)
            StatusChipTone.WARNING ->
              Triple(colors.badgeApprovedBg, colors.badgeApprovedFg, Icons.Default.WarningAmber)
            StatusChipTone.ERROR ->
              Triple(
                MaterialTheme.colorScheme.errorContainer,
                MaterialTheme.colorScheme.onErrorContainer,
                Icons.Default.ErrorOutline,
              )
            StatusChipTone.INFO ->
              Triple(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer,
                Icons.Default.Info,
              )
          }

        Surface(
          onClick = onDismiss,
          color = bg,
          contentColor = fg,
          shape = MasjidTheme.shapes.pill,
          shadowElevation = dimens.elevationFloating,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = dimens.spaceXl, vertical = dimens.spaceLg),
            horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = fg,
              modifier = Modifier.size(dimens.iconMd),
            )
            Text(
              text = active.message,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = fg,
            )
          }
        }
      }
    }
  }
}
