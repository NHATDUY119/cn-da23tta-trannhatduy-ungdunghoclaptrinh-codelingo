package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// ============================================================================
// FILE: GameDao.kt
// MÔ TẢ: DAO truy xuất Room Database cho Ngân hàng câu hỏi OTA & Lịch sử ván đấu
// ============================================================================

@Dao
interface GameDao {

    // ── 1. NGÂN HÀNG CÂU HỎI OTA (GAME CATALOGS) ──

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCatalog(catalog: GameCatalogEntity)

    @Query("SELECT * FROM game_catalogs WHERE gameType = :gameType AND language = :language")
    suspend fun getCatalog(gameType: String, language: String): GameCatalogEntity?

    @Query("SELECT revision FROM game_catalogs WHERE gameType = :gameType AND language = :language")
    suspend fun getCatalogRevision(gameType: String, language: String): Int?

    // ── 2. LỊCH SỬ VÁN CHƠI (GAME SESSIONS) ──

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSession(session: GameSessionEntity)

    @Query("SELECT * FROM game_sessions WHERE userId = :userId ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentSessions(userId: String, limit: Int = 20): Flow<List<GameSessionEntity>>

    @Query("SELECT * FROM game_sessions WHERE userId = :userId AND gameType = :gameType ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentSessionsByGame(userId: String, gameType: String, limit: Int = 20): Flow<List<GameSessionEntity>>

    @Query("SELECT MAX(score) FROM game_sessions WHERE userId = :userId AND gameType = :gameType AND language = :language")
    suspend fun getBestScore(userId: String, gameType: String, language: String): Int?

    @Query("SELECT COUNT(*) FROM game_sessions WHERE userId = :userId AND gameType = :gameType")
    suspend fun getTotalGamesPlayed(userId: String, gameType: String): Int

    @Query("DELETE FROM game_sessions WHERE userId = :userId")
    suspend fun clearSessionsForUser(userId: String)
}

