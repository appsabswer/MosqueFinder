package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import com.abswer.mosquefinder.ui.theme.MasjidTheme

/**
 * Atmospheric mosque silhouette skyline and glowing crescent moon for hero headers.
 */
@Composable
fun HeroMosqueSkylineOverlay(modifier: Modifier = Modifier) {
  val colors = MasjidTheme.colors
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft backlit horizon mist under the distant mosque skyline
    val mistCenter = Offset(w * 0.68f, h * 0.62f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(colors.heroSkylineMist, colors.transparent),
          center = mistCenter,
          radius = w * 0.42f,
        ),
      radius = w * 0.42f,
      center = mistCenter,
    )

    // Back skyline layer (smaller flanking domes & minaret)
    val backPath = Path().apply {
      moveTo(w * 0.46f, h)
      lineTo(w * 0.46f, h * 0.72f)
      // Left minor dome
      cubicTo(w * 0.47f, h * 0.56f, w * 0.53f, h * 0.56f, w * 0.54f, h * 0.72f)
      // Mid minaret silhouette
      lineTo(w * 0.58f, h * 0.72f)
      lineTo(w * 0.585f, h * 0.34f)
      lineTo(w * 0.595f, h * 0.25f)
      lineTo(w * 0.605f, h * 0.34f)
      lineTo(w * 0.61f, h * 0.70f)
      // Right pavilion dome
      cubicTo(w * 0.79f, h * 0.52f, w * 0.87f, h * 0.52f, w * 0.88f, h * 0.72f)
      lineTo(w * 0.96f, h * 0.72f)
      lineTo(w * 0.96f, h)
      close()
    }
    drawPath(path = backPath, color = colors.heroSkylineBack)

    // Foreground mosque dome + tall main minaret silhouette
    val frontPath = Path().apply {
      moveTo(w * 0.56f, h)
      lineTo(w * 0.56f, h * 0.76f)
      lineTo(w * 0.61f, h * 0.72f)
      // Central grand onion dome
      cubicTo(w * 0.60f, h * 0.52f, w * 0.66f, h * 0.45f, w * 0.695f, h * 0.39f)
      cubicTo(w * 0.73f, h * 0.45f, w * 0.79f, h * 0.52f, w * 0.78f, h * 0.72f)
      lineTo(w * 0.80f, h * 0.72f)
      // Tall right minaret with finial spire
      lineTo(w * 0.805f, h * 0.24f)
      lineTo(w * 0.818f, h * 0.14f)
      lineTo(w * 0.831f, h * 0.24f)
      lineTo(w * 0.836f, h * 0.70f)
      lineTo(w * 0.90f, h * 0.73f)
      // Outer slender corner minaret
      lineTo(w * 0.905f, h * 0.40f)
      lineTo(w * 0.916f, h * 0.30f)
      lineTo(w * 0.927f, h * 0.40f)
      lineTo(w * 0.932f, h * 0.74f)
      lineTo(w, h * 0.76f)
      lineTo(w, h)
      close()
    }
    drawPath(path = frontPath, color = colors.heroSkylineFront)

    // Soft tree silhouettes at far right margin
    drawCircle(color = colors.heroSkylineFront, radius = h * 0.14f, center = Offset(w * 0.95f, h * 0.82f))
    drawCircle(color = colors.heroSkylineFront, radius = h * 0.11f, center = Offset(w * 0.88f, h * 0.84f))

    // Glowing crescent moon high in upper center-right sky
    val moonCenter = Offset(w * 0.54f, h * 0.23f)
    val moonRadius = (h * 0.085f).coerceAtLeast(10f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(colors.heroCrescentColor.copy(alpha = 0.28f), colors.transparent),
          center = moonCenter,
          radius = moonRadius * 2.4f,
        ),
      radius = moonRadius * 2.4f,
      center = moonCenter,
    )
    val outerMoon = Path().apply {
      addOval(Rect(center = moonCenter, radius = moonRadius))
    }
    val innerCut = Path().apply {
      addOval(
        Rect(
          center = Offset(moonCenter.x + moonRadius * 0.36f, moonCenter.y - moonRadius * 0.22f),
          radius = moonRadius * 0.86f,
        ),
      )
    }
    val crescent = Path.combine(PathOperation.Difference, outerMoon, innerCut)
    drawPath(path = crescent, color = colors.heroCrescentColor)
  }
}

