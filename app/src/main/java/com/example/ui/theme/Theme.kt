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
    cyberBlack = Color(0xFFE0E7FF),         // Màu nền Pastel (Indigo 100) để làm nổi bật lớp kính Trắng
    cyberSurface = Color(0xFFFFFFFF),       // Thẻ nổi màu Trắng (White)
    cyberSurfaceLight = Color(0xFFEEF2FF),  // Thẻ chìm (Indigo 50)
    cyberPrimary = Color(0xFF4F46E5),       // Màu Tím Neon đậm (Indigo 600)
    cyberSecondary = Color(0xFF059669),     // Xanh lá đậm (Emerald 600)
    cyberAccent = Color(0xFFE11D48),        // Đỏ hồng đậm (Rose 600)
    cyberYellow = Color(0xFFD97706),        // Cam đậm (Amber 600)
    cyberPink = Color(0xFFC026D3),          // Hồng đậm (Fuchsia 600)
    cyberText = Color(0xFF0F172A),          // Đen nhám (Slate 900)
    cyberMuted = Color(0xFF64748B),         // Xám nhạt (Slate 500)
    keycapShadow = Color(0xFFCBD5E1),       // Bóng đổ
    systemProgressStart = Color(0xFF6366F1),// Tím Neon nhạt
    systemProgressEnd = Color(0xFF3B82F6)   // Xanh Neon nhạt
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
