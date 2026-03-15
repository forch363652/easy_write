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

    override suspend fun logoutAll(): Int = billUserDao.logoutAll()
}
