package com.joker.kit.core.network.datasource.image

import com.joker.kit.core.model.network.BillImageRecognitionResponse
import com.joker.kit.core.model.network.ImageEnhanceResponse
import com.joker.kit.core.network.service.BillImageService
import java.io.File
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody

class BillImageNetworkDataSourceImpl @Inject constructor(
    private val billImageService: BillImageService
) : BillImageNetworkDataSource {

    private val octetStream = "application/octet-stream".toMediaType()

    override suspend fun billsRecognition(imageFile: File): BillImageRecognitionResponse {
        return billImageService.billsRecognition(imageFile.asRequestBody(octetStream))
    }

    override suspend fun cropEnhanceImage(imageFile: File): ImageEnhanceResponse {
        return billImageService.cropEnhanceImage(body = imageFile.asRequestBody(octetStream))
    }
}
