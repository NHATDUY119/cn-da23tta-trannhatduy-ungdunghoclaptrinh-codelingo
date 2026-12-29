package com.example.repository

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.Chapter
import com.example.data.Lesson
import com.example.data.Question
import com.example.data.repository.CurriculumRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: CurriculumRepositoryTest.kt
// MÔ TẢ: Unit Tests cho CurriculumRepository kiểm tra Caching 3 tầng,
//        Versioning và Moshi JSON Serialization với Robolectric.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CurriculumRepositoryTest {

    private lateinit var context: Context
    private lateinit var repository: CurriculumRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        repository = CurriculumRepository(context)
        repository.clearCache("Python")
        repository.clearCache("C")
    }

    @Test
    fun getLocalVersion_returnsDefaultVersionOne() {
        val version = repository.getLocalVersion("Python")
        assertEquals(1, version)
    }

    @Test
    fun setLocalVersion_updatesStoredVersion() {
        repository.setLocalVersion("Python", 5)
        val updated = repository.getLocalVersion("Python")
        assertEquals(5, updated)
    }

    @Test
    fun jsonSerialization_correctlyConvertsChaptersToAndFromJson() {
        val sampleQuestions = listOf(
            Question(
                id = "test_q1",
                questionText = "Hàm in trong Python là gì?",
                codeSnippet = "print('Hello')",
                options = listOf("print()", "echo", "printf", "cout"),
                correctAnswerIdx = 0,
                explanation = "print() là hàm in chuẩn trong Python"
            )
        )
        val sampleLessons = listOf(
            Lesson(
                id = "test_l1",
                title = "Bài học kiểm thử",
                description = "Mô tả kiểm thử",
                estimatedMinutes = 3,
                questions = sampleQuestions
            )
        )
        val sampleChapters = listOf(
            Chapter(
                id = "test_ch1",
                title = "Chương 1",
                subtitle = "Khởi đầu",
                lessons = sampleLessons
            )
        )

        // Serialize
        val jsonString = repository.toJson(sampleChapters)
        assertNotNull(jsonString)
        assertTrue(jsonString.contains("test_ch1"))
        assertTrue(jsonString.contains("Hàm in trong Python là gì?"))

        // Deserialize
        val parsed = repository.parseJson(jsonString)
        assertEquals(1, parsed.size)
        assertEquals("test_ch1", parsed[0].id)
        assertEquals("Chương 1", parsed[0].title)
        assertEquals(1, parsed[0].lessons.size)
        assertEquals(1, parsed[0].lessons[0].questions.size)
        assertEquals("print()", parsed[0].lessons[0].questions[0].options[0])
    }

    @Test
    fun loadChapters_returnsNonEmptyCurriculumForPythonAndC() {
        val pythonChapters = repository.loadChapters("Python")
        assertNotNull(pythonChapters)
        assertTrue("Giáo trình Python không được rỗng", pythonChapters.isNotEmpty())

        val cChapters = repository.loadChapters("C")
        assertNotNull(cChapters)
        assertTrue("Giáo trình C không được rỗng", cChapters.isNotEmpty())
    }

    @Test
    fun localCache_overridesFallbackWhenPresent() {
        val customChapter = listOf(
            Chapter(
                id = "custom_ch_99",
                title = "Chương Đặc Biệt Tải Từ Cloud",
                subtitle = "OTA Update Test",
                lessons = emptyList()
            )
        )
        val customJson = repository.toJson(customChapter)

        // Giả lập tải OTA thành công và ghi vào cache
        val cacheFile = repository.getCacheFile("Python")
        cacheFile.writeText(customJson)
        repository.setLocalVersion("Python", 10)

        // Act: Nạp giáo trình Python
        val loaded = repository.loadChapters("Python")

        // Assert: Dữ liệu nạp phải là từ cache (custom_ch_99), không phải từ APK
        assertEquals(1, loaded.size)
        assertEquals("custom_ch_99", loaded[0].id)
        assertEquals("Chương Đặc Biệt Tải Từ Cloud", loaded[0].title)
        assertEquals(10, repository.getLocalVersion("Python"))
    }
}
