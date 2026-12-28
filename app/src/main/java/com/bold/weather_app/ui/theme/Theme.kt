package com.bold.weather_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ActionRed,
    onPrimary = Color.White,
    primaryContainer = ActionRed,
    onPrimaryContainer = Color.White,
    secondaryContainer = NightSurface,
    onSecondaryContainer = CloudBlue,
    background = NightBlue,
    surface = NightSurface,
)

private val LightColorScheme = lightColorScheme(
    primary = ActionRed,
    onPrimary = Color.White,
    primaryContainer = ActionRed,
    onPrimaryContainer = Color.White,
    secondaryContainer = CloudBlue,
    onSecondaryContainer = ToolbarBlue,
    background = Color(0xFFF8FBFF),
    surface = Color.White,
    onBackground = ToolbarBlue,
    onSurface = ToolbarBlue,
)

@Composable
fun WeatherappTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
