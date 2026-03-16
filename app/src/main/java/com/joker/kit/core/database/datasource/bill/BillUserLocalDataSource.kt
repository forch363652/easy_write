package com.joker.kit.core.database.datasource.bill

import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow

interface BillUserLocalDataSource {
    suspend fun getActiveUser(): BillUserEntity?
    fun getActiveUserFlow(): Flow<BillUserEntity?>
    suspend fun upsertUser(user: BillUserEntity)
    suspend fun activateUser(username: String, nickname: String, avatar: String)
    suspend fun logoutAll(): Int
}
