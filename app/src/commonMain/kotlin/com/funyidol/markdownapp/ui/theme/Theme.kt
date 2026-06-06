package com.funyidol.markdownapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = InkBlueDark,
    secondary = MarginTealDark,
    tertiary = HighlighterAmberDark,
    background = PageBgDark,
    surface = CardSurfaceDark,
    surfaceContainerLow = SidebarBgDark,
    onPrimary = OnInkBlueDark,
    onSecondary = OnMarginTealDark,
    onBackground = OnPageBgDark,
    onSurface = OnCardSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = InkBlueLight,
    secondary = MarginTealLight,
    tertiary = HighlighterAmberLight,
    background = PageBgLight,
    surface = CardSurfaceLight,
    surfaceContainerLow = SidebarBgLight,
    onPrimary = OnInkBlueLight,
    onSecondary = OnMarginTealLight,
    onBackground = OnPageBgLight,
    onSurface = OnCardSurfaceLight
)

@Composable
fun MarkdownAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
