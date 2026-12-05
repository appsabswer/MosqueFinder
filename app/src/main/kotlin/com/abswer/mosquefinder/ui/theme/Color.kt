package com.abswer.mosquefinder.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// Light Mode — Sanctuary Emerald, Warm Parchment Ivory & Burnished Gold
val EmeraldDeep = Color(0xFF0A5236)
val EmeraldPrimary = Color(0xFF106D48)
val EmeraldVibrant = Color(0xFF19865A)
val EmeraldOnPrimary = Color(0xFFFFFFFF)
val EmeraldPrimaryContainer = Color(0xFFD8F3E5)
val EmeraldOnPrimaryContainer = Color(0xFF063322)

val GoldSecondary = Color(0xFFC88E1E)
val GoldDeep = Color(0xFF8F640F)
val GoldOnSecondary = Color(0xFFFFFFFF)
val GoldSecondaryContainer = Color(0xFFFCF0CF)
val GoldOnSecondaryContainer = Color(0xFF3E2900)

val TealTertiary = Color(0xFF155E75)
val TealOnTertiary = Color(0xFFFFFFFF)
val TealTertiaryContainer = Color(0xFFD2EEF7)
val TealOnTertiaryContainer = Color(0xFF03232E)

val IvoryBackground = Color(0xFFF6F2E8)
val IvorySurface = Color(0xFFFFFEFA)
val IvorySurfaceVariant = Color(0xFFEDE6D7)
val CardBorderLight = Color(0xFFE3DAC6)
val CharcoalOnSurface = Color(0xFF151A16)
val SlateOnSurfaceVariant = Color(0xFF555E57)
val SoftOutline = Color(0xFF8A8E85)

// Dark Mode — Midnight Haramain Sapphire-Obsidian & Burnished Gold
val DarkHeroStart = Color(0xFF05242B)
val DarkHeroMid = Color(0xFF094D45)
val DarkHeroEnd = Color(0xFF0E6957)

val DarkPrimary = Color(0xFF2CC896)
val DarkOnPrimary = Color(0xFF042419)
val DarkPrimaryContainer = Color(0xFF0B4639)
val DarkOnPrimaryContainer = Color(0xFFBDF7E2)

val DarkSecondary = Color(0xFFF4C554)
val DarkOnSecondary = Color(0xFF241600)
val DarkSecondaryContainer = Color(0xFF382A08)
val DarkOnSecondaryContainer = Color(0xFFFDE49C)

val DarkBackground = Color(0xFF080D12)
val DarkSurface = Color(0xFF101920)
val DarkSurfaceVariant = Color(0xFF18252E)
val CardBorderDark = Color(0xFF263842)
val DarkOnSurface = Color(0xFFF4F1EA)
val DarkOnSurfaceVariant = Color(0xFFAAB8C0)

val BadgeVerifiedBg = Color(0xFFD1FAE5)
val BadgeVerifiedFg = Color(0xFF065F46)
val BadgeCommunityBg = Color(0xFFDBEAFE)
val BadgeCommunityFg = Color(0xFF1E40AF)
val BadgeApprovedBg = Color(0xFFFEF3C7)
val BadgeApprovedFg = Color(0xFF92400E)
val BadgeReverifyBg = Color(0xFFFEE2E2)
val BadgeReverifyFg = Color(0xFF991B1B)

val ErrorLight = Color(0xFFB42318)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFEE4E2)
val OnErrorContainerLight = Color(0xFF7A271A)

val ErrorDark = Color(0xFFFDA29B)
val OnErrorDark = Color(0xFF47100E)
val ErrorContainerDark = Color(0xFF47181B)
val OnErrorContainerDark = Color(0xFFFEE4E2)

private val BadgeVerifiedBgDark = Color(0xFF0A392E)
private val BadgeVerifiedFgDark = Color(0xFF5EEAD4)
private val BadgeCommunityBgDark = Color(0xFF132D4E)
private val BadgeCommunityFgDark = Color(0xFF93C5FD)
private val BadgeApprovedBgDark = Color(0xFF3E2D07)
private val BadgeApprovedFgDark = Color(0xFFFCD34D)
private val BadgeReverifyBgDark = Color(0xFF47181B)
private val BadgeReverifyFgDark = Color(0xFFFCA5A5)

