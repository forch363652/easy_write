package com.joker.kit.feature.manualadd.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * 金额弹窗表达式计算器。
 * 支持 + - * / 与小数，不支持括号。
 */
internal object ExpressionEvaluator {
    fun evaluateOrNull(expression: String): BigDecimal? {
        val tokens = tokenize(expression) ?: return null
        if (tokens.isEmpty()) return null
        val values = ArrayDeque<BigDecimal>()
        val ops = ArrayDeque<Char>()

        fun applyTopOp(): Boolean {
            val op = ops.removeLastOrNull() ?: return false
            val right = values.removeLastOrNull() ?: return false
            val left = values.removeLastOrNull() ?: return false
            val result = when (op) {
                '+' -> left.add(right)
                '-' -> left.subtract(right)
                '*' -> left.multiply(right)
                '/' -> {
                    if (right.compareTo(BigDecimal.ZERO) == 0) return false
                    left.divide(right, 2, RoundingMode.HALF_UP)
                }
                else -> return false
            }
            values.addLast(result)
            return true
        }

        tokens.forEach { token ->
            if (token.length == 1 && token[0] in "+-*/") {
                val op = token[0]
                while (ops.isNotEmpty() && precedence(ops.last()) >= precedence(op)) {
                    if (!applyTopOp()) return null
                }
                ops.addLast(op)
            } else {
                values.addLast(token.toBigDecimalOrNull() ?: return null)
            }
        }

        while (ops.isNotEmpty()) {
            if (!applyTopOp()) return null
        }
        return values.singleOrNull()
    }

    private fun precedence(op: Char): Int {
        return when (op) {
            '*', '/' -> 2
            '+', '-' -> 1
            else -> 0
        }
    }

    private fun tokenize(expression: String): List<String>? {
        val src = expression.replace(" ", "")
        if (src.isBlank()) return emptyList()
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var dotUsed = false

        fun flushNumber() {
            if (current.isNotEmpty()) {
                result.add(current.toString())
                current.clear()
                dotUsed = false
            }
        }

        src.forEachIndexed { index, c ->
            when {
                c.isDigit() -> current.append(c)
                c == '.' -> {
                    if (dotUsed) return null
                    if (current.isEmpty()) current.append('0')
                    current.append('.')
                    dotUsed = true
                }
                c in "+-*/" -> {
                    if (index == 0 || index == src.lastIndex) return null
                    flushNumber()
                    val prev = result.lastOrNull()
                    if (prev != null && prev.length == 1 && prev[0] in "+-*/") return null
                    result.add(c.toString())
                }
                else -> return null
            }
        }
        flushNumber()
        if (result.lastOrNull()?.let { it.length == 1 && it[0] in "+-*/" } == true) return null
        return result
    }
}
