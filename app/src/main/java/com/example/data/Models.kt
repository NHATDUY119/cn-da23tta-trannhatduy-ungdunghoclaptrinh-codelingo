package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val xp: Int = 0,
    val hearts: Int = 10,
    val lastHeartLostTimeMillis: Long = 0,
    val currentLanguage: String = "Python",
    val streak: Int = 0,
    val lastActiveDate: String = "" // ISO date string representation
)

@Entity(tableName = "lesson_progress")
data class LessonProgress(
    @PrimaryKey val lessonId: String,
    val completed: Boolean = false,
    val lastScorePercent: Int = 0,
    val unlockTime: Long = 0
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey val questionId: String,
    val chapterId: String,
    val lessonId: String,
    val lessonTitle: String,
    val questionText: String,
    val codeSnippet: String,
    val optionsJson: String, // Comma-separated or JSON string of answers
    val correctAnswerIdx: Int,
    val explanation: String,
    val timestampAdded: Long = System.currentTimeMillis()
)

fun MistakeEntity.isTextInput(): Boolean = this.correctAnswerIdx == -1
fun MistakeEntity.getCorrectTextAnswer(): String = this.optionsJson.split("||").firstOrNull() ?: ""

// Representation of static questions for Lessons (not in Room, loaded statically, and mistakes stored in Room)
data class Question(
    val id: String,
    val questionText: String,
    val codeSnippet: String,
    val options: List<String>,
    val correctAnswerIdx: Int,
    val explanation: String
)

fun Question.isTextInput(): Boolean = this.correctAnswerIdx == -1
fun Question.getCorrectTextAnswer(): String = this.options.firstOrNull() ?: ""

data class Lesson(
    val id: String,
    val title: String,
    val description: String,
    val estimatedMinutes: Int = 5,
    val questions: List<Question>
)

data class Chapter(
    val id: String,
    val title: String,
    val subtitle: String,
    val lessons: List<Lesson>
)

data class DailyQuest(
    val id: Int,
    val title: String,
    val description: String,
    val target: Int,
    var progress: Int = 0,
    var isClaimed: Boolean = false,
    val rewardType: String, // "XP" or "HEART"
    val rewardAmount: Int
)
