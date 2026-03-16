package com.joker.kit.core.data.repository

import com.joker.kit.core.model.entity.BillUser
import kotlinx.coroutines.flow.Flow

interface BillUserRepository {
    suspend fun getActiveUser(): BillUser?
    fun observeActiveUser(): Flow<BillUser?>
    suspend fun getOrCreateActiveUser(defaultUsername: String = "local_guest"): BillUser
    suspend fun syncActiveUser(username: String, nickname: String = "", avatar: String = "")
}
