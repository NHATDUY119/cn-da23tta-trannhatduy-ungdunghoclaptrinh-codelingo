package com.example.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// ============================================================================
// FILE: LessonAssetLoaderTest.kt
// MÔ TẢ: Unit Tests cho LessonAssetLoader kiểm thử đọc và parse file JSON.
// ============================================================================
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LessonAssetLoaderTest {

    @Test
    fun loadChaptersFromAsset_loadsPythonLessonsSuccessfully() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val chapters = LessonAssetLoader.loadChaptersFromAsset(context, "lessons/python_lessons.json")

        assertNotNull(chapters)
        assertFalse("Danh sách chương Python không được rỗng", chapters.isEmpty())
        assertNotNull(chapters.first().lessons)
        assertFalse("Bài học trong chương đầu không được rỗng", chapters.first().lessons.isEmpty())
    }

    @Test
    fun loadChaptersFromAsset_loadsCLessonsSuccessfully() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val chapters = LessonAssetLoader.loadChaptersFromAsset(context, "lessons/c_lessons.json")

        assertNotNull(chapters)
        assertFalse("Danh sách chương C không được rỗng", chapters.isEmpty())
        assertNotNull(chapters.first().lessons)
        assertFalse("Bài học trong chương đầu không được rỗng", chapters.first().lessons.isEmpty())
    }
}
