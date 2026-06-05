package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// ============================================================================
// FILE: Theme.kt
// MÔ TẢ: Cấu hình và áp dụng Theme cho toàn bộ ứng dụng.
//
// THIẾT KẾ:
//   - Cung cấp 2 bảng màu: DarkCyberColors (chế độ tối) và LightCyberColors.
//   - Sử dụng CompositionLocalProvider để "inject" bảng màu vào Composition Tree.
//   - Kết hợp cả MaterialTheme (cho Material3 components mặc định) và
//     hệ thống màu tùy chỉnh CodeLingoColors (cho components riêng).
//
// CÁCH SỬ DỤNG:
//   MyApplicationTheme(isDarkTheme = viewModel.isDarkMode) {
//       // Bên trong, mọi Composable đều truy cập được CyberPrimary, CyberText...
//   }
// ============================================================================

// ── Bảng màu chế độ TỐI (Cyberpunk Neon trên nền đen) ──
val DarkCyberColors = CodeLingoColors(
    cyberBlack = Color(0xFF0A0B0D),           // Đen gần tuyệt đối (nền chính)
    cyberSurface = Color(0xFF1E1F23),         // Xám đen (card nổi)
    cyberSurfaceLight = Color(0xFF2D2E32),    // Xám đen nhạt (card chìm)
    cyberPrimary = Color(0xFF00F0FF),         // Cyan Neon rực rỡ (accent chính)
    cyberSecondary = Color(0xFF39FF14),       // Xanh lá Neon (ngôn ngữ C, thành công)
    cyberAccent = Color(0xFFFF3131),          // Đỏ Neon (cảnh báo, mất mạng)
    cyberYellow = Color(0xFFFBBF24),          // Vàng rực (XP, streak, cửa hàng)
    cyberPink = Color(0xFFD946EF),            // Hồng tím Neon (confetti, trang trí)
    cyberText = Color(0xFFE2E8F0),            // Trắng ngà (chữ chính - dễ đọc trên nền tối)
    cyberMuted = Color(0xFF64748B),           // Xám mờ (chữ phụ, hint)
    keycapShadow = Color(0xFF141416),         // Đen đậm (bóng đổ nút KeycapButton)
    systemProgressStart = Color(0xFF06B6D4),  // Cyan nhạt (gradient thanh tiến trình)
    systemProgressEnd = Color(0xFF3B82F6)     // Xanh dương (gradient thanh tiến trình)
)

// ── Bảng màu chế độ SÁNG (Pastel Glassmorphism trên nền trắng) ──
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

/**
 * [MyApplicationTheme] - Composable gốc áp dụng Theme cho toàn bộ ứng dụng.
 *
 * @param isDarkTheme true = Dark Mode, false = Light Mode. Mặc định true.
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
    isDarkTheme: Boolean = true,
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

    // Cung cấp bảng màu tùy chỉnh vào Composition Tree
    // → Mọi Composable con đều có thể đọc LocalCodeLingoColors.current
    CompositionLocalProvider(
        LocalCodeLingoColors provides colors
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,     // Font JetBrains Mono (xem Type.kt)
            content = content
        )
    }
}

