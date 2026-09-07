package com.example.data

// ============================================================================
// FILE: LessonData.kt
// MÔ TẢ: Lớp trung gian (Facade) phân phối dữ liệu giáo trình bài học
//         theo ngôn ngữ lập trình đang được chọn.
//
// THIẾT KẾ:
//   - Dữ liệu bài học được hardcode tĩnh trong 2 file riêng biệt:
//     + PythonLessonData.kt → Giáo trình Python 3
//     + CLessonData.kt      → Giáo trình C Programming
//   - LessonData đóng vai trò "bộ định tuyến" (router), giúp UI và ViewModel
//     chỉ cần gọi getChapters(language) mà không cần biết dữ liệu nằm ở file nào.
//
// CÁCH SỬ DỤNG:
//   val chapters = LessonData.getChapters("Python") // Trả về danh sách chương Python
//   val chapters = LessonData.getChapters("C")      // Trả về danh sách chương C
// ============================================================================
object LessonData {

    /** Danh sách các ngôn ngữ lập trình được hỗ trợ trong ứng dụng */
    val languages = listOf("Python", "C")

    /** Giáo trình Python - tham chiếu đến dữ liệu tĩnh trong PythonLessonData */
    val pythonChapters = PythonLessonData.pythonChapters

    /** Giáo trình C - tham chiếu đến dữ liệu tĩnh trong CLessonData */
    val cChapters = CLessonData.cChapters

    /**
     * Lấy danh sách chương (Chapters) theo ngôn ngữ đang chọn.
     * Ưu tiên nạp từ Assets JSON qua [LessonAssetLoader], fallback sang dữ liệu tĩnh nếu không có context.
     *
     * @param language Tên ngôn ngữ ("Python" hoặc "C").
     * @param context Context ứng dụng để đọc assets (tùy chọn).
     */
    fun getChapters(language: String, context: android.content.Context? = null): List<Chapter> {
        if (context != null) {
            val fileName = if (language.lowercase() == "c") "lessons/c_lessons.json" else "lessons/python_lessons.json"
            val loaded = com.example.utils.LessonAssetLoader.loadChaptersFromAsset(context, fileName)
            if (loaded.isNotEmpty()) return loaded
        }
        return if (language.lowercase() == "c") cChapters else pythonChapters
    }
}


