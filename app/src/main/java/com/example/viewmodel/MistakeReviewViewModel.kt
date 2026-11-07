package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.repository.*
import com.example.domain.AnswerEvaluator
import com.example.utils.SoundPlayer
import kotlinx.coroutines.*
import org.json.JSONObject

class MistakeReviewViewModel(private val repository:MistakeRepository,private val sync:ProgressSyncRepository,
    private val ownerId:()->String?,private val updateQuest:(Int,Int)->Unit,private val onError:(String)->Unit) : ViewModel() {
    var activeMistakeIndex by mutableStateOf(0)
        internal set
    var selectedMistakeOptionIdx by mutableStateOf<Int?>(null)
        internal set
    var inputTextAnswer by mutableStateOf("")
        internal set
    var isMistakeAnswerChecked by mutableStateOf(false)
        internal set
    var isMistakeCorrect by mutableStateOf(false)
        internal set
    private var answeredOwner:String?=null
    fun selectOption(idx:Int) { if(!isMistakeAnswerChecked)selectedMistakeOptionIdx=idx }
    fun check(mistake:MistakeEntity) {
        val owner=ownerId() ?: return
        if(isMistakeAnswerChecked || mistake.userId!=owner)return
        val options=mistake.optionsJson.split("||")
        val answer=if(mistake.isTextInput())inputTextAnswer else options.getOrNull(selectedMistakeOptionIdx ?: -1) ?: return
        val expected=if(mistake.isTextInput())mistake.getCorrectTextAnswer() else options.getOrNull(mistake.correctAnswerIdx) ?: return
        val correct=if(mistake.isTextInput()) AnswerEvaluator.text(answer,expected,codeSnippet=mistake.codeSnippet) else AnswerEvaluator.choice(selectedMistakeOptionIdx,mistake.correctAnswerIdx,options.size)
        answeredOwner=owner
        isMistakeAnswerChecked=true
        isMistakeCorrect=correct
        if(correct){SoundPlayer.playCorrect();updateQuest(3,1)}else SoundPlayer.playIncorrect()
        viewModelScope.launch {
            try {
                sync.record("mistakeResolve",JSONObject().put("questionId",mistake.questionId).put("answer",answer),owner) { p ->
                    if(correct)p.copy(xp=p.xp+2) else p.copy(hearts=if(p.hearts>1)p.hearts-1 else p.hearts,
                        lastHeartLostTimeMillis=if(p.hearts==10)System.currentTimeMillis() else p.lastHeartLostTimeMillis)
                }
            }catch(e:CancellationException){throw e}catch(e:Exception){onError(e.localizedMessage ?: "Không lưu được kết quả ôn tập.")}
        }
    }
    fun next(mistake:MistakeEntity?,size:Int) {
        val owner=answeredOwner
        if(isMistakeAnswerChecked && isMistakeCorrect && mistake!=null && owner==ownerId()) {
            viewModelScope.launch { repository.deleteMistake(mistake.questionId,owner) }
            if(activeMistakeIndex>=size-1)activeMistakeIndex=0
        }else activeMistakeIndex=if(size>0)(activeMistakeIndex+1)%size else 0
        selectedMistakeOptionIdx=null;inputTextAnswer="";isMistakeAnswerChecked=false;isMistakeCorrect=false
    }
    fun reset() { activeMistakeIndex=0;selectedMistakeOptionIdx=null;inputTextAnswer="";isMistakeAnswerChecked=false;isMistakeCorrect=false;answeredOwner=null }
    fun close() { viewModelScope.cancel() }
}
