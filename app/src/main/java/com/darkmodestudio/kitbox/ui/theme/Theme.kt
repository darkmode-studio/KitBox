package com.darkmodestudio.kitbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.darkmodestudio.kitbox.model.ToolCategory

private val DarkColors = darkColorScheme(
    primary = Color(0xFF73A2FA),
    onPrimary = Color(0xFF0A1424),
    primaryContainer = Color(0xFF1A2D4D),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Color(0xFF74C69D),
    onSecondary = Color(0xFF0A2418),
    secondaryContainer = Color(0xFF1A3628),
    onSecondaryContainer = Color(0xFFCDEEE0),
    tertiary = Color(0xFFF4A261),
    background = Color(0xFF0B0E14),
    surface = Color(0xFF131822),
    surfaceVariant = Color(0xFF1C2331),
    outlineVariant = Color(0xFF283142),
    onBackground = Color(0xFFF3F4F6),
    onSurface = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF9CA7BA)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF6F7FB),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECEFF6),
    outlineVariant = Color(0xFFD7DEE9),
    onBackground = Color(0xFF111827),
    onSurface = Color(0xFF111827),
    onSurfaceVariant = Color(0xFF5B6474)
)

fun categoryAccentColor(category: ToolCategory, darkTheme: Boolean): Color = when (category) {
    ToolCategory.PDF -> if (darkTheme) Color(0xFFF87171) else Color(0xFFDC2626)
    ToolCategory.IMAGE -> if (darkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
    ToolCategory.DATA_DEV -> if (darkTheme) Color(0xFF34D399) else Color(0xFF059669)
    ToolCategory.UTILITIES -> if (darkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
    ToolCategory.ANIME_STUDIO -> if (darkTheme) Color(0xFFC084FC) else Color(0xFF7C3AED)
}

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
