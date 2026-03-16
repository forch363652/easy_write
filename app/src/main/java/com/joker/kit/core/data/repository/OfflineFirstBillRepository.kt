package com.joker.kit.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.joker.kit.core.auth.AuthStrictPolicy
import com.joker.kit.core.database.datasource.bill.BillLocalDataSource
import com.joker.kit.core.database.mapper.toEntity
import com.joker.kit.core.database.mapper.toModel
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.entity.User
import com.joker.kit.core.network.datasource.bill.BillNetworkDataSource
import com.joker.kit.core.network.mapper.toModel
import com.joker.kit.core.state.UserState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstBillRepository @Inject constructor(
    private val billLocalDataSource: BillLocalDataSource,
    private val billNetworkDataSource: BillNetworkDataSource,
    private val billUserRepository: BillUserRepository,
    private val userState: UserState
) : BillRepository {
    override suspend fun syncPendingBills() {
        if (!userState.isLoggedIn.value) {
            throw IllegalStateException("当前未登录，无法补传待同步账单")
        }
        val activeUser = resolveActiveUser()
        val pending = billLocalDataSource.getPendingSyncBills()
            .map { it.toModel() }
            .filter { it.username == activeUser.username }

        pending.forEach { bill ->
            when {
                bill.deletedAt != null && bill.cloudId > 0L -> {
                    val deleteResp = runCatching { billNetworkDataSource.deleteBill(bill.cloudId) }.getOrNull()
                    if (deleteResp != null && AuthStrictPolicy.isSuccess(deleteResp.code)) {
                        billLocalDataSource.delete(bill.toEntity())
                    }
                }

                bill.cloudId <= 0L -> {
                    val addResp = runCatching { billNetworkDataSource.addBill(bill) }.getOrNull()
                    val remote = if (addResp != null && AuthStrictPolicy.isSuccess(addResp.code)) {
                        addResp.data?.firstOrNull()
                    } else {
                        null
                    }
                    if (remote != null) {
                        billLocalDataSource.update(
                            bill.copy(
                                cloudId = remote.id,
                                thirdPartyId = remote.thirdPartyId,
                                imagesComment = remote.imagesComment,
                                isSynced = true
                            ).toEntity()
                        )
                    }
                }

                else -> {
                    val updateResp = runCatching { billNetworkDataSource.updateBill(bill) }.getOrNull()
                    val remote = if (updateResp != null && AuthStrictPolicy.isSuccess(updateResp.code)) {
                        updateResp.data?.firstOrNull()
                    } else {
                        null
                    }
                    if (remote != null) {
                        billLocalDataSource.update(
                            bill.copy(
                                cloudId = remote.id,
                                thirdPartyId = remote.thirdPartyId,
                                imagesComment = remote.imagesComment,
                                isSynced = true
                            ).toEntity()
                        )
                    }
                }
            }
        }
    }

    override suspend fun syncBills() {
        if (!userState.isLoggedIn.value) {
            throw IllegalStateException("当前未登录，无法同步账单")
        }
        val activeUser = resolveActiveUser()
        val resp = billNetworkDataSource.getBills(offset = -1, limit = -1)
        if (!AuthStrictPolicy.isSuccess(resp.code)) {
            throw IllegalStateException(resp.message ?: "同步账单失败")
        }
        val bills = resp.data.orEmpty().map { bill ->
            bill.toModel().copy(
                username = activeUser.username,
                isSynced = true,
                deletedAt = null
            )
        }
        billLocalDataSource.replaceByUsername(
            username = activeUser.username,
            bills = bills.map { it.toEntity() }
        )
    }


    override fun getPagingData(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String?,
        onlyUnsynced: Boolean
    ): Flow<PagingData<Bill>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 40,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                billLocalDataSource.getAllPaging(
                    startDate = startDate,
                    endDate = endDate,
                    category = category,
                    type = type,
                    onlyUnsynced = onlyUnsynced
                )
            }
        ).flow
            .map { pagingData -> pagingData.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllId(): Flow<List<Int>> = billLocalDataSource.getAllId()

    override fun getAllFlow(): Flow<List<Bill>> {
        return billLocalDataSource.getAllFlow()
            .map { list -> list.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllByDate(date: LocalDate): Flow<List<Bill>> {
        return billLocalDataSource.getAllByDate(date)
            .map { list -> list.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllDateFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        limit: Int
    ): Flow<List<LocalDate>> = billLocalDataSource.getAllDateFlow(startDate, endDate, category, limit)

    override fun getTotalAmountFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String
    ): Flow<BigDecimal> {
        return billLocalDataSource.getTotalAmountFlow(startDate, endDate, category, type)
            .map { it ?: BigDecimal.ZERO }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun getAllCategories(type: String?): List<String> {
        return billLocalDataSource.getAllCategories(type)
    }

    override suspend fun insertBill(bill: Bill) {
        if (bill.amount < BigDecimal.ZERO) {
            throw IllegalStateException("金额不能为负数")
        }
        val activeUser = resolveActiveUser()
        val localBill = bill.copy(username = activeUser.username, isSynced = false)
        if (!userState.isLoggedIn.value) {
            billLocalDataSource.insertBill(localBill.toEntity())
            return
        }
        val resp = runCatching { billNetworkDataSource.addBill(localBill) }.getOrNull()
        if (resp != null && AuthStrictPolicy.isSuccess(resp.code)) {
            val remoteBill = resp.data?.firstOrNull()
            val merged = if (remoteBill != null) {
                localBill.copy(
                    cloudId = remoteBill.id,
                    thirdPartyId = remoteBill.thirdPartyId,
                    imagesComment = remoteBill.imagesComment,
                    isSynced = true
                )
            } else {
                localBill.copy(isSynced = true)
            }
            billLocalDataSource.insertBill(merged.toEntity())
        } else {
            billLocalDataSource.insertBill(localBill.toEntity())
        }
    }

    override suspend fun insertBillList(bills: List<Bill>) {
        if (bills.any { it.amount < BigDecimal.ZERO }) {
            throw IllegalStateException("金额不能为负数")
        }
        val activeUser = resolveActiveUser()
        val localBills = bills.map { it.copy(username = activeUser.username, isSynced = false) }
        if (!userState.isLoggedIn.value) {
            localBills.forEach { billLocalDataSource.insertBill(it.toEntity()) }
            return
        }
        val resp = runCatching { billNetworkDataSource.addBillList(localBills) }.getOrNull()
        if (resp != null && AuthStrictPolicy.isSuccess(resp.code)) {
            val remoteBills = resp.data.orEmpty()
            val merged = localBills.mapIndexed { index, bill ->
                val remote = remoteBills.getOrNull(index)
                if (remote != null) {
                    bill.copy(
                        cloudId = remote.id,
                        thirdPartyId = remote.thirdPartyId,
                        imagesComment = remote.imagesComment,
                        isSynced = true
                    )
                } else {
                    bill.copy(isSynced = true)
                }
            }
            merged.forEach { billLocalDataSource.insertBill(it.toEntity()) }
        } else {
            localBills.forEach { billLocalDataSource.insertBill(it.toEntity()) }
        }
    }

    override suspend fun updateBill(bill: Bill): Int {
        if (bill.amount < BigDecimal.ZERO) {
            throw IllegalStateException("金额不能为负数")
        }
        if (!userState.isLoggedIn.value) {
            return billLocalDataSource.update(bill.copy(isSynced = false).toEntity())
        }
        if (bill.cloudId <= 0L) {
            // 本地账单尚未绑定云端ID：登录态下先尝试走新增接口补齐云端主键，再更新本地。
            val addResp = runCatching { billNetworkDataSource.addBill(bill) }.getOrNull()
            val addedRemote = if (addResp != null && AuthStrictPolicy.isSuccess(addResp.code)) {
                addResp.data?.firstOrNull()
            } else {
                null
            }
            val merged = if (addedRemote != null) {
                bill.copy(
                    cloudId = addedRemote.id,
                    thirdPartyId = addedRemote.thirdPartyId,
                    imagesComment = addedRemote.imagesComment,
                    isSynced = true
                )
            } else {
                bill.copy(isSynced = false)
            }
            val affected = billLocalDataSource.update(merged.toEntity())
            if (addedRemote == null) {
                throw IllegalStateException("本地已更新，云端同步失败（未获取远端ID）")
            }
            return affected
        }

        val resp = runCatching { billNetworkDataSource.updateBill(bill) }.getOrNull()
        val remote = if (resp != null && AuthStrictPolicy.isSuccess(resp.code)) {
            resp.data?.firstOrNull()
        } else {
            null
        }
        val merged = if (remote != null) {
            bill.copy(
                cloudId = remote.id,
                thirdPartyId = remote.thirdPartyId,
                imagesComment = remote.imagesComment,
                isSynced = true
            )
        } else {
            bill.copy(isSynced = false)
        }
        val affected = billLocalDataSource.update(merged.toEntity())
        if (remote == null) {
            throw IllegalStateException("本地已更新，云端更新失败")
        }
        return affected
    }

    override suspend fun replaceByUsername(username: String, bills: List<Bill>) {
        billLocalDataSource.replaceByUsername(
            username = username,
            bills = bills.map { it.toEntity() }
        )
    }

    override suspend fun deleteBill(bill: Bill) {
        if (!userState.isLoggedIn.value || bill.cloudId <= 0L) {
            billLocalDataSource.delete(bill.toEntity())
            return
        }
        val resp = runCatching { billNetworkDataSource.deleteBill(bill.cloudId) }.getOrNull()
        if (resp != null && AuthStrictPolicy.isSuccess(resp.code)) {
            billLocalDataSource.delete(bill.toEntity())
        } else {
            billLocalDataSource.update(
                bill.copy(
                    deletedAt = LocalDateTime.now(),
                    isSynced = false
                ).toEntity()
            )
        }
    }

    override suspend fun getMaxDate(): LocalDate? = billLocalDataSource.getMaxDate()

    private suspend fun resolveActiveUser() = if (userState.isLoggedIn.value) {
        val user = userState.userInfo.value
        val username = buildRemoteUsername(user)
        billUserRepository.syncActiveUser(
            username = username,
            nickname = user?.nickName.orEmpty(),
            avatar = user?.avatarUrl.orEmpty()
        )
        billUserRepository.getOrCreateActiveUser(defaultUsername = username)
    } else {
        billUserRepository.getOrCreateActiveUser(defaultUsername = "local_guest")
    }

    private fun buildRemoteUsername(user: User?): String {
        if (!user?.phone.isNullOrBlank()) return user?.phone.orEmpty()
        if (!user?.nickName.isNullOrBlank()) return user?.nickName.orEmpty()
        return "app_user"
    }
}
