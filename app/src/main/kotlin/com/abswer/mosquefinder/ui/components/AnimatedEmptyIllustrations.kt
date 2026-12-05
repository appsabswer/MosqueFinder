package com.abswer.mosquefinder.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.abswer.mosquefinder.ui.theme.MasjidTheme

enum class EmptyIllustrationKind {
  MOSQUE_NEARBY,
  SEARCH,
  FAVORITES,
  SUBMISSIONS,
  ADMIN,
}

/**
 * Multi-layered vector mosque sanctuary illustration with soft arch halo, twin minarets,
 * golden lit portal, lush foliage, and subtle breathing motion.
 */
@Composable
fun IllustratedMosqueScene(modifier: Modifier = Modifier) {
  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val motion = MasjidTheme.motion

  val infinite = rememberInfiniteTransition(label = "sanctuary_scene")
  val breath by infinite.animateFloat(
    initialValue = 0.985f,
    targetValue = 1.015f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationPulseMs, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse,
      ),
    label = "sanctuary_breath",
  )

  Canvas(
    modifier =
      modifier
        .size(width = dimens.sanctuaryIllusWidth, height = dimens.sanctuaryIllusHeight)
        .graphicsLayer {
          scaleX = breath
          scaleY = breath
        },
  ) {
    val w = size.width
    val h = size.height
    val groundY = h * 0.90f

    // 1. Soft domed sanctuary mist backdrop
    val haloPath = Path().apply {
      moveTo(w * 0.14f, groundY)
      lineTo(w * 0.14f, h * 0.56f)
      cubicTo(w * 0.14f, h * 0.08f, w * 0.86f, h * 0.08f, w * 0.86f, h * 0.56f)
      lineTo(w * 0.86f, groundY)
      close()
    }
    drawPath(
      path = haloPath,
      brush = Brush.verticalGradient(listOf(colors.sanctuaryHaloStart, colors.sanctuaryHaloEnd)),
    )

    // 2. Soft sky clouds left and right
    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.055f, center = Offset(w * 0.21f, h * 0.48f))
    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.070f, center = Offset(w * 0.27f, h * 0.45f))
    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.050f, center = Offset(w * 0.32f, h * 0.49f))

    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.055f, center = Offset(w * 0.68f, h * 0.47f))
    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.072f, center = Offset(w * 0.74f, h * 0.44f))
    drawCircle(colors.sanctuaryCloudTint, radius = w * 0.048f, center = Offset(w * 0.80f, h * 0.48f))

    // 3. Curved horizon ground ribbon
    drawRoundRect(
      color = colors.sanctuaryGroundLine,
      topLeft = Offset(w * 0.04f, groundY - h * 0.02f),
      size = Size(w * 0.92f, h * 0.06f),
      cornerRadius = CornerRadius(h * 0.03f, h * 0.03f),
    )

    // 4. Flanking trees and lush foliage shrubs
    fun drawTreeCluster(trunkX: Float, canopyR: Float) {
      drawRect(
        color = colors.sanctuaryMosqueDark,
        topLeft = Offset(trunkX - w * 0.008f, groundY - canopyR * 1.15f),
        size = Size(w * 0.016f, canopyR * 1.15f),
      )
      drawCircle(colors.sanctuaryFoliageDark, radius = canopyR, center = Offset(trunkX, groundY - canopyR * 1.35f))
      drawCircle(
        colors.sanctuaryFoliageLight,
        radius = canopyR * 0.72f,
        center = Offset(trunkX - canopyR * 0.22f, groundY - canopyR * 1.55f),
      )
    }
    drawTreeCluster(w * 0.13f, w * 0.042f)
    drawTreeCluster(w * 0.21f, w * 0.052f)
    drawTreeCluster(w * 0.79f, w * 0.052f)
    drawTreeCluster(w * 0.87f, w * 0.042f)
    drawCircle(colors.sanctuaryFoliageLight, radius = w * 0.034f, center = Offset(w * 0.26f, groundY - h * 0.025f))
    drawCircle(colors.sanctuaryFoliageLight, radius = w * 0.034f, center = Offset(w * 0.74f, groundY - h * 0.025f))

    // 5. Side wing pavilions & smaller domes
    drawRect(
      color = colors.sanctuaryMosqueDark,
      topLeft = Offset(w * 0.28f, h * 0.62f),
      size = Size(w * 0.44f, groundY - h * 0.62f),
    )
    drawRect(
      color = colors.sanctuaryMosqueBody,
      topLeft = Offset(w * 0.30f, h * 0.64f),
      size = Size(w * 0.40f, groundY - h * 0.64f),
    )

    fun drawMinorDome(cx: Float, radiusW: Float, baseY: Float) {
      val domePath = Path().apply {
        moveTo(cx - radiusW, baseY)
        cubicTo(cx - radiusW * 1.05f, baseY - radiusW * 0.95f, cx - radiusW * 0.3f, baseY - radiusW * 1.15f, cx, baseY - radiusW * 1.45f)
        cubicTo(cx + radiusW * 0.3f, baseY - radiusW * 1.15f, cx + radiusW * 1.05f, baseY - radiusW * 0.95f, cx + radiusW, baseY)
        close()
      }
      drawPath(path = domePath, color = colors.sanctuaryMosqueBody)
      drawCircle(color = colors.sanctuaryDoorGlow, radius = w * 0.009f, center = Offset(cx, baseY - radiusW * 1.56f))
    }
    drawMinorDome(w * 0.33f, w * 0.045f, h * 0.62f)
    drawMinorDome(w * 0.67f, w * 0.045f, h * 0.62f)

    // 6. Twin flanking slender minarets
    fun drawMinaret(cx: Float) {
      val shaftW = w * 0.036f
      val topY = h * 0.32f
      drawRect(
        color = colors.sanctuaryMosqueBody,
        topLeft = Offset(cx - shaftW / 2f, topY),
        size = Size(shaftW, groundY - topY),
      )
      drawRect(
        color = colors.sanctuaryMosqueDark,
        topLeft = Offset(cx, topY),
        size = Size(shaftW / 2f, groundY - topY),
      )
      // Balcony collar
      drawRoundRect(
        color = colors.sanctuaryMosqueLight,
        topLeft = Offset(cx - shaftW * 0.85f, h * 0.46f),
        size = Size(shaftW * 1.7f, h * 0.032f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      // Conical cap + gold finial
      val cap = Path().apply {
        moveTo(cx - shaftW * 0.72f, topY)
        cubicTo(cx - shaftW * 0.6f, topY - h * 0.06f, cx, topY - h * 0.11f, cx, topY - h * 0.12f)
        cubicTo(cx, topY - h * 0.11f, cx + shaftW * 0.6f, topY - h * 0.06f, cx + shaftW * 0.72f, topY)
        close()
      }
      drawPath(path = cap, color = colors.sanctuaryMosqueLight)
      drawLine(
        color = colors.sanctuaryDoorGlow,
        start = Offset(cx, topY - h * 0.12f),
        end = Offset(cx, topY - h * 0.17f),
        strokeWidth = dimens.stroke.toPx(),
      )
      drawCircle(color = colors.sanctuaryDoorGlow, radius = w * 0.008f, center = Offset(cx, topY - h * 0.17f))
    }
    drawMinaret(w * 0.37f)
    drawMinaret(w * 0.63f)

    // 7. Central grand onion dome + crescent moon finial
    val mainDomeBaseY = h * 0.52f
    val mainDomeLeft = w * 0.405f
    val mainDomeRight = w * 0.595f
    val mainDomePeakY = h * 0.18f
    val mainDomePath = Path().apply {
      moveTo(mainDomeLeft, mainDomeBaseY)
      cubicTo(w * 0.375f, h * 0.32f, w * 0.45f, h * 0.24f, w * 0.50f, mainDomePeakY)
      cubicTo(w * 0.55f, h * 0.24f, w * 0.625f, h * 0.32f, mainDomeRight, mainDomeBaseY)
      close()
    }
    drawPath(path = mainDomePath, color = colors.sanctuaryMosqueBody)
    // Highlight left curvature rib on dome
    val domeHighlight = Path().apply {
      moveTo(w * 0.44f, mainDomeBaseY)
      cubicTo(w * 0.42f, h * 0.35f, w * 0.46f, h * 0.26f, w * 0.50f, mainDomePeakY + h * 0.01f)
      cubicTo(w * 0.485f, h * 0.29f, w * 0.475f, h * 0.39f, w * 0.48f, mainDomeBaseY)
      close()
    }
    drawPath(path = domeHighlight, color = colors.sanctuaryMosqueLight.copy(alpha = 0.65f))

    // Golden finial + crescent above main dome
    drawLine(
      color = colors.sanctuaryDoorGlow,
      start = Offset(w * 0.50f, mainDomePeakY),
      end = Offset(w * 0.50f, h * 0.11f),
      strokeWidth = dimens.stroke.toPx(),
    )
    val crescentRadius = w * 0.025f
    val crescentCenter = Offset(w * 0.50f, h * 0.085f)
    val cOuter = Path().apply { addOval(Rect(center = crescentCenter, radius = crescentRadius)) }
    val cInner = Path().apply {
      addOval(
        Rect(
          center = Offset(crescentCenter.x + crescentRadius * 0.36f, crescentCenter.y - crescentRadius * 0.18f),
          radius = crescentRadius * 0.82f,
        ),
      )
    }
    drawPath(path = Path.combine(PathOperation.Difference, cOuter, cInner), color = colors.sanctuaryDoorGlow)

    // 8. Central iwan facade with golden lit pointed-arch portal & side arched windows
    drawRoundRect(
      color = colors.sanctuaryMosqueLight,
      topLeft = Offset(w * 0.425f, h * 0.52f),
      size = Size(w * 0.15f, groundY - h * 0.52f),
      cornerRadius = CornerRadius(4f, 4f),
    )
    val portalFrame = Path().apply {
      moveTo(w * 0.455f, groundY)
      lineTo(w * 0.455f, h * 0.72f)
      cubicTo(w * 0.455f, h * 0.63f, w * 0.485f, h * 0.60f, w * 0.50f, h * 0.57f)
      cubicTo(w * 0.515f, h * 0.60f, w * 0.545f, h * 0.63f, w * 0.545f, h * 0.72f)
      lineTo(w * 0.545f, groundY)
      close()
    }
    drawPath(path = portalFrame, color = colors.sanctuaryDoorFrame)
    val portalGlow = Path().apply {
      moveTo(w * 0.468f, groundY)
      lineTo(w * 0.468f, h * 0.74f)
      cubicTo(w * 0.468f, h * 0.66f, w * 0.49f, h * 0.63f, w * 0.50f, h * 0.61f)
      cubicTo(w * 0.51f, h * 0.63f, w * 0.532f, h * 0.66f, w * 0.532f, h * 0.74f)
      lineTo(w * 0.532f, groundY)
      close()
    }
    drawPath(path = portalGlow, color = colors.sanctuaryDoorGlow)

    // Warm lit arched side windows
    fun drawArchWindow(cx: Float, cy: Float) {
      val winW = w * 0.022f
      val winH = h * 0.095f
      val winPath = Path().apply {
        moveTo(cx - winW / 2f, cy + winH / 2f)
        lineTo(cx - winW / 2f, cy)
        cubicTo(cx - winW / 2f, cy - winH * 0.4f, cx, cy - winH * 0.55f, cx, cy - winH * 0.6f)
        cubicTo(cx, cy - winH * 0.55f, cx + winW / 2f, cy - winH * 0.4f, cx + winW / 2f, cy)
        lineTo(cx + winW / 2f, cy + winH / 2f)
        close()
      }
      drawPath(path = winPath, color = colors.sanctuaryDoorGlow.copy(alpha = 0.82f))
    }
    drawArchWindow(w * 0.315f, h * 0.75f)
    drawArchWindow(w * 0.685f, h * 0.75f)
  }
}

