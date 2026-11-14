package com.example.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ProgressSyncRepository
import com.example.domain.ChestReward
import com.example.domain.ShopUseCase
import com.example.utils.SoundPlayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.cancel

class ShopViewModel(
    private val repository: ProgressSyncRepository,
    private val ownerId: () -> String?,
    private val isGuest: () -> Boolean,
    private val backup: () -> Unit,
    private val onHeartsRecovered: () -> Unit = {}
) : ViewModel() {
    var message by mutableStateOf<String?>(null)
        internal set
    var isPurchasing by mutableStateOf(false)
        private set
    var openedChestReward by mutableStateOf<ChestReward?>(null)
        internal set

    fun clearMessage() { message = null }
    fun clearChestReward() { openedChestReward = null }

    fun purchase(product: String) {
        if (isPurchasing) return
        val owner = ownerId() ?: return
        isPurchasing = true
        viewModelScope.launch {
            try {
                // Áp dụng Cập nhật lạc quan (Optimistic Update) tức thì:
                // Nếu là rương may mắn, quay số trước để gửi cùng event và hiển thị ngay cho người dùng
                val chestReward = if (product == "chest") ShopUseCase().rollChestReward() else null
                val payload = org.json.JSONObject().put("productId", product)
                if (chestReward != null) {
                    payload.put("rewardType", chestReward.type)
                    payload.put("rewardAmount", chestReward.amount)
                }

                var resultMsg = "Đã mua vật phẩm thành công!"
                var updatedHearts = 0
                repository.record(
                    "purchase",
                    payload,
                    owner
                ) { current ->
                    val result = ShopUseCase().purchaseWithDetails(current, product, chestReward)
                    resultMsg = result.message
                    updatedHearts = result.progress.hearts
                    result.progress
                }

                SoundPlayer.playCorrect()
                message = resultMsg
                if (updatedHearts > 0) {
                    onHeartsRecovered()
                }
                if (chestReward != null) {
                    openedChestReward = chestReward
                }
                if (isGuest()) backup()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                SoundPlayer.playIncorrect()
                message = e.localizedMessage ?: "Không thể mua vật phẩm."
            } finally {
                isPurchasing = false
            }
        }
    }

    fun close() { viewModelScope.cancel() }
}
