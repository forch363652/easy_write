package com.joker.kit.core.model.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillImageRecognitionResponse(
    @SerialName("code")
    val code: Int = -1,
    @SerialName("message")
    val message: String = "",
    @SerialName("result")
    val result: BillCropResult? = null
)

@Serializable
data class BillCropResult(
    @SerialName("object_list")
    val objectList: List<BillCropObject> = emptyList()
)

@Serializable
data class BillCropObject(
    @SerialName("item_list")
    val itemList: List<BillCropItem> = emptyList()
)

@Serializable
data class BillCropItem(
    @SerialName("key")
    val key: String = "",
    @SerialName("value")
    val value: String = "",
    @SerialName("description")
    val description: String = ""
)

@Serializable
data class ImageEnhanceResponse(
    @SerialName("code")
    val code: Int = -1,
    @SerialName("message")
    val message: String = "",
    @SerialName("result")
    val result: ImageEnhanceResult? = null
)

@Serializable
data class ImageEnhanceResult(
    @SerialName("image")
    val image: String = ""
)
