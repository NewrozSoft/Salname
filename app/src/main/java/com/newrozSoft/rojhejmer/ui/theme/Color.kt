package com.newrozSoft.rojhejmer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// SALNAME — MATERIAL 3 COLOR SYSTEM
//
// Every season is defined as a complete Material 3 tonal palette (light + dark)
// with the full set of roles introduced by the M3 surface system:
// surfaceDim / surfaceBright / surfaceContainer* / inverse* / outline*.
//
// The palettes follow the Material tonal-value rules (40/80 for accents,
// 90/30 for containers, 98/6 for backgrounds, 100→90 for surface containers)
// so every foreground/background pair keeps accessible contrast.
// ---------------------------------------------------------------------------

/** Newroz gold — the 21-ray sun brand accent (kept stable across seasons). */
val KurdishSunGold = Color(0xFFFFB300)

/** Softer highlight gold used on top of dark surfaces. */
val KurdishSunAmber = Color(0xFFFFC94D)

/**
 * A complete Material 3 color role set for a single season + brightness.
 * Palette objects are converted to a [androidx.compose.material3.ColorScheme]
 * by [com.newrozSoft.rojhejmer.ui.theme.getSeasonalColorScheme].
 */
@Immutable
internal data class SalnamePalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val inversePrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceDim: Color,
    val surfaceBright: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val scrim: Color = Color(0xFF000000)
)

// ---------------------------------------------------------------------------
// ERROR ROLES (shared, non-seasonal)
// ---------------------------------------------------------------------------
private val ErrorLight = Color(0xFFB3261E)
private val OnErrorLight = Color(0xFFFFFFFF)
private val ErrorContainerLight = Color(0xFFF9DEDC)
private val OnErrorContainerLight = Color(0xFF410E0B)

private val ErrorDark = Color(0xFFF2B8B5)
private val OnErrorDark = Color(0xFF601410)
private val ErrorContainerDark = Color(0xFF8C1D18)
private val OnErrorContainerDark = Color(0xFFF9DEDC)

// ---------------------------------------------------------------------------
// SPRING — "Bahar" · emerald growth, blossom & morning dew
// ---------------------------------------------------------------------------
internal val SpringLight = SalnamePalette(
    primary = Color(0xFF2C6A4C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB3F1CD),
    onPrimaryContainer = Color(0xFF002114),
    inversePrimary = Color(0xFF97D5B1),
    secondary = Color(0xFF4F6355),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2E8D7),
    onSecondaryContainer = Color(0xFF0C1F15),
    tertiary = Color(0xFF7C5266),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E6),
    onTertiaryContainer = Color(0xFF31091F),
    background = Color(0xFFF6FBF5),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF6FBF5),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDEE5DD),
    onSurfaceVariant = Color(0xFF424942),
    surfaceDim = Color(0xFFD6DBD5),
    surfaceBright = Color(0xFFF6FBF5),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EF),
    surfaceContainer = Color(0xFFEAEFE9),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDEE4DD),
    outline = Color(0xFF727971),
    outlineVariant = Color(0xFFC2C9C0),
    inverseSurface = Color(0xFF2D322E),
    inverseOnSurface = Color(0xFFEEF2ED),
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

internal val SpringDark = SalnamePalette(
    primary = Color(0xFF97D5B1),
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF10513A),
    onPrimaryContainer = Color(0xFFB3F1CD),
    inversePrimary = Color(0xFF2C6A4C),
    secondary = Color(0xFFB6CCB9),
    onSecondary = Color(0xFF223529),
    secondaryContainer = Color(0xFF384B3D),
    onSecondaryContainer = Color(0xFFD2E8D7),
    tertiary = Color(0xFFEFB8CE),
    onTertiary = Color(0xFF4A2536),
    tertiaryContainer = Color(0xFF633B4C),
    onTertiaryContainer = Color(0xFFFFD9E6),
    background = Color(0xFF101410),
    onBackground = Color(0xFFE0E4DE),
    surface = Color(0xFF101410),
    onSurface = Color(0xFFE0E4DE),
    surfaceVariant = Color(0xFF424942),
    onSurfaceVariant = Color(0xFFC2C9C0),
    surfaceDim = Color(0xFF101410),
    surfaceBright = Color(0xFF363B37),
    surfaceContainerLowest = Color(0xFF0B0F0B),
    surfaceContainerLow = Color(0xFF181D19),
    surfaceContainer = Color(0xFF1C211D),
    surfaceContainerHigh = Color(0xFF272B27),
    surfaceContainerHighest = Color(0xFF323632),
    outline = Color(0xFF8C938A),
    outlineVariant = Color(0xFF424942),
    inverseSurface = Color(0xFFE0E4DE),
    inverseOnSurface = Color(0xFF2D322E),
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

