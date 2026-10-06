package com.example.domain

import com.example.data.UserProgress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class LessonReward(val xp:Int,val gems:Int)

class LessonCompletionUseCase {
    fun reward(correct:Int,total:Int,completed:Boolean,boosted:Boolean):LessonReward {
        require(total>0 && correct in 0..total)
        val perfect=correct==total
        val xp=correct*(if(completed)2 else 5)+(if(perfect)if(completed)4 else 10 else 0)
        return LessonReward(xp*(if(boosted)2 else 1),if(completed)2 else if(perfect)10 else 5)
    }

    fun complete(progress:UserProgress,correct:Int,total:Int,completed:Boolean,now:Long):UserProgress {
        val reward=reward(correct,total,completed,progress.doubleXpEndTimeMillis>now)
        val formatter=SimpleDateFormat("yyyy-MM-dd",Locale.US).apply { timeZone=TimeZone.getTimeZone("Asia/Bangkok");isLenient=false }
        val today=formatter.format(Date(now))
        val last=runCatching { formatter.parse(progress.lastActiveDate) }.getOrNull()
        var streak=progress.streak
        var freeze=progress.streakFreezeCount
        if(last==null || today>progress.lastActiveDate) {
            val days=last?.let { (formatter.parse(today)!!.time-it.time)/86400000L }
            streak=when {
                days==1L -> streak+1
                days==2L && freeze>0 -> { freeze--;streak+1 }
                else -> 1
            }
        }
        return progress.copy(xp=progress.xp+reward.xp,gems=progress.gems+reward.gems,streak=streak,
            streakFreezeCount=freeze,lastActiveDate=if(last!=null && progress.lastActiveDate>today)progress.lastActiveDate else today)
    }
}
