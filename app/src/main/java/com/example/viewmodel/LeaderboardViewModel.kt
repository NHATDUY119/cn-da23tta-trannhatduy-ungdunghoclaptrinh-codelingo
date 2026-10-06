package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppUser
import com.example.data.repository.LeaderboardRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.cancel

class LeaderboardViewModel(repository:LeaderboardRepository,users:StateFlow<AppUser?>) : ViewModel() {
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val leaderboardUsers=users.flatMapLatest { user -> repository.getLeaderboardFlow(user?.uid,user?.isAnonymous ?: true) }
        .stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),repository.getFallbackLeaderboard(users.value?.uid,users.value?.isAnonymous ?: true))
    fun close() { viewModelScope.cancel() }
}
