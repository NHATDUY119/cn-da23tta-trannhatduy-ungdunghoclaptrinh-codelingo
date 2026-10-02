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
    @Json(name = "last_active_date") val lastActiveDate: String? = null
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
data class LessonProgressRequest(
    val lessonId: String,
    val score: Int = 100,
    val xpGained: Int = 15
)

@JsonClass(generateAdapter = true)
data class LessonProgressResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class AddMistakeRequest(
    val questionId: String,
    val wrongAnswer: String
)

@JsonClass(generateAdapter = true)
data class BaseApiResponse(
    val success: Boolean,
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class UpdateUserStateRequest(
    val gems: Int? = null,
    val hearts: Int? = null,
    val xp: Int? = null,
    val streak: Int? = null
)

@JsonClass(generateAdapter = true)
data class CompletedLessonSummaryDto(
    @Json(name = "lesson_id") val lessonId: String,
    @Json(name = "is_completed") val isCompleted: Boolean = true,
    @Json(name = "best_score") val bestScore: Int = 100
)

@JsonClass(generateAdapter = true)
data class ProgressSummaryResponse(
    val success: Boolean,
    val user: UserDto? = null,
    val completedLessons: List<CompletedLessonSummaryDto> = emptyList(),
    val error: String? = null
)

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
data class AiExplainResponse(
    val success: Boolean,
    val isDemo: Boolean = false,
    val tutorResponse: String? = null,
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
    val exitCode: Int = 0,
    val executionTimeMs: Long = 0,
    val engine: String = "Piston Sandbox",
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

