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
     *
     * @param language Tên ngôn ngữ ("Python" hoặc "C"), không phân biệt hoa/thường.
     * @return Danh sách [Chapter] tương ứng. Mặc định trả về Python nếu không khớp.
     */
    fun getChapters(language: String): List<Chapter> {
        return if (language.lowercase() == "c") cChapters else pythonChapters
    }
}

