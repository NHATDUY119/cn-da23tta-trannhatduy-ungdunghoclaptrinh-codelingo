package com.example.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

// ============================================================================
// FILE: ApiService.kt
// MÔ TẢ: Interface định nghĩa toàn bộ HTTP Endpoints kết nối Node.js Backend Server
// ============================================================================
interface ApiService {

    // ── 1. AUTHENTICATION ──

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("auth/me")
    suspend fun getProfile(): Response<AuthResponse>

    // ── 2. CURRICULUM & COURSES ──

    @GET("courses")
    suspend fun getCourses(): Response<CoursesResponse>

    @GET("curriculum/{language}/version")
    suspend fun getCurriculumVersion(@Path("language") language: String): Response<CurriculumVersionResponse>

    @GET("curriculum/{language}")
    suspend fun getCurriculumRaw(@Path("language") language: String): Response<ResponseBody>

    // ── 3. LEADERBOARD ──

    @GET("leaderboard")
    suspend fun getLeaderboard(@Query("limit") limit: Int = 50): Response<LeaderboardResponse>

    // ── 4. USER PROGRESS & MISTAKES ──

    @POST("progress/lesson")
    suspend fun submitLessonProgress(@Body request: LessonProgressRequest): Response<LessonProgressResponse>

    @POST("progress/mistakes")
    suspend fun addMistake(@Body request: AddMistakeRequest): Response<BaseApiResponse>

    @DELETE("progress/mistakes/{questionId}")
    suspend fun removeMistake(@Path("questionId") questionId: String): Response<BaseApiResponse>

    @GET("progress/summary")
    suspend fun getProgressSummary(): Response<ProgressSummaryResponse>

    @POST("progress/state")
    suspend fun updateUserState(@Body request: UpdateUserStateRequest): Response<BaseApiResponse>

    // ── 5. AI TUTOR & INTERACTIVE COMPILER ──

    @POST("ai/explain")
    suspend fun explainQuestion(@Body request: AiExplainRequest): Response<AiExplainResponse>

    @POST("compile/run")
    suspend fun runCode(@Body request: CodeRunRequest): Response<CodeRunResponse>

    @GET("status")
    suspend fun getStatus(): Response<ServerHealthResponse>
}
