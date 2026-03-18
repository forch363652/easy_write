package com.joker.kit.core.database.datasource.bill

import androidx.paging.PagingSource
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBillLocalDataSource @Inject constructor(
    private val billDao: BillDao
) : BillLocalDataSource {
    override fun getAllPaging(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String?,
        onlyUnsynced: Boolean
    ): PagingSource<Int, BillEntity> = billDao.getAllPaging(
        startDate = startDate,
        endDate = endDate,
        category = category,
        type = type,
        onlyUnsynced = onlyUnsynced
    )

    override fun getAllId(): Flow<List<Int>> = billDao.getAllId()

    override fun getAllFlow(): Flow<List<BillEntity>> = billDao.getAllFlow()

    override fun getAllByDate(date: LocalDate): Flow<List<BillEntity>> = billDao.getAllByDate(date)

    override fun getAllDateFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        limit: Int
    ): Flow<List<LocalDate>> = billDao.getAllDateFlow(startDate, endDate, category, limit)

    override fun getTotalAmountFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String
    ): Flow<BigDecimal?> = billDao.getTotalAmountFlow(startDate, endDate, category, type)

    override suspend fun getTotalAmount(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String
    ): BigDecimal? = billDao.getTotalAmount(startDate, endDate, category, type)

    override suspend fun getAllCategories(type: String?): List<String> = billDao.getAllCategories(type)

    override suspend fun getAllCategoriesInRange(
        startDate: LocalDate?,
        endDate: LocalDate?,
        type: String
    ): List<String> = billDao.getAllCategory(startDate, endDate, type)

    override suspend fun getMaxDate(): LocalDate? = billDao.getMaxDate()

    override suspend fun getPendingSyncBills(): List<BillEntity> = billDao.getPendingSyncBills()

    override suspend fun replaceByUsername(username: String, bills: List<BillEntity>) {
        billDao.deleteOld(username)
        billDao.insertAll(bills)
    }

    override suspend fun insertBill(bill: BillEntity) {
        billDao.insert(bill)
    }

    override suspend fun insertBillAndReturnId(bill: BillEntity): Long {
        return billDao.insertAndReturnId(bill)
    }

    override suspend fun update(bill: BillEntity): Int = billDao.update(bill)

    override suspend fun delete(bill: BillEntity): Int = billDao.delete(bill)
}
