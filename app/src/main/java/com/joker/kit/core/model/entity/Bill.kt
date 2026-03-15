package com.joker.kit.core.model.entity

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 账单领域模型
 */
data class Bill(
    val localId: Int = 0,
    val cloudId: Long = 0,
    val thirdPartyId: String? = "",
    val username: String = "",
    val amount: BigDecimal = BigDecimal.ZERO,
    val comment: String = "",
    val datetime: LocalDateTime = LocalDateTime.now(),
    val date: LocalDate = LocalDate.now(),
    val category: String = "",
    val transactionPartner: String = "",
    val name: String = "",
    val type: String = "",
    val createdAt: LocalDateTime? = LocalDateTime.now(),
    val updatedAt: LocalDateTime? = LocalDateTime.now(),
    val deletedAt: LocalDateTime? = null,
    val isSynced: Boolean? = null,
    val imagesComment: List<String>? = null
) {
    companion object {
        const val TYPE_IN = "in"
        const val TYPE_OUT = "out"
    }
}
