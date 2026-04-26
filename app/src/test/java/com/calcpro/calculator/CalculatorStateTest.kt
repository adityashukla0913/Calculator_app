package com.calcpro.calculator

import com.calcpro.calculator.model.CalculatorAction
import com.calcpro.calculator.model.CalculatorOperation
import com.calcpro.calculator.utils.CalculatorEngine
import org.junit.Assert.*
import org.junit.Test

/**
 * Additional tests focusing on the CalculatorEngine's state transitions —
 * mirrors what the ViewModel does internally.
 *
 * Full ViewModel tests require Robolectric or an instrumented test environment
 * due to AndroidViewModel needing an Application context.
 * Those live in androidTest/. These are pure JVM tests.
 */
class CalculatorStateTest {

    // ── Chain calculations ─────────────────────────────────────────────────────

    @Test
    fun `chained addition produces correct result`() {
        // Simulates: 5 + 3 + 2 = 10
        var acc = 5.0
        acc = CalculatorEngine.calculate(acc, 3.0, CalculatorOperation.Add).getOrThrow()
        acc = CalculatorEngine.calculate(acc, 2.0, CalculatorOperation.Add).getOrThrow()
        assertEquals(10.0, acc, 0.0001)
    }

    @Test
    fun `mixed operations follow correct precedence via sequential entry`() {
        // Calculator evaluates left-to-right (not BODMAS) like physical calculators
        // 2 + 3 × 4 entered sequentially = (2+3)×4 = 20
        var acc = 2.0
        acc = CalculatorEngine.calculate(acc, 3.0, CalculatorOperation.Add).getOrThrow()
        acc = CalculatorEngine.calculate(acc, 4.0, CalculatorOperation.Multiply).getOrThrow()
        assertEquals(20.0, acc, 0.0001)
    }

    // ── Format edge cases ──────────────────────────────────────────────────────

    @Test
    fun `very small decimal formatted correctly`() {
        val result = CalculatorEngine.formatResult(0.001)
        assertEquals("0.001", result)
    }

    @Test
    fun `negative zero displays as zero`() {
        val result = CalculatorEngine.formatResult(-0.0)
        assertEquals("0", result)
    }

    @Test
    fun `large integer formatted with commas`() {
        val result = CalculatorEngine.formatResult(1234567.0)
        assertTrue("Expected commas in $result", result.contains(","))
        assertEquals("1,234,567", result)
    }

    // ── Percent operation ──────────────────────────────────────────────────────

    @Test
    fun `percent of value calculates correctly`() {
        // 200 % 15 means 15% of 200 = 30
        val result = CalculatorEngine.calculate(200.0, 15.0, CalculatorOperation.Percent)
        assertEquals(30.0, result.getOrThrow(), 0.0001)
    }

    // ── Square and square root ─────────────────────────────────────────────────

    @Test
    fun `square of 0 is 0`() {
        assertEquals(0.0, CalculatorEngine.square(0.0), 0.0001)
    }

    @Test
    fun `square of negative number is positive`() {
        assertEquals(25.0, CalculatorEngine.square(-5.0), 0.0001)
    }

    @Test
    fun `sqrt of 2 is approximately 1_414`() {
        val result = CalculatorEngine.squareRoot(2.0).getOrThrow()
        assertEquals(1.4142, result, 0.0001)
    }

    // ── Parse edge cases ───────────────────────────────────────────────────────

    @Test
    fun `empty string returns null`() {
        assertNull(CalculatorEngine.parseNumber(""))
    }

    @Test
    fun `negative number string parses correctly`() {
        assertEquals(-42.0, CalculatorEngine.parseNumber("-42")!!, 0.0001)
    }

    @Test
    fun `isValidNumber returns false for letters`() {
        assertFalse(CalculatorEngine.isValidNumber("hello"))
    }

    @Test
    fun `isValidNumber returns true for decimals`() {
        assertTrue(CalculatorEngine.isValidNumber("3.14"))
    }
}
