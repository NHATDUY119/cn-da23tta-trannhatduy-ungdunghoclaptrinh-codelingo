package com.example.data.repository

import com.example.data.MistakeEntity
import com.example.data.MistakeDao
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: MistakeRepository.kt
// MÔ TẢ: Repository quản lý danh sách các câu hỏi trả lời sai (Sổ lỗi).
// ============================================================================
class MistakeRepository(
    private val mistakeDao: MistakeDao
) {
    val allMistakesFlow: Flow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()

    suspend fun insertMistake(mistake: MistakeEntity) {
        mistakeDao.insertMistake(mistake)
    }

    suspend fun deleteMistake(questionId: String) {
        mistakeDao.deleteMistake(questionId)
    }

    suspend fun clearAllMistakes() {
        mistakeDao.clearAllMistakes()
    }
}
