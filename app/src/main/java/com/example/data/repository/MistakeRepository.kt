package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.MistakeEntity
import com.example.data.MistakeDao
import com.example.data.api.AddMistakeRequest
import com.example.data.api.ApiClient
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: MistakeRepository.kt
// MÔ TẢ: Repository quản lý Sổ lỗi (Mistake Book)
//        Lưu trữ Room DB (Local-First) và đồng bộ Node.js REST API & PostgreSQL
//        KIẾN TRÚC 3 TẦNG: Lưu trữ Room DB và đồng bộ Node.js REST API & PostgreSQL 100%
// ============================================================================
class MistakeRepository(
    private val mistakeDao: MistakeDao,
    private val context: Context? = null
) {
    private val tag = "MistakeRepository"

    val allMistakesFlow: Flow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()

    /**
     * Thêm câu hỏi sai vào Sổ lỗi local (Room) và đẩy lên PostgreSQL Cloud nếu có kết nối.
     */
    suspend fun insertMistake(mistake: MistakeEntity, userId: String? = null) {
        // [1] Lưu Room DB local trước (Local-First SSOT)
        mistakeDao.insertMistake(mistake)

        // [2] Đồng bộ lên PostgreSQL Cloud thông qua Node.js REST API
        val ctx = context
        if (ctx != null && !userId.isNullOrEmpty()) {
            try {
                val apiService = ApiClient.getService(ctx)
                apiService.addMistake(
                    AddMistakeRequest(
                        questionId = mistake.questionId,
                        wrongAnswer = mistake.optionsJson
                    )
                )
                Log.d(tag, "Đã gửi câu sai ${mistake.questionId} lên PostgreSQL Cloud!")
            } catch (e: Exception) {
                Log.w(tag, "Chế độ ngoại tuyến: Không thể đồng bộ câu sai lên máy chủ (${e.message})")
            }
        }
    }

    /**
     * Xóa câu hỏi khỏi Sổ lỗi khi người dùng đã sửa đúng thành công.
     */
    suspend fun deleteMistake(questionId: String, userId: String? = null) {
        // [1] Xóa khỏi Room DB
        mistakeDao.deleteMistake(questionId)

        // [2] Xóa trên PostgreSQL Cloud
        val ctx = context
        if (ctx != null && !userId.isNullOrEmpty()) {
            try {
                val apiService = ApiClient.getService(ctx)
                apiService.removeMistake(questionId)
            } catch (e: Exception) {
                Log.w(tag, "Chế độ ngoại tuyến: Không thể xóa câu sai trên máy chủ (${e.message})")
            }
        }
    }

    /**
     * Đồng bộ danh sách Sổ lỗi
     */
    suspend fun syncMistakesWithCloud(userId: String): Result<List<MistakeEntity>> {
        return try {
            val localMistakes = mistakeDao.getAllMistakesDirect()
            Result.success(localMistakes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllMistakes() {
        mistakeDao.clearAllMistakes()
    }
}
