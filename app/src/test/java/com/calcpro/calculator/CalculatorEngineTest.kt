package com.calcpro.calculator

import com.calcpro.calculator.model.CalculatorOperation
import com.calcpro.calculator.utils.CalculatorEngine
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for CalculatorEngine — pure logic, no Android dependencies needed.
 * Run with: ./gradlew test
 */
class CalculatorEngineTest {

    // ── Basic operations ───────────────────────────────────────────────────────

    @Test
    fun `addition returns correct result`() {
        val result = CalculatorEngine.calculate(5.0, 3.0, CalculatorOperation.Add)
        assertTrue(result.isSuccess)
        assertEquals(8.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `subtraction returns correct result`() {
        val result = CalculatorEngine.calculate(10.0, 4.0, CalculatorOperation.Subtract)
        assertTrue(result.isSuccess)
        assertEquals(6.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `multiplication returns correct result`() {
        val result = CalculatorEngine.calculate(6.0, 7.0, CalculatorOperation.Multiply)
        assertTrue(result.isSuccess)
        assertEquals(42.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `division returns correct result`() {
        val result = CalculatorEngine.calculate(15.0, 3.0, CalculatorOperation.Divide)
        assertTrue(result.isSuccess)
        assertEquals(5.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `division by zero returns failure`() {
        val result = CalculatorEngine.calculate(10.0, 0.0, CalculatorOperation.Divide)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("zero") == true)
    }

    // ── Advanced operations ────────────────────────────────────────────────────

    @Test
    fun `square of 9 returns 81`() {
        assertEquals(81.0, CalculatorEngine.square(9.0), 0.0001)
    }

    @Test
    fun `square root of 144 returns 12`() {
        val result = CalculatorEngine.squareRoot(144.0)
        assertTrue(result.isSuccess)
        assertEquals(12.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `square root of negative returns failure`() {
        val result = CalculatorEngine.squareRoot(-4.0)
        assertTrue(result.isFailure)
    }

    @Test
    fun `percentage of 200 returns 2`() {
        assertEquals(2.0, CalculatorEngine.percentage(200.0), 0.0001)
    }

    // ── Formatting ─────────────────────────────────────────────────────────────

    @Test
    fun `format whole number strips decimal`() {
        assertEquals("42", CalculatorEngine.formatResult(42.0))
    }

    @Test
    fun `format decimal trims trailing zeros`() {
        val result = CalculatorEngine.formatResult(3.14)
        assertEquals("3.14", result)
    }

    @Test
    fun `format large number uses commas`() {
        val result = CalculatorEngine.formatResult(1000000.0)
        assertTrue(result.contains(","))
    }

    // ── Parsing ───────────────────────────────────────────────────────────────

    @Test
    fun `parse valid number returns double`() {
        assertEquals(42.5, CalculatorEngine.parseNumber("42.5")!!, 0.0001)
    }

    @Test
    fun `parse invalid string returns null`() {
        assertNull(CalculatorEngine.parseNumber("abc"))
    }

    @Test
    fun `parse number with commas works`() {
        assertEquals(1000.0, CalculatorEngine.parseNumber("1,000")!!, 0.0001)
    }

    // ── Edge cases ────────────────────────────────────────────────────────────

    @Test
    fun `negative number addition`() {
        val result = CalculatorEngine.calculate(-5.0, -3.0, CalculatorOperation.Add)
        assertEquals(-8.0, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `decimal multiplication`() {
        val result = CalculatorEngine.calculate(0.1, 0.2, CalculatorOperation.Add)
        assertEquals(0.3, result.getOrNull()!!, 0.0001)
    }

    @Test
    fun `square root of zero`() {
        val result = CalculatorEngine.squareRoot(0.0)
        assertTrue(result.isSuccess)
        assertEquals(0.0, result.getOrNull()!!, 0.0001)
    }
}
