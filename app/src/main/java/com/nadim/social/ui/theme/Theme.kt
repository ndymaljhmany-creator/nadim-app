package com.nadim.social.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Color(0xFF006B63),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF9CF2E6),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF4A635F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD0E8E2),
    onSecondaryContainer = Color(0xFF071F1B),
    background = Color(0xFFF6FAF8),
    onBackground = Color(0xFF171D1B),
    surface = Color(0xFFF6FAF8),
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFDCE5E1),
    onSurfaceVariant = Color(0xFF404945),
    outline = Color(0xFF707A75),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)
private val DarkScheme = darkColorScheme(
    primary = Color(0xFF80D5C9),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFF9CF2E6),
    secondary = Color(0xFFB4CCC6),
    onSecondary = Color(0xFF1F3531),
    secondaryContainer = Color(0xFF364C47),
    onSecondaryContainer = Color(0xFFD0E8E2),
    background = Color(0xFF101513),
    onBackground = Color(0xFFE0E4E1),
    surface = Color(0xFF101513),
    onSurface = Color(0xFFE0E4E1),
    surfaceVariant = Color(0xFF404945),
    onSurfaceVariant = Color(0xFFC0C9C4),
    outline = Color(0xFF8A938E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun NadimTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
}
