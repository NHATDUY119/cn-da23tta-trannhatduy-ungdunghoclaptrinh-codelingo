package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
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
// ║                   MÀN HÌNH HỌC TẬP CHÍNH (HomeScreen)               ║
// ║                                                                      ║
// ║  Hiển thị lộ trình học dạng "Skill Map" — bản đồ kỹ năng.           ║
// ║  Dữ liệu được tổ chức theo cấu trúc: Chapter → Lesson              ║
// ║                                                                      ║
// ║  Logic mở khóa bài học (Sequential Unlocking):                      ║
// ║    - Bài học đầu tiên luôn được mở                                   ║
// ║    - Bài học N+1 chỉ được mở khi bài học N đã hoàn thành (completed)║
// ║    → Tạo ra lộ trình học tuyến tính, đảm bảo người dùng học đúng   ║
// ║      thứ tự từ cơ bản đến nâng cao                                  ║
// ║                                                                      ║
// ║  Composable trong file:                                              ║
// ║  1. HomeScreen       → Màn hình chính (LazyColumn)                  ║
// ║  2. ChapterSkillNode → Card của từng chương (Chapter)               ║
// ║  3. StatGridItem     → Thẻ thống kê (dùng trong màn hình kết thúc) ║
// ╚══════════════════════════════════════════════════════════════════════╝

