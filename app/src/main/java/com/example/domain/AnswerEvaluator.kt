package com.example.domain

/** Quy tắc chấm đầy đủ; không thay đổi chữ hoa/thường hoặc literal của mã nguồn. */
object AnswerEvaluator {
    fun text(
        answer: String,
        expected: String,
        codeSnippet: String = "",
        alternatives: List<String> = emptyList()
    ): Boolean {
        if (answer.isBlank() || expected.isBlank()) return false
        val allExpected = listOf(expected) + alternatives

        // 1. Khớp trực tiếp (đã trim khoảng trắng đầu cuối)
        val trimmedAns = answer.trim()
        if (allExpected.any { trimmedAns == it.trim() }) return true

        // 2. Chấp nhận tương đương dấu nháy đơn / nháy kép đối với chuỗi literal đơn giản (ví dụ: 'a' vs "a")
        if (allExpected.any { exp ->
            val e = exp.trim()
            if (((e.startsWith("'") && e.endsWith("'")) || (e.startsWith('"') && e.endsWith('"'))) && e.length >= 2) {
                val innerExp = e.substring(1, e.length - 1)
                if (((trimmedAns.startsWith("'") && trimmedAns.endsWith("'")) || (trimmedAns.startsWith('"') && trimmedAns.endsWith('"'))) && trimmedAns.length >= 2) {
                    trimmedAns.substring(1, trimmedAns.length - 1) == innerExp
                } else false
            } else false
        }) return true

        // 3. Khớp với toàn bộ đoạn code khi sửa trực tiếp trên Terminal (thay thế placeholder trong codeSnippet)
        if (codeSnippet.isNotBlank() && codeSnippet.trim() != "...") {
            val placeholders = listOf("...", "\u2026", "____", "___")
            for (ph in placeholders) {
                if (codeSnippet.contains(ph)) {
                    for (exp in allExpected) {
                        val fullExpected = codeSnippet.replace(ph, exp)
                        if (trimmedAns == fullExpected.trim()) return true
                        if (normalizeLines(trimmedAns) == normalizeLines(fullExpected)) return true

                        // Hỗ trợ trường hợp exp dùng nháy đơn nhưng người dùng gõ nháy kép trong code hoàn chỉnh (hoặc ngược lại)
                        if (exp.startsWith("'") && exp.endsWith("'") && exp.length >= 2) {
                            val doubleQuoteExp = "\"" + exp.substring(1, exp.length - 1) + "\""
                            val fullDouble = codeSnippet.replace(ph, doubleQuoteExp)
                            if (normalizeLines(trimmedAns) == normalizeLines(fullDouble)) return true
                        } else if (exp.startsWith('"') && exp.endsWith('"') && exp.length >= 2) {
                            val singleQuoteExp = "'" + exp.substring(1, exp.length - 1) + "'"
                            val fullSingle = codeSnippet.replace(ph, singleQuoteExp)
                            if (normalizeLines(trimmedAns) == normalizeLines(fullSingle)) return true
                        }
                    }
                }
            }
        }

        return false
    }

    private fun normalizeLines(code: String): String =
        code.replace("\r\n", "\n")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")

    fun choice(selected: Int?, correct: Int, optionCount: Int): Boolean =
        selected != null && selected in 0 until optionCount && correct in 0 until optionCount && selected == correct
}
