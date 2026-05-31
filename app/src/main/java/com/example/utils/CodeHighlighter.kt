package com.example.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

object CodeHighlighter {
    private val KeywordColor = Color(0xFFF92672) // Hot Neon Pink
    private val FunctionColor = Color(0xFF66D9EF) // Cyber Blue
    private val StringColor = Color(0xFFE6DB74) // Warm Yellow
    private val NumberColor = Color(0xFFA6E22E) // Tech Lime Green
    private val CommentColor = Color(0xFF75715E) // Dim Gray
    private val NormalColor = Color(0xFFF8F8F2) // Crisp Off-white

    fun highlightCode(code: String, language: String = "Python"): AnnotatedString {
        return buildAnnotatedString {
            append(code)
            
            // Highlight Keywords
            val keywordsList = if (language.lowercase() == "c") {
                listOf("int", "char", "float", "double", "return", "if", "else", "while", "for", "include", "void", "break", "continue")
            } else {
                listOf("def", "if", "else", "elif", "while", "for", "in", "import", "as", "return", "break", "continue", "True", "False", "and", "or", "not", "is")
            }
            
            val keywordRegex = Regex("""\b(${keywordsList.joinToString("|")})\b""")
            keywordRegex.findAll(code).forEach { match ->
                // Make sure keyword is not within a string or comment
                addStyle(
                    SpanStyle(color = KeywordColor, fontWeight = FontWeight.Bold),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // Highlight common built-in functions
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

            // Highlight numerical digits
            val numberRegex = Regex("""\b(\d+)\b""")
            numberRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = NumberColor, fontWeight = FontWeight.Normal),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // Highlight strings (double or single quotes)
            val stringRegex = Regex("""("[^"\\]*(?:\\.[^"\\]*)*"|'[^'\\]*(?:\\.[^'\\]*)*')""")
            stringRegex.findAll(code).forEach { match ->
                addStyle(
                    SpanStyle(color = StringColor, fontWeight = FontWeight.Bold),
                    match.range.first,
                    match.range.last + 1
                )
            }

            // Highlight comments last so they override any embedded keywords/strings/numbers
            val commentRegex = if (language.lowercase() == "c") {
                Regex("""(//.*|/\*[\s\S]*?\*/)""")
            } else {
                Regex("""(#.*)""")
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
}
