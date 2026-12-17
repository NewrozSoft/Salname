package com.newrozSoft.rojhejmer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private fun luxuryDarkColorScheme() = darkColorScheme(
    primary = LuxuryDarkPrimary,
    secondary = KurdishSunGold,
    background = LuxuryDarkBackground,
    surface = LuxuryDarkSurface,
    surfaceVariant = Color(0xFF222733),
    primaryContainer = Color(0xFF2D2410),
    onPrimaryContainer = Color(0xFFFFE082)
)

private fun luxuryLightColorScheme() = lightColorScheme(
    primary = LuxuryLightPrimary,
    secondary = KurdishSunGold,
    background = LuxuryLightBackground,
    surface = LuxuryLightSurface,
    surfaceVariant = Color(0xFFF0EFEA),
    primaryContainer = Color(0xFFFFF8E1),
    onPrimaryContainer = Color(0xFF5D4037)
)

@Composable
fun SalnameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) luxuryDarkColorScheme() else luxuryLightColorScheme(),
        typography = Typography,
        content = content
    )
}

/** Forces a dark palette for a specific section of the UI (mixed light/dark theme). */
@Composable
fun SalnameDarkSection(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = luxuryDarkColorScheme(),
        typography = Typography,
        content = content
    )
}

/** Forces a light palette for a specific section of the UI (mixed light/dark theme). */
@Composable
fun SalnameLightSection(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = luxuryLightColorScheme(),
        typography = Typography,
        content = content
    )
}