// ╔══════════════════════════════════════════════════════════════════════╗
// ║  1. HomeScreen                                                       ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    progress: UserProgress,
    completedLessons: List<LessonProgress>
) {
    val language = progress.currentLanguage
    val dynamicChapters by viewModel.currentChapters.collectAsState()
    val chapters = if (dynamicChapters.isNotEmpty()) dynamicChapters else remember(language) { LessonData.getChapters(language) }
    val curriculumVersion = viewModel.currentCurriculumVersion
    var selectedTheoryChapter by remember { mutableStateOf<Chapter?>(null) }

    // ── LOGIC MỞ KHÓA BÀI HỌC ──
    // Duyệt tuần tự qua từng chapter và lesson:
    //   - Nếu bài trước đã complete → thêm bài này vào danh sách "unlocked"
    //   - previousCompleted = true để bài đầu tiên luôn được mở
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

    // LazyColumn: render list hiệu quả, chỉ render các item đang hiển thị trên màn hình
    // (tương đương RecyclerView truyền thống nhưng với Compose API)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ── MASCOT COMPANION & STATUS HEADER ──
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphism(shape = RoundedCornerShape(16.dp), borderAlpha = 0.4f, backgroundAlpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Linh vật mèo Cyber Coder (tự động phản ứng cảm xúc theo số lượng Tim)
                    val isLowHearts = progress.hearts <= 1
                    val mascotRes = if (isLowHearts) R.drawable.mascot_exhausted else R.drawable.mascot_cyber_cat
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .neonGlow(
                                color = if (isLowHearts) CyberAccent.copy(alpha = 0.4f) else CyberPrimary.copy(alpha = 0.3f),
                                radius = 10.dp,
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .background(CyberBlack)
                            .border(
                                1.5.dp,
                                Brush.linearGradient(
                                    if (isLowHearts) listOf(CyberAccent, CyberYellow) else listOf(CyberPrimary, CyberSecondary)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = mascotRes),
                            contentDescription = "CodeLingo Mascot Companion",
                            modifier = Modifier.size(64.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLowHearts) "LingoBot [CẠN NĂNG LƯỢNG]" else "LingoBot AI",
                                color = if (isLowHearts) CyberAccent else CyberPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFont
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isLowHearts) CyberAccent.copy(alpha = 0.15f) else CyberPrimary.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isLowHearts) CyberAccent.copy(alpha = 0.4f) else CyberPrimary.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (isLowHearts) "LOW HP" else "OTA v$curriculumVersion",
                                    fontSize = 8.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLowHearts) CyberAccent else CyberPrimary,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isLowHearts) "Mình sắp kiệt sức rồi (còn ${progress.hearts} Tim)! Mau ghé Cửa Hàng nạp sinh lực để tiếp tục code nhé! 💔"
                                   else "Chào mừng bạn! Hãy giải mã các thử thách $language và tích lũy XP cùng tôi hôm nay nhé! 🚀",
                            color = if (isLowHearts) CyberAccent.copy(alpha = 0.9f) else CyberText,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // ── BANNER SÂN CHƠI CODE TỰ DO (CODE PLAYGROUND) ──
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.PLAYGROUND) }
                    .neonGlow(CyberSecondary.copy(alpha = 0.2f), radius = 10.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSecondary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(listOf(CyberSecondary.copy(alpha = 0.25f), CyberPrimary.copy(alpha = 0.15f)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Playground",
                            tint = CyberSecondary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CODE PLAYGROUND",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberSecondary,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = CyberYellow.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, CyberYellow.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "SANDBOX",
                                    fontSize = 8.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberYellow,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tự do viết và chạy thử mã Python & C trực tiếp trên Cloud Wandbox!",
                            fontSize = 11.sp,
                            color = CyberText.copy(alpha = 0.8f),
                            lineHeight = 15.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = "Mở",
                        tint = CyberSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // ── BANNER MINIGAME RPG: DIỆT TRÙM BUG MONSTER ──
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.navigateTo(AppScreen.BOSS_BATTLE) }
                    .neonGlow(CyberAccent.copy(alpha = 0.25f), radius = 12.dp, shape = RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = CyberSurface,
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(CyberAccent, CyberPink, CyberPrimary)))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar Boss & Hero thu nhỏ
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CyberBlack)
                            .border(1.5.dp, CyberAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.boss_syntax_goblin),
                            contentDescription = "Boss Bug Monster",
                            modifier = Modifier.size(50.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "DIỆT TRÙM BUG MONSTER",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMonoFont,
                                color = CyberAccent,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = CyberPink.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, CyberPink.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "BOSS RPG",
                                    fontSize = 8.sp,
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPink,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Khiêu chiến 4 Đại Trùm Lỗi Code • Đoạt Cyber Gems 💎 & Danh Hiệu!",
                            fontSize = 11.sp,
                            color = CyberText.copy(alpha = 0.85f),
                            lineHeight = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = "Mở Boss Arena",
                        tint = CyberAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // ── DANH SÁCH CHAPTER ──
        // items() là extension function của LazyColumn, tương đương forEach
        // Mỗi chapter được render thành một ChapterSkillNode
        items(chapters) { chapter ->
            ChapterSkillNode(
                chapter = chapter,
                completedLessons = completedLessons,
                unlockedLessonIds = unlockedLessonIds,
                onLessonSelect = { lesson ->
                    // Gọi ViewModel để bắt đầu bài học → chuyển sang LessonScreen
                    viewModel.startLesson(chapter, lesson)
                },
                onOpenTheory = { selectedTheoryChapter = it }
            )
        }

        // Khoảng trống cuối danh sách (tránh nội dung bị che bởi BottomBar)
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // ── BOTTOM SHEET CẨM NANG LÝ THUYẾT CHƯƠNG ──
    selectedTheoryChapter?.let { chapter ->
        ChapterTheoryBottomSheet(
            chapter = chapter,
            onDismiss = { selectedTheoryChapter = null },
            onStartFirstLesson = {
                val firstLesson = chapter.lessons.firstOrNull()
                if (firstLesson != null && unlockedLessonIds.contains(firstLesson.id)) {
                    viewModel.startLesson(chapter, firstLesson)
                }
            }
        )
    }
}

