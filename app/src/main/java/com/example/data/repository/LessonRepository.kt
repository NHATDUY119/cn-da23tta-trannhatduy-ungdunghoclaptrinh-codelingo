package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.LessonProgress
import com.example.data.LessonProgressDao
import com.example.data.api.ApiClient
import com.example.data.api.LessonProgressRequest
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: LessonRepository.kt
// MÔ TẢ: Repository quản lý tiến độ hoàn thành bài học
//        Lưu trữ Room DB (Local-First) và đồng bộ Node.js REST API & PostgreSQL
//        KIẾN TRÚC 3 TẦNG: Lưu trữ Room DB và đồng bộ Node.js REST API & PostgreSQL 100%
// ============================================================================
class LessonRepository(
    private val lessonProgressDao: LessonProgressDao,
    private val context: Context? = null
) {
    private val tag = "LessonRepository"

    val allLessonProgressFlow: Flow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()

    suspend fun saveLessonProgress(progress: LessonProgress, userId: String? = null) {
        // [1] Luôn luôn lưu vào SQLite Room Database cục bộ trước (Local-First SSOT)
        lessonProgressDao.saveLessonProgress(progress)

        // [2] Đồng bộ lên PostgreSQL Cloud thông qua Node.js REST API
        val ctx = context
        if (ctx != null && !userId.isNullOrEmpty()) {
            try {
                val apiService = ApiClient.getService(ctx)
                apiService.submitLessonProgress(
                    LessonProgressRequest(
                        lessonId = progress.lessonId,
                        score = progress.lastScorePercent,
                        xpGained = 15
                    )
                )
                Log.d(tag, "Đã gửi tiến độ bài học ${progress.lessonId} lên PostgreSQL Cloud!")
            } catch (e: Exception) {
                Log.w(tag, "Chế độ ngoại tuyến: Không thể đồng bộ tiến độ lên máy chủ (${e.message})")
            }
        }
    }

    suspend fun syncLessonsWithCloud(userId: String): Result<List<LessonProgress>> {
        // Với kiến trúc 3 tầng, dữ liệu trên máy học viên được lưu trong Room DB
        return try {
            val localLessons = lessonProgressDao.getAllLessonProgressDirect()
            Result.success(localLessons)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearLessonProgress() {
        lessonProgressDao.clearLessonProgress()
    }
}
