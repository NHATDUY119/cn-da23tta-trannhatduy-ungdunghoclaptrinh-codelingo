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
    var purchasingProduct by mutableStateOf<String?>(null)
        private set
    var openedChestReward by mutableStateOf<ChestReward?>(null)
        internal set

    fun clearMessage() { message = null }
    fun clearChestReward() { openedChestReward = null }

    fun purchase(product: String) {
        if (isPurchasing) return
        val owner = ownerId() ?: return
        isPurchasing = true
        purchasingProduct = product
        viewModelScope.launch {
            try {
                val guestMode = isGuest()
                // Khách quay rương cục bộ; tài khoản đăng nhập để máy chủ quay thưởng (chống giả mạo)
                val localChestReward = if (product == "chest" && guestMode) ShopUseCase().rollChestReward() else null
                val payload = org.json.JSONObject().put("productId", product)

                var resultMsg = "Đã mua vật phẩm thành công!"
                var updatedHearts = 0
                val eventId = repository.record(
                    "purchase",
                    payload,
                    owner,
                    scheduleSync = !(product == "chest" && !guestMode)
                ) { current ->
                    if (product == "chest" && !guestMode) {
                        check(current.gems >= 30) { "Không đủ Kim cương." }
                        resultMsg = "Đã mở Rương may mắn! Đang nhận thưởng từ máy chủ..."
                        updatedHearts = current.hearts
                        current.copy(gems = current.gems - 30)
                    } else {
                        val result = ShopUseCase().purchaseWithDetails(current, product, localChestReward)
                        resultMsg = result.message
                        updatedHearts = result.progress.hearts
                        result.progress
                    }
                }

                SoundPlayer.playCorrect()
                if (product == "chest" && !guestMode) {
                    val flushResult = repository.flushPendingEvents(owner)
                    val serverReward = repository.takeChestReward(eventId)
                    if (serverReward != null) {
                        openedChestReward = serverReward
                        message = "Bạn mở được: ${serverReward.description}"
                        if (serverReward.type == "hearts") onHeartsRecovered()
                    } else if (flushResult.isSuccess) {
                        message = "Đã mở Rương may mắn thành công!"
                    } else {
                        message = "Đã mở Rương may mắn! Phần thưởng sẽ cập nhật khi có mạng."
                    }
                } else {
                    message = resultMsg
                    if (updatedHearts > 0) {
                        onHeartsRecovered()
                    }
                    if (localChestReward != null) {
                        openedChestReward = localChestReward
                    }
                }
                if (guestMode) backup()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                SoundPlayer.playIncorrect()
                message = e.localizedMessage ?: "Không thể mua vật phẩm."
            } finally {
                isPurchasing = false
                purchasingProduct = null
            }
        }
    }

    fun close() { viewModelScope.cancel() }
}
