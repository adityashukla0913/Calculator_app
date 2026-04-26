package com.calcpro.calculator.utils

import com.calcpro.calculator.model.CalculatorOperation
import kotlin.math.sqrt

/**
 * Pure calculation engine - no Android dependencies, fully testable.
 * All functions are stateless and return a Result<Double> for safe error handling.
 */
object CalculatorEngine {

    private const val MAX_DISPLAY_DIGITS = 12
    private const val EPSILON = 1e-10  // Used for floating-point comparison

    /**
     * Perform a binary operation between two numbers.
     * Returns Result.failure on division by zero or other errors.
     */
    fun calculate(
        operand1: Double,
        operand2: Double,
        operation: CalculatorOperation
    ): Result<Double> = runCatching {
        when (operation) {
            is CalculatorOperation.Add      -> operand1 + operand2
            is CalculatorOperation.Subtract -> operand1 - operand2
            is CalculatorOperation.Multiply -> operand1 * operand2
            is CalculatorOperation.Divide   -> {
                if (Math.abs(operand2) < EPSILON) {
                    throw ArithmeticException("Division by zero")
                }
                operand1 / operand2
            }
            is CalculatorOperation.Percent  -> operand1 * (operand2 / 100.0)
        }
    }

    /**
     * Calculate percentage of a single number (e.g., 50% = 0.5)
     */
    fun percentage(value: Double): Double = value / 100.0

    /**
     * Square a number
     */
    fun square(value: Double): Double = value * value

    /**
     * Square root - returns failure for negative numbers
     */
    fun squareRoot(value: Double): Result<Double> = runCatching {
        if (value < 0) throw ArithmeticException("Square root of negative number")
        sqrt(value)
    }

    /**
     * Format a Double result for display.
     * - Strips unnecessary trailing zeros (1.0 → "1")
     * - Trims to MAX_DISPLAY_DIGITS digits
     * - Falls back to scientific notation if too large/small
     */
    fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"

        // Check if it's a whole number
        if (value == Math.floor(value) && Math.abs(value) < 1e12) {
            val longVal = value.toLong()
            return formatWithCommas(longVal.toString())
        }

        // Format with up to 10 decimal places, strip trailing zeros
        var formatted = "%.10f".format(value).trimEnd('0').trimEnd('.')

        // If still too long, use fewer decimal places
        if (formatted.length > MAX_DISPLAY_DIGITS) {
            formatted = "%.6f".format(value).trimEnd('0').trimEnd('.')
        }

        // If STILL too long, use scientific notation
        if (formatted.replace("-", "").replace(".", "").length > MAX_DISPLAY_DIGITS) {
            formatted = "%.4e".format(value)
        }

        return formatted
    }

    /**
     * Format integer string with thousands separators for display.
     * e.g., "1000000" → "1,000,000"
     */
    fun formatWithCommas(number: String): String {
        val isNegative = number.startsWith("-")
        val digits = if (isNegative) number.substring(1) else number
        val parts = digits.split(".")
        val intPart = parts[0].reversed().chunked(3).joinToString(",").reversed()
        return buildString {
            if (isNegative) append("-")
            append(intPart)
            if (parts.size > 1) {
                append(".")
                append(parts[1])
            }
        }
    }

    /**
     * Safely parse a string to Double.
     * Returns null if unparseable.
     */
    fun parseNumber(input: String): Double? {
        return input.replace(",", "").toDoubleOrNull()
    }

    /**
     * Check if a display string represents a valid number
     */
    fun isValidNumber(input: String): Boolean {
        return parseNumber(input) != null
    }
}
