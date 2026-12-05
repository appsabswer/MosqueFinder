package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import com.abswer.mosquefinder.ui.theme.MasjidTheme

object BanglaNumberFormatter {
  private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

  fun toBangla(input: String): String =
    buildString(input.length) {
      for (ch in input) {
        if (ch in '0'..'9') {
          append(banglaDigits[ch - '0'])
        } else {
          append(ch)
        }
      }
    }

  fun toBangla(value: Int): String = toBangla(value.toString())
  fun toBangla(value: Long): String = toBangla(value.toString())

  /** Converts Bangla digits ('০'..'৯') to ASCII digits ('0'..'9') for numeric form fields. */
  fun toEnglishDigits(input: String): String =
    buildString(input.length) {
      for (ch in input) {
        if (ch in '০'..'৯') {
          append(('0' + (ch - '০')))
        } else {
          append(ch)
        }
      }
    }
}

/**
 * Procedural 8-pointed Rub el Hizb Islamic star-lattice pattern drawn in Canvas
 * for hero headers with zero asset/APK size bloat.
 */
@Composable
fun IslamicGeometricOverlay(
  modifier: Modifier = Modifier,
  tint: Color = MasjidTheme.colors.onHero.copy(alpha = 0.08f),
) {
  val cellDp = MasjidTheme.dimens.motifCellSize
  val strokeDp = MasjidTheme.dimens.motifStroke
  Canvas(modifier = modifier.fillMaxSize()) {
    val cellSize = cellDp.toPx()
    val cols = (size.width / cellSize).toInt() + 2
    val rows = (size.height / cellSize).toInt() + 2
    val stroke = Stroke(width = strokeDp.toPx())
    val squareSide = cellSize * 0.44f

    for (r in 0..rows) {
      for (c in 0..cols) {
        val cx = c * cellSize + if (r % 2 == 1) cellSize / 2f else 0f
        val cy = r * cellSize
        val topLeft = Offset(cx - squareSide / 2f, cy - squareSide / 2f)
        val rectSize = Size(squareSide, squareSide)

        drawRect(color = tint, topLeft = topLeft, size = rectSize, style = stroke)
        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
          drawRect(color = tint, topLeft = topLeft, size = rectSize, style = stroke)
        }
        drawCircle(color = tint, radius = squareSide * 0.16f, center = Offset(cx, cy), style = stroke)
      }
    }
  }
}

/**
 * Custom crisp vector mosque dome + minaret + crescent emblem drawn in Canvas.
 */
@Composable
fun MosqueEmblemCanvas(
  modifier: Modifier = Modifier,
  domeColor: Color = MasjidTheme.colors.onHero,
  accentColor: Color = MasjidTheme.colors.goldAccent,
) {
  val finialStroke = MasjidTheme.dimens.stroke
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    drawRoundRect(
      color = domeColor,
      topLeft = Offset(w * 0.16f, h * 0.80f),
      size = Size(w * 0.68f, h * 0.09f),
      cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
    )

    drawRect(color = domeColor.copy(alpha = 0.9f), topLeft = Offset(w * 0.19f, h * 0.42f), size = Size(w * 0.08f, h * 0.38f))
    drawRect(color = domeColor.copy(alpha = 0.9f), topLeft = Offset(w * 0.73f, h * 0.42f), size = Size(w * 0.08f, h * 0.38f))

    val leftCap = Path().apply {
      moveTo(w * 0.18f, h * 0.42f)
      lineTo(w * 0.23f, h * 0.31f)
      lineTo(w * 0.28f, h * 0.42f)
      close()
    }
    val rightCap = Path().apply {
      moveTo(w * 0.72f, h * 0.42f)
      lineTo(w * 0.77f, h * 0.31f)
      lineTo(w * 0.82f, h * 0.42f)
      close()
    }
    drawPath(leftCap, accentColor)
    drawPath(rightCap, accentColor)

    drawRect(
      color = domeColor,
      topLeft = Offset(w * 0.30f, h * 0.50f),
      size = Size(w * 0.40f, h * 0.30f),
    )

    val dome = Path().apply {
      moveTo(w * 0.29f, h * 0.50f)
      cubicTo(w * 0.28f, h * 0.32f, w * 0.42f, h * 0.23f, w * 0.50f, h * 0.17f)
      cubicTo(w * 0.58f, h * 0.23f, w * 0.72f, h * 0.32f, w * 0.71f, h * 0.50f)
      close()
    }
    drawPath(dome, domeColor)

    val arch = Path().apply {
      moveTo(w * 0.44f, h * 0.80f)
      lineTo(w * 0.44f, h * 0.64f)
      cubicTo(w * 0.44f, h * 0.57f, w * 0.56f, h * 0.57f, w * 0.56f, h * 0.64f)
      lineTo(w * 0.56f, h * 0.80f)
      close()
    }
    drawPath(arch, accentColor)

    drawLine(
      color = accentColor,
      start = Offset(w * 0.50f, h * 0.17f),
      end = Offset(w * 0.50f, h * 0.10f),
      strokeWidth = finialStroke.toPx(),
    )
    drawCircle(color = accentColor, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.09f))
  }
}

@Composable
fun GoldOrnamentDivider(modifier: Modifier = Modifier) {
  val dimens = MasjidTheme.dimens
  val colors = MasjidTheme.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    HorizontalDivider(
      modifier = Modifier.weight(1f),
      color = colors.goldAccent.copy(alpha = 0.35f),
    )
    Box(
      modifier =
        Modifier
          .padding(horizontal = dimens.spaceMd)
          .size(dimens.spaceMd)
          .clip(MasjidTheme.shapes.diamond)
          .background(colors.goldAccent.copy(alpha = 0.82f)),
    )
    HorizontalDivider(
      modifier = Modifier.weight(1f),
      color = colors.goldAccent.copy(alpha = 0.35f),
    )
  }
}

