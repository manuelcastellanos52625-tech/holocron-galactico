package com.mpepe.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Amarillo = Color(0xFFFFE81F)

private val Colores = darkColorScheme(
    primary = Amarillo,
    onPrimary = Color.Black,
    secondary = Amarillo,
    background = Color(0xFF0B0C10),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF0B0C10),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF1C1E26),
    onSurfaceVariant = Color(0xFFC9CAD1)
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = content)
}
