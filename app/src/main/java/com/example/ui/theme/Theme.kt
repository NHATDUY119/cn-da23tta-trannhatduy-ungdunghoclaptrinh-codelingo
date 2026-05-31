package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val DarkCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFF0A0B0D),
    cyberSurface = Color(0xFF1E1F23),
    cyberSurfaceLight = Color(0xFF2D2E32),
    cyberPrimary = Color(0xFF00F0FF),
    cyberSecondary = Color(0xFF39FF14),
    cyberAccent = Color(0xFFFF3131),
    cyberYellow = Color(0xFFFBBF24),
    cyberPink = Color(0xFFD946EF),
    cyberText = Color(0xFFE2E8F0),
    cyberMuted = Color(0xFF64748B),
    keycapShadow = Color(0xFF141416),
    systemProgressStart = Color(0xFF06B6D4),
    systemProgressEnd = Color(0xFF3B82F6)
)

val LightCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFFF0F4F8),       // Soft light gray background
    cyberSurface = Color(0xFFFFFFFF),       // White surface
    cyberSurfaceLight = Color(0xFFE2E8F0),  // Slightly darker gray for surface variant
    cyberPrimary = Color(0xFF0284C7),       // Deeper cyan/blue for better contrast on white
    cyberSecondary = Color(0xFF16A34A),     // Deeper green for contrast
    cyberAccent = Color(0xFFDC2626),        // Stronger red for errors
    cyberYellow = Color(0xFFD97706),        // Darker amber
    cyberPink = Color(0xFFC026D3),          // Deeper pink
    cyberText = Color(0xFF0F172A),          // Very dark slate for text
    cyberMuted = Color(0xFF64748B),         // Same slate-500 for muted
    keycapShadow = Color(0xFFCBD5E1),       // Light shadow for keycaps
    systemProgressStart = Color(0xFF0EA5E9),
    systemProgressEnd = Color(0xFF2563EB)
)

@Composable
fun MyApplicationTheme(
    isDarkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (isDarkTheme) DarkCyberColors else LightCyberColors
    
    // We provide a fallback MaterialTheme colorScheme just in case standard Material3 components are used
    val materialColorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = DarkCyberColors.cyberPrimary,
            secondary = DarkCyberColors.cyberSecondary,
            background = DarkCyberColors.cyberBlack,
            surface = DarkCyberColors.cyberSurface,
            onBackground = DarkCyberColors.cyberText,
            onSurface = DarkCyberColors.cyberText,
            error = DarkCyberColors.cyberAccent
        )
    } else {
        lightColorScheme(
            primary = LightCyberColors.cyberPrimary,
            secondary = LightCyberColors.cyberSecondary,
            background = LightCyberColors.cyberBlack,
            surface = LightCyberColors.cyberSurface,
            onBackground = LightCyberColors.cyberText,
            onSurface = LightCyberColors.cyberText,
            error = LightCyberColors.cyberAccent
        )
    }

    CompositionLocalProvider(
        LocalCodeLingoColors provides colors
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
