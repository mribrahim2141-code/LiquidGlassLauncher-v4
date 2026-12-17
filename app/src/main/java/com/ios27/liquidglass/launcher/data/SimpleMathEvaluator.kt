package com.ios27.liquidglass.launcher.data

import java.util.Locale

/**
 * Small, side-effect-free arithmetic evaluator used by launcher search.
 * Intentionally supports one binary operation only; it is not a general expression parser.
 */
object SimpleMathEvaluator {
    private val expression = Regex("^(-?\\d+(?:\\.\\d+)?)([+\\-*/])(-?\\d+(?:\\.\\d+)?)$")

    fun evaluate(input: String): String? {
        val match = expression.matchEntire(input.filterNot(Char::isWhitespace)) ?: return null
        val left = match.groupValues[1].toDoubleOrNull() ?: return null
        val operator = match.groupValues[2]
        val right = match.groupValues[3].toDoubleOrNull() ?: return null
        val result = when (operator) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> if (right != 0.0) left / right else return null
            else -> return null
        }
        if (!result.isFinite()) return null
        return if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", result)
        }
    }
}
