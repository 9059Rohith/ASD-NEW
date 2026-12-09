package com.team96.speakeasy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SpeakEasyColors = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF14634F),
    onPrimary = CloudWhite,
    secondary = Pink,
    onSecondary = CloudWhite,
    tertiary = Teal,
    background = CloudWhite,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    primaryContainer = Lemon,
    onPrimaryContainer = InkDark,
)

@Composable
fun SpeakEasyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpeakEasyColors,
        typography = AppTypography,
        content = content
    )
}
