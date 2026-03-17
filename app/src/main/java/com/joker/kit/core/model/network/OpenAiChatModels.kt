package com.joker.kit.core.model.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenAiChatRequest(
    @SerialName("messages")
    val messages: List<OpenAiChatMessage>,
    @SerialName("model")
    val model: String = "gpt-4o-mini",
    @SerialName("stream")
    val stream: Boolean = false
)

@Serializable
data class OpenAiChatMessage(
    @SerialName("role")
    val role: String,
    @SerialName("content")
    val content: String
)

@Serializable
data class OpenAiChatResponse(
    @SerialName("choices")
    val choices: List<OpenAiChatChoice> = emptyList()
)

@Serializable
data class OpenAiChatChoice(
    @SerialName("message")
    val message: OpenAiChatMessage = OpenAiChatMessage(role = "assistant", content = "")
)
