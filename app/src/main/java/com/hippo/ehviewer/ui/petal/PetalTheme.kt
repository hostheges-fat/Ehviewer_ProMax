package com.hippo.ehviewer.ui.petal

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object PetalPalette {
    val Primary = Color(0xFFA65078)
    val Deep = Color(0xFF7D3B5C)
    val Highlight = Color(0xFFF0859B)
    val Background = Color(0xFFFFF8F7)
    val Card = Color.White
    val Ink = Color(0xFF2A1A22)
    val Muted = Color(0xFF76606B)
    val DarkBackground = Color(0xFF211A21)
    val DarkSurface = Color(0xFF2D242D)
    val DarkText = Color(0xFFF7EFF4)
}
internal val PetalSpring = CubicBezierEasing(0.2f, 1.35f, 0.4f, 1f)
internal val PetalEase = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

@Composable
fun PetalTheme(dark: Boolean, black: Boolean = false, content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(
        primary=PetalPalette.Highlight, onPrimary=Color.White,
        background=if (black) Color.Black else PetalPalette.DarkBackground, onBackground=PetalPalette.DarkText,
        surface=if (black) Color(0xFF080808) else PetalPalette.DarkSurface, onSurface=PetalPalette.DarkText
    ) else lightColorScheme(
        primary=PetalPalette.Primary, onPrimary=Color.White,
        background=PetalPalette.Background, onBackground=PetalPalette.Ink,
        surface=PetalPalette.Card, onSurface=PetalPalette.Ink,
        secondary=PetalPalette.Deep
    )
    MaterialTheme(colorScheme=colors, content=content)
}
