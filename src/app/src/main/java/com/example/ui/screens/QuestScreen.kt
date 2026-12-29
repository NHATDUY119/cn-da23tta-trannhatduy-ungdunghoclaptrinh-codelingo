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
    val barsPadding = LocalScaffoldBarsPadding.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp + barsPadding.calculateTopPadding(),
                bottom = 24.dp + barsPadding.calculateBottomPadding()
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        val completedCount = quests.count { it.progress >= it.target }
        val totalCount = quests.size.coerceAtLeast(1)

        PageIntro("Nhiệm vụ hằng ngày", "Hoàn thành các mục tiêu học tập trong ngày để nhận thưởng. Tiến độ tự động làm mới mỗi ngày.")

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tiến độ hôm nay",
                        color = CyberText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "$completedCount / ${quests.size} mục tiêu",
                        color = CyberPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        fontFamily = AppFont
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (completedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(12.dp)),
                    color = CyberPrimary,
                    trackColor = IceBlueContainer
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
                "XP" -> Icons.Default.Bolt
                "HEART" -> Icons.Default.Favorite
                "GEMS" -> Icons.Default.Diamond
                else -> Icons.Default.Bolt
            }
            val iconTint = when (quest.rewardType) {
                "XP" -> CyberPrimary
                "HEART" -> StatusError
                "GEMS" -> CyberSecondary
                else -> CyberPrimary
            }
            val rewardLabel = when (quest.rewardType) {
                "XP" -> "+${quest.rewardAmount} XP"
                "HEART" -> "+${quest.rewardAmount} Tim"
                "GEMS" -> "+${quest.rewardAmount} Kim cương"
                else -> "+${quest.rewardAmount}"
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = if (isCompleted && !quest.isClaimed) IceBlueContainer else CyberSurface,
                border = BorderStroke(
                    if (isCompleted && !quest.isClaimed) 1.5.dp else 1.dp,
                    if (isCompleted && !quest.isClaimed) CyberPrimary else CyberSurfaceLight
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp).fillMaxWidth()
                ) {
                    // ── DÒNG 1: ICON PHẦN THƯỞNG + TIÊU ĐỀ QUEST + BADGE THƯỞNG ──
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SoftIconBox(
                            icon = iconObj,
                            iconTint = iconTint,
                            containerColor = if (isCompleted && !quest.isClaimed) CyberSurface else IceBlueContainer,
                            size = 42.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = quest.title,
                            color = CyberText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isCompleted && !quest.isClaimed) NavyHeroBg else IceBlueContainer
                        ) {
                            Text(
                                text = rewardLabel,
                                color = if (isCompleted && !quest.isClaimed) NavyHeroText else CyberPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = AppFont,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // ── DÒNG 2: MÔ TẢ NHIỆM VỤ ──
                    Text(
                        text = quest.description,
                        color = CyberMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ── DÒNG 3: THANH TIẾN ĐỘ + NÚT NHẬN THƯỞNG ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Cột bên trái: Progress Bar + Text số tiến độ
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            LinearProgressIndicator(
                                progress = { (quest.progress.toFloat() / quest.target.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(12.dp)),
                                color = if (isCompleted) CyberPrimary else CyberSecondary,
                                trackColor = if (isCompleted && !quest.isClaimed) CyberSurface else IceBlueContainer,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${quest.progress} / ${quest.target}",
                                color = if (isCompleted) CyberPrimary else CyberMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AppFont
                            )
                        }

                        // Cột bên phải: Nút Bấm Nhận Thưởng
                        FriendlyButton(
                            modifier = Modifier.width(114.dp),
                            onClick = { viewModel.claimQuestReward(quest.id) },
                            containerColor = if (quest.isClaimed) IceBlueContainer else if (isCompleted) NavyHeroBg else IceBlueContainer,
                            accentColor = if (isCompleted && !quest.isClaimed) NavyHeroBg else IceBlueContainer,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            enabled = isCompleted && !quest.isClaimed
                        ) {
                            Text(
                                text = if (quest.isClaimed) "Đã nhận"
                                       else if (isCompleted) "Nhận thưởng"
                                       else "Chưa đạt",
                                color = if (quest.isClaimed) CyberMuted 
                                       else if (isCompleted) NavyHeroText 
                                       else CyberMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = AppFont,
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
