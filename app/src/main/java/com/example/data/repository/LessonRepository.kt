package com.example.data.repository

import com.example.data.LessonProgress
import com.example.data.LessonProgressDao
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: LessonRepository.kt
// MÔ TẢ: Repository quản lý trạng thái hoàn thành của các bài học.
// ============================================================================
class LessonRepository(
    private val lessonProgressDao: LessonProgressDao
) {
    val allLessonProgressFlow: Flow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()

    suspend fun saveLessonProgress(progress: LessonProgress) {
        lessonProgressDao.saveLessonProgress(progress)
    }

    suspend fun clearLessonProgress() {
        lessonProgressDao.clearLessonProgress()
    }
}
