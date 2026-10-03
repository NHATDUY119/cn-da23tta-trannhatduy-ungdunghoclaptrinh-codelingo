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
        val ctx = context
        if (ctx != null && !userId.isBlank() && !userId.startsWith("guest_")) {
            try {
                val apiService = ApiClient.getService(ctx)
                val summaryRes = apiService.getProgressSummary()
                if (summaryRes.isSuccessful && summaryRes.body()?.success == true) {
                    val localLessons = lessonProgressDao.getAllLessonProgressDirect()
                    val cloudCompleted = summaryRes.body()?.completedLessons ?: emptyList()
                    val cloudMap = cloudCompleted.associateBy { it.lessonId }

                    // [BƯỚC 1: PUSH] Đẩy các bài học hoàn thành lúc Offline lên Cloud PostgreSQL
                    val offlineCompleted = localLessons.filter { it.completed }
                    for (localLesson in offlineCompleted) {
                        val cloudItem = cloudMap[localLesson.lessonId]
                        if (cloudItem == null || localLesson.lastScorePercent > cloudItem.bestScore) {
                            try {
                                apiService.submitLessonProgress(
                                    LessonProgressRequest(
                                        lessonId = localLesson.lessonId,
                                        score = localLesson.lastScorePercent,
                                        xpGained = 15
                                    )
                                )
                                Log.d(tag, "Đã đẩy bài học hoàn thành lúc Offline [${localLesson.lessonId}] lên Cloud!")
                            } catch (e: Exception) {
                                Log.w(tag, "Không thể đẩy bài học [${localLesson.lessonId}] lên Cloud: ${e.message}")
                            }
                        }
                    }

                    // [BƯỚC 2: PULL & MERGE] Kéo các bài học trên Cloud về Room DB cục bộ
                    for (item in cloudCompleted) {
                        val localItem = localLessons.find { it.lessonId == item.lessonId }
                        val bestScore = maxOf(localItem?.lastScorePercent ?: 0, item.bestScore)
                        val isCompleted = (localItem?.completed == true) || item.isCompleted
                        lessonProgressDao.saveLessonProgress(
                            LessonProgress(
                                lessonId = item.lessonId,
                                completed = isCompleted,
                                lastScorePercent = bestScore
                            )
                        )
                    }
                    Log.d(tag, "Đã hoàn tất đồng bộ 2 chiều bài học (${cloudCompleted.size} bài từ Cloud, ${offlineCompleted.size} bài cục bộ)")
                }
            } catch (e: Exception) {
                Log.w(tag, "Không thể đồng bộ bài học với Cloud (${e.localizedMessage})")
            }
        }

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
