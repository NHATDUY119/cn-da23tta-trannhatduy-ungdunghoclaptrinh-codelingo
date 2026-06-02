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
fun HomeScreen(
    viewModel: AppViewModel,
    progress: UserProgress,
    completedLessons: List<LessonProgress>
) {
    val language = progress.currentLanguage
    val chapters = remember(language) { LessonData.getChapters(language) }

    val unlockedLessonIds = remember(chapters, completedLessons) {
        val unlocked = mutableSetOf<String>()
        var previousCompleted = true // Bài đầu tiên luôn được mở

        for (chapter in chapters) {
            for (lesson in chapter.lessons) {
                if (previousCompleted) {
                    unlocked.add(lesson.id)
                }
                
                // Xác định trạng thái của lesson này cho bài tiếp theo
                val isCompleted = completedLessons.any { it.lessonId == lesson.id && it.completed }
                previousCompleted = isCompleted
            }
        }
        unlocked
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Terminal Title Screen
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphism(shape = RoundedCornerShape(12.dp), borderAlpha = 0.4f, backgroundAlpha = 0.2f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "systemctl status codelingo.service",
                        color = CyberMuted,
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "● CODELINGO --- ACTIVE",
                        color = CyberPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = "Lộ trình học $language của bạn đã sẵn sàng ngoại tuyến. Chinh phục các bài học, tích lũy XP, và mài sắc tư duy thuật toán ngay hôm nay! 🔥",
                        color = CyberText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Chapters Skill Map Nodes
        items(chapters) { chapter ->
            ChapterSkillNode(
                chapter = chapter,
                completedLessons = completedLessons,
                unlockedLessonIds = unlockedLessonIds,
                onLessonSelect = { lesson ->
                    viewModel.startLesson(chapter, lesson)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun ChapterSkillNode(
    chapter: Chapter,
    completedLessons: List<LessonProgress>,
    unlockedLessonIds: Set<String>,
    onLessonSelect: (Lesson) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val completedMap = remember(completedLessons) {
        completedLessons.associateBy { it.lessonId }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Chapter Banner Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(CyberSurface, CyberBlack)),
                    RoundedCornerShape(8.dp)
                )
                .border(BorderStroke(1.dp, CyberSurfaceLight), RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(CyberSurfaceLight, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chapter.id.takeLast(1).uppercase(),
                    color = CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    fontFamily = JetBrainsMonoFont
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = chapter.title,
                    color = CyberText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = chapter.subtitle,
                    color = CyberMuted,
                    fontSize = 11.sp
                )
            }
        }

        // List of child Lessons representing branching node links
        chapter.lessons.forEachIndexed { idx, lesson ->
            val progressState = completedMap[lesson.id]
            val isCompleted = progressState?.completed == true
            val lastScore = progressState?.lastScorePercent ?: 0
            val isUnlocked = unlockedLessonIds.contains(lesson.id)

            val alignment = when (idx % 2) {
                0 -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                contentAlignment = alignment
            ) {
                val baseModifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clickable {
                        if (!isUnlocked) {
                            SoundPlayer.playIncorrect()
                            android.widget.Toast.makeText(context, "Hãy hoàn thành bài học trước đó để giải mã tín hiệu này!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            onLessonSelect(lesson)
                        }
                    }

                val finalModifier = if (isUnlocked && !isCompleted) {
                    baseModifier
                        .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp)
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.25f)
                } else if (isCompleted) {
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.15f)
                } else {
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.1f, backgroundAlpha = 0.05f)
                }

                Box(
                    modifier = finalModifier
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            color = if (isCompleted) CyberPrimary 
                                    else if (!isUnlocked) CyberMuted 
                                    else CyberText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.description,
                            color = CyberMuted.copy(alpha = if (!isUnlocked) 0.5f else 1f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        if (isCompleted) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = lastScore / 100f,
                                    modifier = Modifier.size(16.dp),
                                    color = CyberPrimary,
                                    trackColor = CyberSurfaceLight,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Đã đạt: $lastScore%",
                                    color = CyberPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = JetBrainsMonoFont
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    KeycapButton(
                        onClick = { 
                            if (!isUnlocked) {
                                SoundPlayer.playIncorrect()
                                android.widget.Toast.makeText(context, "Hãy hoàn thành bài học trước đó để giải mã tín hiệu này!", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                onLessonSelect(lesson)
                            }
                        },
                        containerColor = if (isCompleted) CyberSurfaceLight else if (!isUnlocked) CyberBlack else CyberSurface,
                        accentColor = if (isCompleted) CyberSecondary else if (!isUnlocked) CyberMuted else CyberPrimary,
                        enabled = true,
                        modifier = Modifier.width(if (!isUnlocked) 110.dp else 100.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isUnlocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = CyberMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = if (isCompleted) "LUYỆN LẠI" else if (!isUnlocked) "BỊ KHÓA" else "HỌC NGAY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = if (isCompleted) CyberSecondary else if (!isUnlocked) CyberMuted else CyberPrimary
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun StatGridItem(
    label: String,
    value: String,
    valueColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isHorizontal: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neonGlow(color = valueColor.copy(alpha = 0.2f), radius = 12.dp, shape = RoundedCornerShape(16.dp))
            .glassmorphism(shape = RoundedCornerShape(16.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
    ) {
        if (isHorizontal) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = label, color = CyberMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    fontFamily = JetBrainsMonoFont
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, color = CyberMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    fontFamily = JetBrainsMonoFont
                )
            }
        }
    }
}

