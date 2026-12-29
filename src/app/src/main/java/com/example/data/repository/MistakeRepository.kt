package com.example.data.repository

import android.content.Context
import com.example.data.MistakeEntity
import com.example.data.MistakeDao
import kotlinx.coroutines.flow.Flow

class MistakeRepository(private val mistakeDao: MistakeDao, private val context: Context? = null) {
    val allMistakesFlow: Flow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()
    suspend fun insertMistake(mistake: MistakeEntity, userId: String? = null) =
        mistakeDao.insertMistake(mistake.copy(userId=userId ?: mistake.userId))
    suspend fun deleteMistake(questionId: String, userId: String? = null) {
        if(userId!=null)mistakeDao.deleteMistakeForUser(questionId,userId) else mistakeDao.deleteMistake(questionId)
    }
    suspend fun syncMistakesWithCloud(userId: String): Result<List<MistakeEntity>> = runCatching { mistakeDao.getAllMistakesDirect() }
    suspend fun clearAllMistakes() = mistakeDao.clearAllMistakes()
}
