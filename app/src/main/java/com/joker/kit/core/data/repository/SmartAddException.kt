package com.joker.kit.core.data.repository

sealed class SmartAddException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {
    class TranscriptionFailed(cause: Throwable) :
        SmartAddException("语音识别请求失败", cause)

    data object EmptyTranscription :
        SmartAddException("语音识别结果为空")

    class ChatRequestFailed(cause: Throwable) :
        SmartAddException("智能解析请求失败", cause)

    data object EmptyChatContent :
        SmartAddException("AI 返回内容为空")

    data object JsonNotFound :
        SmartAddException("AI 返回内容中未找到 JSON")

    class JsonParseFailed(cause: Throwable) :
        SmartAddException("AI 返回 JSON 解析失败", cause)
}
