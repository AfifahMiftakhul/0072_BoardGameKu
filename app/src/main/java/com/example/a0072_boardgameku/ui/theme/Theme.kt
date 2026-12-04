package com.example.a0072_boardgameku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BoardGameKuDarkColorScheme = darkColorScheme(
    primary = AquaGreen,
    onPrimary = DarkNavy,

    secondary = Ocean,
    onSecondary = White,

    tertiary = AquaGreen,
    onTertiary = DarkNavy,

    background = DarkNavy,
    onBackground = White,

    surface = Ocean,
    onSurface = White,

    surfaceVariant = Color(0xFF315985),
    onSurfaceVariant = White,

    outline = Color(0xFF8EA8C7),
    outlineVariant = Color(0xFF55769C),

    error = Color(0xFFFF6B6B),
    onError = White
)

@Composable
fun _0072_BoardGameKuTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BoardGameKuDarkColorScheme,
        typography = Typography,
        content = content
    )
}