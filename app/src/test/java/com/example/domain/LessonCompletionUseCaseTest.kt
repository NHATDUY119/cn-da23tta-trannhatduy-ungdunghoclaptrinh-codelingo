package com.example.domain

import com.example.data.UserProgress
import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class LessonCompletionUseCaseTest {
    private val useCase=LessonCompletionUseCase()
    @Test fun zeroScore_replayAndBooster_keepRewardRules() {
        assertEquals(LessonReward(0,5),useCase.reward(0,4,false,false))
        assertEquals(LessonReward(30,10),useCase.reward(4,4,false,false))
        assertEquals(LessonReward(12,2),useCase.reward(4,4,true,false))
        assertEquals(LessonReward(60,10),useCase.reward(4,4,false,true))
    }
    @Test fun completingAfterMissingOneDay_consumesOneFreezeOnce() {
        val now=Instant.parse("2026-10-05T18:00:00Z").toEpochMilli()
        val before=UserProgress(streak=4,lastActiveDate="2026-10-04",streakFreezeCount=2)
        val first=useCase.complete(before,1,1,false,now)
        assertEquals("2026-10-06",first.lastActiveDate)
        assertEquals(5,first.streak)
        assertEquals(1,first.streakFreezeCount)
        val second=useCase.complete(first,1,1,true,now)
        assertEquals(5,second.streak)
        assertEquals(1,second.streakFreezeCount)
    }
}
