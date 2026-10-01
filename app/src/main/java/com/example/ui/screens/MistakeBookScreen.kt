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
// ║                   SỔ LỖI ÔN TẬP (MistakeBookScreen)                 ║
// ║                                                                      ║
// ║  Hiển thị các câu hỏi mà người dùng trả lời sai trong bài học.      ║
// ║  Người dùng có thể làm lại câu đúng để:                             ║
// ║    - Nhận +2 XP phần thưởng                                          ║
// ║    - Xóa câu đó khỏi sổ lỗi (nếu trả lời đúng)                     ║
// ║                                                                      ║
// ║  Hỗ trợ 2 dạng câu hỏi:                                             ║
// ║    1. Trắc nghiệm (Multiple Choice) → chọn 1 trong N đáp án        ║
// ║    2. Điền vào chỗ trống (Text Input) → gõ đoạn code               ║
// ║                                                                      ║
// ║  Dữ liệu đến từ: Room DB (bảng MistakeEntity) → ViewModel           ║
// ║    → filteredMistakes (lọc theo ngôn ngữ) → MistakeBookScreen       ║
// ╚══════════════════════════════════════════════════════════════════════╝
@Composable
fun MistakeBookScreen(
    viewModel: AppViewModel,
    mistakes: List<MistakeEntity>
) {
    // ── TRƯỜNG HỢP SỔ LỖI TRỐNG ──
    // Nếu chưa có lỗi nào → hiển thị màn hình chúc mừng và thoát khỏi Composable
    if (mistakes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.mascot_victory),
                contentDescription = "Zero Mistakes Mascot Victory",
                modifier = Modifier.size(170.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "[MISTAKE DATABASE EMPTY]",
                color = CyberPrimary,
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tuyệt vời! Bạn đang chạy hệ thống ổn định và không thu thập được lỗi sai nào. Hãy tiếp tục làm bài học để luyện tập nhé! 💻",
                color = CyberText,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
        return  // Dừng tại đây, không render phần còn lại
    }

    // ── XÁC ĐỊNH CÂU LỖI ĐANG HIỂN THỊ ──
    // coerceIn(0, size-1) đảm bảo index không vượt ra ngoài danh sách
    val safeIndex = viewModel.activeMistakeIndex.coerceIn(0, mistakes.size - 1)
    val mistake = mistakes[safeIndex]

    // Tách chuỗi đáp án từ JSON lưu dưới dạng chuỗi phân cách bằng "||"
    // Ví dụ: "int||float||str||bool" → ["int", "float", "str", "bool"]
    val optionsList = remember(mistake) {
        mistake.optionsJson.split("||")
    }

    // focusManager dùng để ẩn bàn phím ảo khi bấm ra ngoài TextField
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            // pointerInput + detectTapGestures: khi bấm vào bất kỳ đâu → ẩn bàn phím
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── HEADER SỔ LỖI ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.4f, backgroundAlpha = 0.15f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.mascot_wrong),
                    contentDescription = "Mascot Sad Over Bugs",
                    modifier = Modifier.size(56.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SỔ TAY ÔN TẬP (MISTAKE BOOK)",
                        color = CyberAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = JetBrainsMonoFont
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Còn ${mistakes.size} lỗi cần fix! Cùng gỡ bug để giải cứu LingoBot và nhận +2 XP nào! 🐛",
                        color = CyberText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // ── THẺ CÂU HỎI ĐANG ÔN ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neonGlow(color = CyberSecondary.copy(alpha = 0.15f), radius = 16.dp, shape = RoundedCornerShape(24.dp))
                .glassmorphism(shape = RoundedCornerShape(24.dp), borderAlpha = 0.3f, backgroundAlpha = 0.1f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Hiển thị số thứ tự và tên bài học gốc của câu hỏi này
                Text(
                    text = "LỖI SAI ${safeIndex + 1}/${mistakes.size} • ${mistake.lessonTitle}",
                    color = CyberSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    fontFamily = JetBrainsMonoFont
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = mistake.questionText,
                    color = CyberText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // ── KHỐI CODE MINH HỌA ──
        // Chỉ hiển thị nếu câu hỏi có đoạn code đi kèm (không rỗng)
        if (mistake.codeSnippet.isNotEmpty()) {
            // TerminalCodeBlock là Composable tùy chỉnh hiển thị code có syntax highlight
            // Xem chi tiết tại Components.kt
            TerminalCodeBlock(code = mistake.codeSnippet)
        }

        // ── PHẦN TRẢ LỜI (2 DẠNG) ──
        if (mistake.isTextInput()) {
            // DẠNG 1: Điền vào ô trống (gõ đoạn code)
            // enabled = false sau khi đã kiểm tra → khóa không cho sửa
            OutlinedTextField(
                value = viewModel.inputTextAnswer,
                onValueChange = { if (!viewModel.isMistakeAnswerChecked) viewModel.updateInputTextAnswer(it) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                enabled = !viewModel.isMistakeAnswerChecked,
                textStyle = LocalTextStyle.current.copy(
                    color = CyberPrimary,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 14.sp
                ),
                placeholder = { Text("Sửa lại đoạn mã đúng...", color = CyberMuted, fontFamily = JetBrainsMonoFont, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = CyberSecondary,
                    disabledBorderColor = CyberSurfaceLight,
                    focusedContainerColor = CyberSurfaceLight.copy(alpha = 0.5f),
                    unfocusedContainerColor = CyberSurface
                ),
                shape = RoundedCornerShape(4.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )
        } else {
            // DẠNG 2: Trắc nghiệm chọn đáp án
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                optionsList.forEachIndexed { idx, option ->
                    val isSelected = (viewModel.selectedMistakeOptionIdx == idx)
                    val isChecked = viewModel.isMistakeAnswerChecked
                    val isCorrect = mistake.correctAnswerIdx == idx

                    // Màu nền nút thay đổi theo trạng thái:
                    //   Đã check + đúng    → xanh lá mờ
                    //   Đã check + sai     → đỏ/cam mờ
                    //   Đang chọn (chưa check) → xám sáng
                    //   Bình thường        → xám tối
                    val btnColor = when {
                        isChecked && isCorrect            -> CyberPrimary.copy(alpha = 0.2f)
                        isChecked && isSelected && !isCorrect -> CyberAccent.copy(alpha = 0.2f)
                        isSelected                        -> CyberSurfaceLight
                        else                              -> CyberSurface
                    }

                    KeycapButton(
                        onClick = { viewModel.selectMistakeOption(idx) },
                        containerColor = btnColor,
                        accentColor = if (isSelected) CyberSecondary else CyberSurfaceLight,
                        // Khóa nút sau khi đã kiểm tra (không cho chọn lại)
                        enabled = !isChecked
                    ) {
                        Text(
                            text = option,
                            color = when {
                                isChecked && isCorrect            -> CyberPrimary
                                isChecked && isSelected && !isCorrect -> CyberAccent
                                isSelected                        -> CyberSecondary
                                else                              -> CyberText
                            },
                            fontSize = 13.sp,
                            fontFamily = JetBrainsMonoFont,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // ── KẾT QUẢ VÀ GIẢI THÍCH ──
        // Chỉ hiển thị sau khi người dùng bấm SUBMIT
        if (viewModel.isMistakeAnswerChecked) {
            val glowColor = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlow(color = glowColor.copy(alpha = 0.3f), radius = 20.dp, shape = RoundedCornerShape(24.dp))
                    .glassmorphism(
                        shape = RoundedCornerShape(24.dp),
                        borderAlpha = 0.6f,
                        backgroundAlpha = 0.2f
                    )
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    // Icon check xanh (đúng) hoặc X đỏ (sai)
                    Icon(
                        imageVector = if (viewModel.isMistakeCorrect) Icons.Default.OfflinePin else Icons.Default.Dangerous,
                        contentDescription = "Validation status",
                        tint = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (viewModel.isMistakeCorrect) "ĐÃ KHẮC PHỤC THÀNH CÔNG! +2 XP 🌟" else "VẪN CHƯA ĐÚNG! ❌",
                            color = if (viewModel.isMistakeCorrect) CyberPrimary else CyberAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMonoFont
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        // Giải thích tại sao đáp án đúng/sai (lấy từ DB)
                        Text(
                            text = mistake.explanation,
                            color = CyberText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Đẩy các nút action xuống cuối màn hình
        Spacer(modifier = Modifier.weight(1f))

        // ── NÚT HÀNH ĐỘNG (SUBMIT / TIẾP THEO) ──
        if (!viewModel.isMistakeAnswerChecked) {
            // Nút KIỂM TRA — enabled khi người dùng đã chọn/điền đáp án
            KeycapButton(
                onClick = { viewModel.checkMistakeAnswer(mistake) },
                containerColor = CyberPrimary,
                accentColor = CyberPrimary,
                enabled = if (mistake.isTextInput()) viewModel.inputTextAnswer.isNotBlank() else viewModel.selectedMistakeOptionIdx != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "KIỂM TRA BẢN VÁ (SUBMIT)",
                    color = if ((mistake.isTextInput() && viewModel.inputTextAnswer.isNotBlank()) || (!mistake.isTextInput() && viewModel.selectedMistakeOptionIdx != null)) CyberSurface else CyberMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        } else {
            // Sau khi đã kiểm tra → hiện nút TIẾP THEO để chuyển sang câu lỗi kế tiếp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                KeycapButton(
                    onClick = { viewModel.nextMistakePage(mistake, mistakes.size) },
                    containerColor = CyberSecondary,
                    accentColor = CyberSecondary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TIẾP THEO ->",
                        color = CyberSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
