package com.riza.mywallet.ui.util

import java.text.NumberFormat
import java.util.Locale

object AmountExpressionEvaluator {
    private val indoLocale: Locale = Locale.forLanguageTag("id-ID")
    private val operators = setOf('+', '-', '*', '/')

    fun hasOperator(expr: String): Boolean = expr.any { it in operators }

    fun appendDigit(expr: String, digits: String): String {
        if (expr == "0" && digits != "000") return digits
        if (expr == "0" && digits == "000") return "0"
        val currentToken = expr.takeLastWhile { it.isDigit() }
        if (currentToken.length + digits.length > 12) return expr
        if (currentToken.isEmpty() && (digits == "0" || digits == "000")) return "${expr}0"
        return expr + digits
    }

    fun appendOperator(expr: String, op: Char): String {
        if (op !in operators || expr.isEmpty()) return expr
        return if (expr.last() in operators) {
            expr.dropLast(1) + op
        } else {
            expr + op
        }
    }

    fun backspace(expr: String): String = if (expr.isNotEmpty()) expr.dropLast(1) else ""

    fun formatExpressionForDisplay(expr: String): String {
        if (expr.isEmpty()) return "0"
        val nf = NumberFormat.getIntegerInstance(indoLocale)
        val out = StringBuilder()
        var numBuf = StringBuilder()

        fun flushNum() {
            if (numBuf.isNotEmpty()) {
                val parsed = numBuf.toString().toLongOrNull()
                out.append(if (parsed != null) nf.format(parsed) else numBuf.toString())
                numBuf = StringBuilder()
            }
        }

        for (ch in expr) {
            if (ch.isDigit()) {
                numBuf.append(ch)
            } else {
                flushNum()
                val symbol = when (ch) {
                    '*' -> " × "
                    '/' -> " ÷ "
                    '+' -> " + "
                    '-' -> " - "
                    else -> ch.toString()
                }
                out.append(symbol)
            }
        }
        flushNum()
        return out.toString().trim()
    }

    fun evaluate(expr: String): Long? {
        val cleaned = expr.trim().dropLastWhile { it in operators }
        if (cleaned.isEmpty()) return null

        val numbers = mutableListOf<Double>()
        val ops = mutableListOf<Char>()
        var idx = 0
        while (idx < cleaned.length) {
            val start = idx
            while (idx < cleaned.length && cleaned[idx].isDigit()) idx++
            if (start == idx) return null
            numbers.add(cleaned.substring(start, idx).toDouble())
            if (idx < cleaned.length) {
                val op = cleaned[idx]
                if (op !in operators) return null
                ops.add(op)
                idx++
            }
        }

        // First pass: * and /
        var i = 0
        while (i < ops.size) {
            when (ops[i]) {
                '*' -> {
                    numbers[i] = numbers[i] * numbers[i + 1]
                    numbers.removeAt(i + 1)
                    ops.removeAt(i)
                }
                '/' -> {
                    if (numbers[i + 1] == 0.0) return null
                    numbers[i] = numbers[i] / numbers[i + 1]
                    numbers.removeAt(i + 1)
                    ops.removeAt(i)
                }
                else -> i++
            }
        }

        // Second pass: + and -
        var result = numbers[0]
        for (j in ops.indices) {
            result = when (ops[j]) {
                '+' -> result + numbers[j + 1]
                '-' -> result - numbers[j + 1]
                else -> result
            }
        }

        val rounded = Math.round(result)
        return if (rounded > 0L) rounded else null
    }
}
