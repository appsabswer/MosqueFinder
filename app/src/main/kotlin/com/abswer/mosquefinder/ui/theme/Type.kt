package com.abswer.mosquefinder.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.abswer.mosquefinder.R

// Regular (400) and Bold (700) map cleanly across all Material 3 weights via Compose FontMatcher.
val SolaimanLipiFamily =
  FontFamily(
    Font(R.font.solaiman_lipi_regular, FontWeight.Normal),
    Font(R.font.solaiman_lipi_bold, FontWeight.Bold),
  )

private val banglaLineHeightStyle =
  LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
  )

private fun banglaTextStyle(
  fontWeight: FontWeight,
  fontSizeSp: Float,
  lineHeightSp: Float,
  scale: Float,
  letterSpacingSp: Float = 0f,
): TextStyle =
  TextStyle(
    fontFamily = SolaimanLipiFamily,
    fontWeight = fontWeight,
    fontSize = (fontSizeSp * scale).sp,
    lineHeight = (lineHeightSp * scale).sp,
    letterSpacing = letterSpacingSp.sp,
    lineHeightStyle = banglaLineHeightStyle,
  )

/** Builds the app-wide Material 3 [Typography] with SolaimanLipi across every text slot. */
fun scaledTypography(largeFont: Boolean): Typography {
  val scale = if (largeFont) 1.18f else 1.0f
  return Typography(
    displayLarge = banglaTextStyle(FontWeight.Bold, 31f, 42f, scale, letterSpacingSp = -0.25f),
    displayMedium = banglaTextStyle(FontWeight.Bold, 28f, 38f, scale, letterSpacingSp = -0.2f),
    displaySmall = banglaTextStyle(FontWeight.ExtraBold, 25f, 35f, scale, letterSpacingSp = -0.2f),
    headlineLarge = banglaTextStyle(FontWeight.Bold, 23f, 32f, scale),
    headlineMedium = banglaTextStyle(FontWeight.Bold, 21f, 30f, scale),
    headlineSmall = banglaTextStyle(FontWeight.Bold, 19.5f, 28f, scale),
    titleLarge = banglaTextStyle(FontWeight.Bold, 18.5f, 27f, scale, letterSpacingSp = 0.05f),
    titleMedium = banglaTextStyle(FontWeight.Bold, 15.5f, 23f, scale, letterSpacingSp = 0.05f),
    titleSmall = banglaTextStyle(FontWeight.SemiBold, 13.5f, 20f, scale, letterSpacingSp = 0.05f),
    bodyLarge = banglaTextStyle(FontWeight.Normal, 14.5f, 22f, scale, letterSpacingSp = 0.1f),
    bodyMedium = banglaTextStyle(FontWeight.Normal, 13f, 20f, scale, letterSpacingSp = 0.1f),
    bodySmall = banglaTextStyle(FontWeight.Normal, 11.5f, 17.5f, scale, letterSpacingSp = 0.1f),
    labelLarge = banglaTextStyle(FontWeight.SemiBold, 12.5f, 18.5f, scale, letterSpacingSp = 0.1f),
    labelMedium = banglaTextStyle(FontWeight.Medium, 11f, 16f, scale, letterSpacingSp = 0.1f),
    labelSmall = banglaTextStyle(FontWeight.SemiBold, 10f, 14.5f, scale, letterSpacingSp = 0.1f),
  )
}
