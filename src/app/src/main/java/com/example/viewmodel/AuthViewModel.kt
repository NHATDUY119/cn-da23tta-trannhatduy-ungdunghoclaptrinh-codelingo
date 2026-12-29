package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.UserDto
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CancellationException

class AuthViewModel(
    private val repository: AuthRepository,
    private val beforeLogin: suspend () -> Unit,
    private val onAuthenticated: suspend (UserDto?) -> Unit,
    private val onGuest: suspend () -> Unit,
    private val onSignedOut: () -> Unit
) : ViewModel() {
    val currentUser=repository.currentUserFlow
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    private fun execute(guest:Boolean, callback:(Boolean,String?)->Unit, operation:suspend ((Boolean,String?)->Unit)->Unit) {
        if(isLoading)return
        isLoading=true
        errorMessage=null
        viewModelScope.launch {
            try {
                beforeLogin()
                var result:Pair<Boolean,String?> = false to "Không nhận được phản hồi đăng nhập."
                operation { success,error -> result=success to error }
                if(result.first) { if(guest)onGuest() else onAuthenticated(repository.latestUserDto) }
                errorMessage=result.second
                callback(result.first,result.second)
            }catch(e:CancellationException){throw e}
            catch(e:Exception){errorMessage=e.localizedMessage;callback(false,errorMessage)}
            finally { isLoading=false }
        }
    }
    fun login(email:String,pass:String,callback:(Boolean,String?)->Unit)=execute(false,callback){repository.signInWithEmail(email,pass,it)}
    fun register(email:String,pass:String,name:String,callback:(Boolean,String?)->Unit)=execute(false,callback){repository.signUpWithEmail(email,pass,name,it)}
    fun guest(callback:(Boolean,String?)->Unit)=execute(true,callback){repository.signInAnonymously(it)}
    fun logout() {
        if(isLoading)return
        viewModelScope.launch { repository.signOut();onGuest();onSignedOut() }
    }
    fun close() { viewModelScope.cancel() }
}
