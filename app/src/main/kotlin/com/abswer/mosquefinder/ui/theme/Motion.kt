package com.abswer.mosquefinder.ui.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

@Immutable
data class MasjidMotionTokens(
  val durationInstantMs: Int = 140,
  val durationFastMs: Int = 220,
  val durationMediumMs: Int = 340,
  val durationSlowMs: Int = 520,
  val durationSplashMs: Int = 900,
  val durationAuroraMs: Int = 6500,
  val durationShimmerMs: Int = 1250,
  val durationPulseMs: Int = 1900,
  val staggerStepMs: Int = 45,
  val staggerCapItems: Int = 8,
  val statusChipDismissMs: Long = 2600L,
  val searchHintCycleMs: Long = 3200L,
  val pressScale: Float = 0.982f,
  val activeTabScale: Float = 1.06f,
  val inactiveAlpha: Float = 0.7f,
) {
  fun floatSpringSnappy() =
    spring<Float>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  fun floatSpringBouncy() =
    spring<Float>(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow,
    )

  fun dpSpringBouncy() =
    spring<Dp>(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow,
    )

  fun floatSpringGentle() =
    spring<Float>(
      dampingRatio = 0.92f,
      stiffness = Spring.StiffnessLow,
    )

  fun intOffsetSpring() =
    spring<IntOffset>(
      dampingRatio = 0.85f,
      stiffness = Spring.StiffnessMediumLow,
    )

  fun <T> tweenFast() =
    tween<T>(
      durationMillis = durationFastMs,
      easing = FastOutSlowInEasing,
    )

  fun <T> tweenMedium() =
    tween<T>(
      durationMillis = durationMediumMs,
      easing = FastOutSlowInEasing,
    )

  fun screenEnter(): EnterTransition =
    fadeIn(tween(durationMediumMs, easing = FastOutSlowInEasing)) +
      slideInHorizontally(tween(durationMediumMs, easing = FastOutSlowInEasing)) { it / 12 }

  fun screenExit(): ExitTransition =
    fadeOut(tween(durationFastMs)) +
      slideOutHorizontally(tween(durationFastMs)) { -it / 16 }

  fun screenPopEnter(): EnterTransition =
    fadeIn(tween(durationMediumMs, easing = FastOutSlowInEasing)) +
      slideInHorizontally(tween(durationMediumMs, easing = FastOutSlowInEasing)) { -it / 12 }

  fun screenPopExit(): ExitTransition =
    fadeOut(tween(durationFastMs)) +
      slideOutHorizontally(tween(durationFastMs)) { it / 12 }

  fun <S> stepContentTransform(forward: Boolean): AnimatedContentTransitionScope<S>.() -> ContentTransform =
    {
      val dir = if (forward) 1 else -1
      (fadeIn(tween(durationMediumMs)) +
        slideInHorizontally(tween(durationMediumMs, easing = FastOutSlowInEasing)) { dir * it / 5 }) togetherWith
        (fadeOut(tween(durationFastMs)) +
          slideOutHorizontally(tween(durationFastMs)) { -dir * it / 6 })
    }

  fun sheetCardEnter(): EnterTransition =
    fadeIn(tween(durationFastMs)) +
      slideInVertically(intOffsetSpring()) { it / 2 }

  fun sheetCardExit(): ExitTransition =
    fadeOut(tween(durationInstantMs)) +
      slideOutVertically(tween(durationInstantMs)) { it / 2 }

  fun chipEnter(): EnterTransition =
    fadeIn(tween(durationFastMs)) +
      scaleIn(initialScale = 0.92f, animationSpec = floatSpringBouncy()) +
      slideInVertically(intOffsetSpring()) { -it / 2 }

  fun chipExit(): ExitTransition =
    fadeOut(tween(durationInstantMs)) +
      scaleOut(targetScale = 0.94f, animationSpec = tween(durationInstantMs))
}

val LocalMasjidMotion = staticCompositionLocalOf { MasjidMotionTokens() }
