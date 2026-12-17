package com.ios27.liquidglass.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SimpleMathEvaluatorTest {
    @Test fun addsIntegers() = assertEquals("5", SimpleMathEvaluator.evaluate("2+3"))

    @Test fun supportsWhitespaceAndDecimals() =
        assertEquals("3.75", SimpleMathEvaluator.evaluate(" 1.5 + 2.25 "))

    @Test fun supportsSubtractionAndNegativeNumbers() =
        assertEquals("-5", SimpleMathEvaluator.evaluate("-2-3"))

    @Test fun supportsMultiplication() =
        assertEquals("12", SimpleMathEvaluator.evaluate("3*4"))

    @Test fun supportsDivision() =
        assertEquals("2.50", SimpleMathEvaluator.evaluate("5/2"))

    @Test fun rejectsDivisionByZero() =
        assertNull(SimpleMathEvaluator.evaluate("5/0"))

    @Test fun rejectsUnsupportedExpressions() {
        assertNull(SimpleMathEvaluator.evaluate("1+2+3"))
        assertNull(SimpleMathEvaluator.evaluate("open settings"))
        assertNull(SimpleMathEvaluator.evaluate(""))
    }
}
