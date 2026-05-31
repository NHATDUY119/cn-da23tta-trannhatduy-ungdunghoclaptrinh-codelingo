package com.example.data

object LessonData {
    val languages = listOf("Python", "C")

    val pythonChapters = PythonLessonData.pythonChapters
    val cChapters = CLessonData.cChapters

    fun getChapters(language: String): List<Chapter> {
        return if (language.lowercase() == "c") cChapters else pythonChapters
    }
}
