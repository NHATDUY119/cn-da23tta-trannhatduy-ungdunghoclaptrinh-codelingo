package com.example.data.repository

import android.content.Context
import com.example.data.LessonProgress
import com.example.data.LessonProgressDao
import kotlinx.coroutines.flow.Flow

class LessonRepository(private val lessonProgressDao: LessonProgressDao, private val context: Context? = null) {
    val allLessonProgressFlow: Flow<List<LessonProgress>> = lessonProgressDao.getAllLessonProgressFlow()
    suspend fun saveLessonProgress(progress: LessonProgress, userId: String? = null) =
        lessonProgressDao.saveLessonProgress(progress.copy(userId=userId ?: progress.userId))
    suspend fun syncLessonsWithCloud(userId: String): Result<List<LessonProgress>> =
        runCatching { lessonProgressDao.getAllLessonProgressDirect() }
    suspend fun clearLessonProgress() = lessonProgressDao.clearLessonProgress()
}
