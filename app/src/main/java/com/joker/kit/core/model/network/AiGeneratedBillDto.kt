package com.joker.kit.core.model.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 大模型输出的账单 JSON DTO
 */
@Serializable
data class AiGeneratedBillDto(
    @SerialName("amount")
    val amount: String = "",
    @SerialName("comment")
    val comment: String = "",
    @SerialName("datetime")
    val datetime: String = "",
    @SerialName("category")
    val category: String = "",
    @SerialName("transaction_partner")
    val transactionPartner: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("type")
    val type: String = ""
)
