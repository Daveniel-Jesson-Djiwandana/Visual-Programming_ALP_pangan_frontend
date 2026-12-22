package com.davenieljessondjiwandana.vp_alp_android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Teal = Color(0xFF0E7C86)
private val TealMuda = Color(0xFFD9EEEC)
private val Ink = Color(0xFF10201F)
private val Abu = Color(0xFF56696A)

// Hanya tema terang. Warna mengikuti aplikasi, bukan wallpaper HP.
private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealMuda,
    onPrimaryContainer = Ink,
    secondaryContainer = TealMuda,
    onSecondaryContainer = Ink,
    background = TealMuda,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    onSurfaceVariant = Abu,
    outline = Color(0xFF7C9291),
    outlineVariant = Color(0xFFDCE6E5),
    error = Color(0xFFB3261E),
)

@Composable
fun VP_ALP_AndroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content,
    )
}
