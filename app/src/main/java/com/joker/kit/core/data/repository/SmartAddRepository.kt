package com.joker.kit.core.data.repository

import com.joker.kit.core.model.entity.AiBillDraft
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.network.AiGeneratedBillDto
import com.joker.kit.core.model.network.OpenAiChatMessage
import com.joker.kit.core.model.network.OpenAiChatRequest
import com.joker.kit.core.network.datasource.ai.OpenAiNetworkDataSource
import com.joker.kit.core.util.text.extractJsonFromText
import java.io.File
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Singleton
class SmartAddRepository @Inject constructor(
    private val openAiNetworkDataSource: OpenAiNetworkDataSource,
    private val json: Json
) {
    suspend fun transcribeAudio(audioFile: File): String {
        val text = runCatching {
            openAiNetworkDataSource.transcriptions(audioFile).text.trim()
        }.getOrElse { throwable ->
            throw SmartAddException.TranscriptionFailed(throwable)
        }
        if (text.isBlank()) {
            throw SmartAddException.EmptyTranscription
        }
        return text
    }

    suspend fun parseBillFromText(
        text: String,
        outCategories: List<String>,
        inCategories: List<String>,
        now: LocalDateTime
    ): AiBillDraft {
        val prompt = buildPrompt(
            text = text,
            outCategories = outCategories,
            inCategories = inCategories,
            now = now
        )
        val response = runCatching {
            openAiNetworkDataSource.chat(
                OpenAiChatRequest(
                    messages = listOf(
                        OpenAiChatMessage(
                            role = "user",
                            content = prompt
                        )
                    )
                )
            )
        }.getOrElse { throwable ->
            throw SmartAddException.ChatRequestFailed(throwable)
        }
        val rawContent = response.choices.firstOrNull()?.message?.content.orEmpty()
        if (rawContent.isBlank()) {
            throw SmartAddException.EmptyChatContent
        }
        val jsonText = extractJsonFromText(rawContent)
            ?: throw SmartAddException.JsonNotFound
        val dto = runCatching {
            json.decodeFromString<AiGeneratedBillDto>(jsonText)
        }.getOrElse { throwable ->
            throw SmartAddException.JsonParseFailed(throwable)
        }
        return dto.toDomain(now)
    }

    private fun buildPrompt(
        text: String,
        outCategories: List<String>,
        inCategories: List<String>,
        now: LocalDateTime
    ): String {
        val nowText = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        return """
            你是记账助手。请把这段话解析成 JSON："$text"
            当前时间：$nowText
            支出类别候选：${outCategories.joinToString(",")}
            收入类别候选：${inCategories.joinToString(",")}
            只输出 JSON，不要输出其它文字。字段如下：
            {
              "amount": "1000",
              "comment": "备注",
              "datetime": "yyyy-MM-dd HH:mm:ss",
              "category": "类别",
              "transaction_partner": "对方",
              "name": "名称",
              "type": "out"
            }
            规则：
            1) type 只能是 "in" 或 "out"；
            2) amount 必须是正数字符串；
            3) 不确定就尽量填空字符串，datetime 缺失则用当前时间；
            4) category 优先从候选类别中选择。
        """.trimIndent()
    }

    private fun AiGeneratedBillDto.toDomain(now: LocalDateTime): AiBillDraft {
        val normalizedType = normalizeType(type)
        val parsedAmount = amount.toBigDecimalOrNull()?.takeIf { it >= BigDecimal.ZERO } ?: BigDecimal.ZERO
        val parsedDateTime = parseDateTimeOrNow(datetime, now)
        return AiBillDraft(
            amount = parsedAmount,
            comment = comment.trim(),
            datetime = parsedDateTime,
            category = category.trim(),
            transactionPartner = transactionPartner.trim(),
            name = name.trim(),
            type = normalizedType
        )
    }

    private fun normalizeType(rawType: String): String {
        val value = rawType.trim().lowercase()
        return when (value) {
            Bill.TYPE_IN, "income", "收入" -> Bill.TYPE_IN
            else -> Bill.TYPE_OUT
        }
    }

    private fun parseDateTimeOrNow(raw: String, now: LocalDateTime): LocalDateTime {
        val value = raw.trim()
        if (value.isBlank()) return now
        val formatters = listOf(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        )
        return formatters.firstNotNullOfOrNull { formatter ->
            runCatching { LocalDateTime.parse(value, formatter) }.getOrNull()
        } ?: now
    }
}