private val ShimmerLightBase = Color(0xFFE7DFD0)
private val ShimmerLightHighlight = Color(0xFFF7F2E8)
private val ShimmerDarkBase = Color(0xFF16222B)
private val ShimmerDarkHighlight = Color(0xFF233440)

// Sculpted CTA & Dock Tokens
private val CtaEmeraldStartLight = Color(0xFF157D54)
private val CtaEmeraldEndLight = Color(0xFF0A4E34)
private val CtaEmeraldRimLight = Color(0xFF35B48E)
private val CtaEmeraldStartDark = Color(0xFF148D66)
private val CtaEmeraldEndDark = Color(0xFF09523D)
private val CtaEmeraldRimDark = Color(0xFF3AD1A1)

private val CtaMintStartLight = Color(0xFFE9F6EE)
private val CtaMintEndLight = Color(0xFFD1ECDD)
private val CtaMintInkLight = Color(0xFF0E4530)
private val CtaMintRimLight = Color(0xFFBCE1CB)
private val CtaMintStartDark = Color(0xFF103127)
private val CtaMintEndDark = Color(0xFF0B241C)
private val CtaMintInkDark = Color(0xFFDDF8EC)
private val CtaMintRimDark = Color(0xFF215B48)

private val CtaGoldStart = Color(0xFFFDECA8)
private val CtaGoldEnd = Color(0xFFF6C244)
private val CtaGoldInk = Color(0xFF2A1800)
private val CtaGoldRim = Color(0xFFE6BE53)

private val CtaSurfaceStartLight = Color(0xFFFFFDF9)
private val CtaSurfaceEndLight = Color(0xFFF3EBDC)
private val CtaSurfaceRimLight = Color(0xFFD9C9AB)
private val CtaSurfaceStartDark = Color(0xFF192630)
private val CtaSurfaceEndDark = Color(0xFF111A22)
private val CtaSurfaceRimDark = Color(0xFF2D414E)

private val CtaDangerLightBg = Color(0xFFFEE4E2)
private val CtaDangerLightFg = Color(0xFFB42318)
private val CtaDangerLightRim = Color(0xFFFECACA)
private val CtaDangerDarkBg = Color(0xFF3D171B)
private val CtaDangerDarkFg = Color(0xFFFDA29B)
private val CtaDangerDarkRim = Color(0xFF6B2830)

private val PrayerDawnLight = Color(0xFF0E7490)
private val PrayerNoonLight = Color(0xFFD97706)
private val PrayerAfternoonLight = Color(0xFF0D9488)
private val PrayerSunsetLight = Color(0xFFEA580C)
private val PrayerNightLight = Color(0xFF4338CA)
private val PrayerJumahLight = Color(0xFF065F46)

private val PrayerDawnDark = Color(0xFF38BDF8)
private val PrayerNoonDark = Color(0xFFFBBF24)
private val PrayerAfternoonDark = Color(0xFF2DD4BF)
private val PrayerSunsetDark = Color(0xFFFB923C)
private val PrayerNightDark = Color(0xFFA5B4FC)
private val PrayerJumahDark = Color(0xFF34D399)

private val UserLocationHaloLight = Color(0xFF0EA5E9).copy(alpha = 0.24f)
private val UserLocationFillLight = Color(0xFF0284C7)
private val UserLocationHaloDark = Color(0xFF38BDF8).copy(alpha = 0.28f)
private val UserLocationFillDark = Color(0xFF38BDF8)
private val PickedPinFillLight = Color(0xFFDC2626)
private val PickedPinFillDark = Color(0xFFF87171)

