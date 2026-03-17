package com.joker.kit.core.model.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiTranscriptionResponse(
    @SerialName("text")
    val text: String = ""
)
