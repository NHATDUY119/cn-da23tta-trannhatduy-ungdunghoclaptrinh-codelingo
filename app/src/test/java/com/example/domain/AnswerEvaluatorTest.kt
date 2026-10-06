package com.example.domain

import org.junit.Assert.*
import org.junit.Test

class AnswerEvaluatorTest {
    @Test fun text_requiresWholeAnswer() {
        assertTrue(AnswerEvaluator.text(" print(1) ","print(1)"))
        assertFalse(AnswerEvaluator.text("xxxprint(1)yyy","print(1)"))
        assertFalse(AnswerEvaluator.text("PRINT(1)","print(1)"))
        assertFalse(AnswerEvaluator.text("print(\"ab\")","print(\"a b\")"))
        assertFalse(AnswerEvaluator.text("",""))
    }
    @Test fun choice_checksSelectionAndRange() {
        assertTrue(AnswerEvaluator.choice(0,0,2))
        assertFalse(AnswerEvaluator.choice(null,0,2))
        assertFalse(AnswerEvaluator.choice(5,5,2))
    }
}
