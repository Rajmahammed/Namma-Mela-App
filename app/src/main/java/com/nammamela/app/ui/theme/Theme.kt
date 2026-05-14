package com.nammamela.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NammaMelaLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF6D1024),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE2A8),
    onPrimaryContainer = Color(0xFF2B050D),
    secondary = Color(0xFFC58A16),
    onSecondary = Color(0xFF2B050D),
    secondaryContainer = Color(0xFFFFF0C7),
    onSecondaryContainer = Color(0xFF3C2500),
    tertiary = Color(0xFF8A1538),
    onTertiary = Color.White,
    background = Color(0xFFFFF8EA),
    onBackground = Color(0xFF241316),
    surface = Color(0xFFFFFCF4),
    onSurface = Color(0xFF241316),
    surfaceVariant = Color(0xFFFFEBC2),
    onSurfaceVariant = Color(0xFF5D4037),
    outline = Color(0xFFC9A24A),
    error = Color(0xFFB3261E),
    onError = Color.White
)

@Composable
fun NammaMelaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NammaMelaLightColors,
        typography = Typography,
        content = content
    )
}