// ╔══════════════════════════════════════════════════════════════════════╗
// ║  2. ChapterSkillNode                                                 ║
// ║                                                                      ║
// ║  Composable hiển thị một chương học (Chapter) bao gồm:              ║
// ║    - Banner tiêu đề chương (tên, mô tả phụ, chữ số thứ tự)         ║
// ║    - Danh sách Lesson Card xen kẽ trái/phải (Zigzag layout)        ║
// ║                                                                      ║
// ║  Mỗi Lesson Card có 3 trạng thái:                                   ║
// ║    LOCKED     → Chưa mở khóa, icon 🔒, nút "BỊ KHÓA" (xám)       ║
// ║    UNLOCKED   → Đã mở, phát sáng xanh, nút "HỌC NGAY" (xanh)     ║
// ║    COMPLETED  → Đã hoàn thành, hiện điểm %, nút "LUYỆN LẠI"       ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun ChapterSkillNode(
    chapter: Chapter,
    completedLessons: List<LessonProgress>,
    unlockedLessonIds: Set<String>,
    onLessonSelect: (Lesson) -> Unit,
    onOpenTheory: (Chapter) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    // Tạo map lessonId → LessonProgress để tra cứu nhanh hơn (O(1) thay vì O(n))
    val completedMap = remember(completedLessons) {
        completedLessons.associateBy { it.lessonId }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ── BANNER TIÊU ĐỀ CHƯƠNG ──
        // Gradient ngang từ CyberSurface → CyberBlack tạo chiều sâu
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
            // Hình tròn hiển thị ký tự cuối của chapter.id (ví dụ: "ch1" → "1")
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
            Column(modifier = Modifier.weight(1f)) {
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

            Spacer(modifier = Modifier.width(8.dp))

            // Nút mở cẩm nang tài liệu lý thuyết của chương
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        SoundPlayer.playClick()
                        onOpenTheory(chapter)
                    },
                shape = RoundedCornerShape(20.dp),
                color = CyberPrimary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Cẩm nang lý thuyết",
                        tint = CyberPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LÝ THUYẾT",
                        color = CyberPrimary,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont
                    )
                }
            }
        }

        // ── DANH SÁCH LESSON (ZIG-ZAG LAYOUT) ──
        // forEachIndexed: lấy cả index (idx) và giá trị (lesson)
        chapter.lessons.forEachIndexed { idx, lesson ->
            val progressState = completedMap[lesson.id]
            val isCompleted = progressState?.completed == true
            val lastScore = progressState?.lastScorePercent ?: 0
            val isUnlocked = unlockedLessonIds.contains(lesson.id)

            // Zigzag: bài index chẵn căn trái, bài index lẻ căn phải
            val alignment = when (idx % 2) {
                0    -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                contentAlignment = alignment
            ) {
                // Modifier cơ sở: luôn chiếm 92% chiều rộng + clickable
                val baseModifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clickable {
                        if (!isUnlocked) {
                            // Bài bị khóa: phát âm thanh sai + hiện Toast thông báo
                            SoundPlayer.playIncorrect()
                            android.widget.Toast.makeText(context, "Hãy hoàn thành bài học trước đó để giải mã tín hiệu này!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            onLessonSelect(lesson)
                        }
                    }

                // Modifier cuối: thêm visual khác nhau theo trạng thái
                val finalModifier = if (isUnlocked && !isCompleted) {
                    // Đã mở, chưa học → phát sáng xanh nổi bật
                    baseModifier
                        .neonGlow(color = CyberPrimary.copy(alpha = 0.3f), radius = 16.dp)
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.6f, backgroundAlpha = 0.25f)
                } else if (isCompleted) {
                    // Đã hoàn thành → viền mờ hơn, nền nhạt hơn
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.15f)
                } else {
                    // Bị khóa → viền và nền rất mờ (gần như trong suốt)
                    baseModifier
                        .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.1f, backgroundAlpha = 0.05f)
                }

                Box(modifier = finalModifier) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                // Màu chữ khác nhau theo trạng thái: xanh (done), mờ (locked), trắng (open)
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
                            // Hiển thị điểm % của lần làm gần nhất nếu đã hoàn thành
                            if (isCompleted) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    // CircularProgressIndicator nhỏ thể hiện % điểm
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

                        // ── NÚT HÀNH ĐỘNG ──
                        // Văn bản và màu sắc nút thay đổi theo 3 trạng thái của lesson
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
                                    // Hiện icon khóa khi bài bị locked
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

// ╔══════════════════════════════════════════════════════════════════════╗
// ║  3. StatGridItem                                                     ║
// ║                                                                      ║
// ║  Thẻ thống kê (Stat Card) dùng trong màn hình kết thúc bài học.     ║
// ║  Hỗ trợ 2 chế độ layout:                                            ║
// ║    isHorizontal = false (mặc định) → Icon + Label ở trên, giá trị  ║
// ║                                       lớn ở dưới (kiểu Card dọc)   ║
// ║    isHorizontal = true              → Icon + Label bên trái, giá trị║
// ║                                       bên phải (kiểu Row ngang)     ║
// ║  Ví dụ sử dụng: "+25 XP" | "80%" | "2m 30s"                        ║
// ╚══════════════════════════════════════════════════════════════════════╝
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
            .neonGlow(color = valueColor.copy(alpha = 0.2f), radius = 12.dp, shape = RoundedCornerShape(16.dp))
            .glassmorphism(shape = RoundedCornerShape(16.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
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
            // Layout dọc: Icon + Label ở trên, giá trị lớn ở dưới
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
