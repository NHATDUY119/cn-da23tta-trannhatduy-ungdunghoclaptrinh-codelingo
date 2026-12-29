package com.example.viewmodel

import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyQuest
import com.example.data.repository.*
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

class QuestViewModel(private val repository:QuestRepository,private val sync:ProgressSyncRepository,
    private val ownerId:()->String?,private val isGuest:()->Boolean,private val onError:(String)->Unit) : ViewModel() {
    var dailyQuests by mutableStateOf<List<DailyQuest>>(emptyList())
        private set
    private val listener=SharedPreferences.OnSharedPreferenceChangeListener { _,key ->
        if(key=="cloud_summary_"+ownerId())load()
    }
    init { repository.listen(listener) }
    fun load() { dailyQuests=repository.load(ownerId() ?: "guest_local") }
    fun update(id:Int,amount:Int) {
        val owner=ownerId() ?: return
        load()
        dailyQuests=dailyQuests.map { if(it.id==id)it.copy(progress=(it.progress+amount).coerceIn(0,it.target)) else it }
        repository.save(owner,dailyQuests)
    }
    fun claim(id:Int) {
        val owner=ownerId() ?: return
        val q=dailyQuests.find { it.id==id } ?: return
        if(q.progress<q.target || q.isClaimed)return
        val guest=isGuest()
        dailyQuests=dailyQuests.map { if(it.id==id)it.copy(isClaimed=true) else it }
        viewModelScope.launch {
            try {
                sync.record("quest",JSONObject().put("questId",id),owner) { p ->
                    if(!guest)p else when(q.rewardType) {
                        "XP" -> p.copy(xp=p.xp+q.rewardAmount)
                        "GEMS" -> p.copy(gems=p.gems+q.rewardAmount)
                        else -> p.copy(hearts=minOf(10,p.hearts+q.rewardAmount))
                    }
                }
                if(ownerId()==owner && guest)repository.save(owner,dailyQuests)
            }catch(e:CancellationException){throw e}
            catch(e:Exception){if(ownerId()==owner)load();onError(e.localizedMessage ?: "Không thể nhận thưởng.")}
        }
    }
    fun close() { repository.stop(listener);viewModelScope.cancel() }
}
