package com.abswer.mosquefinder.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val MasjidMaterialShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(15.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

// Concave emerald wave curve behind the straddling search pill (matching sanctuary concept)
private val HeroArchBottomShape: Shape =
  GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cornerDip = (h * 0.085f).coerceAtMost(28f)
    val archLift = (h * 0.135f).coerceAtMost(42f)
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h - cornerDip)
    cubicTo(w * 0.72f, h + cornerDip * 0.3f, w * 0.63f, h - archLift, w * 0.50f, h - archLift)
    cubicTo(w * 0.37f, h - archLift, w * 0.28f, h + cornerDip * 0.3f, 0f, h - cornerDip)
    close()
  }

@Immutable
data class MasjidExtendedShapes(
  val pill: Shape = RoundedCornerShape(50),
  val actionPill: Shape = RoundedCornerShape(50),
  val circle: Shape = CircleShape,
  val chipSmall: Shape = RoundedCornerShape(8.dp),
  val chip: Shape = RoundedCornerShape(10.dp),
  val buttonCompact: Shape = RoundedCornerShape(12.dp),
  val button: Shape = RoundedCornerShape(14.dp),
  val buttonVisual: Shape = RoundedCornerShape(16.dp),
  val input: Shape = RoundedCornerShape(15.dp),
  val actionTile: Shape = RoundedCornerShape(15.dp),
  val medallion: Shape = RoundedCornerShape(10.dp),
  val cardCompact: Shape = RoundedCornerShape(14.dp),
  val cardElevated: Shape = RoundedCornerShape(16.dp),
  val card: Shape = RoundedCornerShape(18.dp),
  val cardLarge: Shape = RoundedCornerShape(20.dp),
  val heroCompactBottom: Shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
  val heroBottom: Shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
  val heroArchBottom: Shape = HeroArchBottomShape,
  val sheetTop: Shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
  val navDock: Shape = RoundedCornerShape(24.dp),
  val diamond: Shape = RoundedCornerShape(2.dp),
)

val LocalMasjidShapes = staticCompositionLocalOf { MasjidExtendedShapes() }
