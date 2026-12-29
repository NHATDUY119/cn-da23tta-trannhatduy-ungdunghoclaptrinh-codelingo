package com.example.domain

import org.junit.Assert.*
import org.junit.Test

class AnswerEvaluatorTest {
    @Test fun text_requiresWholeAnswer() {
        assertTrue(AnswerEvaluator.text(" print(1) ", "print(1)"))
        assertFalse(AnswerEvaluator.text("xxxprint(1)yyy", "print(1)"))
        assertFalse(AnswerEvaluator.text("PRINT(1)", "print(1)"))
        assertFalse(AnswerEvaluator.text("print(\"ab\")", "print(\"a b\")"))
        assertFalse(AnswerEvaluator.text("", ""))
    }

    @Test fun text_supportsDirectCodeEditingInSnippet() {
        // Trường hợp 1: Sửa trực tiếp bên trong khối hàm (c_q1_1_9)
        val snippetC1 = "int main() {\n    ...\n    return 0;\n}"
        val expectedC1 = "printf(\"CodeLingo\");"

        // Người dùng sửa trực tiếp code hoàn chỉnh với đúng indent
        assertTrue(AnswerEvaluator.text(
            answer = "int main() {\n    printf(\"CodeLingo\");\n    return 0;\n}",
            expected = expectedC1,
            codeSnippet = snippetC1
        ))

        // Người dùng sửa với indent 2 space hoặc không thụt lề
        assertTrue(AnswerEvaluator.text(
            answer = "int main() {\n  printf(\"CodeLingo\");\n  return 0;\n}",
            expected = expectedC1,
            codeSnippet = snippetC1
        ))

        // Người dùng chỉ gõ phần điền
        assertTrue(AnswerEvaluator.text(
            answer = "printf(\"CodeLingo\");",
            expected = expectedC1,
            codeSnippet = snippetC1
        ))

        // Nhập sai câu lệnh trong code hoàn chỉnh
        assertFalse(AnswerEvaluator.text(
            answer = "int main() {\n    printf(\"Wrong\");\n    return 0;\n}",
            expected = expectedC1,
            codeSnippet = snippetC1
        ))

        // Trường hợp 2: Sửa trực tiếp ở đầu câu lệnh (c_q1_1_10)
        val snippetC2 = "... main() {\n    return 0;\n}"
        val expectedC2 = "int"
        assertTrue(AnswerEvaluator.text(
            answer = "int main() {\n    return 0;\n}",
            expected = expectedC2,
            codeSnippet = snippetC2
        ))
        assertTrue(AnswerEvaluator.text(
            answer = "int",
            expected = expectedC2,
            codeSnippet = snippetC2
        ))
        assertFalse(AnswerEvaluator.text(
            answer = "void main() {\n    return 0;\n}",
            expected = expectedC2,
            codeSnippet = snippetC2
        ))

        // Trường hợp 3: Nối dòng con trỏ (c_q5_1_9)
        val snippetC3 = "int x = 10;\n..."
        val expectedC3 = "int *ptr = &x;"
        assertTrue(AnswerEvaluator.text(
            answer = "int x = 10;\nint *ptr = &x;",
            expected = expectedC3,
            codeSnippet = snippetC3
        ))

        // Trường hợp 4: Python đối số nháy đơn / nháy kép (py_q7_2_9)
        val snippetPy = "open('test.txt', ...)"
        val expectedPy = "'a'"
        assertTrue(AnswerEvaluator.text(
            answer = "open('test.txt', 'a')",
            expected = expectedPy,
            codeSnippet = snippetPy
        ))
        assertTrue(AnswerEvaluator.text(
            answer = "open('test.txt', \"a\")",
            expected = expectedPy,
            codeSnippet = snippetPy
        ))
        assertTrue(AnswerEvaluator.text(
            answer = "'a'",
            expected = expectedPy,
            codeSnippet = snippetPy
        ))
        assertTrue(AnswerEvaluator.text(
            answer = "\"a\"",
            expected = expectedPy,
            codeSnippet = snippetPy
        ))

        // Trường hợp snippet chỉ là "..." -> không so khớp full code với "...", chỉ so khớp expected
        assertTrue(AnswerEvaluator.text(
            answer = "int x = 10;",
            expected = "int x = 10;",
            codeSnippet = "..."
        ))
    }

    @Test fun choice_checksSelectionAndRange() {
        assertTrue(AnswerEvaluator.choice(0, 0, 2))
        assertFalse(AnswerEvaluator.choice(null, 0, 2))
        assertFalse(AnswerEvaluator.choice(5, 5, 2))
    }
}
