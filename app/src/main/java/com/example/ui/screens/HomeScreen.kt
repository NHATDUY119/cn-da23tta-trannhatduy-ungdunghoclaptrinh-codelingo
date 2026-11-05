package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel

@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    progress: UserProgress,
    completedLessons: List<LessonProgress>
) {
    val language = progress.currentLanguage
    val dynamicChapters by viewModel.currentChapters.collectAsState()
    val fallbackChapters = remember(language) { LessonData.getChapters(language) }
    val chapters = dynamicChapters.ifEmpty { fallbackChapters }
    var selectedTheoryChapter by remember { mutableStateOf<Chapter?>(null) }
    val completedIds = remember(completedLessons) {
        completedLessons.filter { it.completed }.map { it.lessonId }.toSet()
    }
    // Giữ quy tắc mở khóa tuần tự theo tiến độ đã lưu.
    val unlockedLessonIds = remember(chapters, completedIds) {
        buildSet {
            var previousCompleted = true
            for (chapter in chapters) {
                for (lesson in chapter.lessons) {
                    if (previousCompleted) add(lesson.id)
                    previousCompleted = lesson.id in completedIds
                }
            }
        }
    }
    val nextLesson = chapters.flatMap { chapter -> chapter.lessons.map { chapter to it } }
        .firstOrNull { (_, lesson) -> lesson.id in unlockedLessonIds && lesson.id !in completedIds }
    val totalLessons = chapters.sumOf { it.lessons.size }
    val finishedLessons = chapters.sumOf { chapter -> chapter.lessons.count { it.id in completedIds } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(28.dp), color = CyberSurfaceLight) {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mỗi ngày một chút", style = MaterialTheme.typography.headlineSmall, color = CyberText)
                        Text(
                            if (progress.hearts <= 1) "Nghỉ một chút hoặc ghé cửa hàng để hồi tim nhé."
                            else "Cùng LingoBot học $language hôm nay!",
                            style = MaterialTheme.typography.bodyMedium, color = CyberMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Image(
                        painterResource(if (progress.hearts <= 1) R.drawable.mascot_exhausted else R.drawable.mascot_cyber_cat),
                        contentDescription = "Linh vật LingoBot", modifier = Modifier.size(80.dp).clip(CircleShape), contentScale = ContentScale.Fit
                    )
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        if (nextLesson == null) "Bạn đã hoàn thành lộ trình!" else "Bài học tiếp theo",
                        style = MaterialTheme.typography.labelLarge, color = CyberPrimary
                    )
                    Text(
                        nextLesson?.second?.title ?: "Ôn lại để nhớ lâu hơn",
                        style = MaterialTheme.typography.titleLarge, color = CyberText
                    )
                    Text(
                        nextLesson?.second?.description ?: "Chọn một bài đã hoàn thành bên dưới để luyện lại.",
                        style = MaterialTheme.typography.bodyMedium, color = CyberMuted
                    )
                    LinearProgressIndicator(
                        progress = { if (totalLessons == 0) 0f else finishedLessons.toFloat() / totalLessons },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = CyberPrimary, trackColor = CyberSurfaceLight
                    )
                    Text("$finishedLessons / $totalLessons bài đã hoàn thành", style = MaterialTheme.typography.bodySmall, color = CyberMuted)
                    nextLesson?.let { (chapter, lesson) ->
                        Button(
                            onClick = { viewModel.startLesson(chapter, lesson) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Tiếp tục học")
                        }
                    }
                }
            }
        }
        item {
            Text("Lộ trình của bạn", style = MaterialTheme.typography.headlineSmall, color = CyberText)
        }
        items(chapters, key = { it.id }) { chapter ->
            ChapterSkillNode(
                chapter, completedLessons, unlockedLessonIds,
                onLessonSelect = { viewModel.startLesson(chapter, it) },
                onOpenTheory = { selectedTheoryChapter = it }
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Thử thêm một chút", style = MaterialTheme.typography.titleLarge, color = CyberText)
                LearningToolCard("Terminal", "Viết và chạy thử mã Python hoặc C.", Icons.Default.Terminal, CyberSecondary) {
                    viewModel.navigateTo(AppScreen.PLAYGROUND)
                }
                LearningToolCard("Boss battle", "Thử sức với các trùm lỗi code và nhận Gems.", Icons.Default.SportsEsports, CyberPink) {
                    viewModel.navigateTo(AppScreen.BOSS_BATTLE)
                }
            }
        }
    }

    selectedTheoryChapter?.let { chapter ->
        ChapterTheoryBottomSheet(
            chapter = chapter,
            onDismiss = { selectedTheoryChapter = null },
            onStartFirstLesson = {
                chapter.lessons.firstOrNull()?.takeIf { it.id in unlockedLessonIds }
                    ?.let { viewModel.startLesson(chapter, it) }
            }
        )
    }
}

