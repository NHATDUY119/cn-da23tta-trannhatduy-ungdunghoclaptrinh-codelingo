package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ProgressSyncRepository
import com.example.domain.ShopUseCase
import com.example.utils.SoundPlayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel

class ShopViewModel(private val repository:ProgressSyncRepository,private val ownerId:()->String?,private val isGuest:()->Boolean,private val backup:()->Unit) : ViewModel() {
    var message by mutableStateOf<String?>(null)
        internal set
    var isPurchasing by mutableStateOf(false)
        private set
    fun clearMessage() { message=null }
    fun purchase(product: String) {
        if(isPurchasing)return
        if(!isGuest()){purchaseOnlineAccount(product);return}
        val owner=ownerId() ?: return
        isPurchasing=true
        viewModelScope.launch {
            try {
                repository.record("purchase",org.json.JSONObject().put("productId",product),owner) { com.example.domain.ShopUseCase().purchase(it,product) }
                SoundPlayer.playCorrect();message="Đã mua vật phẩm."
                backup()
            }catch(e: kotlinx.coroutines.CancellationException){throw e}catch(e: Exception){SoundPlayer.playIncorrect();message=e.localizedMessage}finally{isPurchasing=false}
        }
    }

    private fun purchaseOnlineAccount(product: String) {
        val owner=ownerId() ?: return
        isPurchasing=true
        viewModelScope.launch {
            try {
                if(product in listOf("chest","booster")) {
                    repository.sync(owner).getOrThrow()
                    repository.record("purchase",org.json.JSONObject().put("productId",product),owner)
                    repository.sync(owner).getOrThrow()
                    message=if(product=="chest")"Đã mở rương. Số dư đã cập nhật từ server." else "Đã kích hoạt Booster theo thời gian server."
                }else {
                    repository.record("purchase",org.json.JSONObject().put("productId",product),owner) { p ->
                        val cost=when(product){"heart"->15;"refill"->100;"freeze"->50;else->45}
                        check(p.gems>=cost){"Không đủ Gems."}
                        check(product !in listOf("heart","refill") || p.hearts<10){"Tim đã đầy."}
                        check(product!="freeze" || p.streakFreezeCount<2){"Đã có tối đa 2 Freeze."}
                        p.copy(gems=p.gems-cost,hearts=when(product){"heart"->p.hearts+1;"refill"->10;else->p.hearts},
                            streakFreezeCount=p.streakFreezeCount+if(product=="freeze")1 else 0,
                            doubleXpEndTimeMillis=if(product=="booster")maxOf(System.currentTimeMillis(),p.doubleXpEndTimeMillis)+900000 else p.doubleXpEndTimeMillis)
                    }
                    message="Đã lưu giao dịch; đang chờ Cloud xác nhận."
                }
            }catch(e: kotlinx.coroutines.CancellationException){throw e}catch(e: Exception){message=e.localizedMessage}finally{isPurchasing=false}
        }
    }
    fun close() { viewModelScope.cancel() }
}
