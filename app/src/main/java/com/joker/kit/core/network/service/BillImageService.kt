package com.joker.kit.core.network.service

import com.joker.kit.core.model.network.BillImageRecognitionResponse
import com.joker.kit.core.model.network.ImageEnhanceResponse
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface BillImageService {
    @POST("/robot/v1.0/api/bills_crop")
    suspend fun billsRecognition(
        @Body body: RequestBody
    ): BillImageRecognitionResponse

    @POST("/ai/service/v1/crop_enhance_image")
    suspend fun cropEnhanceImage(
        @Query("enhance_mode") enhanceMode: Int = 2,
        @Query("correct_direction") correctDirection: Int = 1,
        @Body body: RequestBody
    ): ImageEnhanceResponse
}
