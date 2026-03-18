package com.joker.kit.core.data.repository

import android.util.Base64
import com.joker.kit.core.network.datasource.image.BillImageNetworkDataSource
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageRecognizeRepository @Inject constructor(
    private val billImageNetworkDataSource: BillImageNetworkDataSource
) {
    suspend fun recognizeBillText(imageFile: File): String {
        val response = billImageNetworkDataSource.billsRecognition(imageFile)
        val text = response.result.orEmptyText()
        if (text.isBlank()) {
            throw IllegalStateException(response.message.ifBlank { "未识别到有效票据信息" })
        }
        return text
    }

    suspend fun cropEnhanceImage(imageFile: File): File {
        val response = billImageNetworkDataSource.cropEnhanceImage(imageFile)
        val rawBase64 = response.result?.image?.trim().orEmpty()
        if (rawBase64.isBlank()) {
            throw IllegalStateException(response.message.ifBlank { "图片增强失败，返回为空" })
        }
        val pureBase64 = rawBase64.substringAfter("base64,", rawBase64)
        val bytes = runCatching { Base64.decode(pureBase64, Base64.DEFAULT) }
            .getOrElse { throw IllegalStateException("图片增强结果无法解码") }
        val parent = imageFile.parentFile ?: throw IllegalStateException("缓存目录不可用")
        val fileName = "enhanced-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))}.jpg"
        val outFile = File(parent, fileName)
        outFile.outputStream().use { it.write(bytes) }
        return outFile
    }

    private fun com.joker.kit.core.model.network.BillCropResult?.orEmptyText(): String {
        return this?.objectList
            .orEmpty()
            .flatMap { it.itemList }
            .mapNotNull { item ->
                val value = item.value.takeIf { it.isNotBlank() }
                    ?: item.description.takeIf { it.isNotBlank() }
                val key = item.key.takeIf { it.isNotBlank() }
                when {
                    value == null -> null
                    key == null -> value
                    else -> "$key:$value"
                }
            }
            .joinToString(separator = "\n")
    }
}
