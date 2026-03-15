package com.joker.kit.core.model.entity

/**
 * 账单模块本地用户模型
 */
data class BillUser(
    val id: Int = 0,
    val username: String,
    val nickname: String,
    val avatar: String,
    val isActive: Boolean
)
