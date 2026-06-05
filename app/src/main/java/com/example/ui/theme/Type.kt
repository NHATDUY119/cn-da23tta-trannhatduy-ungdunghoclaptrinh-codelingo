package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// ============================================================================
// FILE: Type.kt
// MÔ TẢ: Cấu hình Typography (kiểu chữ) toàn cục cho ứng dụng.
//
// THIẾT KẾ:
//   - Sử dụng font JetBrains Mono (monospace) cho toàn bộ ứng dụng,
//     tạo phong cách IDE/Terminal đặc trưng phù hợp với app học lập trình.
//   - Font file nằm trong res/font/ (jetbrains_mono và jetbrains_mono_bold).
//   - Được áp dụng thông qua MaterialTheme.typography trong Theme.kt.
//
// CÁC MỨC FONT SIZE:
//   displayLarge  = 28sp → Tiêu đề lớn (tên màn hình, kết quả bài học)
//   headlineMedium = 20sp → Tiêu đề phụ (tên chương, dialog header)
//   titleLarge    = 18sp → Label nút lớn, tên bài học
//   bodyLarge     = 14sp → Nội dung chính (câu hỏi, giải thích)
//   bodyMedium    = 12sp → Nội dung phụ (mô tả, sub-label)
//   labelLarge    = 14sp → Label nút nhỏ (chữ in hoa, letter-spacing rộng)
// ============================================================================

/** FontFamily chứa font JetBrains Mono - Regular và Bold */
val JetBrainsMonoFont = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),     // Trọng lượng thường (400)
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)    // Trọng lượng đậm (700)
)

/** Bảng Typography toàn cục, áp dụng JetBrains Mono cho mọi Text component */
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,       // Tiêu đề chính
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,       // Tiêu đề phụ
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,       // Tên bài học
        lineHeight = 24.sp,
        letterSpacing = 0.25.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,       // Nội dung chính
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,       // Nội dung phụ
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = JetBrainsMonoFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,       // Label nút (chữ cách rộng)
        lineHeight = 16.sp,
        letterSpacing = 1.25.sp
    )
)

