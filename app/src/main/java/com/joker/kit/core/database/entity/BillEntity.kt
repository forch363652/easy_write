package com.joker.kit.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(
    tableName = "bills",
    indices = [
        Index(value = ["username", "cloud_id"]),
        Index(value = ["third_party_id"], unique = true)
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "local_id")
    val localId: Int = 0,
    @ColumnInfo(name = "cloud_id")
    val cloudId: Long = 0,
    @ColumnInfo(name = "third_party_id")
    val thirdPartyId: String? = "",
    val username: String = "",
    val amount: BigDecimal,
    val comment: String,
    val datetime: LocalDateTime,
    val date: LocalDate,
    val category: String,
    @ColumnInfo(name = "transaction_partner")
    val transactionPartner: String = "",
    val name: String = "",
    val type: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: LocalDateTime? = LocalDateTime.now(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: LocalDateTime? = LocalDateTime.now(),
    @ColumnInfo(name = "deleted_at")
    val deletedAt: LocalDateTime? = null,
    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean? = null,
    @ColumnInfo(name = "images_comment")
    val imagesComment: List<String>? = null
)
