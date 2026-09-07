package com.example.data.repository

import android.util.Log
import com.example.data.LeaderboardUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// ============================================================================
// FILE: LeaderboardRepository.kt
// MÔ TẢ: Repository quản lý Bảng Xếp Hạng Người Dùng Toàn Cầu (Global Realtime Leaderboard).
//
// Tính năng:
// 1. Lắng nghe thay đổi thời gian thực (Realtime Snapshot) từ Cloud Firestore.
// 2. Tự động đánh số thứ hạng (Rank 1, 2, 3...) theo điểm kinh nghiệm (XP) giảm dần.
// 3. Đánh dấu vị trí người dùng hiện tại (isCurrentUser = true).
// 4. Cơ chế Fallback thông minh: Cung cấp danh sách giả lập sinh động khi không có Internet.
// ============================================================================
class LeaderboardRepository {

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Luồng dữ liệu phản ứng (Flow) trả về Top học viên xuất sắc nhất toàn cầu.
     * Quy tắc: Tài khoản Khách (isGuest = true) KHÔNG ĐƯỢC XẾP HẠNG.
     */
    fun getLeaderboardFlow(currentUserId: String? = null, isGuest: Boolean = true): Flow<List<LeaderboardUser>> = callbackFlow {
        val fs = firestore
        if (fs == null) {
            trySend(getFallbackLeaderboard(currentUserId, isGuest))
            awaitClose { }
            return@callbackFlow
        }

        val listener = fs.collection("users")
            .orderBy("xp", Query.Direction.DESCENDING)
            .limit(40)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("LeaderboardRepository", "Firestore listener error (${error.code}): ${error.message}, using fallback", error)
                    trySend(getFallbackLeaderboard(currentUserId, isGuest))
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val activeDocsByEmail = mutableMapOf<String, com.google.firebase.firestore.DocumentSnapshot>()
                    val validDocs = mutableListOf<com.google.firebase.firestore.DocumentSnapshot>()

                    for (doc in snapshot.documents) {
                        val name = doc.getString("displayName") ?: ""
                        val email = doc.getString("email")?.trim()?.lowercase()
                        val explicitGuest = doc.getBoolean("isGuest") ?: false

                        // Bỏ qua tài khoản khách
                        val isLegacyOrNewGuest = explicitGuest ||
                                email.isNullOrBlank() ||
                                name.contains("Khách", ignoreCase = true) ||
                                name.contains("Guest", ignoreCase = true)

                        if (isLegacyOrNewGuest) {
                            if (!explicitGuest) {
                                doc.reference.update("isGuest", true)
                            }
                            continue
                        }

                        // Xử lý tài khoản trùng Email (Ghost / Orphan do xóa trên Firebase Auth Console)
                        val existingDoc = activeDocsByEmail[email]
                        if (existingDoc == null) {
                            activeDocsByEmail[email] = doc
                            validDocs.add(doc)
                        } else {
                            val uid = doc.getString("userId") ?: doc.id
                            val existingUid = existingDoc.getString("userId") ?: existingDoc.id

                            if (uid == currentUserId) {
                                // Doc mới này chính là user hiện tại -> Thay thế doc cũ và xóa doc mồ côi
                                validDocs.remove(existingDoc)
                                existingDoc.reference.delete()
                                activeDocsByEmail[email] = doc
                                validDocs.add(doc)
                            } else if (existingUid == currentUserId) {
                                // Doc cũ là user hiện tại -> Xóa doc mồ côi này
                                doc.reference.delete()
                            } else {
                                // So sánh updatedAt: giữ doc mới hơn, dọn dẹp doc cũ
                                val currentUpdated = doc.getLong("updatedAt") ?: 0L
                                val existingUpdated = existingDoc.getLong("updatedAt") ?: 0L
                                if (currentUpdated >= existingUpdated) {
                                    validDocs.remove(existingDoc)
                                    existingDoc.reference.delete()
                                    activeDocsByEmail[email] = doc
                                    validDocs.add(doc)
                                } else {
                                    doc.reference.delete()
                                }
                            }
                        }
                    }

                    // Sắp xếp lại danh sách hợp lệ theo XP giảm dần
                    val sortedDocs = validDocs.sortedByDescending { (it.getLong("xp") ?: 0L) }

                    var rank = 1
                    val users = sortedDocs.map { doc ->
                        val uid = doc.getString("userId") ?: doc.id
                        val name = doc.getString("displayName") ?: ""
                        val xp = (doc.getLong("xp") ?: 0L).toInt()
                        val streak = (doc.getLong("streak") ?: 0L).toInt()
                        val isCurrent = (!isGuest) && (uid == currentUserId)

                        LeaderboardUser(
                            userId = uid,
                            displayName = if (name.isNotBlank()) name else "Học viên CodeLingo",
                            xp = xp,
                            streak = streak,
                            rank = rank++,
                            isCurrentUser = isCurrent
                        )
                    }

                    Log.d("LeaderboardRepository", "⚡ Realtime Snapshot: Nhận cập nhật từ Cloud! Có ${users.size} học viên chính thức.")
                    if (users.isNotEmpty()) {
                        trySend(users)
                    } else {
                        trySend(getFallbackLeaderboard(currentUserId, isGuest))
                    }
                } else {
                    trySend(getFallbackLeaderboard(currentUserId, isGuest))
                }
            }

        awaitClose {
            listener.remove()
        }
    }

    /**
     * Danh sách dự phòng (Fallback) khi offline hoặc chưa có dữ liệu mạng.
     * Chỉ gắn tài khoản người dùng vào bảng nếu KHÔNG PHẢI là tài khoản Khách.
     */
    fun getFallbackLeaderboard(currentUserId: String? = null, isGuest: Boolean = true): List<LeaderboardUser> {
        val mockData = mutableListOf(
            LeaderboardUser("user_1", "Hoàng Long (Senior C)", 1250, 14, 1),
            LeaderboardUser("user_2", "Minh Anh (Python Dev)", 980, 9, 2),
            LeaderboardUser("user_3", "Quang Huy (Embedded)", 820, 7, 3),
            LeaderboardUser("user_4", "Bảo Châu (AI Engineer)", 650, 5, 4),
            LeaderboardUser("user_5", "Thành Đạt (Backend)", 540, 4, 5),
            LeaderboardUser("user_6", "Khánh Linh (Fresher)", 420, 3, 6),
            LeaderboardUser("user_7", "Văn Hùng (Kotlin Dev)", 310, 2, 7)
        )
        // Chỉ thêm người dùng vào bảng nếu là tài khoản đã đăng ký hợp lệ
        if (!isGuest && !currentUserId.isNullOrBlank()) {
            mockData.add(
                LeaderboardUser(currentUserId, "Bạn (Hiện tại)", 150, 1, 8, isCurrentUser = true)
            )
        }
        return mockData
    }
}
