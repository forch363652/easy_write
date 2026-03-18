package com.joker.kit.core.database.datasource.bill

import androidx.paging.PagingSource
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface BillLocalDataSource {
    fun getAllPaging(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null,
        onlyUnsynced: Boolean = false
    ): PagingSource<Int, BillEntity>

    fun getAllId(): Flow<List<Int>>
    fun getAllFlow(): Flow<List<BillEntity>>
    fun getAllByDate(date: LocalDate): Flow<List<BillEntity>>
    fun getAllDateFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        limit: Int = 20
    ): Flow<List<LocalDate>>

    fun getTotalAmountFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): Flow<BigDecimal?>

    suspend fun getTotalAmount(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): BigDecimal?

    suspend fun getAllCategories(type: String? = null): List<String>

    suspend fun getAllCategoriesInRange(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: String
    ): List<String>

    suspend fun getMaxDate(): LocalDate?
    suspend fun getPendingSyncBills(): List<BillEntity>
    suspend fun replaceByUsername(username: String, bills: List<BillEntity>)
    suspend fun insertBill(bill: BillEntity)
    suspend fun insertBillAndReturnId(bill: BillEntity): Long
    suspend fun update(bill: BillEntity): Int
    suspend fun delete(bill: BillEntity): Int
}
