package com.joker.kit.core.database.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

@Dao
interface BillDao {

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    suspend fun getAll(): List<BillEntity>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.is_synced = 0 ORDER BY bills.datetime DESC"
    )
    suspend fun getPendingSyncBills(): List<BillEntity>

    @Query(
        "SELECT bills.local_id FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    fun getAllId(): Flow<List<Int>>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    fun getAllFlow(): Flow<List<BillEntity>>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND (:onlyUnsynced = 0 OR bills.is_synced = 0) " +
            "AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC"
    )
    fun getAllPaging(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null,
        onlyUnsynced: Boolean = false
    ): PagingSource<Int, BillEntity>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC LIMIT :limit"
    )
    suspend fun getRecent(limit: Int): List<BillEntity>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC LIMIT :limit"
    )
    fun getRecentFlow(limit: Int): Flow<List<BillEntity>>

    @Query("DELETE FROM bills WHERE username = :username AND (is_synced = 1 OR is_synced IS NULL)")
    suspend fun deleteOld(username: String): Int

    @Query(
        "SELECT DISTINCT bills.date FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    fun getAllDate(): PagingSource<Int, LocalDate>

    @Query(
        "SELECT DISTINCT bills.category FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    suspend fun getAllCategories(type: String? = null): List<String>

    @Query(
        "SELECT DISTINCT bills.date FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC LIMIT :limit"
    )
    fun getAllDateFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        limit: Int = 20
    ): Flow<List<LocalDate>>

    @Query(
        "SELECT DISTINCT bills.category FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND type = :type AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    suspend fun getAllCategory(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: String
    ): List<String>

    @Query(
        "SELECT SUM(bills.amount) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND type = :type AND bills.deleted_at IS NULL"
    )
    fun getTotalAmountFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): Flow<BigDecimal?>

    @Query(
        "SELECT Count(bills.local_id) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND bills.deleted_at IS NULL"
    )
    fun countBillFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null
    ): Flow<Int>

    @Query(
        "SELECT SUM(bills.amount) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date < :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND type = :type AND bills.deleted_at IS NULL"
    )
    suspend fun getTotalAmount(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): BigDecimal?

    @Query(
        "SELECT MAX(bills.date) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL ORDER BY bills.date DESC LIMIT 1"
    )
    suspend fun getMaxDate(): LocalDate?

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE bills.date = :date AND users.is_active = 1 " +
            "AND bills.deleted_at IS NULL ORDER BY bills.date DESC"
    )
    fun getAllByDate(date: LocalDate): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bills: List<BillEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bill: BillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAndReturnId(bill: BillEntity): Long

    @Delete
    suspend fun delete(bill: BillEntity): Int

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(bill: BillEntity): Int
}
