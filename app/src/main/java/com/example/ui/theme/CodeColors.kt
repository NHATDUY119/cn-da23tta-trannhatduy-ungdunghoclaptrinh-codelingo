package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Khung code theo cùng chế độ sáng/tối với giao diện học tập.
val CodeBackground: Color @Composable get() = if (IsDarkTheme) Color(0xFF182A22) else Color(0xFFF3F7F1)
val CodeToolbar: Color @Composable get() = if (IsDarkTheme) Color(0xFF263D30) else Color(0xFFE6F1E5)
val CodeForeground: Color @Composable get() = CyberText
val CodeMuted: Color @Composable get() = CyberMuted
