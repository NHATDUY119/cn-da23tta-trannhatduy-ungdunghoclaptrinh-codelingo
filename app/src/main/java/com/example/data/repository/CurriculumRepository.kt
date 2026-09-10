package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.Chapter
import com.example.data.LessonData
import com.example.utils.LessonAssetLoader
import com.example.utils.awaitTask
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

// ============================================================================
// FILE: CurriculumRepository.kt
// MÔ TẢ: Quản lý Giáo Trình Đám Mây Động (Remote Dynamic Curriculum & OTA Updates).
//
// KIẾN TRÚC 3 TẦNG (3-Tier Offline-First Content Delivery):
//   1. Tầng 1 (Cloud): Cloud Firestore `curriculum/{language}` (Document chứa version & chaptersJson).
//   2. Tầng 2 (Local Cache): `filesDir/curriculum/{language}_cache.json` (bộ nhớ trong thiết bị).
//   3. Tầng 3 (Fallback APK Assets): `assets/lessons/{language}_lessons.json` (đóng gói sẵn trong APK).
//
// ĐẶC ĐIỂM KỸ THUẬT:
//   - Tối ưu 99% chi phí Firestore: Chỉ so sánh trường `version`, chỉ tải về khi `remoteVersion > localVersion`.
//   - Hỗ trợ Offline 100%: Mất mạng vẫn học bình thường từ local cache.
//   - Admin CMS Publishing: Cho phép đẩy nội dung mới lên đám mây trực tiếp.
// ============================================================================

/**
 * Kết quả đồng bộ giáo trình từ Cloud Firestore.
 */
data class CurriculumSyncResult(
    val hasUpdate: Boolean,
    val newVersion: Int,
    val message: String
)