@Composable
fun AnimatedEmptyIllustration(
  kind: EmptyIllustrationKind,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  if (kind == EmptyIllustrationKind.MOSQUE_NEARBY && icon == null) {
    IllustratedMosqueScene(modifier = modifier)
    return
  }

  val colors = MasjidTheme.colors
  val dimens = MasjidTheme.dimens
  val motion = MasjidTheme.motion
  val primary = MaterialTheme.colorScheme.primary
  val container = MaterialTheme.colorScheme.primaryContainer
  val secondary = colors.goldAccent

  val infinite = rememberInfiniteTransition(label = "empty_illus")
  val pulse by infinite.animateFloat(
    initialValue = 0.86f,
    targetValue = 1.08f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationPulseMs, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse,
      ),
    label = "pulse",
  )
  val sweep by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(motion.durationAuroraMs, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Restart,
      ),
    label = "sweep",
  )

  Box(
    modifier = modifier.size(dimens.emptyIllusSize),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val radius = size.minDimension / 2f
      drawCircle(
        color = container.copy(alpha = 0.45f),
        radius = radius * 0.88f * pulse,
      )
      drawCircle(
        color = container.copy(alpha = 0.85f),
        radius = radius * 0.68f,
      )
      rotate(degrees = sweep) {
        drawArc(
          color = if (kind == EmptyIllustrationKind.FAVORITES) secondary else primary.copy(alpha = 0.55f),
          startAngle = -35f,
          sweepAngle = 70f,
          useCenter = false,
          style = Stroke(width = dimens.stroke.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(
          color = secondary,
          radius = dimens.spaceXs.toPx(),
          center = Offset(size.width / 2f, dimens.spaceXs.toPx()),
        )
      }
    }

    if (icon != null && kind != EmptyIllustrationKind.MOSQUE_NEARBY) {
      androidx.compose.material3.Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (kind == EmptyIllustrationKind.FAVORITES) secondary else primary,
        modifier = Modifier.size(dimens.icon2xl),
      )
    } else {
      MosqueEmblemCanvas(
        domeColor = primary,
        accentColor = secondary,
        modifier = Modifier.size(dimens.emblemBox),
      )
    }
  }
}

@Composable
fun AnimatedEmptyStateView(
  kind: EmptyIllustrationKind,
  message: String,
  subtitle: String? = null,
  icon: ImageVector? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val dimens = MasjidTheme.dimens
  Column(
    modifier =
      modifier.padding(
        horizontal = dimens.screenPadding,
        vertical = dimens.spaceMd,
      ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    AnimatedEmptyIllustration(kind = kind, icon = icon)
    Spacer(modifier = Modifier.height(dimens.spaceMd))
    Text(
      text = message,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
      textAlign = TextAlign.Center,
    )
    if (!subtitle.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(dimens.spaceXs))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
    }
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(dimens.spaceXl))
      Button(
        onClick = onAction,
        shape = MasjidTheme.shapes.button,
      ) {
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
