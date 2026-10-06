package com.example.data.api

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

// ============================================================================
// FILE: ApiService.kt
// MÔ TẢ: Interface định nghĩa toàn bộ HTTP Endpoints kết nối Node.js Backend Server
// ============================================================================
interface ApiService {
    @POST("progress/events")
    suspend fun submitEvent(@Body request: ProgressEventRequest): Response<ProgressEventResponse>
    @GET("progress/mistakes")
    suspend fun getMistakes(): Response<MistakesResponse>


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

                @GET("progress/summary")
    suspend fun getProgressSummary(): Response<ProgressSummaryResponse>

        // ── 5. AI TUTOR & INTERACTIVE COMPILER ──

    @POST("ai/explain")
    suspend fun explainQuestion(@Body request: AiExplainRequest): Response<AiExplainResponse>

    @POST("compile/run")
    suspend fun runCode(@Body request: CodeRunRequest): Response<CodeRunResponse>

    @GET("status")
    suspend fun getStatus(): Response<ServerHealthResponse>
}