class CurriculumRepository(
    private val context: Context,
    private val firestoreInstance: FirebaseFirestore? = null
) {
    private val tag = "CurriculumRepo"

    private val firestore: FirebaseFirestore? by lazy {
        if (firestoreInstance != null) return@lazy firestoreInstance
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w(tag, "Không thể khởi tạo FirebaseFirestore: ${e.localizedMessage}")
            null
        }
    }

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
        return prefs.getInt("version_$langKey", 1)
    }

    /** Ghi nhận phiên bản giáo trình cục bộ mới */
    fun setLocalVersion(language: String, version: Int) {
        val langKey = language.lowercase().trim()
        prefs.edit().putInt("version_$langKey", version).apply()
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
                val cachedChapters = chapterListAdapter.fromJson(json)
                if (!cachedChapters.isNullOrEmpty()) {
                    Log.d(tag, "Nạp giáo trình $language thành công từ Local Cache (v${getLocalVersion(langKey)})")
                    return cachedChapters
                }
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
                } catch (e: Exception) {
                    Log.w(tag, "Không thể ghi cache khởi đầu: ${e.localizedMessage}")
                }
                return loadedFromAsset
            }
        } catch (e: Exception) {
            Log.w(tag, "Không thể đọc assets: ${e.localizedMessage}")
        }

        // [Tầng 3] Fallback sang hardcoded data tĩnh
        Log.d(tag, "Fallback nạp giáo trình $language từ mã nguồn tĩnh LessonData")
        return if (langKey == "c") LessonData.cChapters else LessonData.pythonChapters
    }

    /**
     * Đồng bộ giáo trình từ Cloud Firestore (Smart OTA Sync).
     * Chỉ tải về khi `remoteVersion > localVersion`, tiết kiệm 99% chi phí mạng và Firestore Quota.
     */
    suspend fun syncCurriculumWithCloud(language: String): CurriculumSyncResult {
        val fs = firestore
            ?: return CurriculumSyncResult(false, getLocalVersion(language), "Firestore không khả dụng")

        val langKey = language.lowercase().trim()
        val localVersion = getLocalVersion(langKey)

        return try {
            val docRef = fs.collection("curriculum").document(langKey)
            val snapshot = docRef.get().awaitTask()

            if (!snapshot.exists()) {
                return CurriculumSyncResult(false, localVersion, "Chưa có giáo trình đám mây cho $language")
            }

            val remoteVersion = snapshot.getLong("version")?.toInt() ?: localVersion

            if (remoteVersion > localVersion) {
                val chaptersJson = snapshot.getString("chaptersJson")
                if (!chaptersJson.isNullOrBlank()) {
                    val parsed = chapterListAdapter.fromJson(chaptersJson)
                    if (!parsed.isNullOrEmpty()) {
                        // Ghi đè vào cache cục bộ
                        getCacheFile(langKey).writeText(chaptersJson)
                        setLocalVersion(langKey, remoteVersion)
                        Log.i(tag, "Đã cập nhật OTA giáo trình $language từ v$localVersion lên v$remoteVersion")
                        return CurriculumSyncResult(
                            hasUpdate = true,
                            newVersion = remoteVersion,
                            message = "Đã cập nhật giáo trình $language lên phiên bản mới nhất v$remoteVersion! 🎉"
                        )
                    }
                }
                CurriculumSyncResult(false, localVersion, "Dữ liệu giáo trình trên đám mây không đúng định dạng")
            } else {
                CurriculumSyncResult(
                    hasUpdate = false,
                    newVersion = localVersion,
                    message = "Giáo trình $language đã là phiên bản mới nhất (v$localVersion)"
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Lỗi đồng bộ giáo trình từ đám mây", e)
            CurriculumSyncResult(
                hasUpdate = false,
                newVersion = localVersion,
                message = "Lỗi tải giáo trình đám mây: ${e.localizedMessage}"
            )
        }
    }

    /**
     * Đẩy giáo trình lên Cloud Firestore (Admin CMS Publish).
     * Tự động tăng số phiên bản `version` lên +1 và lưu đè lên document `curriculum/{language}`.
     *
     * @param language Tên ngôn ngữ ("Python" hoặc "C")
     * @param customJson Chuỗi JSON giáo trình tùy chọn (nếu null sẽ lấy file JSON asset hiện tại)
     * @return Phiên bản mới sau khi xuất bản
     */
    suspend fun publishCurriculumToCloud(language: String, customJson: String? = null): Int {
        val fs = firestore ?: throw IllegalStateException("Firebase Firestore chưa sẵn sàng!")
        val langKey = language.lowercase().trim()
        val localVersion = getLocalVersion(langKey)

        // 1. Lấy dữ liệu JSON để tải lên
        val jsonToUpload = if (!customJson.isNullOrBlank()) {
            customJson
        } else {
            val assetFileName = if (langKey == "c") "lessons/c_lessons.json" else "lessons/python_lessons.json"
            try {
                context.assets.open(assetFileName).bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                val cacheFile = getCacheFile(langKey)
                if (cacheFile.exists() && cacheFile.length() > 0) {
                    cacheFile.readText()
                } else {
                    val fallback = if (langKey == "c") LessonData.cChapters else LessonData.pythonChapters
                    chapterListAdapter.toJson(fallback)
                }
            }
        }

        // 2. Kiểm tra tính hợp lệ của cú pháp JSON
        val validated = chapterListAdapter.fromJson(jsonToUpload)
        if (validated.isNullOrEmpty()) {
            throw IllegalArgumentException("Dữ liệu giáo trình không hợp lệ hoặc rỗng!")
        }

        // 3. Đọc phiên bản Cloud hiện tại để xác định nextVersion
        val docRef = fs.collection("curriculum").document(langKey)
        val currentRemoteVersion = try {
            val snapshot = docRef.get().awaitTask()
            snapshot.getLong("version")?.toInt() ?: localVersion
        } catch (e: Exception) {
            localVersion
        }

        val nextVersion = maxOf(currentRemoteVersion, localVersion) + 1

        // 4. Đẩy payload lên Cloud Firestore
        val payload = mapOf(
            "version" to nextVersion,
            "language" to language,
            "updatedAt" to System.currentTimeMillis(),
            "chaptersJson" to jsonToUpload
        )

        docRef.set(payload, SetOptions.merge()).awaitTask()

        // 5. Cập nhật ngay bản cache và version cục bộ cho thiết bị Admin
        getCacheFile(langKey).writeText(jsonToUpload)
        setLocalVersion(langKey, nextVersion)

        Log.i(tag, "Admin đã xuất bản thành công giáo trình $language lên Cloud Firestore phiên bản v$nextVersion")
        return nextVersion
    }

    /** Tiện ích parse JSON thành danh sách Chapter */
    fun parseJson(json: String): List<Chapter> {
        return try {
            chapterListAdapter.fromJson(json) ?: emptyList()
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

    /** Lấy chế độ máy chủ hiện tại: "FIREBASE" hoặc "CUSTOM_SERVER" */
    fun getServerMode(): String {
        return prefs.getString("server_mode", "FIREBASE") ?: "FIREBASE"
    }

    /** Đổi chế độ máy chủ */
    fun setServerMode(mode: String) {
        prefs.edit().putString("server_mode", mode).apply()
    }

    /** Lấy địa chỉ máy chủ riêng đã lưu */
    fun getCustomServerUrl(): String {
        return prefs.getString("custom_server_url", "http://192.168.0.105:3000") ?: "http://192.168.0.105:3000"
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
        } catch (e: Exception) {
            Pair(false, "Không thể kết nối ($cleanUrl): ${e.localizedMessage} 🔴")
        }
    }

    /**
     * Đồng bộ giáo trình từ Máy Chủ Riêng (Node.js Express REST API).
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
                return@withContext CurriculumSyncResult(false, localVersion, "Máy chủ phản hồi lỗi: HTTP ${conn.responseCode}")
            }

            val versionJson = conn.inputStream.bufferedReader().use { it.readText() }
            val remoteVersion = org.json.JSONObject(versionJson).optInt("version", localVersion)

            if (remoteVersion > localVersion) {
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
                        if (!parsed.isNullOrEmpty()) {
                            getCacheFile(langKey).writeText(chaptersJson)
                            setLocalVersion(langKey, remoteVersion)
                            return@withContext CurriculumSyncResult(
                                hasUpdate = true,
                                newVersion = remoteVersion,
                                message = "Đã cập nhật $language lên v$remoteVersion từ Máy Chủ Riêng! 🚀"
                            )
                        }
                    }
                }
                CurriculumSyncResult(false, localVersion, "Dữ liệu máy chủ không đúng định dạng")
            } else {
                CurriculumSyncResult(
                    hasUpdate = false,
                    newVersion = localVersion,
                    message = "Giáo trình $language đã là bản mới nhất (v$localVersion)"
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Lỗi kết nối tới Máy chủ riêng: ${e.localizedMessage}")
            CurriculumSyncResult(
                hasUpdate = false,
                newVersion = localVersion,
                message = "Lỗi kết nối máy chủ: ${e.localizedMessage}"
            )
        }
    }
}