@Immutable
data class MasjidExtendedColors(
  val heroGradientStart: Color,
  val heroGradientMid: Color,
  val heroGradientEnd: Color,
  val onHero: Color,
  val onHeroMuted: Color,
  val onHeroSurface: Color,
  val onHeroSurfaceStrong: Color,
  val onHeroBorder: Color,
  val goldAccent: Color,
  val onGoldAccent: Color,
  val goldContainer: Color,
  val onGoldContainer: Color,
  val goldHaloGlow: Color,
  val glassSurface: Color,
  val glassBorder: Color,
  val cardBorder: Color,
  val shimmerBase: Color,
  val shimmerHighlight: Color,
  val ctaEmeraldStart: Color,
  val ctaEmeraldEnd: Color,
  val onCtaEmerald: Color,
  val ctaEmeraldRim: Color,
  val ctaMintStart: Color,
  val ctaMintEnd: Color,
  val onCtaMint: Color,
  val ctaMintRim: Color,
  val ctaGoldStart: Color,
  val ctaGoldEnd: Color,
  val onCtaGold: Color,
  val ctaGoldRim: Color,
  val ctaSurfaceStart: Color,
  val ctaSurfaceEnd: Color,
  val ctaSurfaceRim: Color,
  val ctaDangerBg: Color,
  val ctaDangerFg: Color,
  val ctaDangerRim: Color,
  val navDockBg: Color,
  val navDockBorder: Color,
  val navCenterOrbStart: Color,
  val navCenterOrbEnd: Color,
  val onNavCenterOrb: Color,
  val navCenterOrbRim: Color,
  val navCenterGoldStart: Color,
  val navCenterGoldEnd: Color,
  val onNavCenterGold: Color,
  val tileMapBgStart: Color,
  val tileMapBgEnd: Color,
  val tileMapAccent: Color,
  val tileMapBorder: Color,
  val tileSearchBgStart: Color,
  val tileSearchBgEnd: Color,
  val tileSearchAccent: Color,
  val tileSearchBorder: Color,
  val tileFavoriteBgStart: Color,
  val tileFavoriteBgEnd: Color,
  val tileFavoriteAccent: Color,
  val tileFavoriteBorder: Color,
  val tileAddBgStart: Color,
  val tileAddBgEnd: Color,
  val tileAddAccent: Color,
  val tileAddBorder: Color,
  val heroSkylineBack: Color,
  val heroSkylineFront: Color,
  val heroSkylineMist: Color,
  val heroCrescentColor: Color,
  val sanctuaryHaloStart: Color,
  val sanctuaryHaloEnd: Color,
  val sanctuaryCloudTint: Color,
  val sanctuaryMosqueBody: Color,
  val sanctuaryMosqueDark: Color,
  val sanctuaryMosqueLight: Color,
  val sanctuaryDoorGlow: Color,
  val sanctuaryDoorFrame: Color,
  val sanctuaryFoliageDark: Color,
  val sanctuaryFoliageLight: Color,
  val sanctuaryGroundLine: Color,
  val archDividerTint: Color,
  val bottomWatermarkTint: Color,
  val streakBgStart: Color,
  val streakBgEnd: Color,
  val badgeVerifiedBg: Color,
  val badgeVerifiedFg: Color,
  val badgeCommunityBg: Color,
  val badgeCommunityFg: Color,
  val badgeApprovedBg: Color,
  val badgeApprovedFg: Color,
  val badgeReverifyBg: Color,
  val badgeReverifyFg: Color,
  val prayerDawnTint: Color,
  val prayerNoonTint: Color,
  val prayerAfternoonTint: Color,
  val prayerSunsetTint: Color,
  val prayerNightTint: Color,
  val prayerJumahTint: Color,
  val mapClusterFill: Color,
  val mapClusterStroke: Color,
  val mapPinFill: Color,
  val mapPinStroke: Color,
  val mapLabelText: Color,
  val userLocationHalo: Color,
  val userLocationFill: Color,
  val userLocationStroke: Color,
  val pickedPinFill: Color,
  val statusScrimStart: Color,
  val statusScrimMid: Color,
  val transparent: Color,
)

