package com.example.utils

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/**
 * Safe recursive-descent math expression evaluator (no eval()).
 * Supports +, -, ×, ÷, parentheses (), and phone-style percent:
 *  - "200 + 10%" => 200 + (200 * 0.10) = 220
 *  - "200 - 10%" => 200 - (200 * 0.10) = 180
 *  - "50%"       => 0.5
 *  - "200 * 10%" => 200 * 0.10 = 20
 */
object SafeMathParser {

    fun evaluate(rawInput: String): Double? {
        val normalized = rawInput
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace(" ", "")
        if (normalized.isEmpty()) return null
        return runCatching {
            val parser = Parser(normalized)
            val result = parser.parseExpression()
            if (parser.pos != normalized.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                result
            }
        }.getOrNull()
    }

    fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return ""
        val clean = if (abs(value) < 1e-12) 0.0 else value
        val bd = BigDecimal.valueOf(clean).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
        return bd.toPlainString()
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> {
                        pos++
                        val term = parseTermMaybePercent(left)
                        left += term
                    }
                    '-' -> {
                        pos++
                        val term = parseTermMaybePercent(left)
                        left -= term
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseTermMaybePercent(baseLeft: Double): Double {
            val start = pos
            val valWithoutPct = parseTermDirect()
            // Check if the term ended with a trailing '%' immediately (handled inside parseFactor)
            // Wait: if parseFactor converted N% into N/100.0, how do we distinguish "10%" for phone-style "+ 10%"?
            // Let's inspect if the slice [start..pos) is a simple number ending in '%'
            val slice = s.substring(start, pos)
            if (slice.endsWith("%") && !slice.dropLast(1).any { it in setOf('*', '/', '(', ')') }) {
                val pct = slice.dropLast(1).toDoubleOrNull()
                if (pct != null) {
                    return baseLeft * (pct / 100.0)
                }
            }
            return valWithoutPct
        }

        private fun parseTerm(): Double = parseTermDirect()

        private fun parseTermDirect(): Double {
            var left = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> {
                        pos++
                        left *= parseFactor()
                    }
                    '/' -> {
                        pos++
                        val right = parseFactor()
                        if (abs(right) < 1e-15) throw ArithmeticException("Division by zero")
                        left /= right
                    }
                    else -> break
                }
            }
            return left
        }

        private fun parseFactor(): Double {
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end")
            val sign = when (s[pos]) {
                '+' -> { pos++; 1.0 }
                '-' -> { pos++; -1.0 }
                else -> 1.0
            }
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end")

            var value = if (s[pos] == '(') {
                pos++
                val inner = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Unmatched '('")
                pos++
                inner
            } else {
                val start = pos
                var dotSeen = false
                while (pos < s.length && (s[pos].isDigit() || (s[pos] == '.' && !dotSeen))) {
                    if (s[pos] == '.') dotSeen = true
                    pos++
                }
                if (pos == start) throw IllegalArgumentException("Expected number at $pos")
                s.substring(start, pos).toDouble()
            }

            if (pos < s.length && s[pos] == '%') {
                pos++
                value /= 100.0
            }
            return sign * value
        }
    }
}
