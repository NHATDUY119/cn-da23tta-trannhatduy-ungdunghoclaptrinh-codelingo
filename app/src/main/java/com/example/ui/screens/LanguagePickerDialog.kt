package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.CircleArrowBadge
import com.example.ui.LanguageLogo
import com.example.ui.SoftIconBox
import com.example.ui.theme.*

@Composable
fun LanguagePickerDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        SoftIconBox(
                            icon = Icons.Default.Code,
                            iconTint = CyberPrimary,
                            containerColor = IceBlueContainer,
                            size = 42.dp,
                            cornerRadius = 14.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Chọn ngôn ngữ học",
                                fontFamily = AppFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = CyberText
                            )
                            Text(
                                text = "Chuyển lộ trình bất cứ lúc nào",
                                color = CyberMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(IceBlueContainer)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng",
                            tint = CyberPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Python Option Card
                LanguageOptionBentoCard(
                    title = "Python",
                    languageKey = "Python",
                    badgeText = "PY",
                    description = "Cú pháp trực quan, phù hợp bắt đầu học thuật toán.",
                    isSelected = currentLanguage == "Python",
                    onClick = { onSelect("Python") }
                )

                // C Option Card
                LanguageOptionBentoCard(
                    title = "Ngôn ngữ C",
                    languageKey = "C",
                    badgeText = "C",
                    description = "Quản lý bộ nhớ, con trỏ và nền tảng lập trình hệ thống.",
                    isSelected = currentLanguage == "C",
                    onClick = { onSelect("C") }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageOptionBentoCard(
    title: String,
    languageKey: String,
    badgeText: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (isSelected) NavyHeroBg else IceBlueContainer,
        border = if (isSelected) null else BorderStroke(1.dp, CyberSurfaceLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(if (isSelected) NavyHeroSurface else CyberSurface, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                LanguageLogo(language = languageKey, size = 30.dp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) NavyHeroText else CyberText,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        fontFamily = AppFont,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) NavyHeroSurface else CyberSurface,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = if (isSelected) "ĐANG HỌC" else badgeText,
                            color = if (isSelected) NavyHeroAccent else CyberPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    color = if (isSelected) NavyHeroMuted else CyberMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Đang chọn",
                            tint = Color(0xFF0B2240),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                CircleArrowBadge(
                    containerColor = CyberSurface,
                    contentColor = CyberPrimary,
                    size = 32.dp
                )
            }
        }
    }
}