// ---------------------------------------------------------------------------
// SUMMER — "Havîn" · Mediterranean azure, sunlit amber & turquoise sea
// ---------------------------------------------------------------------------
internal val SummerLight = SalnamePalette(
    primary = Color(0xFF00639B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE5FF),
    onPrimaryContainer = Color(0xFF001D33),
    inversePrimary = Color(0xFF96CCFF),
    secondary = Color(0xFF7C5800),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDF9B),
    onSecondaryContainer = Color(0xFF271900),
    tertiary = Color(0xFF00696E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9CF0F6),
    onTertiaryContainer = Color(0xFF002022),
    background = Color(0xFFF7FAFE),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF7FAFE),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41474D),
    surfaceDim = Color(0xFFD8DAE0),
    surfaceBright = Color(0xFFF7FAFE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4F9),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    surfaceContainerHighest = Color(0xFFE0E2E8),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE),
    inverseSurface = Color(0xFF2D3135),
    inverseOnSurface = Color(0xFFEEF1F6),
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

internal val SummerDark = SalnamePalette(
    primary = Color(0xFF96CCFF),
    onPrimary = Color(0xFF003353),
    primaryContainer = Color(0xFF004A77),
    onPrimaryContainer = Color(0xFFCFE5FF),
    inversePrimary = Color(0xFF00639B),
    secondary = Color(0xFFF5BF48),
    onSecondary = Color(0xFF412D00),
    secondaryContainer = Color(0xFF5E4300),
    onSecondaryContainer = Color(0xFFFFDF9B),
    tertiary = Color(0xFF80D4DA),
    onTertiary = Color(0xFF00363A),
    tertiaryContainer = Color(0xFF004F53),
    onTertiaryContainer = Color(0xFF9CF0F6),
    background = Color(0xFF0F1418),
    onBackground = Color(0xFFDFE2E8),
    surface = Color(0xFF0F1418),
    onSurface = Color(0xFFDFE2E8),
    surfaceVariant = Color(0xFF41474D),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceDim = Color(0xFF0F1418),
    surfaceBright = Color(0xFF35393E),
    surfaceContainerLowest = Color(0xFF0A0F13),
    surfaceContainerLow = Color(0xFF181C20),
    surfaceContainer = Color(0xFF1C2024),
    surfaceContainerHigh = Color(0xFF262A2F),
    surfaceContainerHighest = Color(0xFF31353A),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41474D),
    inverseSurface = Color(0xFFDFE2E8),
    inverseOnSurface = Color(0xFF2D3135),
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

// ---------------------------------------------------------------------------
// AUTUMN — "Payîz" · terracotta clay, harvest gold & dusk plum
// ---------------------------------------------------------------------------
internal val AutumnLight = SalnamePalette(
    primary = Color(0xFF9C4221),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF380D00),
    inversePrimary = Color(0xFFFFB59B),
    secondary = Color(0xFF7C5800),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDF9B),
    onSecondaryContainer = Color(0xFF271900),
    tertiary = Color(0xFF6B5778),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF2DAFF),
    onTertiaryContainer = Color(0xFF251431),
    background = Color(0xFFFDF8F6),
    onBackground = Color(0xFF201A18),
    surface = Color(0xFFFDF8F6),
    onSurface = Color(0xFF201A18),
    surfaceVariant = Color(0xFFF5DED6),
    onSurfaceVariant = Color(0xFF53433E),
    surfaceDim = Color(0xFFE2D8D4),
    surfaceBright = Color(0xFFFDF8F6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFBF2EE),
    surfaceContainer = Color(0xFFF5ECE7),
    surfaceContainerHigh = Color(0xFFEFE6E1),
    surfaceContainerHighest = Color(0xFFE9DFDA),
    outline = Color(0xFF85736D),
    outlineVariant = Color(0xFFD8C2BB),
    inverseSurface = Color(0xFF352F2D),
    inverseOnSurface = Color(0xFFFAEEE9),
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

