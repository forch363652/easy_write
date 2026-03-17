package com.joker.kit.core.util.text

private val jsonObjectPattern = """\{.*\}""".toRegex(RegexOption.DOT_MATCHES_ALL)

fun extractJsonFromText(text: String): String? {
    return jsonObjectPattern.find(text)?.value
}
