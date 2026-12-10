package com.mireproductor.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B0914)
val SurfaceDark = Color(0xFF1A162B)
val AccentPurple = Color(0xFFBB86FC)
val AccentPink = Color(0xFFFF79C6)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB3ACC9)

private val DarkColors = darkColorScheme(
    primary = AccentPurple,
    secondary = AccentPink,
    background = BgDark,
    surface = SurfaceDark,
    onPrimary = Color.Black,
    onSurface = TextPrimary
)

@Composable
fun MusicProTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
