package com.joker.kit.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username", "is_active"])
    ]
)
data class BillUserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val nickname: String,
    val avatar: String,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean
)
