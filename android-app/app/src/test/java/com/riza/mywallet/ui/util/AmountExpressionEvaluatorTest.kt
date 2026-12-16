package com.riza.mywallet.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AmountExpressionEvaluatorTest {

    @Test
    fun `evaluates plain integer and arithmetic precedence`() {
        assertEquals(15_000L, AmountExpressionEvaluator.evaluate("15000"))
        assertEquals(18_500L, AmountExpressionEvaluator.evaluate("15000+3500"))
        assertEquals(20_000L, AmountExpressionEvaluator.evaluate("10000+2*5000"))
        assertEquals(25_000L, AmountExpressionEvaluator.evaluate("100000/4"))
    }

    @Test
    fun `handles trailing operator and rejects zero or division by zero`() {
        assertEquals(15_000L, AmountExpressionEvaluator.evaluate("15000+"))
        assertNull(AmountExpressionEvaluator.evaluate("10000/0"))
        assertNull(AmountExpressionEvaluator.evaluate("5000-5000"))
        assertNull(AmountExpressionEvaluator.evaluate(""))
    }

    @Test
    fun `appendOperator replaces consecutive operator cleanly`() {
        val afterPlus = AmountExpressionEvaluator.appendOperator("15000", '+')
        val replaced = AmountExpressionEvaluator.appendOperator(afterPlus, '*')
        assertEquals("15000*", replaced)
    }

    @Test
    fun `appendDigit handles 000 shortcut cleanly`() {
        val step1 = AmountExpressionEvaluator.appendDigit("", "15")
        val step2 = AmountExpressionEvaluator.appendDigit(step1, "000")
        assertEquals("15000", step2)
    }
}
