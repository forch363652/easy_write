package com.joker.kit.core.model.network

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class NetworkBill(
    @SerialName("local_id")
    val localId: Int = 0,
    @SerialName("id")
    val id: Long = 0,
    @SerialName("third_party_id")
    val thirdPartyId: String? = "",
    @SerialName("username")
    val username: String = "",
    @SerialName("amount")
    val amount: JsonElement = JsonPrimitive(0),
    @EncodeDefault
    @SerialName("comment")
    val comment: String = "",
    @SerialName("datetime")
    val datetime: Long = 0L,
    @SerialName("date")
    val date: Long = 0L,
    @SerialName("category")
    val category: String = "",
    @SerialName("transaction_partner")
    val transactionPartner: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("type")
    val type: String = "",
    @SerialName("created_at")
    val createdAt: Long? = null,
    @SerialName("updated_at")
    val updatedAt: Long? = null,
    @SerialName("deleted_at")
    val deletedAt: Long? = null,
    @EncodeDefault
    @SerialName("images_comment")
    val imagesComment: List<String> = emptyList()
)
