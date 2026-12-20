package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardUser
import com.example.ui.NavyHeroCard
import com.example.ui.SoftIconBox
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

@Composable
fun LeaderboardScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit = {}
) {
    val leaderboardUsers by viewModel.leaderboardUsers.collectAsState()
    val isSyncing = viewModel.isSyncingCloud
    val syncMsg = viewModel.syncMessage
    val barsPadding = com.example.ui.LocalScaffoldBarsPadding.current

    val infiniteTransition = rememberInfiniteTransition(label = "sync_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = 8.dp + barsPadding.calculateTopPadding(),
            bottom = 24.dp + barsPadding.calculateBottomPadding()
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header gọn gàng (Bỏ nút Back dư thừa vì Xếp hạng là tab chính)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bảng xếp hạng",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberText
                    )
                    Text(
                        text = "Xếp hạng học viên theo tổng XP tích lũy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberMuted
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = IceBlueContainer,
                    border = BorderStroke(1.dp, CyberSurfaceLight),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isSyncing) { viewModel.syncWithCloud() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Đồng bộ",
                            tint = CyberPrimary,
                            modifier = Modifier
                                .size(16.dp)
                                .then(if (isSyncing) Modifier.rotate(rotationAngle) else Modifier)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Làm mới",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AppFont,
                            color = CyberPrimary
                        )
                    }
                }
            }
        }

        // 2. Thông báo trạng thái đồng bộ (nếu có)
        if (syncMsg != null) {
            val isSyncError = viewModel.syncStatus == AppViewModel.SyncStatus.ERROR
            item {
                AnimatedVisibility(visible = true) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSyncError) StatusError.copy(alpha = 0.12f) else IceBlueContainer,
                        border = BorderStroke(1.dp, if (isSyncError) StatusError.copy(alpha = 0.4f) else CyberPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSyncError) Icons.Default.Warning else Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = if (isSyncError) StatusError else CyberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = syncMsg,
                                fontSize = 13.sp,
                                color = if (isSyncError) StatusError else CyberText
                            )
                        }
                    }
                }
            }
        }

        // 3. Thẻ Podium Top 3 (Deep Navy Hero Card)
        if (leaderboardUsers.size >= 3) {
            item {
                TopThreePodiumCard(
                    top1 = leaderboardUsers[0],
                    top2 = leaderboardUsers[1],
                    top3 = leaderboardUsers[2]
                )
            }
        }

        // 4. Thông báo dành cho tài khoản Khách (Guest)
        if (viewModel.isGuestUser) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = IceBlueContainer,
                    border = BorderStroke(1.dp, CyberSurfaceLight)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SoftIconBox(
                            icon = Icons.Default.Lock,
                            iconTint = CyberPrimary,
                            containerColor = CyberSurface,
                            size = 40.dp,
                            cornerRadius = 12.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Chế độ Khách",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberText
                            )
                            Text(
                                text = "Đăng ký tài khoản để lưu điểm và ghi danh xếp hạng.",
                                fontSize = 12.sp,
                                color = CyberMuted,
                                lineHeight = 17.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.LOGIN) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyHeroBg,
                                contentColor = NavyHeroText
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Text(
                                text = "Đăng ký",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyHeroText,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 5. Danh sách xếp hạng chi tiết
        items(leaderboardUsers, key = { it.userId }) { user ->
            LeaderboardUserItem(user = user)
        }
    }
}

@Composable
private fun TopThreePodiumCard(
    top1: LeaderboardUser,
    top2: LeaderboardUser,
    top3: LeaderboardUser
) {
    NavyHeroCard(
        shape = RoundedCornerShape(26.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PodiumColumn(
                user = top2,
                rank = 2,
                badgeColor = Color(0xFF94A3B8),
                avatarSize = 44.dp,
                modifier = Modifier.weight(1f)
            )
            PodiumColumn(
                user = top1,
                rank = 1,
                badgeColor = Color(0xFFFBBF24),
                avatarSize = 54.dp,
                isChampion = true,
                modifier = Modifier.weight(1.15f)
            )
            PodiumColumn(
                user = top3,
                rank = 3,
                badgeColor = Color(0xFFD97706),
                avatarSize = 44.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PodiumColumn(
    user: LeaderboardUser,
    rank: Int,
    badgeColor: Color,
    avatarSize: androidx.compose.ui.unit.Dp,
    isChampion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shortName = remember(user.displayName) {
        user.displayName.substringBefore("(").trim()
    }
    val initial = remember(shortName) {
        shortName.firstOrNull()?.uppercase() ?: "#"
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = if (isChampion) NavyHeroSurface else NavyHeroSurface.copy(alpha = 0.55f),
        border = if (isChampion) BorderStroke(1.5.dp, badgeColor.copy(alpha = 0.7f)) else null
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isChampion) 14.dp else 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(avatarSize + 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape)
                        .background(if (isChampion) badgeColor.copy(alpha = 0.22f) else NavyHeroBg)
                        .border(2.dp, badgeColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        fontSize = if (isChampion) 20.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NavyHeroText
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = badgeColor,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isChampion) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Top 1",
                                tint = Color(0xFF0B2240),
                                modifier = Modifier.size(12.dp)
                            )
                        } else {
                            Text(
                                text = "$rank",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0B2240)
                            )
                        }
                    }
                }
            }

            Text(
                text = shortName,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NavyHeroText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = NavyHeroBg
            ) {
                Text(
                    text = "${user.xp} XP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = AppFont,
                    color = NavyHeroAccent,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun LeaderboardUserItem(user: LeaderboardUser) {
    val rank = user.rank
    val isTop3 = rank <= 3
    val isCurrent = user.isCurrentUser

    val rankBgColor = when (rank) {
        1 -> Color(0xFFFEF3C7)
        2 -> Color(0xFFE2E8F0)
        3 -> Color(0xFFFFEDD5)
        else -> IceBlueContainer
    }
    val rankTextColor = when (rank) {
        1 -> Color(0xFFB45309)
        2 -> Color(0xFF334155)
        3 -> Color(0xFFC2410C)
        else -> CyberPrimary
    }

    val cleanName = remember(user.displayName) {
        user.displayName.substringBefore("(").trim()
    }
    val initial = remember(cleanName) {
        cleanName.firstOrNull()?.uppercase() ?: "U"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (isCurrent) IceBlueContainer else CyberSurface,
        border = BorderStroke(
            if (isCurrent) 1.5.dp else 1.dp,
            if (isCurrent) CyberPrimary else CyberSurfaceLight
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Huy hiệu thứ hạng (#1, #2, #3...)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = rankBgColor,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AppFont,
                        color = rankTextColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // 2. Avatar chữ cái đầu (Initials Avatar)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isCurrent || isTop3) NavyHeroBg else IceBlueContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCurrent || isTop3) NavyHeroText else CyberPrimary
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // 3. Tên hiển thị & Chuỗi Streak (không bị gãy dòng)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = cleanName,
                        fontSize = 14.sp,
                        fontWeight = if (isCurrent || isTop3) FontWeight.ExtraBold else FontWeight.Bold,
                        color = CyberText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isCurrent) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NavyHeroBg
                        ) {
                            Text(
                                text = "BẠN",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyHeroText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (user.streak > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = CyberYellow,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Chuỗi ${user.streak} ngày",
                            fontSize = 12.sp,
                            color = CyberMuted,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4. Điểm XP gọn gàng
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isCurrent) NavyHeroBg else IceBlueContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "XP",
                        tint = if (isCurrent) NavyHeroAccent else CyberPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${user.xp} XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AppFont,
                        color = if (isCurrent) NavyHeroText else CyberPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
