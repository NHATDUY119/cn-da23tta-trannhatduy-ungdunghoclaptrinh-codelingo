package com.example.data.repository

import android.util.Log
import com.example.data.LessonProgress
import com.example.data.LessonProgressDao
import com.example.utils.awaitTask
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: LessonRepository.kt
// MÔ TẢ: Repository quản lý trạng thái hoàn thành của các bài học
//        hỗ trợ lưu trữ cục bộ (Room DB) và đồng bộ đám mây (Cloud Firestore).
// ============================================================================
class LessonRepository(
    private val lessonProgressDao: LessonProgressDao
) {
    private val firestore: com.google.firebase.firestore.FirebaseFirestore? by lazy {
        try {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    val allLessonProgressFlow: Flow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()

    suspend fun saveLessonProgress(progress: LessonProgress, userId: String? = null) {
        lessonProgressDao.saveLessonProgress(progress)

        if (!userId.isNullOrEmpty() && firestore != null) {
            try {
                val data = mapOf(
                    "lessonId" to progress.lessonId,
                    "completed" to progress.completed,
                    "lastScorePercent" to progress.lastScorePercent,
                    "unlockTime" to progress.unlockTime,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore?.collection("users")?.document(userId)
                    ?.collection("lessons")?.document(progress.lessonId)
                    ?.set(data, com.google.firebase.firestore.SetOptions.merge())
            } catch (e: Exception) {
                Log.e("LessonRepository", "Failed to sync lesson progress to cloud", e)
            }
        }
    }

    suspend fun syncLessonsWithCloud(userId: String): Result<List<LessonProgress>> {
        val fs = firestore ?: return Result.failure(Exception("Firestore không khả dụng"))
        return try {
            val querySnapshot = fs.collection("users").document(userId).collection("lessons").get().awaitTask()
            val cloudLessons = mutableListOf<LessonProgress>()
            for (doc in querySnapshot.documents) {
                val lessonId = doc.getString("lessonId") ?: doc.id
                val completed = doc.getBoolean("completed") ?: true
                val score = (doc.getLong("lastScorePercent") ?: 100L).toInt()
                val unlockTime = doc.getLong("unlockTime") ?: System.currentTimeMillis()
                cloudLessons.add(LessonProgress(lessonId, completed, score, unlockTime))
            }
            if (cloudLessons.isNotEmpty()) {
                lessonProgressDao.saveAllLessonProgress(cloudLessons)
                Log.d("LessonRepository", "Synced ${cloudLessons.size} lessons from Cloud!")
            }
            Result.success(cloudLessons)
        } catch (e: Exception) {
            Log.e("LessonRepository", "Error syncing lessons from cloud", e)
            Result.failure(e)
        }
    }

    suspend fun clearLessonProgress() {
        lessonProgressDao.clearLessonProgress()
    }
}