@Composable
private fun LearningToolCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(24.dp), color = CyberSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(color.copy(alpha = 0.1f), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = CyberText)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = CyberMuted)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = CyberMuted)
        }
    }
}

@Composable
fun ChapterSkillNode(
    chapter: Chapter,
    completedLessons: List<LessonProgress>,
    unlockedLessonIds: Set<String>,
    onLessonSelect: (Lesson) -> Unit,
    onOpenTheory: (Chapter) -> Unit = {}
) {
    val completedMap = remember(completedLessons) { completedLessons.associateBy { it.lessonId } }
    val finished = chapter.lessons.count { completedMap[it.id]?.completed == true }
    Surface(shape = RoundedCornerShape(28.dp), color = CyberSurface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(chapter.title, style = MaterialTheme.typography.titleLarge, color = CyberText)
            Text(chapter.subtitle, style = MaterialTheme.typography.bodyMedium, color = CyberMuted)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$finished / ${chapter.lessons.size} bài", style = MaterialTheme.typography.labelLarge, color = CyberPrimary)
                TextButton(onClick = { onOpenTheory(chapter) }) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cẩm nang")
                }
            }
            chapter.lessons.forEachIndexed { index, lesson ->
                val result = completedMap[lesson.id]
                val completed = result?.completed == true
                val unlocked = lesson.id in unlockedLessonIds
                val color = if (completed || unlocked) CyberPrimary else CyberMuted
                val stateText = when {
                    completed -> "Đã hoàn thành · ${result?.lastScorePercent ?: 0}% · Luyện lại"
                    unlocked -> "Sẵn sàng · Học ngay"
                    else -> "Hoàn thành bài trước để mở khóa"
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(48.dp)) {
                        Surface(
                            shape = CircleShape, color = if (completed || unlocked) CyberSurfaceLight else CyberBlack,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    completed -> Icon(Icons.Default.Check, contentDescription = "Đã hoàn thành", tint = color)
                                    !unlocked -> Icon(Icons.Default.Lock, contentDescription = "Chưa mở khóa", tint = color)
                                    else -> Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = color)
                                }
                            }
                        }
                        if (index < chapter.lessons.lastIndex) {
                            Box(Modifier.width(3.dp).heightIn(min = 48.dp).background(CyberSurfaceLight, CircleShape))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        onClick = { onLessonSelect(lesson) },
                        enabled = unlocked,
                        shape = RoundedCornerShape(24.dp),
                        color = if (unlocked && !completed) CyberSurfaceLight else CyberBlack,
                        modifier = Modifier.weight(1f),
                        border = if (unlocked && !completed) BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.25f)) else null
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = CyberText)
                            Text(lesson.description, style = MaterialTheme.typography.bodyMedium, color = CyberMuted)
                            Text(stateText, style = MaterialTheme.typography.labelMedium, color = color)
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
            // Viền phát sáng màu của giá trị (XP=vàng, accuracy=xanh, time=tím)
            .neonGlow(color = valueColor.copy(alpha = 0.2f), radius = 12.dp, shape = RoundedCornerShape(24.dp))
            .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
    ) {
        if (isHorizontal) {
            // Layout ngang: [Icon + Label] ←—————————————————→ [Giá trị]
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = label, color = CyberMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    fontFamily = AppFont
                )
            }
        } else {
            // Layout dọc: Icon + Label ở trên, giá trị lớn ở dưới
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = icon, contentDescription = label, tint = valueColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label, color = CyberMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = value,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    fontFamily = AppFont
                )
            }
        }
    }
}