@Composable
fun HeroAmbientGlowOverlay(modifier: Modifier = Modifier) {
  val glowColor = MasjidTheme.colors.goldHaloGlow
  val emeraldGlow = MasjidTheme.colors.onHeroSurface
  val transparent = MasjidTheme.colors.transparent
  Canvas(modifier = modifier) {
    val rightCenter = Offset(size.width * 0.88f, size.height * 0.18f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(glowColor, transparent),
          center = rightCenter,
          radius = size.width * 0.65f,
        ),
      radius = size.width * 0.65f,
      center = rightCenter,
    )
    val leftCenter = Offset(size.width * 0.14f, size.height * 0.92f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(emeraldGlow, transparent),
          center = leftCenter,
          radius = size.width * 0.50f,
        ),
      radius = size.width * 0.50f,
      center = leftCenter,
    )
  }
}

/**
 * Draw-phase animated aurora hero gradient that avoids triggering Compose recompositions on every frame.
 */
fun Modifier.animatedAuroraBackground(): Modifier = composed {
  val colors = MasjidTheme.colors
  val motion = MasjidTheme.motion
  val transition = rememberInfiniteTransition(label = "aurora")
  val startShift =
    transition.animateColor(
      initialValue = colors.heroGradientStart,
      targetValue = colors.heroGradientMid,
      animationSpec =
        infiniteRepeatable(
          animation = tween(motion.durationAuroraMs),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "aurora_start",
    )
  val endShift =
    transition.animateColor(
      initialValue = colors.heroGradientMid,
      targetValue = colors.heroGradientEnd,
      animationSpec =
        infiniteRepeatable(
          animation = tween(motion.durationAuroraMs),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "aurora_end",
    )
  drawBehind {
    drawRect(brush = Brush.linearGradient(colors = listOf(startShift.value, endShift.value)))
  }
}

@Composable
fun AnimatedBrandAuroraBrush(): Brush {
  val colors = MasjidTheme.colors
  val motion = MasjidTheme.motion
  val transition = rememberInfiniteTransition(label = "aurora")
  val startShift by transition.animateColor(
    initialValue = colors.heroGradientStart,
    targetValue = colors.heroGradientMid,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationAuroraMs),
        repeatMode = RepeatMode.Reverse,
      ),
    label = "aurora_start",
  )
  val endShift by transition.animateColor(
    initialValue = colors.heroGradientMid,
    targetValue = colors.heroGradientEnd,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationAuroraMs),
        repeatMode = RepeatMode.Reverse,
      ),
    label = "aurora_end",
  )
  return Brush.linearGradient(colors = listOf(startShift, endShift))
}

@Composable
fun GlassChipSurface(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  shape: Shape = MasjidTheme.shapes.pill,
  containerColor: Color = MasjidTheme.colors.glassSurface,
  contentColor: Color = MaterialTheme.colorScheme.onSurface,
  borderColor: Color = MasjidTheme.colors.glassBorder,
  contentPadding: PaddingValues =
    PaddingValues(
      horizontal = MasjidTheme.dimens.chipPadH,
      vertical = MasjidTheme.dimens.chipPadV,
    ),
  content: @Composable RowScope.() -> Unit,
) {
  val border = BorderStroke(MasjidTheme.dimens.hairline, borderColor)
  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier,
      shape = shape,
      color = containerColor,
      contentColor = contentColor,
      border = border,
    ) {
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
      )
    }
  } else {
    Surface(
      modifier = modifier,
      shape = shape,
      color = containerColor,
      contentColor = contentColor,
      border = border,
    ) {
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
      )
    }
  }
}