val LightMasjidColors =
  MasjidExtendedColors(
    heroGradientStart = EmeraldDeep,
    heroGradientMid = EmeraldPrimary,
    heroGradientEnd = EmeraldVibrant,
    onHero = EmeraldOnPrimary,
    onHeroMuted = EmeraldOnPrimary.copy(alpha = 0.88f),
    onHeroSurface = EmeraldOnPrimary.copy(alpha = 0.16f),
    onHeroSurfaceStrong = EmeraldOnPrimary.copy(alpha = 0.25f),
    onHeroBorder = Color(0xFFFFE59E).copy(alpha = 0.40f),
    goldAccent = GoldSecondary,
    onGoldAccent = GoldOnSecondary,
    goldContainer = GoldSecondaryContainer,
    onGoldContainer = GoldOnSecondaryContainer,
    goldHaloGlow = CtaGoldStart.copy(alpha = 0.22f),
    glassSurface = IvorySurface.copy(alpha = 0.92f),
    glassBorder = CardBorderLight.copy(alpha = 0.90f),
    cardBorder = CardBorderLight,
    shimmerBase = ShimmerLightBase,
    shimmerHighlight = ShimmerLightHighlight,
    ctaEmeraldStart = CtaEmeraldStartLight,
    ctaEmeraldEnd = CtaEmeraldEndLight,
    onCtaEmerald = EmeraldOnPrimary,
    ctaEmeraldRim = CtaEmeraldRimLight,
    ctaMintStart = CtaMintStartLight,
    ctaMintEnd = CtaMintEndLight,
    onCtaMint = CtaMintInkLight,
    ctaMintRim = CtaMintRimLight,
    ctaGoldStart = CtaGoldStart,
    ctaGoldEnd = CtaGoldEnd,
    onCtaGold = CtaGoldInk,
    ctaGoldRim = CtaGoldRim,
    ctaSurfaceStart = CtaSurfaceStartLight,
    ctaSurfaceEnd = CtaSurfaceEndLight,
    ctaSurfaceRim = CtaSurfaceRimLight,
    ctaDangerBg = CtaDangerLightBg,
    ctaDangerFg = CtaDangerLightFg,
    ctaDangerRim = CtaDangerLightRim,
    navDockBg = IvorySurface,
    navDockBorder = CtaSurfaceRimLight.copy(alpha = 0.85f),
    navCenterOrbStart = Color(0xFF1F9A68),
    navCenterOrbEnd = Color(0xFF0A5C3C),
    onNavCenterOrb = EmeraldOnPrimary,
    navCenterOrbRim = IvorySurface,
    navCenterGoldStart = CtaGoldStart,
    navCenterGoldEnd = CtaGoldEnd,
    onNavCenterGold = CtaGoldInk,
    tileMapBgStart = Color(0xFFEEFAF3),
    tileMapBgEnd = Color(0xFFD6F1E2),
    tileMapAccent = Color(0xFF0E7A52),
    tileMapBorder = Color(0xFFBEE3CE),
    tileSearchBgStart = Color(0xFFEEF7FF),
    tileSearchBgEnd = Color(0xFFD6EAFD),
    tileSearchAccent = Color(0xFF1972C8),
    tileSearchBorder = Color(0xFFBEDCF6),
    tileFavoriteBgStart = Color(0xFFFEF1EE),
    tileFavoriteBgEnd = Color(0xFFFCDDD7),
    tileFavoriteAccent = Color(0xFFDD4B3E),
    tileFavoriteBorder = Color(0xFFF4C5BE),
    tileAddBgStart = Color(0xFFF4EEFE),
    tileAddBgEnd = Color(0xFFE3D8FC),
    tileAddAccent = Color(0xFF6B4EE0),
    tileAddBorder = Color(0xFFD0C0F5),
    heroSkylineBack = Color(0xFF063D28).copy(alpha = 0.56f),
    heroSkylineFront = Color(0xFF042D1D).copy(alpha = 0.78f),
    heroSkylineMist = Color(0xFF62D2A2).copy(alpha = 0.24f),
    heroCrescentColor = Color(0xFFFFF6D6),
    sanctuaryHaloStart = Color(0xFFD6EBDF),
    sanctuaryHaloEnd = IvoryBackground.copy(alpha = 0f),
    sanctuaryCloudTint = Color(0xFFFFFFFF).copy(alpha = 0.72f),
    sanctuaryMosqueBody = Color(0xFF10754E),
    sanctuaryMosqueDark = Color(0xFF094E33),
    sanctuaryMosqueLight = Color(0xFF219668),
    sanctuaryDoorGlow = Color(0xFFF8D064),
    sanctuaryDoorFrame = Color(0xFFFCF2D2),
    sanctuaryFoliageDark = Color(0xFF216D4B),
    sanctuaryFoliageLight = Color(0xFF4BA169),
    sanctuaryGroundLine = Color(0xFFD2E5D6),
    archDividerTint = Color(0xFF126B48),
    bottomWatermarkTint = Color(0xFF147654).copy(alpha = 0.13f),
    streakBgStart = IvorySurface,
    streakBgEnd = Color(0xFFFCF5DE),
    badgeVerifiedBg = BadgeVerifiedBg,
    badgeVerifiedFg = BadgeVerifiedFg,
    badgeCommunityBg = BadgeCommunityBg,
    badgeCommunityFg = BadgeCommunityFg,
    badgeApprovedBg = BadgeApprovedBg,
    badgeApprovedFg = BadgeApprovedFg,
    badgeReverifyBg = BadgeReverifyBg,
    badgeReverifyFg = BadgeReverifyFg,
    prayerDawnTint = PrayerDawnLight,
    prayerNoonTint = PrayerNoonLight,
    prayerAfternoonTint = PrayerAfternoonLight,
    prayerSunsetTint = PrayerSunsetLight,
    prayerNightTint = PrayerNightLight,
    prayerJumahTint = PrayerJumahLight,
    mapClusterFill = EmeraldDeep,
    mapClusterStroke = GoldSecondary,
    mapPinFill = GoldSecondary,
    mapPinStroke = EmeraldOnPrimary,
    mapLabelText = EmeraldOnPrimary,
    userLocationHalo = UserLocationHaloLight,
    userLocationFill = UserLocationFillLight,
    userLocationStroke = EmeraldOnPrimary,
    pickedPinFill = PickedPinFillLight,
    statusScrimStart = EmeraldDeep.copy(alpha = 0.80f),
    statusScrimMid = EmeraldDeep.copy(alpha = 0.30f),
    transparent = Color.Transparent,
  )

