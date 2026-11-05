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

// Bảng màu Deep Midnight Navy cho chế độ tối.
val DarkCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFF071120),           // Nền chính Midnight Navy tối sâu
    cyberSurface = Color(0xFF0F2138),         // Thẻ nổi Dark Navy
    cyberSurfaceLight = Color(0xFF183152),    // Bề mặt phụ Slate Navy
    cyberPrimary = Color(0xFF7CC2FF),         // Sky Ice Blue nổi bật trên nền tối
    cyberSecondary = Color(0xFF60A5FA),       // Royal Sky Blue
    cyberAccent = Color(0xFFFF8A80),          // Đỏ Coral sáng (Tim, cảnh báo)
    cyberYellow = Color(0xFFFBBF24),          // Vàng Amber (XP, Streak)
    cyberPink = Color(0xFF38BDF8),            // Xanh Cyan sáng (Điểm nhấn phụ)
    cyberText = Color(0xFFF0F6FC),            // Trắng băng dễ đọc
    cyberMuted = Color(0xFF94A8C4),           // Xám lam nhạt
    keycapShadow = Color(0xFF040B14),         // Bóng đổ sâu
    systemProgressStart = Color(0xFF2563EB),  // Gradient Royal Blue
    systemProgressEnd = Color(0xFF7CC2FF)     // Gradient Sky Blue
)

// Bảng màu High-Contrast Clean Modern UI (Deep Navy & Soft Ice Blue trên nền Trắng).
val LightCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFFF5F8FC),           // Nền chính Trắng xám lạnh tinh khiết
    cyberSurface = Color(0xFFFFFFFF),         // Thẻ nổi Trắng tinh khiết
    cyberSurfaceLight = Color(0xFFE6F0FB),    // Bề mặt phụ Xanh Băng nhạt (Soft Ice Blue)
    cyberPrimary = Color(0xFF0B2240),         // Màu chủ đạo Xanh Navy Đậm (Deep Midnight Navy)
    cyberSecondary = Color(0xFF2563EB),       // Xanh Royal lam sáng (tiến độ, liên kết)
    cyberAccent = Color(0xFFDC2626),          // Đỏ Coral (Tim, báo lỗi)
    cyberYellow = Color(0xFFD97706),          // Vàng Amber đậm (Streak, XP)
    cyberPink = Color(0xFF0284C7),            // Xanh Ocean (Hiệu ứng, huy hiệu)
    cyberText = Color(0xFF0B1E3B),            // Chữ chính Xanh Đen Navy sắc nét
    cyberMuted = Color(0xFF5E718D),           // Chữ phụ Xám xanh Slate
    keycapShadow = Color(0xFFD0E0F2),         // Bóng đổ xanh băng dịu
    systemProgressStart = Color(0xFF0B2240),  // Gradient Deep Navy
    systemProgressEnd = Color(0xFF2563EB)     // Gradient Royal Blue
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
