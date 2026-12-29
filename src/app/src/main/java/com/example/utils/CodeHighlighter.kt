package com.example.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

// ============================================================================
// FILE: CodeHighlighter.kt
// MÔ TẢ: Tiện ích tô màu cú pháp (Syntax Highlighting) cho đoạn code
//         hiển thị trong TerminalCodeBlock trên giao diện.
//
// CÁCH HOẠT ĐỘNG:
//   1. Nhận vào chuỗi code thuần (plain text) + ngôn ngữ (Python/C).
//   2. Sử dụng Regex để tìm kiếm các pattern: keyword, function, number, string, comment.
//   3. Áp dụng SpanStyle (màu sắc, font weight) lên từng vùng khớp regex.
//   4. Trả về AnnotatedString - chuỗi có đánh dấu màu để Compose Text render.
//
// THỨ TỰ ÁP DỤNG MÀU (quan trọng vì có thể bị chồng chéo):
//   Keywords → Functions → Numbers → Strings → Comments (cuối cùng, ghi đè tất cả)
//
// BẢNG MÀU: đổi theo chế độ sáng/tối để giữ độ tương phản trên nền code.
// ============================================================================
object CodeHighlighter {

    /**
     * Tô màu cú pháp cho đoạn code.
     *
     * @param code Đoạn mã nguồn cần tô màu (plain text).
     * @param language Ngôn ngữ lập trình ("Python" hoặc "C") - quyết định danh sách keyword.
     * @param isDark Chọn bảng màu cho nền code sáng hoặc tối.
     * @return [AnnotatedString] - Chuỗi đã được đánh dấu màu, sẵn sàng cho Compose Text.
     */
    fun highlightCode(code: String, language: String = "Python", isDark: Boolean = true): AnnotatedString {
        val KeywordColor = if (isDark) Color(0xFF7CC2FF) else Color(0xFF1D4ED8)
        val FunctionColor = if (isDark) Color(0xFF93C5FD) else Color(0xFF0B2240)
        val StringColor = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)
        val NumberColor = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
        val CommentColor = if (isDark) Color(0xFF94A8C4) else Color(0xFF64748B)
        return buildAnnotatedString {
            // Bước 0: Đưa toàn bộ code vào AnnotatedString (chưa tô màu)
            append(code)
            
            // ── Bước 1: Tô màu từ khóa (Keywords) ──
            // Tùy theo ngôn ngữ, danh sách keyword sẽ khác nhau
            val keywordsList = if (language.lowercase() == "c") {
                listOf("int", "char", "float", "double", "return", "if", "else", "while", "for", "include", "void", "break", "continue")
            } else {
                listOf("def", "if", "else", "elif", "while", "for", "in", "import", "as", "return", "break", "continue", "True", "False", "and", "or", "not", "is")
            }
            
            // \b = word boundary → đảm bảo chỉ khớp từ nguyên vẹn (tránh "define" khớp "def")
            val keywordRegex = Regex("""\b(${keywordsList.joinToString("|")})\b""")
            keywordRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = KeywordColor, fontWeight = FontWeight.Bold),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // ── Bước 2: Tô màu tên hàm built-in (Functions) ──
            // Chỉ khớp khi tên hàm đứng ngay trước dấu ngoặc mở "("
            val functionsList = if (language.lowercase() == "c") {
                listOf("printf", "scanf", "main")
            } else {
                listOf("print", "range", "len", "input", "int", "str", "float", "list", "dict", "append")
            }
            val functionRegex = Regex("""\b(${functionsList.joinToString("|")})(?=\s*\()""")
            functionRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = FunctionColor, fontWeight = FontWeight.Normal),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // ── Bước 3: Tô màu số (Numbers) ──
            val numberRegex = Regex("""\b(\d+)\b""")
            numberRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = NumberColor, fontWeight = FontWeight.Normal),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // ── Bước 4: Tô màu chuỗi ký tự (Strings) ──
            // Hỗ trợ cả dấu nháy đơn ('...') và dấu nháy kép ("...")
            // Xử lý ký tự escape (\") bên trong chuỗi
            val stringRegex = Regex(""""[^"\\]*(?:\\.[^"\\]*)*"|'[^'\\]*(?:\\.[^'\\]*)*'""")
            stringRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = StringColor, fontWeight = FontWeight.Bold),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // ── Bước 5: Tô màu comment (Comments) - ÁP DỤNG CUỐI CÙNG ──
            // Quan trọng: Comment được tô cuối cùng để ghi đè (override) lên tất cả
            // các style trước đó (keyword, string, number nằm trong comment sẽ bị mờ đi)
            val commentRegex = if (language.lowercase() == "c") {
                Regex("""(//.*|/\*[\s\S]*?\*/)""") // C: dòng "//" hoặc khối "/* */"
            } else {
                Regex("""(#.*)""")                  // Python: dòng "#"
            }
            commentRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = CommentColor, fontWeight = FontWeight.Normal),
                    match.range.first,
                    match.range.last + 1
                )
            }
        }
    }

    /**
     * Định dạng văn bản phản hồi của Gia sư AI từ Markdown sang AnnotatedString đẹp mắt.
     * Chuyển đổi:
     *   - **in đậm** -> FontWeight.Bold + màu nổi bật
     *   - `inline code` -> JetBrainsMonoFont + nền mờ nổi bật
     *   - Gạch đầu dòng -> Ký hiệu bullet point •
     */
    fun formatAiMarkdown(
        rawText: String,
        boldColor: Color,
        codeColor: Color,
        codeBgColor: Color
    ): AnnotatedString {
        return buildAnnotatedString {
            val regex = Regex("""(\[.*?\]\(https?://[^\s)]+\)|https?://[^\s)]+|\*\*.*?\*\*|`.*?`|(?m)^[-*]\s+)""")
            var lastIdx = 0

            for (match in regex.findAll(rawText)) {
                if (match.range.first > lastIdx) {
                    append(rawText.substring(lastIdx, match.range.first))
                }

                val matchedStr = match.value
                when {
                    matchedStr.startsWith("[") && matchedStr.contains("](") && matchedStr.endsWith(")") -> {
                        val label = matchedStr.substring(1, matchedStr.indexOf("]("))
                        val url = matchedStr.substring(matchedStr.indexOf("](") + 2, matchedStr.length - 1)
                        val start = length
                        pushStringAnnotation(tag = "URL", annotation = url)
                        append(label)
                        addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = boldColor,
                                textDecoration = TextDecoration.Underline
                            ),
                            start,
                            length
                        )
                        pop()
                    }
                    matchedStr.startsWith("http://") || matchedStr.startsWith("https://") -> {
                        val url = matchedStr
                        val start = length
                        pushStringAnnotation(tag = "URL", annotation = url)
                        append(url)
                        addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Medium,
                                color = boldColor,
                                textDecoration = TextDecoration.Underline
                            ),
                            start,
                            length
                        )
                        pop()
                    }
                    matchedStr.startsWith("**") && matchedStr.endsWith("**") && matchedStr.length >= 4 -> {
                        val boldText = matchedStr.substring(2, matchedStr.length - 2)
                        val start = length
                        append(boldText)
                        addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = boldColor
                            ),
                            start,
                            length
                        )
                    }
                    matchedStr.startsWith("`") && matchedStr.endsWith("`") && matchedStr.length >= 2 -> {
                        val codeText = matchedStr.substring(1, matchedStr.length - 1)
                        val start = length
                        append(" $codeText ")
                        addStyle(
                            SpanStyle(
                                fontFamily = com.example.ui.theme.JetBrainsMonoFont,
                                fontWeight = FontWeight.SemiBold,
                                color = codeColor,
                                background = codeBgColor
                            ),
                            start,
                            length
                        )
                    }
                    matchedStr.trim().startsWith("-") || matchedStr.trim().startsWith("*") -> {
                        append("• ")
                    }
                    else -> append(matchedStr)
                }
                lastIdx = match.range.last + 1
            }
            if (lastIdx < rawText.length) {
                append(rawText.substring(lastIdx))
            }
        }
    }

    /**
     * Trích xuất đoạn mã (code block) đầu tiên trong văn bản markdown (giữa 3 dấu backticks ```).
     * Phục vụ tính năng nạp thẳng mã nguồn vào Playground để chạy thử nghiệm.
     */
    fun extractFirstCodeBlock(rawText: String): String? {
        val regex = Regex("""```(?:[a-zA-Z0-9_\-+]+)?\s*\n?([\s\S]*?)```""")
        val match = regex.find(rawText)
        return match?.groups?.get(1)?.value?.trim()?.takeIf { it.isNotBlank() }
    }
}
