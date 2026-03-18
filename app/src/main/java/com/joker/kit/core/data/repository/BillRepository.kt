package com.joker.kit.core.data.repository

import androidx.paging.PagingData
import com.joker.kit.core.model.entity.Bill
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface BillRepository {
    suspend fun saveBillAndUpload(bill: Bill): BillSaveResult
    suspend fun syncBills()
    suspend fun syncPendingBills()

    fun getPagingData(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null,
        onlyUnsynced: Boolean = false
    ): Flow<PagingData<Bill>>

    fun getAllId(): Flow<List<Int>>
    fun getAllFlow(): Flow<List<Bill>>
    fun getAllByDate(date: LocalDate): Flow<List<Bill>>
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
    ): Flow<BigDecimal>

    suspend fun getTotalAmount(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): BigDecimal

    suspend fun getAllCategories(type: String? = null): List<String>

    suspend fun getAllCategoriesInRange(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: String
    ): List<String>
    suspend fun insertBill(bill: Bill)
    suspend fun insertBillList(bills: List<Bill>)
    suspend fun updateBill(bill: Bill): BillSaveResult
    suspend fun replaceByUsername(username: String, bills: List<Bill>)
    suspend fun deleteBill(bill: Bill)
    suspend fun getMaxDate(): LocalDate?
}
