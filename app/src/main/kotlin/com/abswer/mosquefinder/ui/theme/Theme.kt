package com.abswer.mosquefinder.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.abswer.mosquefinder.data.local.DarkModePreference

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = GoldSecondary,
    onSecondary = GoldOnSecondary,
    secondaryContainer = GoldSecondaryContainer,
    onSecondaryContainer = GoldOnSecondaryContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealTertiaryContainer,
    onTertiaryContainer = TealOnTertiaryContainer,
    background = IvoryBackground,
    onBackground = CharcoalOnSurface,
    surface = IvorySurface,
    onSurface = CharcoalOnSurface,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = SlateOnSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = CardBorderLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = TealTertiaryContainer,
    onTertiary = TealOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = SoftOutline,
    outlineVariant = CardBorderDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

private val LocalIsDarkTheme = staticCompositionLocalOf { false }

object MasjidTheme {
  val colors: MasjidExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalMasjidColors.current

  val shapes: MasjidExtendedShapes
    @Composable
    @ReadOnlyComposable
    get() = LocalMasjidShapes.current

  val dimens: MasjidDimens
    @Composable
    @ReadOnlyComposable
    get() = LocalMasjidDimens.current

  val motion: MasjidMotionTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalMasjidMotion.current

  val isDark: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalIsDarkTheme.current
}

@Composable
fun SunniMasjidFinderTheme(
  darkModePreference: DarkModePreference = DarkModePreference.SYSTEM,
  largeFontEnabled: Boolean = false,
  dynamicColorEnabled: Boolean = false,
  content: @Composable () -> Unit,
) {
  val useDarkTheme: Boolean =
    when (darkModePreference) {
      DarkModePreference.SYSTEM -> isSystemInDarkTheme()
      DarkModePreference.LIGHT -> false
      DarkModePreference.DARK -> true
    }

  val context = LocalContext.current
  val useDynamic = dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val colorScheme =
    when {
      useDynamic && useDarkTheme -> dynamicDarkColorScheme(context)
      useDynamic -> dynamicLightColorScheme(context)
      useDarkTheme -> DarkColorScheme
      else -> LightColorScheme
    }
  val extendedColors =
    when {
      useDynamic -> dynamicMasjidColors(colorScheme, useDarkTheme)
      useDarkTheme -> DarkMasjidColors
      else -> LightMasjidColors
    }

  CompositionLocalProvider(
    LocalMasjidColors provides extendedColors,
    LocalMasjidShapes provides MasjidExtendedShapes(),
    LocalMasjidDimens provides MasjidDimens(),
    LocalMasjidMotion provides MasjidMotionTokens(),
    LocalIsDarkTheme provides useDarkTheme,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      shapes = MasjidMaterialShapes,
      typography = scaledTypography(largeFont = largeFontEnabled),
      content = content,
    )
  }
}
