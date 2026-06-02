package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.JetBrainsMonoFont
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.example.data.*
import com.example.ui.theme.*
import com.example.utils.SoundPlayer
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

import com.example.ui.theme.*
import com.example.ui.*

@Composable
fun QuestScreen(viewModel: AppViewModel) {
    val quests = viewModel.dailyQuests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BẢNG NHIỆM VỤ HÀNG NGÀY",
                    color = CyberYellow,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = JetBrainsMonoFont
                )
                Text(
                    text = "Hoàn thành các mục tiêu trong ngày để nhận thêm Kinh nghiệm (XP) hoặc Mạng sống (Hearts). Nhiệm vụ sẽ làm mới vào ngày hôm sau! 🚀",
                    color = CyberText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Quests List
        quests.forEach { quest ->
            val isCompleted = quest.progress >= quest.target
            val glowColor = if (isCompleted && !quest.isClaimed) CyberPrimary else Color.Transparent
            val iconObj = if (quest.rewardType == "XP") Icons.Default.Star else Icons.Default.Favorite
            val iconTint = if (quest.rewardType == "XP") CyberYellow else CyberAccent

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(
                        shape = RoundedCornerShape(24.dp), 
                        borderAlpha = if (isCompleted && !quest.isClaimed) 0.6f else 0.3f, 
                        backgroundAlpha = if (isCompleted && !quest.isClaimed) 0.3f else 0.15f
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth()
                ) {
                    // Dòng 1: Tiêu đề + Icon loại phần thưởng
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = if (isCompleted) iconTint.copy(alpha = 0.15f) else CyberSurfaceLight,
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconObj,
                                contentDescription = null,
                                tint = if (isCompleted) iconTint else CyberMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = quest.title,
                            color = if (isCompleted && !quest.isClaimed) CyberPrimary else CyberText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dòng 2: Mô tả nhiệm vụ
                    Text(
                        text = quest.description,
                        color = CyberMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dòng 3: Progress Bar & Nút Bấm
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cột Tiến Độ
                        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                            LinearProgressIndicator(
                                progress = (quest.progress.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = iconTint,
                                trackColor = CyberBlack.copy(alpha = 0.5f),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${quest.progress} / ${quest.target}",
                                color = if (isCompleted) iconTint else CyberMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont
                            )
                        }

                        // Nút Bấm
                        KeycapButton(
                            modifier = Modifier.width(110.dp),
                            onClick = { viewModel.claimQuestReward(quest.id) },
                            containerColor = if (quest.isClaimed) CyberSurfaceLight else if (isCompleted) CyberPrimary else CyberBlack,
                            accentColor = if (quest.isClaimed) CyberSurfaceLight else if (isCompleted) CyberPrimary else CyberMuted,
                            enabled = isCompleted && !quest.isClaimed
                        ) {
                            Text(
                                text = if (quest.isClaimed) "ĐÃ NHẬN" else if (isCompleted) "NHẬN ${quest.rewardAmount} ${if(quest.rewardType == "XP") "XP" else "❤️"}" else "CHƯA XONG",
                                color = if (quest.isClaimed) CyberMuted else if (isCompleted) CyberBlack else CyberMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFont
                            )
                        }
                    }
                }
            }
        }
    }
}

