package com.example.utils

import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class CodeHighlighterTest {

    @Test
    fun `formatAiMarkdown nhan dien link markdown va gan URL annotation`() {
        val markdown = "Tham khảo [Python Docs](https://docs.python.org/3/) để biết thêm chi tiết."
        val result = CodeHighlighter.formatAiMarkdown(
            rawText = markdown,
            boldColor = Color.Blue,
            codeColor = Color.Green,
            codeBgColor = Color.LightGray
        )

        val annotations = result.getStringAnnotations("URL", 0, result.length)
        assertEquals(1, annotations.size)
        assertEquals("https://docs.python.org/3/", annotations[0].item)
        assertTrue(result.text.contains("Python Docs"))
        assertFalse(result.text.contains("[Python Docs]"))
    }

    @Test
    fun `formatAiMarkdown nhan dien URL tran va gan URL annotation`() {
        val text = "Truy cập https://en.cppreference.com/w/c để đọc tài liệu C."
        val result = CodeHighlighter.formatAiMarkdown(
            rawText = text,
            boldColor = Color.Blue,
            codeColor = Color.Green,
            codeBgColor = Color.LightGray
        )

        val annotations = result.getStringAnnotations("URL", 0, result.length)
        assertEquals(1, annotations.size)
        assertEquals("https://en.cppreference.com/w/c", annotations[0].item)
    }

    @Test
    fun `extractFirstCodeBlock trich xuat dung code block`() {
        val text = """
            Giải thích...
            ```python
            def hello():
                print("CodeLingo")
            ```
            Kết luận...
        """.trimIndent()

        val extracted = CodeHighlighter.extractFirstCodeBlock(text)
        assertNotNull(extracted)
        assertTrue(extracted!!.contains("def hello():"))
        assertTrue(extracted.contains("print(\"CodeLingo\")"))
    }
}

