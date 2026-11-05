package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.dp

// ============================================================================
// FILE: Theme.kt
// MÔ TẢ: Cấu hình và áp dụng Theme cho toàn bộ ứng dụng.
//
// THIẾT KẾ:
//   - Cung cấp 2 bảng màu: DarkCyberColors (chế độ tối) và LightCyberColors thân thiện.
//   - Sử dụng CompositionLocalProvider để "inject" bảng màu vào Composition Tree.
//   - Kết hợp cả MaterialTheme (cho Material3 components mặc định) và
//     hệ thống màu tùy chỉnh CodeLingoColors (cho components riêng).
//
// CÁCH SỬ DỤNG:
//   MyApplicationTheme(isDarkTheme = viewModel.isDarkMode) {
//       // Bên trong, mọi Composable đều truy cập được CyberPrimary, CyberText...
//   }
// ============================================================================

// Bảng màu xanh dịu cho chế độ tối.
val DarkCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFF14231D),
    cyberSurface = Color(0xFF20352A),
    cyberSurfaceLight = Color(0xFF2D4437),
    cyberPrimary = Color(0xFF9BD5AD),
    cyberSecondary = Color(0xFFAFC9F2),
    cyberAccent = Color(0xFFFFB4AB),
    cyberYellow = Color(0xFFECC780),
    cyberPink = Color(0xFFD8B5DE),
    cyberText = Color(0xFFEDF4ED),
    cyberMuted = Color(0xFFB3C5B7),
    keycapShadow = Color(0xFF0E1B15),
    systemProgressStart = Color(0xFF9BD5AD),
    systemProgressEnd = Color(0xFF7EBE98)
)

// Nền sáng nhẹ, thẻ trắng và màu xanh lá chủ đạo.
val LightCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFFF4F8F2),
    cyberSurface = Color(0xFFFFFFFF),
    cyberSurfaceLight = Color(0xFFE6F1E5),
    cyberPrimary = Color(0xFF326B46),
    cyberSecondary = Color(0xFF42658F),
    cyberAccent = Color(0xFFB3403E),
    cyberYellow = Color(0xFF8A5C16),
    cyberPink = Color(0xFF89508D),
    cyberText = Color(0xFF23382B),
    cyberMuted = Color(0xFF586A5D),
    keycapShadow = Color(0xFFCFDECA),
    systemProgressStart = Color(0xFF568965),
    systemProgressEnd = Color(0xFF326B46)
)

/**
 * [MyApplicationTheme] - Composable gốc áp dụng Theme cho toàn bộ ứng dụng.
 *
 * @param isDarkTheme true = Dark Mode, false = Light Mode. Mặc định false.
 * @param content Nội dung UI con bên trong theme.
 *
 * Hoạt động:
 * 1. Chọn bảng màu tùy chỉnh (CodeLingoColors) dựa trên isDarkTheme.
 * 2. Cung cấp (provide) bảng màu vào CompositionLocal tree → mọi component con
 *    có thể truy cập thông qua CyberPrimary, CyberText...
 * 3. Đồng thời cấu hình MaterialTheme với colorScheme tương ứng
 *    → Đảm bảo Material3 components (AlertDialog, Snackbar...) cũng đúng màu.
 */
@Composable
fun MyApplicationTheme(
    isDarkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Chọn bảng màu tùy chỉnh theo theme
    val colors = if (isDarkTheme) DarkCyberColors else LightCyberColors
    
    // Cấu hình MaterialTheme colorScheme làm fallback cho Material3 components
    // (ví dụ: AlertDialog, Snackbar, TextField sẽ dùng palette này)
    val materialColorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = DarkCyberColors.cyberPrimary,
            secondary = DarkCyberColors.cyberSecondary,
            background = DarkCyberColors.cyberBlack,
            surface = DarkCyberColors.cyberSurface,
            onBackground = DarkCyberColors.cyberText,
            onSurface = DarkCyberColors.cyberText,
            error = DarkCyberColors.cyberAccent,
            onPrimary = DarkCyberColors.cyberBlack,
            onSecondary = DarkCyberColors.cyberBlack,
            secondaryContainer = DarkCyberColors.cyberSurfaceLight,
            onSecondaryContainer = DarkCyberColors.cyberText,
            tertiary = DarkCyberColors.cyberYellow,
            onTertiary = DarkCyberColors.cyberBlack,
            tertiaryContainer = DarkCyberColors.cyberSurfaceLight,
            onTertiaryContainer = DarkCyberColors.cyberText,
            onError = DarkCyberColors.cyberBlack,
            errorContainer = Color(0xFF522F2C),
            onErrorContainer = DarkCyberColors.cyberAccent,
            primaryContainer = DarkCyberColors.cyberSurfaceLight,
            onPrimaryContainer = DarkCyberColors.cyberText,
            surfaceVariant = DarkCyberColors.cyberSurfaceLight,
            onSurfaceVariant = DarkCyberColors.cyberMuted,
            outline = DarkCyberColors.cyberMuted,
            outlineVariant = DarkCyberColors.cyberSurfaceLight
        )
    } else {
        lightColorScheme(
            primary = LightCyberColors.cyberPrimary,
            secondary = LightCyberColors.cyberSecondary,
            background = LightCyberColors.cyberBlack,
            surface = LightCyberColors.cyberSurface,
            onBackground = LightCyberColors.cyberText,
            onSurface = LightCyberColors.cyberText,
            error = LightCyberColors.cyberAccent,
            onPrimary = Color.White,
            onSecondary = Color.White,
            secondaryContainer = LightCyberColors.cyberSurfaceLight,
            onSecondaryContainer = LightCyberColors.cyberText,
            tertiary = LightCyberColors.cyberYellow,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFF1D8),
            onTertiaryContainer = LightCyberColors.cyberYellow,
            onError = Color.White,
            errorContainer = Color(0xFFFBEAE8),
            onErrorContainer = LightCyberColors.cyberAccent,
            primaryContainer = LightCyberColors.cyberSurfaceLight,
            onPrimaryContainer = LightCyberColors.cyberText,
            surfaceVariant = LightCyberColors.cyberSurfaceLight,
            onSurfaceVariant = LightCyberColors.cyberMuted,
            outline = LightCyberColors.cyberMuted,
            outlineVariant = LightCyberColors.cyberSurfaceLight
        )
    }

    // Cung cấp bảng màu tùy chỉnh vào Composition Tree
    // → Mọi Composable con đều có thể đọc LocalCodeLingoColors.current
    CompositionLocalProvider(
        LocalCodeLingoColors provides colors,
        LocalDarkTheme provides isDarkTheme
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(8.dp),
                small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(20.dp),
                large = RoundedCornerShape(24.dp),
                extraLarge = RoundedCornerShape(32.dp)
            ),
            content = content
        )
    }
}

private val LocalDarkTheme = compositionLocalOf { false }
val IsDarkTheme: Boolean @Composable get() = LocalDarkTheme.current
