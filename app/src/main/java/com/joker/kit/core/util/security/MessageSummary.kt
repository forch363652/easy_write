package com.joker.kit.core.util.security

import java.security.MessageDigest

/**
 * 字符串摘要工具
 */
fun messageSummary(input: String, algorithm: String = "SHA-256"): String {
    val digest = MessageDigest.getInstance(algorithm).digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
}