val DarkMasjidColors =
  MasjidExtendedColors(
    heroGradientStart = DarkHeroStart,
    heroGradientMid = DarkHeroMid,
    heroGradientEnd = DarkHeroEnd,
    onHero = DarkOnSurface,
    onHeroMuted = DarkOnSurface.copy(alpha = 0.86f),
    onHeroSurface = DarkOnSurface.copy(alpha = 0.13f),
    onHeroSurfaceStrong = DarkOnSurface.copy(alpha = 0.22f),
    onHeroBorder = DarkSecondary.copy(alpha = 0.36f),
    goldAccent = DarkSecondary,
    onGoldAccent = DarkOnSecondary,
    goldContainer = DarkSecondaryContainer,
    onGoldContainer = DarkOnSecondaryContainer,
    goldHaloGlow = DarkSecondary.copy(alpha = 0.18f),
    glassSurface = DarkSurfaceVariant.copy(alpha = 0.88f),
    glassBorder = CardBorderDark.copy(alpha = 0.92f),
    cardBorder = CardBorderDark,
    shimmerBase = ShimmerDarkBase,
    shimmerHighlight = ShimmerDarkHighlight,
    ctaEmeraldStart = CtaEmeraldStartDark,
    ctaEmeraldEnd = CtaEmeraldEndDark,
    onCtaEmerald = DarkOnSurface,
    ctaEmeraldRim = CtaEmeraldRimDark.copy(alpha = 0.55f),
    ctaMintStart = CtaMintStartDark,
    ctaMintEnd = CtaMintEndDark,
    onCtaMint = CtaMintInkDark,
    ctaMintRim = CtaMintRimDark,
    ctaGoldStart = CtaGoldStart,
    ctaGoldEnd = CtaGoldEnd,
    onCtaGold = CtaGoldInk,
    ctaGoldRim = CtaGoldRim.copy(alpha = 0.80f),
    ctaSurfaceStart = CtaSurfaceStartDark,
    ctaSurfaceEnd = CtaSurfaceEndDark,
    ctaSurfaceRim = CtaSurfaceRimDark,
    ctaDangerBg = CtaDangerDarkBg,
    ctaDangerFg = CtaDangerDarkFg,
    ctaDangerRim = CtaDangerDarkRim,
    navDockBg = DarkSurface,
    navDockBorder = CtaSurfaceRimDark.copy(alpha = 0.92f),
    navCenterOrbStart = Color(0xFF20AA78),
    navCenterOrbEnd = Color(0xFF0A5C43),
    onNavCenterOrb = EmeraldOnPrimary,
    navCenterOrbRim = DarkSurface,
    navCenterGoldStart = CtaGoldStart,
    navCenterGoldEnd = CtaGoldEnd,
    onNavCenterGold = CtaGoldInk,
    tileMapBgStart = Color(0xFF132D25),
    tileMapBgEnd = Color(0xFF0D201A),
    tileMapAccent = Color(0xFF34D399),
    tileMapBorder = Color(0xFF1E4B3C),
    tileSearchBgStart = Color(0xFF12273A),
    tileSearchBgEnd = Color(0xFF0D1B29),
    tileSearchAccent = Color(0xFF60A5FA),
    tileSearchBorder = Color(0xFF214464),
    tileFavoriteBgStart = Color(0xFF31191D),
    tileFavoriteBgEnd = Color(0xFF231114),
    tileFavoriteAccent = Color(0xFFFB7185),
    tileFavoriteBorder = Color(0xFF562931),
    tileAddBgStart = Color(0xFF241C3A),
    tileAddBgEnd = Color(0xFF181328),
    tileAddAccent = Color(0xFFA78BFA),
    tileAddBorder = Color(0xFF3D2F61),
    heroSkylineBack = Color(0xFF03191A).copy(alpha = 0.65f),
    heroSkylineFront = Color(0xFF021112).copy(alpha = 0.82f),
    heroSkylineMist = Color(0xFF2CC896).copy(alpha = 0.16f),
    heroCrescentColor = Color(0xFFFDF0B6),
    sanctuaryHaloStart = Color(0xFF123329),
    sanctuaryHaloEnd = DarkBackground.copy(alpha = 0f),
    sanctuaryCloudTint = Color(0xFF9ED4BE).copy(alpha = 0.14f),
    sanctuaryMosqueBody = Color(0xFF1B8D65),
    sanctuaryMosqueDark = Color(0xFF0D593E),
    sanctuaryMosqueLight = Color(0xFF32B888),
    sanctuaryDoorGlow = Color(0xFFFCD872),
    sanctuaryDoorFrame = Color(0xFF1C3F32),
    sanctuaryFoliageDark = Color(0xFF17553B),
    sanctuaryFoliageLight = Color(0xFF2B8459),
    sanctuaryGroundLine = Color(0xFF1B3A2E),
    archDividerTint = Color(0xFF34D399),
    bottomWatermarkTint = Color(0xFF2CC896).copy(alpha = 0.08f),
    streakBgStart = DarkSurface,
    streakBgEnd = lerp(DarkSurface, DarkSecondaryContainer, 0.42f),
    badgeVerifiedBg = BadgeVerifiedBgDark,
    badgeVerifiedFg = BadgeVerifiedFgDark,
    badgeCommunityBg = BadgeCommunityBgDark,
    badgeCommunityFg = BadgeCommunityFgDark,
    badgeApprovedBg = BadgeApprovedBgDark,
    badgeApprovedFg = BadgeApprovedFgDark,
    badgeReverifyBg = BadgeReverifyBgDark,
    badgeReverifyFg = BadgeReverifyFgDark,
    prayerDawnTint = PrayerDawnDark,
    prayerNoonTint = PrayerNoonDark,
    prayerAfternoonTint = PrayerAfternoonDark,
    prayerSunsetTint = PrayerSunsetDark,
    prayerNightTint = PrayerNightDark,
    prayerJumahTint = PrayerJumahDark,
    mapClusterFill = DarkHeroMid,
    mapClusterStroke = DarkSecondary,
    mapPinFill = DarkSecondary,
    mapPinStroke = DarkBackground,
    mapLabelText = DarkOnSurface,
    userLocationHalo = UserLocationHaloDark,
    userLocationFill = UserLocationFillDark,
    userLocationStroke = DarkBackground,
    pickedPinFill = PickedPinFillDark,
    statusScrimStart = DarkHeroStart.copy(alpha = 0.86f),
    statusScrimMid = DarkHeroStart.copy(alpha = 0.34f),
    transparent = Color.Transparent,
  )

