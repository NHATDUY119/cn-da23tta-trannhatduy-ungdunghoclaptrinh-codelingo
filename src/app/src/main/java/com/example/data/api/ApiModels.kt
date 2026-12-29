package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ============================================================================
// FILE: ApiModels.kt
// MÔ TẢ: Các Data Transfer Objects (DTO) để truyền nhận dữ liệu qua Retrofit 2
//        Ánh xạ trực tiếp với cấu trúc JSON của Node.js Backend Server
// ============================================================================

// ── 1. AUTHENTICATION DTOS ──

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class UserDto(
    val id: String = "",
    val email: String = "",
    @Json(name = "full_name") val fullName: String = "",
    val role: String = "STUDENT",
    val xp: Int = 0,
    val gems: Int = 100,
    val hearts: Int = 10,
    val streak: Int = 0,
    @Json(name = "current_language") val currentLanguage: String = "Python",
    @Json(name = "last_active_date") val lastActiveDate: String? = null,
    @Json(name = "streak_freeze_count") val streakFreezeCount: Int = 0,
    @Json(name = "double_xp_end_at") val doubleXpEndAt: String? = null,
    @Json(name = "last_heart_lost_at") val lastHeartLostAt: String? = null,
    @Json(name = "state_revision") val stateRevision: Long = 0
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null,
    val error: String? = null
)

// ── 2. CURRICULUM DTOS ──

@JsonClass(generateAdapter = true)
data class CourseDto(
    val id: String,
    val title: String,
    val description: String?,
    @Json(name = "icon_name") val iconName: String?,
    @Json(name = "color_hex") val colorHex: String?
)

