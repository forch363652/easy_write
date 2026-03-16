package com.joker.kit.core.data.repository

import com.joker.kit.core.database.datasource.bill.BillUserLocalDataSource
import com.joker.kit.core.database.mapper.toEntity
import com.joker.kit.core.database.mapper.toModel
import com.joker.kit.core.model.entity.BillUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstBillUserRepository @Inject constructor(
    private val billUserLocalDataSource: BillUserLocalDataSource
) : BillUserRepository {
    override suspend fun getActiveUser(): BillUser? {
        return billUserLocalDataSource.getActiveUser()?.toModel()
    }

    override fun observeActiveUser(): Flow<BillUser?> {
        return billUserLocalDataSource.getActiveUserFlow().map { it?.toModel() }
    }

    override suspend fun getOrCreateActiveUser(defaultUsername: String): BillUser {
        val active = getActiveUser()
        if (active != null) return active

        // 当前项目尚未接入完整登录账号体系，先提供本地兜底用户以保障账单查询链路可用。
        val created = BillUser(
            username = defaultUsername,
            nickname = "本地用户",
            avatar = "",
            isActive = true
        )
        billUserLocalDataSource.upsertUser(created.toEntity())
        return created
    }

    override suspend fun syncActiveUser(username: String, nickname: String, avatar: String) {
        billUserLocalDataSource.activateUser(
            username = username,
            nickname = nickname,
            avatar = avatar
        )
    }
}
