package com.phoenix2000.radio.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Charte Phoenix2000 : noir violacé, magenta néon, vert néon. */
object P2K {
    val Bg = Color(0xFF0A000D)
    val BgGlow = Color(0xFF2A0633)
    val Surface = Color(0xFF170420)
    val SurfaceHi = Color(0xFF1D0628)
    val Border = Color(0xFF5A1D63)
    val BorderSoft = Color(0xFF3A0F42)
    val Track = Color(0xFF2A0A33)
    val Magenta = Color(0xFFE040E8)
    val Green = Color(0xFF39FF14)
    val Text = Color(0xFFF3E6F5)
    val Muted = Color(0xFFB9A3BE)
    val Error = Color(0xFFFF6B8B)
}

@Composable
fun PhoenixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = P2K.Magenta,
            onPrimary = P2K.Bg,
            secondary = P2K.Green,
            onSecondary = P2K.Bg,
            background = P2K.Bg,
            onBackground = P2K.Text,
            surface = P2K.Bg,
            onSurface = P2K.Text,
            surfaceVariant = P2K.Surface,
            onSurfaceVariant = P2K.Muted,
            surfaceContainer = P2K.Surface,
            surfaceContainerHigh = P2K.Surface,
            outline = P2K.Border,
            error = P2K.Error,
        ),
        content = content
    )
}
