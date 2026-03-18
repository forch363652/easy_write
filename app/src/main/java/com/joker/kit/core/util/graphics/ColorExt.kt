package com.joker.kit.core.util.graphics

import androidx.compose.ui.graphics.Color

private fun Color.toArgbInt(): Int {
    val a = (alpha * 255).toInt().coerceIn(0, 255)
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}

/**
 * 将 Compose Color 转为 ARGB 十六进制字符串（含透明度），用于图表等原生 View 配置。
 */
fun Color.toArgbHex(): String = "#%08X".format(toArgbInt().toLong().and(0xFFFFFFFFL))

/**
 * 将 Compose Color 转为 RGB 十六进制字符串（不含透明度），用于图表等配置。
 */
fun Color.toRgbHex(): String = "#%06X".format(toArgbInt().and(0xFFFFFF))
