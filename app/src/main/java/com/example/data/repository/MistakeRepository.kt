package com.example.data.repository

import android.util.Log
import com.example.data.MistakeEntity
import com.example.data.MistakeDao
import com.example.utils.awaitTask
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: MistakeRepository.kt
// MÔ TẢ: Repository quản lý Sổ lỗi với cơ chế đồng bộ hai chiều Cloud Firestore.
// ============================================================================
class MistakeRepository(
    private val mistakeDao: MistakeDao
) {
    private val firestore: FirebaseFirestore? by lazy {
        try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    }

    val allMistakesFlow: Flow<List<MistakeEntity>> = mistakeDao.getAllMistakesFlow()

    /**
     * Thêm câu hỏi sai vào Sổ lỗi local (Room) và đẩy lên Cloud Firestore nếu người dùng đã đăng nhập.
     */
    suspend fun insertMistake(mistake: MistakeEntity, userId: String? = null) {
        // [1] Lưu Room DB local trước (Local-First SSOT)
        mistakeDao.insertMistake(mistake)

        // [2] Đồng bộ lên Cloud Firestore
        if (!userId.isNullOrEmpty() && firestore != null) {
            try {
                val data = mapOf(
                    "questionId" to mistake.questionId,
                    "chapterId" to mistake.chapterId,
                    "lessonId" to mistake.lessonId,
                    "lessonTitle" to mistake.lessonTitle,
                    "questionText" to mistake.questionText,
                    "codeSnippet" to mistake.codeSnippet,
                    "optionsJson" to mistake.optionsJson,
                    "correctAnswerIdx" to mistake.correctAnswerIdx,
                    "explanation" to mistake.explanation,
                    "timestampAdded" to mistake.timestampAdded,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore?.collection("users")?.document(userId)
                    ?.collection("mistakes")?.document(mistake.questionId)
                    ?.set(data, com.google.firebase.firestore.SetOptions.merge())
            } catch (e: Exception) {
                Log.e("MistakeRepository", "Failed to sync mistake to cloud", e)
            }
        }
    }

    /**
     * Xóa câu hỏi khỏi Sổ lỗi khi người dùng đã sửa đúng thành công.
     */
    suspend fun deleteMistake(questionId: String, userId: String? = null) {
        // [1] Xóa khỏi Room DB
        mistakeDao.deleteMistake(questionId)

        // [2] Xóa trên Cloud Firestore
        if (!userId.isNullOrEmpty() && firestore != null) {
            try {
                firestore?.collection("users")?.document(userId)
                    ?.collection("mistakes")?.document(questionId)
                    ?.delete()
            } catch (e: Exception) {
                Log.e("MistakeRepository", "Failed to delete mistake from cloud", e)
            }
        }
    }

    /**
     * Kéo danh sách Sổ lỗi từ Cloud Firestore về thiết bị mới khi đăng nhập.
     */
    suspend fun syncMistakesWithCloud(userId: String): Result<List<MistakeEntity>> {
        val fs = firestore ?: return Result.failure(Exception("Firestore không khả dụng"))
        return try {
            val querySnapshot = fs.collection("users").document(userId)
                .collection("mistakes").get().awaitTask()
            
            val cloudMistakes = mutableListOf<MistakeEntity>()
            for (doc in querySnapshot.documents) {
                val qId = doc.getString("questionId") ?: doc.id
                val chId = doc.getString("chapterId") ?: ""
                val lId = doc.getString("lessonId") ?: ""
                val lTitle = doc.getString("lessonTitle") ?: ""
                val qText = doc.getString("questionText") ?: ""
                val code = doc.getString("codeSnippet") ?: ""
                val optJson = doc.getString("optionsJson") ?: ""
                val ansIdx = (doc.getLong("correctAnswerIdx") ?: 0L).toInt()
                val exp = doc.getString("explanation") ?: ""
                val time = doc.getLong("timestampAdded") ?: System.currentTimeMillis()
                cloudMistakes.add(MistakeEntity(qId, chId, lId, lTitle, qText, code, optJson, ansIdx, exp, time))
            }
            if (cloudMistakes.isNotEmpty()) {
                mistakeDao.insertAllMistakes(cloudMistakes)
                Log.d("MistakeRepository", "Synced ${cloudMistakes.size} mistakes from Cloud!")
            }
            Result.success(cloudMistakes)
        } catch (e: Exception) {
            Log.e("MistakeRepository", "Error syncing mistakes from cloud", e)
            Result.failure(e)
        }
    }

    suspend fun clearAllMistakes() {
        mistakeDao.clearAllMistakes()
    }
}
