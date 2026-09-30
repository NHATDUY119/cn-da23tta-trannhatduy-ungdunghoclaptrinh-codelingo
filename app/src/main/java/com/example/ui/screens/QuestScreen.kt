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
import com.example.ui.*

// ╔══════════════════════════════════════════════════════════════════════╗
// ║              BẢNG NHIỆM VỤ HÀNG NGÀY (QuestScreen)                  ║
// ║                                                                      ║
// ║  Hiển thị danh sách Daily Quests (nhiệm vụ hàng ngày).              ║
// ║  Mỗi quest bao gồm:                                                  ║
// ║    - Tiêu đề + Icon loại phần thưởng (XP ⭐ hoặc Hearts ❤️)        ║
// ║    - Mô tả mục tiêu cần hoàn thành                                  ║
// ║    - Progress Bar: tiến độ hiện tại / mục tiêu                     ║
// ║    - Nút NHẬN THƯỞNG (chỉ bấm được khi đạt mục tiêu & chưa nhận)  ║
// ║                                                                      ║
// ║  3 trạng thái của mỗi quest:                                         ║
// ║    CHƯA XONG → IN PROGRESS → ĐÃ NHẬN                               ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun QuestScreen(viewModel: AppViewModel) {
    // Lấy danh sách Daily Quests từ ViewModel (được generate mỗi ngày)
    val quests = viewModel.dailyQuests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── HEADER BẢNG NHIỆM VỤ ──
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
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

        // ── VÒNG LẶP HIỂN THỊ TỪNG QUEST ──
        // forEach duyệt qua danh sách quest và render từng item
        quests.forEach { quest ->
            // Kiểm tra trạng thái của quest này
            val isCompleted = quest.progress >= quest.target   // Đã đạt mục tiêu?

            // Xác định icon và màu theo loại phần thưởng (XP, Heart, hoặc Gems)
            val iconObj = when (quest.rewardType) {
                "XP" -> Icons.Default.Star
                "HEART" -> Icons.Default.Favorite
                "GEMS" -> Icons.Default.MonetizationOn
                else -> Icons.Default.Star
            }
            val iconTint = when (quest.rewardType) {
                "XP" -> CyberYellow
                "HEART" -> CyberAccent
                "GEMS" -> CyberPrimary
                else -> CyberPrimary
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                border = BorderStroke(
                    if (isCompleted && !quest.isClaimed) 1.5.dp else 1.dp,
                    if (isCompleted && !quest.isClaimed) CyberPrimary else CyberSurfaceLight
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth()
                ) {
                    // ── DÒNG 1: ICON PHẦN THƯỞNG + TIÊU ĐỀ QUEST ──
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = if (isCompleted) iconTint.copy(alpha = 0.2f) else CyberSurfaceLight,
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
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ── DÒNG 2: MÔ TẢ NHIỆM VỤ ──
                    Text(
                        text = quest.description,
                        color = CyberMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // ── DÒNG 3: THANH TIẾN ĐỘ + NÚT NHẬN THƯỞNG ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cột bên trái: Progress Bar + Text số tiến độ
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            LinearProgressIndicator(
                                progress = (quest.progress.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = iconTint,
                                trackColor = CyberSurfaceLight,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${quest.progress} / ${quest.target}",
                                color = if (isCompleted) iconTint else CyberMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont
                            )
                        }

                        // Cột bên phải: Nút Bấm Nhận Thưởng
                        val isDark = CyberBlack == Color(0xFF0A0B0D)
                        KeycapButton(
                            modifier = Modifier.width(108.dp),
                            onClick = { viewModel.claimQuestReward(quest.id) },
                            containerColor = if (quest.isClaimed) CyberSurfaceLight else if (isCompleted) CyberPrimary else CyberSurfaceLight,
                            accentColor = if (isCompleted && !quest.isClaimed) CyberPrimary else CyberSurfaceLight,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            enabled = isCompleted && !quest.isClaimed
                        ) {
                            Text(
                                text = if (quest.isClaimed) "ĐÃ NHẬN"
                                       else if (isCompleted) {
                                           val unit = when (quest.rewardType) {
                                               "XP" -> "XP"
                                               "HEART" -> "❤️"
                                               "GEMS" -> "💎"
                                               else -> ""
                                           }
                                           "NHẬN $unit"
                                       }
                                       else "CHƯA XONG",
                                color = if (quest.isClaimed) CyberMuted 
                                       else if (isCompleted) (if (isDark) CyberBlack else Color.White) 
                                       else CyberMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = JetBrainsMonoFont,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
