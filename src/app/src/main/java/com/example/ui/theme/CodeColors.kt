package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Khung code theo cùng chế độ sáng/tối với giao diện Navy & Ice Blue.
val CodeBackground: Color @Composable get() = if (IsDarkTheme) Color(0xFF0A1729) else Color(0xFFF0F6FE)
val CodeToolbar: Color @Composable get() = if (IsDarkTheme) Color(0xFF142844) else Color(0xFFDCEAFE)
val CodeForeground: Color @Composable get() = CyberText
val CodeMuted: Color @Composable get() = CyberMuted

// Các token chuyên biệt cho phong cách Bento Deep Navy & Soft Ice Blue
val NavyHeroBg: Color @Composable get() = if (IsDarkTheme) Color(0xFF122847) else Color(0xFF0B2240)
val NavyHeroSurface: Color @Composable get() = if (IsDarkTheme) Color(0xFF1B3861) else Color(0xFF16355D)
val NavyHeroText: Color @Composable get() = Color(0xFFFFFFFF)
val NavyHeroMuted: Color @Composable get() = Color(0xFFB8CCE6)
val NavyHeroAccent: Color @Composable get() = Color(0xFF7CC2FF)

val IceBlueContainer: Color @Composable get() = if (IsDarkTheme) Color(0xFF132640) else Color(0xFFDCEAFE)
val IceBlueInnerCard: Color @Composable get() = if (IsDarkTheme) Color(0xFF1B3354) else Color(0xFFF4F9FF)
val IceBlueBadge: Color @Composable get() = if (IsDarkTheme) Color(0xFF1E3A5F) else Color(0xFFE8F2FE)

// Các token ngữ nghĩa Đúng (Xanh lá) / Sai (Đỏ) chuẩn HCI
val StatusSuccess: Color @Composable get() = if (IsDarkTheme) Color(0xFF22C55E) else Color(0xFF16A34A)
val StatusSuccessBg: Color @Composable get() = if (IsDarkTheme) Color(0xFF0A3622) else Color(0xFFDCFCE7)
val StatusSuccessText: Color @Composable get() = if (IsDarkTheme) Color(0xFF86EFAC) else Color(0xFF15803D)

val StatusError: Color @Composable get() = if (IsDarkTheme) Color(0xFFF87171) else Color(0xFFDC2626)
val StatusErrorBg: Color @Composable get() = if (IsDarkTheme) Color(0xFF451A1A) else Color(0xFFFEE2E2)
val StatusErrorText: Color @Composable get() = if (IsDarkTheme) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
