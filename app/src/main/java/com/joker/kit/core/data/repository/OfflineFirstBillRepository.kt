package com.joker.kit.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.joker.kit.core.database.datasource.bill.BillLocalDataSource
import com.joker.kit.core.database.mapper.toEntity
import com.joker.kit.core.database.mapper.toModel
import com.joker.kit.core.model.entity.Bill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstBillRepository @Inject constructor(
    private val billLocalDataSource: BillLocalDataSource
) : BillRepository {

    override fun getPagingData(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String?
    ): Flow<PagingData<Bill>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 40,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                billLocalDataSource.getAllPaging(startDate, endDate, category, type)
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
        billLocalDataSource.insertBill(bill.toEntity())
    }

    override suspend fun updateBill(bill: Bill): Int = billLocalDataSource.update(bill.toEntity())

    override suspend fun replaceByUsername(username: String, bills: List<Bill>) {
        billLocalDataSource.replaceByUsername(
            username = username,
            bills = bills.map { it.toEntity() }
        )
    }

    override suspend fun deleteBill(bill: Bill) {
        billLocalDataSource.delete(bill.toEntity())
    }

    override suspend fun getMaxDate(): LocalDate? = billLocalDataSource.getMaxDate()
}
