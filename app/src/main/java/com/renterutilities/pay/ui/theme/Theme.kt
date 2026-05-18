package com.renterutilities.pay.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BluePrimary = Color(0xFF1B5E88)
private val BlueSecondary = Color(0xFF4A90B8)
private val SurfaceTint = Color(0xFFE8F4FA)

private val LightColors = lightColorScheme(
    primary = BluePrimary,
    secondary = BlueSecondary,
    tertiary = Color(0xFF2E7D4F),
    background = Color(0xFFF6FAFC),
    surface = Color.White,
    surfaceVariant = SurfaceTint,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8ECAE6),
    secondary = Color(0xFFB8DFF0),
    tertiary = Color(0xFF81C784),
)

@Composable
fun RenterUtilitiesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
