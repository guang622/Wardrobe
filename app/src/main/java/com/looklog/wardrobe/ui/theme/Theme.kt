package com.looklog.wardrobe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary          = Black,
    onPrimary        = White,
    primaryContainer = Gray100,
    onPrimaryContainer = Gray900,
    secondary        = Gray700,
    onSecondary      = White,
    secondaryContainer = Gray200,
    onSecondaryContainer = Gray900,
    tertiary         = Gray500,
    background       = White,
    onBackground     = Gray900,
    surface          = White,
    onSurface        = Gray900,
    surfaceVariant   = Gray100,
    onSurfaceVariant = Gray700,
    outline          = Gray200,
    outlineVariant   = Gray200
)

private val DarkColors = darkColorScheme(
    primary          = White,
    onPrimary        = Gray900,
    primaryContainer = Gray700,
    onPrimaryContainer = White,
    secondary        = Gray400,
    onSecondary      = Gray900,
    secondaryContainer = Gray700,
    onSecondaryContainer = White,
    tertiary         = Gray400,
    background       = Gray900,
    onBackground     = White,
    surface          = Gray900,
    onSurface        = White,
    surfaceVariant   = Color(0xFF2C2C2E),
    onSurfaceVariant = Gray400,
    outline          = Gray700,
    outlineVariant   = Gray700
)

@Composable
fun WardrobeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = WardrobeTypography,
        content = content
    )
}
