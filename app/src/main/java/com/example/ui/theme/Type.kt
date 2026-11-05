package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Font hệ thống cho nội dung tiếng Việt; monospace dành cho mã nguồn.
val AppFont = FontFamily.SansSerif
val JetBrainsMonoFont = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

// Bật includeFontPadding = true theo chuẩn HCI cho tiếng Việt để dấu thanh (Ấ, Ể, Ổ, Ữ) không bị cắt đỉnh/đáy.
private val VietnamesePlatformStyle = PlatformTextStyle(includeFontPadding = true)

val Typography = Typography(
    displayLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 42.sp, platformStyle = VietnamesePlatformStyle),
    displayMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp, platformStyle = VietnamesePlatformStyle),
    displaySmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp, platformStyle = VietnamesePlatformStyle),
    headlineLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp, platformStyle = VietnamesePlatformStyle),
    headlineMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, platformStyle = VietnamesePlatformStyle),
    headlineSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp, platformStyle = VietnamesePlatformStyle),
    titleLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp, platformStyle = VietnamesePlatformStyle),
    titleMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp, platformStyle = VietnamesePlatformStyle),
    titleSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, platformStyle = VietnamesePlatformStyle),
    bodyLarge = TextStyle(fontFamily = AppFont, fontSize = 16.sp, lineHeight = 24.sp, platformStyle = VietnamesePlatformStyle),
    bodyMedium = TextStyle(fontFamily = AppFont, fontSize = 14.sp, lineHeight = 22.sp, platformStyle = VietnamesePlatformStyle),
    bodySmall = TextStyle(fontFamily = AppFont, fontSize = 12.sp, lineHeight = 18.sp, platformStyle = VietnamesePlatformStyle),
    labelLarge = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, platformStyle = VietnamesePlatformStyle),
    labelMedium = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 18.sp, platformStyle = VietnamesePlatformStyle),
    labelSmall = TextStyle(fontFamily = AppFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 18.sp, platformStyle = VietnamesePlatformStyle)
)
