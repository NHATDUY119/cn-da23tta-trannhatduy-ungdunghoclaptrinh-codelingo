package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.DailyQuest
import java.text.SimpleDateFormat
import java.util.*

class QuestRepository(context:Context) {
    private val prefs=context.getSharedPreferences("codelingo_prefs",Context.MODE_PRIVATE)
    private fun today()=SimpleDateFormat("yyyy-MM-dd",Locale.US).apply { timeZone=TimeZone.getTimeZone("Asia/Bangkok") }.format(Date())
    fun load(owner:String):List<DailyQuest> {
        val defaults=listOf(
            DailyQuest(1,"Hoàn thành bài học","Hoàn thành 2 bài học trong ngày",2,0,false,"HEART",1),
            DailyQuest(2,"Luyện tập chính xác","Trả lời đúng 10 câu hỏi bất kỳ",10,0,false,"XP",10),
            DailyQuest(3,"Ôn tập Sổ lỗi","Khắc phục 2 câu sai trong Sổ lỗi",2,0,false,"XP",5),
            DailyQuest(4,"Bài học điểm tuyệt đối","Đạt 100% độ chính xác ở 1 bài học",1,0,false,"GEMS",20))
        if(prefs.getString("${owner}_quest_date",null)!=today())return defaults
        return defaults.map { it.copy(progress=prefs.getInt("${owner}_quest_${it.id}_prog",0).coerceIn(0,it.target),isClaimed=prefs.getBoolean("${owner}_quest_${it.id}_claimed",false)) }
    }
    fun save(owner:String,quests:List<DailyQuest>) {
        prefs.edit().apply {
            putString("${owner}_quest_date",today())
            quests.forEach { putInt("${owner}_quest_${it.id}_prog",it.progress);putBoolean("${owner}_quest_${it.id}_claimed",it.isClaimed) }
        }.apply()
    }
    fun listen(listener:SharedPreferences.OnSharedPreferenceChangeListener)=prefs.registerOnSharedPreferenceChangeListener(listener)
    fun stop(listener:SharedPreferences.OnSharedPreferenceChangeListener)=prefs.unregisterOnSharedPreferenceChangeListener(listener)
}
