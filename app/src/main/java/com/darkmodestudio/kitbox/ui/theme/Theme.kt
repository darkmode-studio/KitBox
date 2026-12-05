package com.darkmodestudio.kitbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF73A2FA),
    onPrimary = Color(0xFF0A1424),
    secondary = Color(0xFF879F92),
    background = Color(0xFF0F1115),
    surface = Color(0xFF161A22),
    surfaceVariant = Color(0xFF1E2430),
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFF3F4F6)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2B6CB0),
    onPrimary = Color.White,
    secondary = Color(0xFF5D7A6B),
    background = Color(0xFFF5F5F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9E9E4),
    onBackground = Color(0xFF14161A),
    onSurface = Color(0xFF14161A)
)

@Composable
fun KitBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
