package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LanguageLogo
import com.example.ui.TerminalCodeBlock
import com.example.ui.glassmorphism
import com.example.ui.neonGlow
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.AppViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R

// ============================================================================
// FILE: PlaygroundScreen.kt
// MÔ TẢ: Sân chơi Lập trình Tự do (Interactive Code Playground / Mobile IDE)
//        Cho phép sinh viên tự do sáng tạo, viết và chạy thử mã Python & C
// ============================================================================

data class CodeSnippetTemplate(
    val title: String,
    val description: String,
    val language: String,
    val code: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("Python") }

    // Bắt phím Back của hệ thống Android để quay về màn hình trước đó
    BackHandler {
        onBack()
    }

    // Danh sách snippet mẫu chuẩn sư phạm
    val pythonSnippets = remember {
        listOf(
            CodeSnippetTemplate(
                title = "1. Hello World Cơ bản",
                description = "Xuất dữ liệu và chuỗi văn bản ra console",
                language = "Python",
                code = "# Chương trình Python đầu tiên\nprint(\"Xin chào thế giới từ CodeLingo!\")\nprint(\"Tôi đang lập trình trên di động 🚀\")"
            ),
            CodeSnippetTemplate(
                title = "2. Tính tổng dãy số từ 1 đến N",
                description = "Vòng lặp For và biến cộng dồn",
                language = "Python",
                code = "n = 10\ntong = 0\nfor i in range(1, n + 1):\n    tong += i\n\nprint(f\"Tổng các số từ 1 đến {n} là:\", tong)"
            ),
            CodeSnippetTemplate(
                title = "3. Kiểm tra Số nguyên tố",
                description = "Hàm def, câu lệnh rẽ nhánh if-else",
                language = "Python",
                code = "def is_prime(num):\n    if num < 2:\n        return False\n    for i in range(2, int(num ** 0.5) + 1):\n        if num % i == 0:\n            return False\n    return True\n\nso_kiem_tra = 17\nif is_prime(so_kiem_tra):\n    print(f\"{so_kiem_tra} là số nguyên tố! ✓\")\nelse:\n    print(f\"{so_kiem_tra} không phải số nguyên tố!\")"
            ),
            CodeSnippetTemplate(
                title = "4. Danh sách (List) & Thao tác mảng",
                description = "Tạo mảng, thêm phần tử và duyệt danh sách",
                language = "Python",
                code = "mon_hoc = [\"Python\", \"C/C++\", \"Java\", \"Kotlin\"]\nmon_hoc.append(\"Rust\")\n\nprint(\"Danh sách ngôn ngữ lập trình:\")\nfor idx, lang in enumerate(mon_hoc, 1):\n    print(f\"{idx}. {lang}\")"
            )
        )
    }

    val cSnippets = remember {
        listOf(
            CodeSnippetTemplate(
                title = "1. C Hello World Chuẩn",
                description = "Cấu trúc hàm main() và lệnh printf",
                language = "C",
                code = "#include <stdio.h>\n\nint main() {\n    printf(\"Xin chao the gioi C Programming!\\n\");\n    printf(\"Bien dich thanh cong tren Cloud Sandbox!\\n\");\n    return 0;\n}"
            ),
            CodeSnippetTemplate(
                title = "2. Vòng lặp For tính Tổng",
                description = "Khai báo biến int và vòng lặp for",
                language = "C",
                code = "#include <stdio.h>\n\nint main() {\n    int n = 10;\n    int sum = 0;\n    for (int i = 1; i <= n; i++) {\n        sum += i;\n    }\n    printf(\"Tong cac so tu 1 den %d la: %d\\n\", n, sum);\n    return 0;\n}"
            ),
            CodeSnippetTemplate(
                title = "3. Mảng 1 chiều & Tìm Max",
                description = "Duyệt mảng số nguyên và tìm phần tử lớn nhất",
                language = "C",
                code = "#include <stdio.h>\n\nint main() {\n    int arr[] = {12, 45, 7, 89, 23, 64};\n    int n = sizeof(arr) / sizeof(arr[0]);\n    int max = arr[0];\n\n    for (int i = 1; i < n; i++) {\n        if (arr[i] > max) {\n            max = arr[i];\n        }\n    }\n    printf(\"Gia tri lon nhat trong mang la: %d\\n\", max);\n    return 0;\n}"
            ),
            CodeSnippetTemplate(
                title = "4. Con trỏ cơ bản (Pointer)",
                description = "Toán tử địa chỉ & và giải tham chiếu *",
                language = "C",
                code = "#include <stdio.h>\n\nint main() {\n    int x = 100;\n    int *ptr = &x;\n\n    printf(\"Gia tri cua x: %d\\n\", x);\n    printf(\"Dia chi bo nho cua x: %p\\n\", (void*)&x);\n    printf(\"Gia tri qua con tro *ptr: %d\\n\", *ptr);\n    return 0;\n}"
            )
        )
    }

    // Mã nguồn hiện tại trong Playground (không key theo selectedLanguage để tránh ghi đè code từ AI Tutor)
    var currentCode by remember {
        mutableStateOf(
            if (selectedLanguage == "C") cSnippets[0].code else pythonSnippets[0].code
        )
    }

    var showSnippetsBottomSheet by remember { mutableStateOf(false) }

    // Đánh thức trước máy chủ Vercel/DB ngay khi mở Terminal để giảm độ trễ lần chạy đầu
    LaunchedEffect(Unit) {
        viewModel.warmUpTerminalServer()
    }

    // Tự động nạp mã nguồn được gửi từ Gia sư AI hoặc Bí kíp ôn tập
    LaunchedEffect(viewModel.playgroundInitialCode) {
        viewModel.playgroundInitialCode?.let { initCode ->
            val initLang = viewModel.playgroundInitialLanguage ?: "Python"
            selectedLanguage = if (initLang.equals("c", ignoreCase = true)) "C" else "Python"
            currentCode = initCode
            viewModel.clearCodeRunOutput()
            viewModel.clearPlaygroundInitialData()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // ── TOP APP BAR ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Trở về",
                        tint = CyberPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Terminal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AppFont,
                        color = CyberPrimary,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Viết và chạy thử Python hoặc C",
                        fontSize = 12.sp,
                        color = CyberMuted,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Nút mở danh sách mẫu code
            Button(
                onClick = { showSnippetsBottomSheet = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = IceBlueContainer,
                    contentColor = CyberPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 48.dp).wrapContentWidth()
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = CyberPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mẫu code",
                    fontSize = 13.sp,
                    color = CyberPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = AppFont,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // ── THANH CHUYỂN ĐỔI NGÔN NGỮ (Bento Pill Switcher) ──
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = IceBlueContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Python" to "Python 3", "C" to "C (GCC)").forEach { (langKey, label) ->
                    val isSelected = selectedLanguage == langKey
                    Surface(
                        onClick = {
                            if (selectedLanguage != langKey) {
                                selectedLanguage = langKey
                                currentCode = if (langKey == "C") cSnippets[0].code else pythonSnippets[0].code
                                viewModel.clearCodeRunOutput()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) NavyHeroBg else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LanguageLogo(language = langKey, size = 16.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontFamily = AppFont,
                                color = if (isSelected) NavyHeroText else CyberMuted,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // ── THANH TIỆN ÍCH BIÊN TẬP (Editor Utility Bar) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mã của bạn",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = AppFont,
                color = CyberText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Nút reset code về mẫu đầu
                TextButton(
                    onClick = {
                        currentCode = if (selectedLanguage == "C") cSnippets[0].code else pythonSnippets[0].code
                        viewModel.clearCodeRunOutput()
                    },
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = CyberMuted, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Làm mới",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberMuted,
                        fontFamily = AppFont,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Nút xóa trắng
                TextButton(
                    onClick = {
                        currentCode = ""
                        viewModel.clearCodeRunOutput()
                    },
                    modifier = Modifier.heightIn(min = 44.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = CyberAccent, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Xóa hết",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CyberAccent,
                        fontFamily = AppFont,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // ── KHUNG TRÌNH BIÊN SOẠN CODE TRỰC TIẾP (Inline Interactive Terminal IDE) ──
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            TerminalCodeBlock(
                code = currentCode,
                language = selectedLanguage,
                isEditable = true,
                onCodeChange = { currentCode = it },
                onRunCode = {
                    viewModel.runCodeOnline(currentCode, selectedLanguage)
                },
                isRunningCode = viewModel.isRunningCode,
                output = viewModel.codeRunOutput,
                onCloseOutput = { viewModel.clearCodeRunOutput() },
                executionTimeMs = viewModel.codeRunExecutionTime,
                isSuccess = viewModel.codeRunSuccess,
                runButtonEnabled = currentCode.isNotBlank(),
                runButtonTooltip = "▶ Chạy",
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    // ── BOTTOM SHEET DANH SÁCH MẪU CODE (Tương thích Light & Dark Mode) ──
    if (showSnippetsBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSnippetsBottomSheet = false },
            containerColor = CyberSurface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = CyberPrimary) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_thinking),
                        contentDescription = "Mascot Thinking",
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CHỌN CODE MẪU (${selectedLanguage.uppercase()})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AppFont,
                            color = CyberPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Bấm vào mẫu để chèn nhanh vào Trình soạn thảo và chạy thử nghiệm:",
                            fontSize = 12.sp,
                            color = CyberMuted
                        )
                    }
                }

                val activeSnippets = if (selectedLanguage == "C") cSnippets else pythonSnippets

                activeSnippets.forEach { snippet ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                currentCode = snippet.code
                                viewModel.clearCodeRunOutput()
                                showSnippetsBottomSheet = false
                            },
                        colors = CardDefaults.cardColors(containerColor = CyberSurfaceLight),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyberPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = snippet.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AppFont,
                                    color = CyberText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = CyberPrimary, modifier = Modifier.size(12.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = snippet.description,
                                fontSize = 12.sp,
                                color = CyberMuted,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.heightIn(min = 48.dp))
            }
        }
    }
}
