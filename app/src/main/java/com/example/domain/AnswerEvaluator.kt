package com.example.domain

/** Quy tắc chấm đầy đủ; không thay đổi chữ hoa/thường hoặc literal của mã nguồn. */
object AnswerEvaluator {
    fun text(answer: String, expected: String, alternatives: List<String> = emptyList()): Boolean {
        if (answer.isBlank() || expected.isBlank()) return false
        return (listOf(expected) + alternatives).any { answer.trim() == it.trim() }
    }
    fun choice(selected: Int?, correct: Int, optionCount: Int): Boolean =
        selected != null && selected in 0 until optionCount && correct in 0 until optionCount && selected == correct
}