@JsonClass(generateAdapter = true)
data class CoursesResponse(
    val success: Boolean,
    val courses: List<CourseDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CurriculumVersionResponse(
    val language: String,
    val version: Int,
    val updatedAt: Long
)

// ── 3. LEADERBOARD DTOS ──

@JsonClass(generateAdapter = true)
data class LeaderboardItemDto(
    val userId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val xp: Int,
    val streak: Int = 0,
    val currentLanguage: String? = null,
    val rank: Int = 0
)

@JsonClass(generateAdapter = true)
data class LeaderboardResponse(
    val success: Boolean,
    val totalUsers: Int = 0,
    val leaderboard: List<LeaderboardItemDto> = emptyList(),
    val error: String? = null
)

// ── 4. PROGRESS DTOS ──

@JsonClass(generateAdapter = true)
data class BaseApiResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class CompletedLessonSummaryDto(
    @Json(name = "lesson_id") val lessonId: String,
    @Json(name = "is_completed") val isCompleted: Boolean = true,
    @Json(name = "best_score") val bestScore: Int = 0
)

@JsonClass(generateAdapter = true)
data class ProgressSummaryResponse(
    val success: Boolean,
    val user: UserDto? = null,
    val completedLessons: List<CompletedLessonSummaryDto> = emptyList(),
    val quests: QuestActivityDto? = null,
    val rushClaims: List<String> = emptyList(),
    val bugHuntClaims: List<String> = emptyList(),
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class QuestActivityDto(val day: String, val lessons: Int = 0, @Json(name="correct_answers") val correctAnswers: Int = 0,
    @Json(name="mistakes_fixed") val mistakesFixed: Int = 0, @Json(name="perfect_lessons") val perfectLessons: Int = 0, val claimed: List<Int> = emptyList())

// ── 5. AI TUTOR & COMPILER DTOS ──

@JsonClass(generateAdapter = true)
data class AiExplainRequest(
    val questionText: String,
    val codeSnippet: String = "",
    val userAnswer: String = "",
    val correctAnswer: String = "",
    val explanation: String = "",
    val language: String = "Python",
    val followUpQuestion: String = ""
)

@JsonClass(generateAdapter = true)
data class AiSourceDto(
    val title: String = "",
    val detail: String = "",
    val url: String = "",
    val type: String = ""
)

@JsonClass(generateAdapter = true)
data class AiExplainResponse(
    val success: Boolean,
    val isDemo: Boolean = false,
    val tutorResponse: String? = null,
    val sources: List<AiSourceDto> = emptyList(),
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class CodeRunRequest(
    val language: String = "python",
    val code: String,
    val stdin: String = ""
)

@JsonClass(generateAdapter = true)
data class CodeRunResponse(
    val success: Boolean,
    val stdout: String = "",
    val stderr: String = "",
    val output: String = "",
    val exitCode: Int? = null,
    val status: String = "UNAVAILABLE",
    val executionTimeMs: Long = 0,
    val engine: String = "Cloud Sandbox",
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class ServerHealthResponse(
    val status: String,
    val appName: String? = null,
    val port: Int = 3000,
    val uptimeSeconds: Long = 0,
    val localIp: String? = null
)


@JsonClass(generateAdapter = true)
data class ProgressEventRequest(val eventId: String, val kind: String, val payload: Map<String, Any?>, val occurredAt: String)
@JsonClass(generateAdapter = true)
data class ProgressEventResponse(val success: Boolean, val user: UserDto? = null, val data: Map<String, Any?>? = null, val error: String? = null)
@JsonClass(generateAdapter = true)
data class MistakesResponse(val success: Boolean, val mistakes: List<MistakeDto> = emptyList())
@JsonClass(generateAdapter = true)
data class MistakeDto(
    @Json(name="question_id") val questionId: String,
    @Json(name="chapter_id") val chapterId: String,
    @Json(name="lesson_id") val lessonId: String,
    @Json(name="lesson_title") val lessonTitle: String,
    val prompt: String, @Json(name="code_snippet") val codeSnippet: String = "",
    val options: List<String> = emptyList(), @Json(name="correct_answer") val correctAnswer: Any?,
    @Json(name="question_type") val questionType: String, val explanation: String = "",
    @Json(name="created_at") val createdAt: String? = null
) {
    fun toEntity(userId: String, fallbackTimestamp: Long = System.currentTimeMillis()): com.example.data.MistakeEntity {
        val parsedTs = createdAt?.takeIf { it.isNotBlank() }?.let { raw ->
            listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd HH:mm:ss")
                .firstNotNullOfOrNull { pattern ->
                    runCatching {
                        java.text.SimpleDateFormat(pattern, java.util.Locale.US).apply {
                            timeZone = java.util.TimeZone.getTimeZone("UTC")
                        }.parse(raw)?.time
                    }.getOrNull()
                }
        } ?: fallbackTimestamp
        return com.example.data.MistakeEntity(
            questionId = questionId,
            chapterId = chapterId,
            lessonId = lessonId,
            lessonTitle = lessonTitle,
            questionText = prompt,
            codeSnippet = codeSnippet,
            optionsJson = (if(questionType=="FILL_BLANK" && options.isEmpty()) listOf(correctAnswer?.toString().orEmpty()) else options).joinToString("||"),
            correctAnswerIdx = if(questionType=="FILL_BLANK")-1 else (correctAnswer as? Number)?.toInt() ?: 0,
            explanation = explanation,
            userId = userId,
            timestampAdded = parsedTs
        )
    }
}

// ── 6. MINIGAME DTOS (OUTPUT RUSH & BUG HUNT) ──

@JsonClass(generateAdapter = true)
data class GameSessionDto(
    val id: String = "",
    val gameType: String = "",
    val language: String = "",
    val score: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val bestStreak: Int = 0,
    val endReason: String = "completed",
    val tierRank: Int = 0,
    val createdAt: String? = null
)

@JsonClass(generateAdapter = true)
data class GameSessionsResponse(
    val success: Boolean,
    val total: Int = 0,
    val sessions: List<GameSessionDto> = emptyList(),
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class GameLeaderboardEntryDto(
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String? = null,
    val highScore: Int = 0,
    val maxCorrect: Int = 0,
    val maxStreak: Int = 0,
    val rank: Int = 0
)

@JsonClass(generateAdapter = true)
data class GameLeaderboardResponse(
    val success: Boolean,
    val gameType: String = "",
    val language: String = "",
    val totalUsers: Int = 0,
    val leaderboard: List<GameLeaderboardEntryDto> = emptyList(),
    val error: String? = null
)
