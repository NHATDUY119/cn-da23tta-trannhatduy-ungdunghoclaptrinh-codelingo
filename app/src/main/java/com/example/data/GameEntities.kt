package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ============================================================================
// FILE: GameEntities.kt
// MÔ TẢ: Các Entity Room Database quản lý Minigame (Output Rush & Bug Hunt)
//        - Ngân hàng câu hỏi động tải từ OTA (game_catalogs)
//        - Lịch sử ván đấu chi tiết (game_sessions)
// ============================================================================

/**
 * Ngân hàng câu hỏi game tải qua OTA, lưu trữ offline-first.
 * Khóa chính là cặp (gameType, language).
 */
@Entity(tableName = "game_catalogs", primaryKeys = ["gameType", "language"])
data class GameCatalogEntity(
    val gameType: String,      // "rush" hoặc "bughunt"
    val language: String,      // "python" hoặc "c"
    val revision: Int,
    val payloadJson: String,   // JSON đầy đủ chứa tiers, rules, questions
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Lịch sử từng ván chơi game của người dùng, phục vụ hiển thị review và thống kê cá nhân.
 */
@Entity(
    tableName = "game_sessions",
    indices = [
        Index(value = ["userId", "createdAt"]),
        Index(value = ["gameType", "language", "score"])
    ]
)
data class GameSessionEntity(
    @PrimaryKey val id: String,    // UUID duy nhất của ván chơi
    val userId: String,
    val gameType: String,          // "rush" hoặc "bughunt"
    val language: String,          // "python" hoặc "c"
    val score: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val bestStreak: Int,
    val endReason: String,         // "COMPLETED", "OUT_OF_LIVES", "TIME_UP"
    val tierRank: Int,             // 0 = Không đạt, 1 = Đồng, 2 = Bạc, 3 = Vàng
    val commandsJson: String,      // JSON mảng các thao tác đáp án
    val createdAt: Long = System.currentTimeMillis()
)