fun dynamicMasjidColors(scheme: ColorScheme, isDark: Boolean): MasjidExtendedColors {
  val base = if (isDark) DarkMasjidColors else LightMasjidColors
  val heroStart = if (isDark) scheme.primaryContainer else scheme.primary
  val heroEnd = if (isDark) scheme.surfaceVariant else scheme.tertiary
  val onHeroColor = if (isDark) scheme.onPrimaryContainer else scheme.onPrimary
  return base.copy(
    heroGradientStart = heroStart,
    heroGradientMid = heroStart.copy(alpha = 0.92f),
    heroGradientEnd = heroEnd,
    onHero = onHeroColor,
    onHeroMuted = onHeroColor.copy(alpha = 0.86f),
    onHeroSurface = onHeroColor.copy(alpha = 0.16f),
    onHeroSurfaceStrong = onHeroColor.copy(alpha = 0.24f),
    onHeroBorder = onHeroColor.copy(alpha = 0.32f),
    goldAccent = scheme.secondary,
    onGoldAccent = scheme.onSecondary,
    goldContainer = scheme.secondaryContainer,
    onGoldContainer = scheme.onSecondaryContainer,
    goldHaloGlow = scheme.secondary.copy(alpha = 0.18f),
    glassSurface = scheme.surface.copy(alpha = 0.90f),
    glassBorder = scheme.outlineVariant.copy(alpha = 0.85f),
    cardBorder = scheme.outlineVariant,
    ctaEmeraldStart = scheme.primary,
    ctaEmeraldEnd = if (isDark) scheme.primaryContainer else lerp(scheme.primary, scheme.tertiary, 0.35f),
    onCtaEmerald = scheme.onPrimary,
    ctaEmeraldRim = scheme.primary.copy(alpha = 0.45f),
    ctaMintStart = lerp(scheme.surface, scheme.primaryContainer, if (isDark) 0.72f else 0.92f),
    ctaMintEnd = scheme.primaryContainer,
    onCtaMint = scheme.onPrimaryContainer,
    ctaMintRim = scheme.primary.copy(alpha = 0.30f),
    ctaGoldStart = scheme.secondaryContainer,
    ctaGoldEnd = lerp(scheme.secondaryContainer, scheme.primaryContainer, 0.55f),
    onCtaGold = scheme.onSecondaryContainer,
    ctaGoldRim = scheme.secondary.copy(alpha = 0.65f),
    ctaSurfaceStart = scheme.surface,
    ctaSurfaceEnd = lerp(scheme.surface, scheme.surfaceVariant, 0.55f),
    ctaSurfaceRim = scheme.outlineVariant,
    navDockBg = scheme.surface,
    navDockBorder = scheme.outlineVariant,
    navCenterOrbStart = scheme.primary,
    navCenterOrbEnd = if (isDark) scheme.primaryContainer else scheme.tertiary,
    onNavCenterOrb = scheme.onPrimary,
    navCenterOrbRim = scheme.surface,
    navCenterGoldStart = scheme.secondary,
    navCenterGoldEnd = scheme.primary,
    onNavCenterGold = scheme.onSecondary,
    streakBgStart = scheme.surface,
    streakBgEnd = lerp(scheme.surface, scheme.secondaryContainer, 0.48f),
    mapClusterFill = heroStart,
    mapClusterStroke = scheme.secondary,
    mapPinFill = scheme.secondary,
    statusScrimStart = heroStart.copy(alpha = 0.80f),
    statusScrimMid = heroStart.copy(alpha = 0.28f),
  )
}

val LocalMasjidColors = staticCompositionLocalOf { LightMasjidColors }
