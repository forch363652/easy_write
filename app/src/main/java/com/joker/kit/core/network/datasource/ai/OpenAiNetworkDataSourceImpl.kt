package com.joker.kit.core.network.datasource.ai

import com.joker.kit.core.model.network.OpenAiChatRequest
import com.joker.kit.core.model.network.OpenAiChatResponse
import com.joker.kit.core.model.network.OpenAiTranscriptionResponse
import com.joker.kit.core.network.service.OpenAiService
import java.io.File
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class OpenAiNetworkDataSourceImpl @Inject constructor(
    private val openAiService: OpenAiService
) : OpenAiNetworkDataSource {
    override suspend fun chat(request: OpenAiChatRequest): OpenAiChatResponse {
        return openAiService.chat(request)
    }

    override suspend fun transcriptions(audioFile: File): OpenAiTranscriptionResponse {
        val mediaType = "audio/mpeg".toMediaType()
        val fileBody = audioFile.asRequestBody(mediaType)
        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = audioFile.name,
            body = fileBody
        )
        return openAiService.transcriptions(
            model = "whisper-1".toRequestBody("text/plain".toMediaType()),
            responseFormat = "json".toRequestBody("text/plain".toMediaType()),
            file = filePart
        )
    }
}
