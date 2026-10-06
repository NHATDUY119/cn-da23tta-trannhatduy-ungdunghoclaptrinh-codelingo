package com.example.data.api

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

// ============================================================================
// FILE: ApiClient.kt
// MÔ TẢ: Quản lý khởi tạo Singleton Retrofit 2 Client với Token Interceptor
// ============================================================================
object ApiClient {

    private const val PREFS_NAME = "codelingo_api_prefs"
    private const val KEY_TOKEN = "jwt_auth_token"
    private const val KEY_BASE_URL = "api_base_url"

    // Mặc định: Kết nối thẳng tới máy chủ Vercel Cloud 24/7 chính thức
    const val DEFAULT_BASE_URL = "https://codelingo-server.vercel.app/api/"

    private var currentBaseUrl: String = DEFAULT_BASE_URL
    private var apiServiceInstance: ApiService? = null

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** Lấy JWT Token đã lưu */
    fun getAuthToken(context: Context): String? {
        return getPrefs(context).getString(KEY_TOKEN, null)
    }

    /** Lưu JWT Token mới */
    fun setAuthToken(context: Context, token: String?) {
        getPrefs(context).edit().putString(KEY_TOKEN, token).apply()
    }

    /** Lấy Base URL hiện tại (Tự động ưu tiên Vercel Cloud nếu đang lưu IP LAN 192.168.* hoặc localhost cũ) */
    fun getBaseUrl(context: Context): String {
        val saved = getPrefs(context).getString(KEY_BASE_URL, null)
        if (saved.isNullOrBlank() || saved.contains("192.168.") || saved.contains("10.0.2.2") || saved.contains("localhost") || !saved.startsWith("https://")) {
            setBaseUrl(context, DEFAULT_BASE_URL)
            return DEFAULT_BASE_URL
        }
        return saved
    }

    /** Cập nhật Base URL máy chủ mới (ví dụ khi kết nối qua IP Wi-Fi) */
    fun setBaseUrl(context: Context, newUrl: String) {
        val clean = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        val finalUrl = if (clean.endsWith("api/")) clean else "${clean}api/"
        getPrefs(context).edit().putString(KEY_BASE_URL, finalUrl).apply()
        currentBaseUrl = finalUrl
        apiServiceInstance = null // Xóa instance cũ để Retrofit tạo lại với URL mới
    }

    /** Lấy hoặc khởi tạo ApiService */
    fun getService(context: Context): ApiService {
        if (apiServiceInstance != null) {
            return apiServiceInstance!!
        }

        currentBaseUrl = getBaseUrl(context)

        apiServiceInstance = createService(context) { getAuthToken(context) }
        return apiServiceInstance!!
    }

    fun getServiceForToken(context: Context, token: String): ApiService = createService(context) { token }

    private fun createService(context: Context, tokenProvider: () -> String?): ApiService {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = tokenProvider()

            val requestBuilder = original.newBuilder()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
            requestBuilder.header("Content-Type", "application/json")
            requestBuilder.header("Accept", "application/json")

            chain.proceed(requestBuilder.build())
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .retryOnConnectionFailure(true)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(getBaseUrl(context))
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(ApiService::class.java)
    }

    /** Kiểm tra kết nối tới Server thông qua Endpoint /api/status */
    suspend fun pingServer(context: Context): Pair<Boolean, String> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val service = getService(context)
            val res = service.getStatus()
            if (res.isSuccessful && res.body() != null) {
                val body = res.body()!!
                val name = body.appName ?: "CodeLingo Server"
                Pair(true, "Kết nối thành công! [$name - Port ${body.port}] 🟢")
            } else {
                Pair(false, "Máy chủ phản hồi HTTP ${res.code()} 🔴")
            }
        } catch (e: Exception) {
            Pair(false, "Không thể kết nối (${getBaseUrl(context)}): ${e.localizedMessage} 🔴")
        }
    }
}

