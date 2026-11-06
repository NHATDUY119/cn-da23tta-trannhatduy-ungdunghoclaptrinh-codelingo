package com.example.data

import android.content.Context
import com.example.data.repository.*

/** Khởi tạo Repository tại một nơi; ViewModel không truy cập DAO. */
class AppContainer(context:Context) {
    private val database=AppDatabase.getDatabase(context)
    val auth=AuthRepository(context)
    val progress=UserProgressRepository(database.userProgressDao(),context)
    val lessons=LessonRepository(database.lessonProgressDao(),context)
    val mistakes=MistakeRepository(database.mistakeDao(),context)
    val sync=ProgressSyncRepository(context,database)
    val tools=LearningToolsRepository(context)
    val curriculum=CurriculumRepository(context)
    val leaderboard=LeaderboardRepository(context)
    val quests=QuestRepository(context)
    val games=GameRepository(context,database)
}
