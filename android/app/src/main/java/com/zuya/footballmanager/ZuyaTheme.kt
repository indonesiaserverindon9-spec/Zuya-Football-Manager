package com.zuya.footballmanager

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ZuyaColors {
    val BgCanvas = Color(0xFF0B1218)
    val BgSurface = Color(0xFF121C25)
    val BgElevated = Color(0xFF17232E)
    val PitchGreen = Color(0xFF0F4B2D)
    val Emerald = Color(0xFF10B981)
    val Gold = Color(0xFFF59E0B)
    val Crimson = Color(0xFFEF4444)
    val Sky = Color(0xFF38BDF8)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextMuted = Color(0xFF94A3B8)
    val Hairline = Color(0x14FFFFFF)
}

private val ZuyaDarkScheme = darkColorScheme(
    primary = ZuyaColors.Emerald,
    secondary = ZuyaColors.Gold,
    background = ZuyaColors.BgCanvas,
    surface = ZuyaColors.BgSurface,
    onPrimary = Color.White,
    onSecondary = Color(0xFF0B1218),
    onBackground = ZuyaColors.TextPrimary,
    onSurface = ZuyaColors.TextPrimary
)

@Composable
fun ZuyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ZuyaDarkScheme,
        content = content
    )
}