internal val AutumnDark = SalnamePalette(
    primary = Color(0xFFFFB59B),
    onPrimary = Color(0xFF5A1B00),
    primaryContainer = Color(0xFF7E2C0D),
    onPrimaryContainer = Color(0xFFFFDBCF),
    inversePrimary = Color(0xFF9C4221),
    secondary = Color(0xFFF5BF48),
    onSecondary = Color(0xFF412D00),
    secondaryContainer = Color(0xFF5E4300),
    onSecondaryContainer = Color(0xFFFFDF9B),
    tertiary = Color(0xFFD6BEE4),
    onTertiary = Color(0xFF3B2946),
    tertiaryContainer = Color(0xFF52405D),
    onTertiaryContainer = Color(0xFFF2DAFF),
    background = Color(0xFF181210),
    onBackground = Color(0xFFEDE0DC),
    surface = Color(0xFF181210),
    onSurface = Color(0xFFEDE0DC),
    surfaceVariant = Color(0xFF53433E),
    onSurfaceVariant = Color(0xFFD8C2BB),
    surfaceDim = Color(0xFF181210),
    surfaceBright = Color(0xFF3E3735),
    surfaceContainerLowest = Color(0xFF120D0B),
    surfaceContainerLow = Color(0xFF201A18),
    surfaceContainer = Color(0xFF251F1C),
    surfaceContainerHigh = Color(0xFF302926),
    surfaceContainerHighest = Color(0xFF3B3431),
    outline = Color(0xFFA08C86),
    outlineVariant = Color(0xFF53433E),
    inverseSurface = Color(0xFFEDE0DC),
    inverseOnSurface = Color(0xFF352F2D),
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

// ---------------------------------------------------------------------------
// WINTER — "Zivistan" · royal ice blue, frozen teal & aurora lavender
// ---------------------------------------------------------------------------
internal val WinterLight = SalnamePalette(
    primary = Color(0xFF3F5F90),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF001B3D),
    inversePrimary = Color(0xFFA9C7FF),
    secondary = Color(0xFF4A6267),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE7EC),
    onSecondaryContainer = Color(0xFF051F23),
    tertiary = Color(0xFF5A5D72),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDFE1F9),
    onTertiaryContainer = Color(0xFF171A2C),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E),
    surfaceDim = Color(0xFFD8DAE0),
    surfaceBright = Color(0xFFF8F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    surfaceContainerHighest = Color(0xFFE0E2E9),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    inverseSurface = Color(0xFF2F3033),
    inverseOnSurface = Color(0xFFF0F0F4),
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

internal val WinterDark = SalnamePalette(
    primary = Color(0xFFA9C7FF),
    onPrimary = Color(0xFF002F64),
    primaryContainer = Color(0xFF1F4775),
    onPrimaryContainer = Color(0xFFD6E3FF),
    inversePrimary = Color(0xFF3F5F90),
    secondary = Color(0xFFB1CBD1),
    onSecondary = Color(0xFF1C3438),
    secondaryContainer = Color(0xFF334B50),
    onSecondaryContainer = Color(0xFFCDE7EC),
    tertiary = Color(0xFFC3C5DD),
    onTertiary = Color(0xFF2C2F42),
    tertiaryContainer = Color(0xFF424659),
    onTertiaryContainer = Color(0xFFDFE1F9),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    surfaceDim = Color(0xFF111318),
    surfaceBright = Color(0xFF37393E),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF1A1C20),
    surfaceContainer = Color(0xFF1E2024),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    inverseSurface = Color(0xFFE2E2E6),
    inverseOnSurface = Color(0xFF2F3033),
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

// ---------------------------------------------------------------------------
// NIGHT — "Şev" · dedicated black & gold night theme
//
// Used whenever the app-wide night mode is enabled, independent of the
// selected season. Deep obsidian surfaces with warm gold accents.
// ---------------------------------------------------------------------------
/** Vertical green gradient painted behind the whole UI in night mode:
 *  lighter pine at the top fading into deep forest green at the bottom. */
val NightGradientTop = Color(0xFF1E5737)
val NightGradientMid = Color(0xFF0C2E1D)
val NightGradientBottom = Color(0xFF04140B)

/** Vertical green gradient painted behind the whole UI in night mode. */
val NightBackgroundGradient: Brush
    get() = Brush.verticalGradient(
        0.00f to NightGradientTop,
        0.50f to NightGradientMid,
        1.00f to NightGradientBottom
    )

internal val NightPalette = SalnamePalette(
    primary = Color(0xFFF3C969),
    onPrimary = Color(0xFF3B2C00),
    primaryContainer = Color(0xFF544000),
    onPrimaryContainer = Color(0xFFFFE2A3),
    inversePrimary = Color(0xFF7A5B00),
    secondary = Color(0xFFD9C38C),
    onSecondary = Color(0xFF3A2E10),
    secondaryContainer = Color(0xFF4A3B18),
    onSecondaryContainer = Color(0xFFF8E3B6),
    tertiary = Color(0xFFE8B08A),
    onTertiary = Color(0xFF4A2800),
    tertiaryContainer = Color(0xFF6A3E12),
    onTertiaryContainer = Color(0xFFFFDCC0),
    background = Color(0xFF06170F),
    onBackground = Color(0xFFF4EAD8),
    surface = Color(0xFF081A11),
    onSurface = Color(0xFFF4EAD8),
    surfaceVariant = Color(0xFF2A241B),
    onSurfaceVariant = Color(0xFFD6C9B3),
    surfaceDim = Color(0xFF04140B),
    surfaceBright = Color(0xFF24563A),
    surfaceContainerLowest = Color(0xFF050403),
    surfaceContainerLow = Color(0xFF12100C),
    surfaceContainer = Color(0xFF17140F),
    surfaceContainerHigh = Color(0xFF221D15),
    surfaceContainerHighest = Color(0xFF2C251B),
    outline = Color(0xFF9C8E77),
    outlineVariant = Color(0xFF3D362A),
    inverseSurface = Color(0xFFF4EAD8),
    inverseOnSurface = Color(0xFF332C1F),
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

// ---------------------------------------------------------------------------
// DARK BACKGROUND GRADIENTS (day & night)
//
// Every theme paints a deep, fully dark vertical gradient behind the whole UI,
// just like the night theme. Each season keeps its own hue identity while the
// lowest stop fades into near-black.
// ---------------------------------------------------------------------------

/** Warm ivory used for text and icons placed directly on a dark gradient. */
val SalnameOnGradient = Color(0xFFF6F1E6)

private val SpringGradientTop = Color(0xFF1C4F30)
private val SpringGradientMid = Color(0xFF0E2A19)
private val SpringGradientBottom = Color(0xFF06150D)

private val SummerGradientTop = Color(0xFF17496E)
private val SummerGradientMid = Color(0xFF0D263C)
private val SummerGradientBottom = Color(0xFF06131F)

private val AutumnGradientTop = Color(0xFF5C3419)
private val AutumnGradientMid = Color(0xFF2E1A0D)
private val AutumnGradientBottom = Color(0xFF150C06)

private val WinterGradientTop = Color(0xFF263B6E)
private val WinterGradientMid = Color(0xFF15223F)
private val WinterGradientBottom = Color(0xFF0A1022)

/** Vertical background gradient matching the identity of each season. */
fun AppThemeMode.dayBackgroundGradient(): Brush = when (this.resolveSeason()) {
    AppThemeMode.SPRING -> Brush.verticalGradient(
        0.00f to SpringGradientTop,
        0.50f to SpringGradientMid,
        1.00f to SpringGradientBottom
    )
    AppThemeMode.SUMMER -> Brush.verticalGradient(
        0.00f to SummerGradientTop,
        0.50f to SummerGradientMid,
        1.00f to SummerGradientBottom
    )
    AppThemeMode.AUTUMN -> Brush.verticalGradient(
        0.00f to AutumnGradientTop,
        0.50f to AutumnGradientMid,
        1.00f to AutumnGradientBottom
    )
    AppThemeMode.WINTER -> Brush.verticalGradient(
        0.00f to WinterGradientTop,
        0.50f to WinterGradientMid,
        1.00f to WinterGradientBottom
    )
    AppThemeMode.AUTO -> Brush.verticalGradient(
        0.00f to SpringGradientTop,
        0.50f to SpringGradientMid,
        1.00f to SpringGradientBottom
    )
}

// ---------------------------------------------------------------------------
// SEASON LOOKUP
// ---------------------------------------------------------------------------

/** Light palette for the given season. */
internal fun AppThemeMode.lightPalette(): SalnamePalette = when (this.resolveSeason()) {
    AppThemeMode.SPRING -> SpringLight
    AppThemeMode.SUMMER -> SummerLight
    AppThemeMode.AUTUMN -> AutumnLight
    AppThemeMode.WINTER -> WinterLight
    AppThemeMode.AUTO -> SpringLight
}

/** Dark palette for the given season. */
internal fun AppThemeMode.darkPalette(): SalnamePalette = when (this.resolveSeason()) {
    AppThemeMode.SPRING -> SpringDark
    AppThemeMode.SUMMER -> SummerDark
    AppThemeMode.AUTUMN -> AutumnDark
    AppThemeMode.WINTER -> WinterDark
    AppThemeMode.AUTO -> SpringDark
}

/**
 * Primary / secondary / tertiary seed colors of a season, in the given
 * brightness. Used by the theme picker to render a palette preview.
 */
fun AppThemeMode.previewColors(dark: Boolean = false): List<Color> {
    val resolved = this.resolveSeason()
    val palette = if (dark) resolved.darkPalette() else resolved.lightPalette()
    return listOf(palette.primary, palette.secondary, palette.tertiary)
}
