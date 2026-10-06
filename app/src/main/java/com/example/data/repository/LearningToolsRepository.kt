package com.example.data.repository

import android.content.Context
import com.example.data.AppDatabase
import com.example.data.AiNoteEntity
import com.example.data.api.*

class LearningToolsRepository(private val context: Context) {
    private val notes = AppDatabase.getDatabase(context).aiNoteDao()
    fun notes(userId: String) = notes.getAiNotesFlowByUserId(userId)
    suspend fun saveNote(note: AiNoteEntity) = notes.insertAiNote(note)
    suspend fun deleteNote(id: Long) = notes.deleteAiNote(id)
    suspend fun explain(request: AiExplainRequest) = ApiClient.getService(context).explainQuestion(request)
    suspend fun run(request: CodeRunRequest) = ApiClient.getService(context).runCode(request)
    suspend fun ping() = ApiClient.pingServer(context)
    fun setServer(url: String) = ApiClient.setBaseUrl(context,url)
}
