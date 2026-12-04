package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.*

val LocalScaffoldBarsPadding = compositionLocalOf { PaddingValues(0.dp) }

@Composable
fun PageIntro(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = CyberText
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = CyberMuted
        )
    }
}

/**
 * Huy hiệu mũi tên tròn (→) đặc trưng ở góc phải các thẻ Bento và nút CTA (giống ảnh mẫu 1).
 */
@Composable
fun CircleArrowBadge(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    contentColor: Color = Color(0xFF0B2240),
    size: Dp = 36.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

/**
 * Khung icon vuông bo góc mềm (Squircle) nền xanh băng nhạt đặc trưng của ảnh mẫu 1 & 2.
 */
@Composable
fun SoftIconBox(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = IceBlueBadge,
    iconTint: Color = CyberPrimary,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(containerColor, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/**
 * Thẻ Hero màu Deep Navy chủ đạo (dùng cho thẻ chính đầu trang như Your Next Appointment / Profile Header).
 */
@Composable
fun NavyHeroCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(26.dp),
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = NavyHeroBg,
        border = if (IsDarkTheme) BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.25f)) else null,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Hiển thị logo ngôn ngữ lập trình (Python hoặc C) từ resource drawable.
 */
@Composable
fun LanguageLogo(
    language: String,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp
) {
    val isC = language.trim().equals("c", ignoreCase = true)
    Image(
        painter = painterResource(if (isC) R.drawable.logo_c else R.drawable.logo_python),
        contentDescription = if (isC) "Logo C" else "Logo Python",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit
    )
}
