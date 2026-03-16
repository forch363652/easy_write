package com.joker.kit.core.database.datasource.bill

import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBillUserLocalDataSource @Inject constructor(
    private val billUserDao: BillUserDao
) : BillUserLocalDataSource {
    override suspend fun getActiveUser(): BillUserEntity? = billUserDao.getActive()

    override fun getActiveUserFlow(): Flow<BillUserEntity?> = billUserDao.getActiveFlow()

    override suspend fun upsertUser(user: BillUserEntity) {
        billUserDao.insert(user)
    }

    override suspend fun activateUser(username: String, nickname: String, avatar: String) {
        billUserDao.logoutAll()
        val existing = billUserDao.getByName(username)
        if (existing != null) {
            billUserDao.insert(
                existing.copy(
                    nickname = nickname,
                    avatar = avatar,
                    isActive = true
                )
            )
        } else {
            billUserDao.insert(
                BillUserEntity(
                    username = username,
                    nickname = nickname,
                    avatar = avatar,
                    isActive = true
                )
            )
        }
    }

    override suspend fun logoutAll(): Int = billUserDao.logoutAll()
}
