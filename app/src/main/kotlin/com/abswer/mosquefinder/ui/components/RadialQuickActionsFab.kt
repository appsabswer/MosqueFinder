package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.abswer.mosquefinder.ui.theme.MasjidTheme

data class RadialFabAction(
  val label: String,
  val icon: ImageVector,
  val onClick: () -> Unit,
)

@Composable
fun RadialQuickActionsFab(
  actions: List<RadialFabAction>,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  val motion = MasjidTheme.motion
  var expanded by remember { mutableStateOf(false) }
  val rotation = remember { Animatable(0f) }

  LaunchedEffect(expanded) {
    rotation.animateTo(
      targetValue = if (expanded) 45f else 0f,
      animationSpec = motion.floatSpringBouncy(),
    )
  }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(dimens.spaceMd),
  ) {
    actions.forEachIndexed { idx, action ->
      AnimatedVisibility(
        visible = expanded,
        enter =
          fadeIn(motion.tweenFast()) +
            scaleIn(initialScale = 0.8f, animationSpec = motion.floatSpringBouncy()) +
            slideInVertically(motion.intOffsetSpring()) { (actions.size - idx) * 24 },
        exit =
          fadeOut(motion.tweenFast()) +
            scaleOut(targetScale = 0.8f) +
            slideOutVertically { 16 },
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(dimens.spaceMd),
        ) {
          Surface(
            onClick = {
              expanded = false
              action.onClick()
            },
            color = MaterialTheme.colorScheme.surface,
            shape = shapes.pill,
            border = cardBorderStroke(),
            shadowElevation = dimens.elevationFloating,
          ) {
            Text(
              text = action.label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = dimens.chipPadH, vertical = dimens.chipPadV),
            )
          }
          SmallFloatingActionButton(
            onClick = {
              expanded = false
              action.onClick()
            },
            shape = shapes.circle,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(dimens.fabSmall),
          ) {
            Icon(
              imageVector = action.icon,
              contentDescription = action.label,
              modifier = Modifier.size(dimens.iconMd),
            )
          }
        }
      }
    }

    FloatingActionButton(
      onClick = { expanded = !expanded },
      shape = shapes.circle,
      containerColor = MasjidTheme.colors.ctaGoldStart,
      contentColor = MasjidTheme.colors.onCtaGold,
      elevation = FloatingActionButtonDefaults.elevation(defaultElevation = dimens.elevationFloating),
      modifier = Modifier.size(dimens.fabSize),
    ) {
      Icon(
        imageVector = Icons.Default.Add,
        contentDescription = contentDescription,
        modifier = Modifier.graphicsLayer { rotationZ = rotation.value },
      )
    }
  }
}
