package com.joker.kit.core.network.datasource.ai

import com.joker.kit.core.model.network.OpenAiChatRequest
import com.joker.kit.core.model.network.OpenAiChatResponse
import com.joker.kit.core.model.network.OpenAiTranscriptionResponse
import java.io.File

interface OpenAiNetworkDataSource {
    suspend fun chat(request: OpenAiChatRequest): OpenAiChatResponse
    suspend fun transcriptions(audioFile: File): OpenAiTranscriptionResponse
}
