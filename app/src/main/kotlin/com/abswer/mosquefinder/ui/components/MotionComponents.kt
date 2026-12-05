package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.abswer.mosquefinder.ui.theme.MasjidTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun rememberShimmerBrush(): Brush {
  val colors = MasjidTheme.colors
  val motion = MasjidTheme.motion
  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = -300f,
    targetValue = 900f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(durationMillis = motion.durationShimmerMs, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
    label = "shimmer_shift",
  )
  return Brush.linearGradient(
    colors = listOf(colors.shimmerBase, colors.shimmerHighlight, colors.shimmerBase),
    start = Offset(shift, 0f),
    end = Offset(shift + 380f, 180f),
  )
}

fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier = composed {
  val pressed by interactionSource.collectIsPressedAsState()
  val motion = MasjidTheme.motion
  val scale by animateFloatAsState(
    targetValue = if (pressed) motion.pressScale else 1f,
    animationSpec = motion.floatSpringSnappy(),
    label = "press_scale",
  )
  graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

@Composable
fun StaggeredAnimatedItem(
  index: Int,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val motion = MasjidTheme.motion
  val clampedIdx = index.coerceAtMost(motion.staggerCapItems)
  val alpha = remember(index) { Animatable(0f) }
  val translationY = remember(index) { Animatable(24f) }

  LaunchedEffect(index) {
    delay((clampedIdx * motion.staggerStepMs).toLong())
    launch {
      alpha.animateTo(1f, animationSpec = tween(motion.durationFastMs))
    }
    launch {
      translationY.animateTo(0f, animationSpec = motion.floatSpringSnappy())
    }
  }

  Box(
    modifier =
      modifier.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = translationY.value
      },
  ) {
    content()
  }
}

@Composable
fun ShimmerMosqueCard(
  brush: Brush,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  val shapes = MasjidTheme.shapes
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = shapes.card,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = cardBorderStroke(),
    elevation = CardDefaults.cardElevation(defaultElevation = dimens.elevationLow),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Box(
        modifier =
          Modifier
            .width(dimens.accentStripWidth)
            .fillMaxHeight()
            .background(brush),
      )
      Column(
        modifier = Modifier.weight(1f).padding(dimens.cardPadding),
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
                .size(dimens.emblemBox)
                .clip(shapes.button)
                .background(brush),
          )
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(dimens.spaceSm),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(0.76f)
                  .height(dimens.shimmerTextHeight)
                  .clip(shapes.chipSmall)
                  .background(brush),
            )
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(0.42f)
                  .height(dimens.shimmerLineHeight)
                  .clip(shapes.chipSmall)
                  .background(brush),
            )
          }
        }
        Box(
          modifier =
            Modifier
              .fillMaxWidth(0.88f)
              .height(dimens.shimmerLineHeight)
              .clip(shapes.chipSmall)
              .background(brush),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.45f)
                .height(dimens.shimmerChipHeight)
                .clip(shapes.chip)
                .background(brush),
          )
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.32f)
                .height(dimens.buttonHeightSmall)
                .clip(shapes.buttonCompact)
                .background(brush),
          )
        }
      }
    }
  }
}

@Composable
fun ShimmerMosqueList(
  count: Int = 3,
  modifier: Modifier = Modifier,
) {
  val brush = rememberShimmerBrush()
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MasjidTheme.dimens.listSpacing),
  ) {
    repeat(count) {
      ShimmerMosqueCard(brush = brush)
    }
  }
}

@Composable
fun AnimatedNumericText(
  text: String,
  style: TextStyle = MaterialTheme.typography.headlineMedium,
  fontWeight: FontWeight = FontWeight.Bold,
  color: Color = androidx.compose.material3.LocalContentColor.current,
  modifier: Modifier = Modifier,
) {
  val motion = MasjidTheme.motion
  AnimatedContent(
    targetState = text,
    transitionSpec = {
      fadeIn(tween(motion.durationFastMs)) togetherWith fadeOut(tween(motion.durationInstantMs))
    },
    label = "numeric_anim",
    modifier = modifier,
  ) { value ->
    Text(
      text = value,
      style = style,
      fontWeight = fontWeight,
      color = color,
    )
  }
}
