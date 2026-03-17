package com.joker.kit.core.network.service

import com.joker.kit.core.model.network.OpenAiChatRequest
import com.joker.kit.core.model.network.OpenAiChatResponse
import com.joker.kit.core.model.network.OpenAiTranscriptionResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface OpenAiService {
    @POST("v1/chat/completions")
    suspend fun chat(@Body request: OpenAiChatRequest): OpenAiChatResponse

    @Multipart
    @POST("v1/audio/transcriptions")
    suspend fun transcriptions(
        @Part("model") model: RequestBody,
        @Part("response_format") responseFormat: RequestBody,
        @Part file: MultipartBody.Part
    ): OpenAiTranscriptionResponse
}
