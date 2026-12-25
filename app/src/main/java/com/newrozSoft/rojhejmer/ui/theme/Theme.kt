package com.newrozSoft.rojhejmer.ui.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

// ---------------------------------------------------------------------------
// SALNAME THEME
//
// One seasonal palette → one Material 3 ColorScheme. All 36 M3 color roles are
// mapped (including the surface-container tonal scale) so components can rely
// purely on MaterialTheme.colorScheme without hard-coded colors.
// ---------------------------------------------------------------------------

private fun SalnamePalette.toColorScheme(isDark: Boolean): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = primary,
        surfaceDim = surfaceDim,
        surfaceBright = surfaceBright,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outline = outline,
        outlineVariant = outlineVariant,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        scrim = scrim
    )
}

/** Resolves the full Material 3 color scheme for a season and brightness. */
fun getSeasonalColorScheme(
    themeMode: AppThemeMode,
    darkTheme: Boolean
): ColorScheme {
    val palette = if (darkTheme) themeMode.darkPalette() else themeMode.lightPalette()
    return palette.toColorScheme(isDark = darkTheme)
}

/** The dedicated black & gold night-mode scheme, shared by all four seasons. */
fun getNightColorScheme(): ColorScheme = NightPalette.toColorScheme(isDark = true)

/** True while the app-wide night mode (black & gold theme) is active. */
val LocalSalnameNightMode = staticCompositionLocalOf { false }

@Composable
fun SalnameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: AppThemeMode = AppThemeMode.AUTO,
    content: @Composable () -> Unit
) {
    // Night mode always uses the dedicated black & gold palette, while the
    // selected season keeps driving the daytime palette.
    val colorScheme = remember(themeMode, darkTheme) {
        if (darkTheme) getNightColorScheme() else getSeasonalColorScheme(themeMode, false)
    }

    SyncSystemBars(darkTheme = darkTheme)

    val currentDensity = LocalDensity.current
    val density = remember(currentDensity) {
        Density(
            density = currentDensity.density,
            fontScale = currentDensity.fontScale.coerceIn(0.8f, 1.15f)
        )
    }

    CompositionLocalProvider(
        LocalSalnameNightMode provides darkTheme,
        LocalDensity provides density
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SalnameTypography,
            shapes = SalnameShapes,
            content = content
        )
    }
}

/**
 * Keeps status/navigation bar icons readable when the user overrides the
 * system dark mode from the in-app theme settings.
 */
@Composable
private fun SyncSystemBars(darkTheme: Boolean) {
    val view = LocalView.current
    val activity = LocalActivity.current
    if (view.isInEditMode || activity == null) return

    SideEffect {
        val window = activity.window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}

/**
 * Forces a dark palette for a specific section of the UI.
 * In night mode this resolves to the black & gold night palette; otherwise it
 * uses the active season's dark tonal palette.
 */
@Composable
fun SalnameDarkSection(
    themeMode: AppThemeMode = AppThemeMode.SPRING,
    content: @Composable () -> Unit
) {
    val nightMode = LocalSalnameNightMode.current
    val colorScheme = remember(themeMode, nightMode) {
        if (nightMode) getNightColorScheme() else getSeasonalColorScheme(themeMode, darkTheme = true)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SalnameTypography,
        shapes = SalnameShapes,
        content = content
    )
}

/**
 * Forces a light palette for a specific section of the UI.
 * In night mode the section stays dark (black & gold) so the whole screen
 * remains in the night theme.
 */
@Composable
fun SalnameLightSection(
    themeMode: AppThemeMode = AppThemeMode.SPRING,
    content: @Composable () -> Unit
) {
    val nightMode = LocalSalnameNightMode.current
    val colorScheme = remember(themeMode, nightMode) {
        if (nightMode) getNightColorScheme() else getSeasonalColorScheme(themeMode, darkTheme = false)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SalnameTypography,
        shapes = SalnameShapes,
        content = content
    )
}
