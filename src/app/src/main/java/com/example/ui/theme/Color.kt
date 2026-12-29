package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

// ============================================================================
// FILE: Color.kt
// MÔ TẢ: Định nghĩa hệ thống màu sắc tùy chỉnh (Custom Color System) cho ứng dụng.
//
// THIẾT KẾ:
//   - Không dùng MaterialTheme.colorScheme mặc định mà tạo hệ thống riêng
//     thông qua CompositionLocal + data class CodeLingoColors.
//   - Hỗ trợ chuyển đổi Dark/Light Mode mượt mà bằng cách thay đổi
//     giá trị của LocalCodeLingoColors tại gốc Composition Tree (Theme.kt).
//
// CÁCH SỬ DỤNG TRONG UI:
//   val color = CyberPrimary    // Tự động lấy màu theo theme hiện tại
//   Text(color = CyberText)     // Trắng ngà (Dark) hoặc Đen nhám (Light)
// ============================================================================

/**
 * [CodeLingoColors] - Data class chứa toàn bộ bảng màu của ứng dụng.
 *
 * Mỗi theme (Dark/Light) sẽ cung cấp một instance khác nhau của class này.
 * → Khi chuyển theme, toàn bộ UI tự động đổi màu mà không cần sửa code component.
 */
data class CodeLingoColors(
    val cyberBlack: Color,          // Màu nền chính (tối nhất)
    val cyberSurface: Color,        // Màu nền card/thẻ nổi
    val cyberSurfaceLight: Color,   // Màu nền card chìm (nhạt hơn surface)
    val cyberPrimary: Color,        // Màu chủ đạo (nút, accent chính)
    val cyberSecondary: Color,      // Màu phụ (Xanh lá - thành công, ngôn ngữ C)
    val cyberAccent: Color,         // Màu cảnh báo/lỗi (Đỏ - mất mạng, sai đáp án)
    val cyberYellow: Color,         // Màu vàng (XP, Streak, cửa hàng)
    val cyberPink: Color,           // Màu hồng (hiệu ứng confetti, trang trí)
    val cyberText: Color,           // Màu chữ chính
    val cyberMuted: Color,          // Màu chữ phụ/mờ (label, hint text)
    val keycapShadow: Color,        // Màu bóng đổ cho nút KeycapButton
    val systemProgressStart: Color, // Màu gradient bắt đầu (thanh tiến trình)
    val systemProgressEnd: Color    // Màu gradient kết thúc (thanh tiến trình)
)

/**
 * CompositionLocal chứa bảng màu hiện tại.
 * Được cung cấp (provide) bởi MyApplicationTheme trong Theme.kt.
 * Nếu không có theme bao bọc → ném lỗi "No colors provided" (debug safety).
 */
val LocalCodeLingoColors = compositionLocalOf<CodeLingoColors> { error("No colors provided") }

// ── Các getter Composable thuận tiện ──
// Mỗi getter tự động đọc từ LocalCodeLingoColors.current
// → Dùng trực tiếp trong bất kỳ Composable nào: CyberPrimary, CyberText...
val CyberBlack: Color @Composable get() = LocalCodeLingoColors.current.cyberBlack
val CyberSurface: Color @Composable get() = LocalCodeLingoColors.current.cyberSurface
val CyberSurfaceLight: Color @Composable get() = LocalCodeLingoColors.current.cyberSurfaceLight
val CyberPrimary: Color @Composable get() = LocalCodeLingoColors.current.cyberPrimary
val CyberSecondary: Color @Composable get() = LocalCodeLingoColors.current.cyberSecondary
val CyberAccent: Color @Composable get() = LocalCodeLingoColors.current.cyberAccent
val CyberYellow: Color @Composable get() = LocalCodeLingoColors.current.cyberYellow
val CyberPink: Color @Composable get() = LocalCodeLingoColors.current.cyberPink
val CyberText: Color @Composable get() = LocalCodeLingoColors.current.cyberText
val CyberMuted: Color @Composable get() = LocalCodeLingoColors.current.cyberMuted
val KeycapShadow: Color @Composable get() = LocalCodeLingoColors.current.keycapShadow
val SystemProgressStart: Color @Composable get() = LocalCodeLingoColors.current.systemProgressStart
val SystemProgressEnd: Color @Composable get() = LocalCodeLingoColors.current.systemProgressEnd

val CyberGreen: Color @Composable get() = if (IsDarkTheme) Color(0xFF22C55E) else Color(0xFF16A34A)
val CyberRed: Color @Composable get() = LocalCodeLingoColors.current.cyberAccent

