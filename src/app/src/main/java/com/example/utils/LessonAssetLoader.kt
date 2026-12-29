package com.example.utils

import android.content.Context
import android.util.Log
import com.example.data.Chapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// ============================================================================
// FILE: LessonAssetLoader.kt
// MÔ TẢ: Đọc và parse dữ liệu bài học (Python, C...) từ các file JSON trong assets/lessons/
//        bằng Moshi JSON library.
// ============================================================================
object LessonAssetLoader {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listChapterType = Types.newParameterizedType(List::class.java, Chapter::class.java)
    private val adapter = moshi.adapter<List<Chapter>>(listChapterType)

    /**
     * Tải danh sách các chương học từ file JSON trong assets/lessons/
     *
     * @param context Application Context
     * @param fileName Tên file trong thư mục assets (ví dụ: "lessons/python_lessons.json")
     * @return Danh sách Chapter đã parse, hoặc danh sách rỗng nếu có lỗi.
     */
    fun loadChaptersFromAsset(context: Context, fileName: String): List<Chapter> {
        return try {
            val jsonString = context.assets.open(fileName).bufferedReader().use { it.readText() }
            adapter.fromJson(jsonString) ?: emptyList()
        } catch (e: Exception) {
            Log.e("LessonAssetLoader", "Error reading asset file: $fileName", e)
            emptyList()
        }
    }
}
