package com.joker.kit.core.network.datasource.image

import com.joker.kit.core.model.network.BillImageRecognitionResponse
import com.joker.kit.core.model.network.ImageEnhanceResponse
import java.io.File

interface BillImageNetworkDataSource {
    suspend fun billsRecognition(imageFile: File): BillImageRecognitionResponse
    suspend fun cropEnhanceImage(imageFile: File): ImageEnhanceResponse
}