/**
 * Centered delicate pointed mihrab arch flourish ornament shown above action banners.
 */
@Composable
fun IslamicArchFlourishDivider(modifier: Modifier = Modifier) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(
      modifier = Modifier.size(width = dimens.archFlourishWidth, height = dimens.archFlourishHeight),
    ) {
      val w = size.width
      val h = size.height
      val stroke =
        Stroke(
          width = dimens.stroke.toPx(),
          cap = StrokeCap.Round,
          join = StrokeJoin.Round,
        )
      val archPath = Path().apply {
        moveTo(w * 0.08f, h * 0.92f)
        cubicTo(w * 0.20f, h * 0.45f, w * 0.38f, h * 0.26f, w * 0.50f, h * 0.08f)
        cubicTo(w * 0.62f, h * 0.26f, w * 0.80f, h * 0.45f, w * 0.92f, h * 0.92f)
      }
      drawPath(path = archPath, color = colors.archDividerTint, style = stroke)
      drawCircle(
        color = colors.goldAccent,
        radius = dimens.space2xs.toPx(),
        center = Offset(w * 0.50f, h * 0.72f),
      )
    }
  }
}

/**
 * Soft repeating pointed-arch mihrab arcade watermark rising gently from the lower canvas edge.
 */
@Composable
fun BottomMihrabWatermark(modifier: Modifier = Modifier) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  Canvas(modifier = modifier.fillMaxWidth().height(dimens.watermarkHeight)) {
    val w = size.width
    val h = size.height
    val count = 6
    val archW = w / count.toFloat()
    val stroke = Stroke(width = dimens.motifStroke.toPx(), cap = StrokeCap.Round)
    val fadeBrush = Brush.verticalGradient(colors = listOf(colors.transparent, colors.bottomWatermarkTint))

    for (i in 0 until count) {
      val x0 = i * archW
      val cx = x0 + archW * 0.5f
      val x1 = x0 + archW
      val outerArch = Path().apply {
        moveTo(x0 + archW * 0.08f, h)
        lineTo(x0 + archW * 0.08f, h * 0.48f)
        cubicTo(x0 + archW * 0.14f, h * 0.24f, cx - archW * 0.12f, h * 0.16f, cx, h * 0.06f)
        cubicTo(cx + archW * 0.12f, h * 0.16f, x1 - archW * 0.14f, h * 0.24f, x1 - archW * 0.08f, h * 0.48f)
        lineTo(x1 - archW * 0.08f, h)
      }
      val innerArch = Path().apply {
        moveTo(x0 + archW * 0.24f, h)
        lineTo(x0 + archW * 0.24f, h * 0.56f)
        cubicTo(x0 + archW * 0.28f, h * 0.36f, cx - archW * 0.08f, h * 0.30f, cx, h * 0.22f)
        cubicTo(cx + archW * 0.08f, h * 0.30f, x1 - archW * 0.28f, h * 0.36f, x1 - archW * 0.24f, h * 0.56f)
        lineTo(x1 - archW * 0.24f, h)
      }
      drawPath(path = outerArch, brush = fadeBrush, style = stroke)
      drawPath(path = innerArch, brush = fadeBrush, style = stroke)
      drawLine(
        brush = fadeBrush,
        start = Offset(x1, h * 0.24f),
        end = Offset(x1, h),
        strokeWidth = dimens.hairline.toPx(),
      )
    }
  }
}

@Composable
fun StepProgressHeader(
  currentStep: Int,
  totalSteps: Int = 5,
  modifier: Modifier = Modifier,
) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val motion = MasjidTheme.motion

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = dimens.space2xl, vertical = dimens.spaceMd),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    for (step in 1..totalSteps) {
      val isActive = step == currentStep
      val isCompleted = step < currentStep
      val circleBg by animateColorAsState(
        targetValue =
          when {
            isActive -> colors.goldAccent
            isCompleted -> colors.onHero
            else -> colors.onHeroSurface
          },
        animationSpec = motion.tweenFast(),
        label = "step_bg_$step",
      )
      val textColor by animateColorAsState(
        targetValue =
          when {
            isActive -> colors.onHero
            isCompleted -> colors.heroGradientStart
            else -> colors.onHeroMuted
          },
        animationSpec = motion.tweenFast(),
        label = "step_fg_$step",
      )
      val dotSize by animateDpAsState(
        targetValue = if (isActive) dimens.stepDotActive else dimens.stepDotIdle,
        animationSpec = motion.dpSpringBouncy(),
        label = "step_size_$step",
      )

      Box(
        modifier =
          Modifier
            .size(dotSize)
            .clip(MasjidTheme.shapes.circle)
            .background(circleBg)
            .then(
              if (isActive) Modifier.border(dimens.stroke, colors.onHero, MasjidTheme.shapes.circle)
              else Modifier,
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = BanglaNumberFormatter.toBangla(step),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = textColor,
        )
      }

      if (step < totalSteps) {
        val fillProgress by animateFloatAsState(
          targetValue = if (isCompleted) 1f else 0f,
          animationSpec = motion.tweenMedium(),
          label = "step_bar_$step",
        )
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(dimens.progressTrackHeight)
              .padding(horizontal = dimens.spaceXs)
              .clip(MasjidTheme.shapes.pill)
              .background(colors.onHeroSurfaceStrong),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(fillProgress)
                .height(dimens.progressTrackHeight)
                .background(colors.onHero),
          )
        }
      }
    }
  }
}
