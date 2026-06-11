package com.dosemate.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// High-contrast palette: seniors report washed-out grays as the #1 readability
// problem. Deep blue primary, unambiguous green/red status colors.
private val LightColors = lightColorScheme(
    primary = Color(0xFF0F4C81),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E4F5),
    onPrimaryContainer = Color(0xFF0A2E4E),
    secondary = Color(0xFF1B7A43),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2EEDC),
    onSecondaryContainer = Color(0xFF0B3D20),
    background = Color(0xFFFDFDFB),
    surface = Color.White,
    onSurface = Color(0xFF14181C),
    surfaceVariant = Color(0xFFEDF1F5),
    onSurfaceVariant = Color(0xFF3C444C),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC4E8),
    onPrimary = Color(0xFF0A2E4E),
    primaryContainer = Color(0xFF2D5E8E),
    onPrimaryContainer = Color(0xFFD3E4F5),
    secondary = Color(0xFF8ED7AB),
    onSecondary = Color(0xFF0B3D20),
    secondaryContainer = Color(0xFF1B5A35),
    onSecondaryContainer = Color(0xFFD2EEDC),
    background = Color(0xFF101418),
    surface = Color(0xFF1A2026),
    onSurface = Color(0xFFE6EAEE),
    surfaceVariant = Color(0xFF2A323A),
    onSurfaceVariant = Color(0xFFC2CAD2),
    error = Color(0xFFF2B8B5)
)

// Everything one or two steps larger than Material defaults; this app is read
// at arm's length by older eyes.
private val baseTypography = Typography()
private val SeniorTypography = Typography(
    headlineMedium = baseTypography.headlineMedium.copy(
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = baseTypography.titleLarge.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    titleMedium = baseTypography.titleMedium.copy(
        fontSize = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = baseTypography.bodyLarge.copy(fontSize = 20.sp),
    bodyMedium = baseTypography.bodyMedium.copy(fontSize = 18.sp),
    labelLarge = baseTypography.labelLarge.copy(fontSize = 18.sp)
)

@Composable
fun DoseMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SeniorTypography,
        content = content
    )
}
