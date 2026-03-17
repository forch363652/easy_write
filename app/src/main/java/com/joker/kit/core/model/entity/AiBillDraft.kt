package com.joker.kit.core.model.entity

import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * AI 解析后的账单草稿（领域模型）
 */
data class AiBillDraft(
    val amount: BigDecimal,
    val comment: String,
    val datetime: LocalDateTime,
    val category: String,
    val transactionPartner: String,
    val name: String,
    val type: String
)
