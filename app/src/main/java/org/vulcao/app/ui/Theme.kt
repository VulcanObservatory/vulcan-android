package org.vulcao.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// AMOLED dark, the same palette as the site: near-black surface, lava orange accent.
private val VulcanColors = darkColorScheme(
    primary = Color(0xFFFF6A00),
    onPrimary = Color(0xFF08080A),
    secondary = Color(0xFFFFB05C),
    background = Color(0xFF08080A),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF08080A),
    onSurface = Color(0xFFF5F5F5),
)

@Composable
fun VulcanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VulcanColors, content = content)
}
