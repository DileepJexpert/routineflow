package com.merapanchang.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warm devotional palette: saffron primary, maroon accents, cream surfaces.
private val LightColors = lightColorScheme(
    primary = Color(0xFFC2410C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE7D6),
    onPrimaryContainer = Color(0xFF5C1A00),
    secondary = Color(0xFF8E2418),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD4),
    onSecondaryContainer = Color(0xFF3F0500),
    background = Color(0xFFFFFBF5),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF221A14),
    surfaceVariant = Color(0xFFF6EBDD),
    onSurfaceVariant = Color(0xFF52443A),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB68F),
    onPrimary = Color(0xFF551F00),
    primaryContainer = Color(0xFF8A3E12),
    onPrimaryContainer = Color(0xFFFFE7D6),
    secondary = Color(0xFFFFB4A6),
    onSecondary = Color(0xFF561E12),
    secondaryContainer = Color(0xFF6E3326),
    onSecondaryContainer = Color(0xFFFFDAD4),
    background = Color(0xFF1B1410),
    surface = Color(0xFF241C16),
    onSurface = Color(0xFFF0E5DC),
    surfaceVariant = Color(0xFF3C3228),
    onSurfaceVariant = Color(0xFFD8C9BB),
    error = Color(0xFFF2B8B5)
)

@Composable
fun MeraPanchangTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
