package com.joker.kit.core.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BillUserDao {

    @Query("SELECT * FROM users")
    suspend fun getAll(): List<BillUserEntity>

    @Query("SELECT * FROM users WHERE is_active = 1 LIMIT 1")
    suspend fun getActive(): BillUserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByName(username: String): BillUserEntity?

    @Query("UPDATE users SET is_active = 0 WHERE is_active = 1")
    suspend fun logoutAll(): Int

    @Query("SELECT * FROM users WHERE is_active = 1 LIMIT 1")
    fun getActiveFlow(): Flow<BillUserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg users: BillUserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: BillUserEntity)

    @Delete
    suspend fun delete(user: BillUserEntity)
}
