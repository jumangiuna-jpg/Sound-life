package com.mireproductor.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Ytm {
    val Black = Color(0xFF000000)
    val Bar = Color(0xFF0F0F0F)
    val Surface = Color(0xFF212121)
    val Chip = Color(0x1AFFFFFF)
    val TextHi = Color(0xFFFFFFFF)
    val TextLo = Color(0xFFAAAAAA)
    val Red = Color(0xFFFF0000)
}

private val Scheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    secondary = Ytm.Red,
    background = Ytm.Black,
    surface = Ytm.Surface,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun SoundLifeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
