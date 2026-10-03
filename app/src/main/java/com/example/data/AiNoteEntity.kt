package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * [AiNoteEntity] - Đại diện cho một Bí kíp / Lời khuyên của Gia sư AI được người học lưu lại.
 */
@Entity(tableName = "ai_notes")
data class AiNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String = "guest_local",
    val questionText: String,
    val codeSnippet: String = "",
    val language: String = "Python",
    val explanation: String,
    val timestamp: Long = System.currentTimeMillis()
)
