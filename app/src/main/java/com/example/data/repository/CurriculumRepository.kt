package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.Chapter
import com.example.data.LessonData
import com.example.utils.LessonAssetLoader
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

// ============================================================================
// FILE: CurriculumRepository.kt
// MÔ TẢ: Quản lý Giáo Trình Đám Mây Động (Remote Dynamic Curriculum & OTA Updates).
//
// KIẾN TRÚC 3 TẦNG (3-Tier Offline-First Content Delivery):
//   1. Tầng 1 (Custom Server): Node.js REST API `/api/curriculum/{language}`
//   2. Tầng 2 (Local Cache): `filesDir/curriculum/{language}_cache.json` (bộ nhớ trong thiết bị).
//   3. Tầng 3 (Fallback APK Assets): `assets/lessons/{language}_lessons.json` (đóng gói sẵn trong APK).
// KIẾN TRÚC 3 TẦNG: Đồng bộ giáo trình OTA qua Node.js REST API Server 100%
// ============================================================================

/**
 * Kết quả đồng bộ giáo trình từ Máy chủ riêng.
 */
data class CurriculumSyncResult(
    val hasUpdate: Boolean,
    val newVersion: Int,
    val message: String,
    val success: Boolean = true
)

class CurriculumRepository(
    private val context: Context
) {
    private val tag = "CurriculumRepo"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listChapterType = Types.newParameterizedType(List::class.java, Chapter::class.java)
    private val chapterListAdapter = moshi.adapter<List<Chapter>>(listChapterType)

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("curriculum_prefs", Context.MODE_PRIVATE)
    }

    /** Thư mục cache cục bộ cho giáo trình */
    private val cacheDir: File
        get() = File(context.filesDir, "curriculum").apply {
            if (!exists()) mkdirs()
        }

    /** Lấy file cache cục bộ theo ngôn ngữ */
    fun getCacheFile(language: String): File {
        val langKey = language.lowercase().trim()
        return File(cacheDir, "${langKey}_cache.json")
    }

    /** Lấy phiên bản giáo trình cục bộ hiện tại (mặc định v1) */
    fun getLocalVersion(language: String): Int {
        val langKey = language.lowercase().trim()
        val file=getCacheFile(langKey)
        if(file.exists()) runCatching { org.json.JSONObject(file.readText()).optInt("version",0) }.getOrNull()?.takeIf { it>0 }?.let { return it }
        return prefs.getInt("version_$langKey", 1)
    }

    /** Ghi nhận phiên bản giáo trình cục bộ mới */
    fun setLocalVersion(language: String, version: Int) {
        val langKey = language.lowercase().trim()
        prefs.edit().putInt("version_$langKey", version).apply()
    }

    /** Xóa cache giáo trình cục bộ để buộc app nạp lại bản mới nhất */
    fun clearCache(language: String? = null) {
        try {
            if (language != null) {
                val langKey = language.lowercase().trim()
                getCacheFile(langKey).delete()
                prefs.edit().remove("version_$langKey").apply()
            } else {
                cacheDir.deleteRecursively()
                prefs.edit().clear().apply()
            }
            Log.d(tag, "Đã xóa sạch cache giáo trình thành công!")
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.w(tag, "Lỗi khi xóa cache giáo trình: ${e.localizedMessage}")
        }
    }

    /**
     * Nạp danh sách chương theo kiến trúc 3 tầng:
     * 1. Đọc từ file cache local (`filesDir/curriculum/{lang}_cache.json`).
     * 2. Nếu chưa có cache, đọc từ assets (`lessons/{lang}_lessons.json`) và ghi cache.
     * 3. Nếu vẫn không được (như môi trường test), fallback sang hardcoded data trong LessonData.
     */
    fun loadChapters(language: String): List<Chapter> {
        val langKey = language.lowercase().trim()

        // [Tầng 1] Đọc từ Local File Cache
        val cacheFile = getCacheFile(langKey)
        if (cacheFile.exists() && cacheFile.length() > 0) {
            try {
                val json = cacheFile.readText()
                val chaptersJson=if(json.trimStart().startsWith("{")) org.json.JSONObject(json).getJSONArray("chapters").toString() else json
                val cachedChapters = chapterListAdapter.fromJson(chaptersJson)
                if (cachedChapters != null) {
                    Log.d(tag, "Nạp giáo trình $language thành công từ Local Cache (v${getLocalVersion(langKey)})")
                    return cachedChapters
                }
            } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
                Log.w(tag, "Lỗi đọc file cache $langKey: ${e.localizedMessage}")
            }
        }

        // [Tầng 2] Nạp từ APK Assets
        val assetFileName = if (langKey == "c") "lessons/c_lessons.json" else "lessons/python_lessons.json"
        try {
            val loadedFromAsset = LessonAssetLoader.loadChaptersFromAsset(context, assetFileName)
            if (loadedFromAsset.isNotEmpty()) {
                Log.d(tag, "Nạp giáo trình $language từ Assets APK và khởi tạo Local Cache")
                try {
                    val jsonToCache = chapterListAdapter.toJson(loadedFromAsset)
                    cacheFile.writeText(jsonToCache)
                } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
                    Log.w(tag, "Không thể ghi cache khởi đầu: ${e.localizedMessage}")
                }
                return loadedFromAsset
            }
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.w(tag, "Không thể đọc assets: ${e.localizedMessage}")
        }

        // [Tầng 3] Fallback sang hardcoded data tĩnh
        Log.d(tag, "Fallback nạp giáo trình $language từ mã nguồn tĩnh LessonData")
        return if (langKey == "c") LessonData.cChapters else LessonData.pythonChapters
    }

    /**
     * Đồng bộ giáo trình từ Máy chủ (Backward Compatibility Alias)
     */
    suspend fun syncCurriculumWithCloud(language: String): CurriculumSyncResult {
        return syncCurriculumWithCustomServer(getCustomServerUrl(), language)
    }

    /** Tiện ích parse JSON thành danh sách Chapter */
    fun parseJson(json: String): List<Chapter> {
        return try {
            chapterListAdapter.fromJson(json) ?: emptyList()
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.e(tag, "Lỗi parse JSON giáo trình", e)
            emptyList()
        }
    }

    /** Tiện ích serialize danh sách Chapter thành chuỗi JSON */
    fun toJson(chapters: List<Chapter>): String {
        return chapterListAdapter.toJson(chapters)
    }

    /** Xóa cache cục bộ để khôi phục về file gốc trong APK */
    fun clearCache(language: String): Boolean {
        val file = getCacheFile(language)
        setLocalVersion(language, 1)
        return if (file.exists()) file.delete() else true
    }

    // ╔══════════════════════════════════════════════════════════════════════╗
    // ║            MÁY CHỦ RIÊNG (CUSTOM NODE.JS SERVER REST API)            ║
    // ╚══════════════════════════════════════════════════════════════════════╝

    /** Lấy chế độ máy chủ hiện tại */
    fun getServerMode(): String {
        return prefs.getString("server_mode", "CUSTOM_SERVER") ?: "CUSTOM_SERVER"
    }

    /** Đổi chế độ máy chủ */
    fun setServerMode(mode: String) {
        prefs.edit().putString("server_mode", mode).apply()
    }

    /** Lấy địa chỉ máy chủ riêng đã lưu (Tự động chuyển IP LAN sang Vercel Cloud) */
    fun getCustomServerUrl(): String {
        val saved = prefs.getString("custom_server_url", null)
        if (saved.isNullOrBlank() || !(saved.startsWith("https://") || saved.startsWith("http://"))) {
            setCustomServerUrl("https://codelingo-server.vercel.app")
            return "https://codelingo-server.vercel.app"
        }
        return saved
    }

    /** Lưu địa chỉ máy chủ riêng */
    fun setCustomServerUrl(url: String) {
        prefs.edit().putString("custom_server_url", url).apply()
    }

    /** Kiểm tra kết nối tới Máy Chủ Riêng (Ping Test) */
    suspend fun pingServer(baseUrl: String): Pair<Boolean, String> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        try {
            val url = java.net.URL("$cleanUrl/api/status")
            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val obj = org.json.JSONObject(body)
                val appName = obj.optString("appName", "CodeLingo Server")
                val port = obj.optInt("port", 3000)
                Pair(true, "Kết nối thành công! [$appName - Port $port] 🟢")
            } else {
                Pair(false, "Máy chủ phản hồi HTTP ${conn.responseCode} 🔴")
            }
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Pair(false, "Không thể kết nối ($cleanUrl): ${e.localizedMessage} 🔴")
        }
    }

    /**
     * Đồng bộ giáo trình từ Máy Chủ Riêng (Node.js Express REST API & PostgreSQL).
     */
    suspend fun syncCurriculumWithCustomServer(baseUrl: String, language: String): CurriculumSyncResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val langKey = language.lowercase().trim()
        val localVersion = getLocalVersion(langKey)
        val cleanUrl = baseUrl.trim().removeSuffix("/")

        try {
            // [1] Kiểm tra nhanh version
            val versionUrl = java.net.URL("$cleanUrl/api/curriculum/$langKey/version")
            val conn = (versionUrl.openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
            }

            if (conn.responseCode != 200) {
                return@withContext CurriculumSyncResult(false, localVersion, "Máy chủ phản hồi: HTTP ${conn.responseCode}",success=false)
            }

            val versionJson = conn.inputStream.bufferedReader().use { it.readText() }
            val remoteVersion = org.json.JSONObject(versionJson).optInt("version", localVersion)

            if (remoteVersion != localVersion) {
                // [2] Tải toàn bộ danh sách bài học mới
                val fullUrl = java.net.URL("$cleanUrl/api/curriculum/$langKey")
                val fullConn = (fullUrl.openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                }

                if (fullConn.responseCode == 200) {
                    val fullJson = fullConn.inputStream.bufferedReader().use { it.readText() }
                    val rootObj = org.json.JSONObject(fullJson)
                    val chaptersArray = rootObj.optJSONArray("chapters")

                    if (chaptersArray != null) {
                        val chaptersJson = chaptersArray.toString()
                        val parsed = chapterListAdapter.fromJson(chaptersJson)
                        if (parsed != null && rootObj.has("version")) {
                            val atomic = android.util.AtomicFile(getCacheFile(langKey))
                            val output = atomic.startWrite()
                            try { output.write(fullJson.toByteArray(Charsets.UTF_8)); atomic.finishWrite(output) }
                            catch(e: Exception) { atomic.failWrite(output); throw e }
                            setLocalVersion(langKey, rootObj.optInt("version",remoteVersion))
                            return@withContext CurriculumSyncResult(
                                hasUpdate = true,
                                newVersion = rootObj.getInt("version"),
                                message = "Đã cập nhật $language lên v$remoteVersion từ Máy Chủ Riêng! 🚀"
                            )
                        }
                    }
                }
                CurriculumSyncResult(false, localVersion, "Dữ liệu máy chủ không đúng định dạng",success=false)
            } else {
                CurriculumSyncResult(
                    hasUpdate = false,
                    newVersion = localVersion,
                    message = "Giáo trình $language đã là bản mới nhất (v$localVersion)"
                )
            }
        } catch(e:kotlinx.coroutines.CancellationException){throw e
        } catch (e: Exception) {
            Log.e(tag, "Lỗi kết nối tới Máy chủ riêng: ${e.localizedMessage}")
            CurriculumSyncResult(
                hasUpdate = false,
                newVersion = localVersion,
                message = "Lỗi kết nối máy chủ: ${e.localizedMessage}",success=false
            )
        }
    }
}
