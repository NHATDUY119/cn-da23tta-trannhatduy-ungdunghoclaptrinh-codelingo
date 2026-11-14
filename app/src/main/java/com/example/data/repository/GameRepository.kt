package com.example.data.repository

import android.content.Context
import com.example.data.*
import com.example.data.api.ApiClient
import com.example.data.api.ApiService
import com.example.data.api.GameLeaderboardEntryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

// ============================================================================
// FILE: GameRepository.kt
// MÔ TẢ: Repository quản lý Ngân hàng câu hỏi động (OTA) & Lịch sử ván đấu Minigame
// KIẾN TRÚC: Offline-First
//   - Câu hỏi: Room Cache -> API OTA (cập nhật nền) -> Fallback Static Question Bank
//   - Ván đấu: Lưu ngay vào Room game_sessions -> Trả về Flow cho giao diện
//   - BXH: Tải từ Server Node.js Cloud Leaderboard
// ============================================================================

class GameRepository(
    private val context: Context,
    private val database: AppDatabase = AppDatabase.getDatabase(context),
    private val apiProvider: () -> ApiService = { ApiClient.getService(context) }
) {
    companion object {
        // Khớp với revision ngân hàng 48 câu/ngôn ngữ được đóng gói trong APK.
        const val BUNDLED_CATALOG_REVISION = 2
    }

    private val gameDao = database.gameDao()

    // ── 1. CÂU HỎI OUTPUT RUSH & BUG HUNT (OFFLINE-FIRST + OTA) ──

    suspend fun getOutputRushQuestions(language: String): List<RushQuestion> =
        resolveQuestions(
            gameType = "rush",
            language = language,
            staticBank = OutputRushQuestionBank.forLanguage(language),
            parser = ::parseRushQuestions
        )

    suspend fun fetchRushCatalogOta(language: String): Boolean = fetchCatalogOta("rush", language)

    suspend fun getBugHuntQuestions(language: String): List<BugHuntQuestion> =
        resolveQuestions(
            gameType = "bughunt",
            language = language,
            staticBank = BugHuntQuestionBank.forLanguage(language),
            parser = ::parseBugHuntQuestions
        )

    suspend fun fetchBugHuntCatalogOta(language: String): Boolean = fetchCatalogOta("bughunt", language)

    /** Ưu tiên Room OTA mới; nếu cache cũ (< BUNDLED_CATALOG_REVISION) ít câu hơn APK thì dùng bản tĩnh. */
    private suspend fun <T> resolveQuestions(
        gameType: String,
        language: String,
        staticBank: List<T>,
        parser: (String, String) -> List<T>
    ): List<T> = withContext(Dispatchers.IO) {
        val normLang = language.lowercase()
        val cached = gameDao.getCatalog(gameType, normLang)
        if (cached != null) {
            val parsed = parser(cached.payloadJson, normLang)
            val cacheIsCurrent = cached.revision >= BUNDLED_CATALOG_REVISION || parsed.size >= staticBank.size
            if (parsed.isNotEmpty() && cacheIsCurrent) return@withContext parsed
        }
        staticBank
    }

    private suspend fun fetchCatalogOta(gameType: String, language: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val normLang = language.lowercase()
            val currentRev = gameDao.getCatalogRevision(gameType, normLang) ?: 0
            val response = apiProvider().getGameCatalogRaw(gameType, normLang, currentRev)
            if (response.code() == 304) return@runCatching true // Đã là mới nhất
            if (response.isSuccessful && response.body() != null) {
                val jsonStr = response.body()!!.string()
                val json = JSONObject(jsonStr)
                if (json.optBoolean("success")) {
                    val data = json.getJSONObject("data")
                    val revision = data.optInt("revision", 1)
                    gameDao.saveCatalog(
                        GameCatalogEntity(
                            gameType = gameType,
                            language = normLang,
                            revision = revision,
                            payloadJson = data.toString()
                        )
                    )
                    return@runCatching true
                }
            }
            false
        }.getOrDefault(false)
    }

    // ── 3. LỊCH SỬ VÁN ĐẤU (GAME SESSIONS PERSISTENCE) ──

    suspend fun saveSession(session: GameSessionEntity) = withContext(Dispatchers.IO) {
        gameDao.insertSession(session)
    }

    fun getRecentSessions(userId: String, limit: Int = 20): Flow<List<GameSessionEntity>> =
        gameDao.getRecentSessions(userId, limit)

    fun getRecentSessionsByGame(userId: String, gameType: String, limit: Int = 20): Flow<List<GameSessionEntity>> =
        gameDao.getRecentSessionsByGame(userId, gameType, limit)

    suspend fun getBestScore(userId: String, gameType: String, language: String): Int = withContext(Dispatchers.IO) {
        gameDao.getBestScore(userId, gameType, language.lowercase()) ?: 0
    }

    // ── 4. BẢNG XẾP HẠNG CLOUD LEADERBOARD ──

    suspend fun getGameLeaderboard(
        gameType: String,
        language: String,
        limit: Int = 20
    ): Result<List<GameLeaderboardEntryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiProvider().getGameLeaderboard(gameType, language.lowercase(), limit)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()!!.leaderboard)
            } else {
                Result.failure(Exception(response.body()?.error ?: "Không thể tải bảng xếp hạng."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── HÀM TRỢ GIÚP PARSE DỮ LIỆU TỪ JSON CATALOG ──

    private fun parseRushQuestions(jsonStr: String, language: String): List<RushQuestion> {
        return try {
            val json = JSONObject(jsonStr)
            val questionsArr = json.optJSONArray("questions") ?: return emptyList()
            val staticPool: Map<String, RushQuestion> = OutputRushQuestionBank.forLanguage(language).associateBy { it.id }
            val result = mutableListOf<RushQuestion>()

            for (i in 0 until questionsArr.length()) {
                val qObj = questionsArr.getJSONObject(i)
                val id = qObj.getString("id")
                val lang = qObj.optString("language", language)
                if (lang.lowercase() != language.lowercase()) continue

                // Nếu có đầy đủ trường nội dung trong OTA
                if (qObj.has("code") && qObj.has("wrongAnswers")) {
                    val wrongArr = qObj.getJSONArray("wrongAnswers")
                    val wrongList = (0 until wrongArr.length()).map { wrongArr.getString(it) }
                    result.add(
                        RushQuestion(
                            id = id,
                            language = lang,
                            level = qObj.optInt("level", 1),
                            code = qObj.getString("code"),
                            answer = qObj.getString("answer"),
                            wrongAnswers = wrongList,
                            explanation = qObj.optString("explanation", "")
                        )
                    )
                } else if (staticPool.containsKey(id)) {
                    // Ghép với ngân hàng tĩnh hiện có
                    val staticQ = staticPool[id]!!
                    result.add(
                        if (qObj.has("answer")) staticQ.copy(answer = qObj.getString("answer"))
                        else staticQ
                    )
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseBugHuntQuestions(jsonStr: String, language: String): List<BugHuntQuestion> {
        return try {
            val json = JSONObject(jsonStr)
            val questionsArr = json.optJSONArray("questions") ?: return emptyList()
            val staticPool: Map<String, BugHuntQuestion> = BugHuntQuestionBank.forLanguage(language).associateBy { it.id }
            val result = mutableListOf<BugHuntQuestion>()

            for (i in 0 until questionsArr.length()) {
                val qObj = questionsArr.getJSONObject(i)
                val id = qObj.getString("id")
                val lang = qObj.optString("language", language)
                if (lang.lowercase() != language.lowercase()) continue

                if (qObj.has("code") && qObj.has("buggyLine")) {
                    result.add(
                        BugHuntQuestion(
                            id = id,
                            language = lang,
                            level = qObj.optInt("level", 1),
                            title = qObj.optString("title", "Tìm lỗi code"),
                            code = qObj.getString("code"),
                            buggyLine = qObj.getInt("buggyLine"),
                            bugName = qObj.optString("bugName", "Lỗi cú pháp"),
                            explanation = qObj.optString("explanation", "")
                        )
                    )
                } else if (staticPool.containsKey(id)) {
                    val staticQ = staticPool[id]!!
                    result.add(
                        if (qObj.has("buggyLine")) staticQ.copy(
                            buggyLine = qObj.getInt("buggyLine"),
                            bugName = qObj.optString("bugName", staticQ.bugName)
                        )
                        else staticQ
                    )
                }
            }
            result
        } catch (e: Exception) {
            emptyList()
        }
    }
}

