package com.example.viewmodel

import com.example.data.Question
import com.example.data.api.AiSourceDto
import org.junit.Assert.*
import org.junit.Test

class AiSourceHelperTest {

    @Test
    fun `resolveEffectiveSources giu nguyen nguon server va loai bo trung lap`() {
        val serverSources = listOf(
            AiSourceDto(
                title = "Python Docs — Built-in Functions",
                detail = "Đặc tả hàm print()",
                url = "https://docs.python.org/3/library/functions.html",
                type = "OFFICIAL_DOC"
            ),
            AiSourceDto(
                title = "Python Docs — Built-in Functions",
                detail = "Trùng lặp",
                url = "https://docs.python.org/3/library/functions.html",
                type = "OFFICIAL_DOC"
            )
        )

        val resolved = AiSourceHelper.resolveEffectiveSources(
            serverSources = serverSources,
            rawText = "Giải thích về print()",
            language = "Python"
        )

        assertEquals(1, resolved.size)
        assertEquals("https://docs.python.org/3/library/functions.html", resolved[0].url)
    }

    @Test
    fun `resolveEffectiveSources tu bo sung nguon dung chu de khi server khong tra sources`() {
        val question = Question(
            id = "c_loop_1",
            questionText = "Vòng lặp for trong C chạy bao nhiêu lần?",
            codeSnippet = "for (int i = 0; i < 3; i++) {}",
            options = listOf("3", "2", "4", "1"),
            correctAnswerIdx = 0,
            explanation = ""
        )

        val resolved = AiSourceHelper.resolveEffectiveSources(
            serverSources = emptyList(),
            rawText = "Vòng lặp chạy 3 lần từ i = 0 đến i = 2.",
            language = "C",
            question = question
        )

        assertTrue(resolved.any { it.url == "https://en.cppreference.com/w/c/language/for" })
        assertFalse(resolved.any { it.title.contains("CodeLingo", ignoreCase = true) })
    }

    @Test
    fun `suggestLocalSources khong nhan nham phep nhan la con tro C`() {
        val question = Question(
            id = "c_mul_1",
            questionText = "Kết quả phép nhân int a = 3 * 4 là bao nhiêu?",
            codeSnippet = "int a = 3 * 4;",
            options = listOf("12", "7", "34", "Lỗi"),
            correctAnswerIdx = 0,
            explanation = ""
        )

        val sources = AiSourceHelper.suggestLocalSources("C", question)
        assertFalse(sources.any { it.url.contains("/pointer") })
    }

    @Test
    fun `ensureSourceSectionInMarkdown luon dinh kem muc Nguon tham khao va link`() {
        val sources = listOf(
            AiSourceDto(
                title = "Python Tutorial — Control Flow Tools",
                detail = "Rẽ nhánh if/else",
                url = "https://docs.python.org/3/tutorial/controlflow.html",
                type = "OFFICIAL_DOC"
            )
        )

        val output = AiSourceHelper.ensureSourceSectionInMarkdown(
            content = "Lệnh if kiểm tra điều kiện đúng mới chạy khối lệnh.",
            sources = sources,
            language = "Python"
        )

        assertTrue(output.contains("Nguồn tham khảo & kiểm chứng"))
        assertTrue(output.contains("[Python Tutorial — Control Flow Tools](https://docs.python.org/3/tutorial/controlflow.html)"))
    }
}
