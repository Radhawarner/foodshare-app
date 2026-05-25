package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = OrangeSecondary,
    secondary = AccentGold,
    tertiary = NavyPrimary,
    background = DarkBackground,
    surface = DarkSurface,
    primaryContainer = PrimaryContainerDark,
    secondaryContainer = SecondaryContainerDark,
    onPrimary = DarkBackground,
    onSecondary = DarkBackground,
    onBackground = LightSurface,
    onSurface = LightSurface
)

private val LightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    secondary = OrangeSecondary,
    tertiary = AccentGold,
    background = LightBackground,
    surface = LightSurface,
    primaryContainer = PrimaryContainerLight,
    secondaryContainer = SecondaryContainerLight,
    onPrimary = LightSurface,
    onSecondary = LightSurface,
    onBackground = NavyPrimary,
    onSurface = NavyPrimary
)

@Composable
fun MyApplicationTheme(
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
