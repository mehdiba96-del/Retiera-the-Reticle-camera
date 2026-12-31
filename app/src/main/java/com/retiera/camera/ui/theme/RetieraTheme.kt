package com.retiera.camera.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RetieraNavy = Color(0xFF0F2942)
val RetieraAmber = Color(0xFFE07A2E)
val RetieraBackground = Color(0xFF0A0F16)
val RetieraSurface = Color(0xFF141D28)
val RetieraSurfaceVariant = Color(0xFF1F2B3A)
val RetieraMatchGreen = Color(0xFF2ECC71)

private val RetieraDarkScheme = darkColorScheme(
    primary = RetieraAmber,
    onPrimary = Color.White,
    secondary = Color(0xFF5FA8D3),
    onSecondary = Color(0xFF061624),
    background = RetieraBackground,
    onBackground = Color(0xFFF2F5F8),
    surface = RetieraSurface,
    onSurface = Color(0xFFF2F5F8),
    surfaceVariant = RetieraSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C0CE)
)

@Composable
fun RetieraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RetieraDarkScheme,
        content = content
    )
}
