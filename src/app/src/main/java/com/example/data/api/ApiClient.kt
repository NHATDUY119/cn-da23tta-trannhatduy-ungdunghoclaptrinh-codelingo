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

    // Máy chủ Vercel Cloud chính thức
    const val DEFAULT_BASE_URL = "https://codelingo-server.vercel.app/api/"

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

    /** Trả về Base URL máy chủ Vercel Cloud chính thức */
    fun getBaseUrl(context: Context): String {
        val prefs = getPrefs(context)
        if (prefs.contains("api_base_url")) {
            prefs.edit().remove("api_base_url").apply()
        }
        return DEFAULT_BASE_URL
    }

    /** Lấy hoặc khởi tạo ApiService */
    fun getService(context: Context): ApiService {
        if (apiServiceInstance != null) {
            return apiServiceInstance!!
        }

        getBaseUrl(context)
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
}

