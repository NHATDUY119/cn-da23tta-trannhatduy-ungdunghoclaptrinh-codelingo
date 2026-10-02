package com.example.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.utils.CodeHighlighter

/**
 * [AiMarkdownPart] - Phân loại các khối nội dung trong phản hồi của Gia sư AI
 */
sealed class AiMarkdownPart {
    data class Text(val content: String) : AiMarkdownPart()
    data class CodeBlock(val language: String, val code: String) : AiMarkdownPart()
}

/**
 * Bóc tách chuỗi Markdown thành các đoạn Text và các khối Code Block hoàn chỉnh
 */
fun parseAiMarkdownParts(rawText: String): List<AiMarkdownPart> {
    val parts = mutableListOf<AiMarkdownPart>()
    val codeBlockRegex = Regex("""```([a-zA-Z0-9_\-+]*)\s*\n?([\s\S]*?)```""")
    var lastIndex = 0

    for (match in codeBlockRegex.findAll(rawText)) {
        if (match.range.first > lastIndex) {
            val textChunk = rawText.substring(lastIndex, match.range.first).trim()
            if (textChunk.isNotEmpty()) {
                parts.add(AiMarkdownPart.Text(textChunk))
            }
        }
        val lang = match.groups[1]?.value?.trim() ?: ""
        val code = match.groups[2]?.value ?: ""
        parts.add(AiMarkdownPart.CodeBlock(language = lang, code = code.trimEnd('\n', '\r')))
        lastIndex = match.range.last + 1
    }

    if (lastIndex < rawText.length) {
        val remaining = rawText.substring(lastIndex).trim()
        if (remaining.isNotEmpty()) {
            parts.add(AiMarkdownPart.Text(remaining))
        }
    }

    return if (parts.isEmpty()) listOf(AiMarkdownPart.Text(rawText)) else parts
}

/**
 * [AiMarkdownView] - Render nội dung giải thích của Gia sư AI với:
 * 1. Các đoạn văn giải thích rõ ràng (in đậm, inline code, bullet points).
 * 2. Các khối code (Code blocks) hiển thị dưới dạng Cyber Terminal Window có Syntax Highlighting và nút chép mã riêng biệt.
 */
@Composable
fun AiMarkdownView(
    rawText: String,
    modifier: Modifier = Modifier,
    defaultLanguage: String = "Python",
    boldColor: Color = CyberYellow,
    codeColor: Color = CyberPrimary,
    codeBgColor: Color = CyberSurfaceLight
) {
    val parts = remember(rawText) { parseAiMarkdownParts(rawText) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        parts.forEach { part ->
            when (part) {
                is AiMarkdownPart.Text -> {
                    val formattedText = remember(part.content, boldColor, codeColor, codeBgColor) {
                        CodeHighlighter.formatAiMarkdown(
                            rawText = part.content,
                            boldColor = boldColor,
                            codeColor = codeColor,
                            codeBgColor = codeBgColor
                        )
                    }
                    Text(
                        text = formattedText,
                        color = CyberText,
                        fontSize = 13.5.sp,
                        lineHeight = 22.sp,
                        letterSpacing = 0.15.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
                    )
                }
                is AiMarkdownPart.CodeBlock -> {
                    AiCodeBlockCard(
                        code = part.code,
                        language = if (part.language.isNotBlank()) part.language else defaultLanguage
                    )
                }
            }
        }
    }
}

/**
 * Khối hiển thị Code Block kiểu Cyber Terminal sang trọng cho Gia sư AI
 */
@Composable
fun AiCodeBlockCard(
    code: String,
    language: String,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(isCopied) {
        if (isCopied) {
            kotlinx.coroutines.delay(2000)
            isCopied = false
        }
    }

    val highlightedCode = remember(code, language) {
        CodeHighlighter.highlightCode(code, language)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Bar Terminal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFF5F56), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFFFFBD2E), CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(Color(0xFF27C93F), CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = language.uppercase(),
                        color = CyberYellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMonoFont
                    )
                }

                // Nút Sao chép code
                Row(
                    modifier = Modifier
                        .clickable {
                            clipboardManager.setText(AnnotatedString(code))
                            isCopied = true
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                        contentDescription = "Copy code",
                        tint = if (isCopied) CyberGreen else CyberMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isCopied) "Đã chép" else "Chép code",
                        color = if (isCopied) CyberGreen else CyberMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = JetBrainsMonoFont
                    )
                }
            }

            // Code View với cuộn ngang nếu dài
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = highlightedCode,
                    color = Color(0xFFF8FAFC),
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp,
                    fontFamily = JetBrainsMonoFont
                )
            }
        }
    }
}
