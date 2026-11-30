package calc.core;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * 数值格式化边界测试。
 *
 * @author 徐星宇
 * @version 1.0
 */
public class NumberFormatterTest {

    @Test
    public void removesTrailingZeros() {
        assertEquals("1.23", NumberFormatter.format(new BigDecimal("1.2300")));
    }

    @Test
    public void roundsHalfUpAtSixteenDigits() {
        assertEquals("0.6666666666666667",
                NumberFormatter.format(new BigDecimal("0.66666666666666665")));
    }

    @Test
    public void formatsZeroAsSingleZero() {
        assertEquals("0", NumberFormatter.format(new BigDecimal("0.000")));
    }

    @Test
    public void formatsNegativeZeroAsZero() {
        assertEquals("0", NumberFormatter.format(new BigDecimal("-0.000")));
    }

    @Test
    public void formatsSixteenDigitInteger() {
        assertEquals("9999999999999999",
                NumberFormatter.format(new BigDecimal("9999999999999999")));
    }

    @Test
    public void rejectsSeventeenDigitInteger() {
        ArithmeticException exception = assertThrows(ArithmeticException.class,
                () -> NumberFormatter.format(new BigDecimal("10000000000000000")));
        assertEquals("溢出", exception.getMessage());
    }

    @Test
    public void formatsSmallDecimalWithoutScientificNotation() {
        assertEquals("0.0000000000000001",
                NumberFormatter.format(new BigDecimal("1E-16")));
    }

    @Test
    public void formatsOneThirdWithSixteenDigits() {
        BigDecimal value = BigDecimal.ONE.divide(new BigDecimal("3"),
                NumberFormatter.CONTEXT);
        assertEquals("0.3333333333333333", NumberFormatter.format(value));
    }

    @Test
    public void parsesTrailingDotInput() {
        assertEquals(new BigDecimal("1"), NumberFormatter.parse("1."));
    }

    @Test
    public void countsDigitsIgnoringSignAndDot() {
        assertEquals(3, NumberFormatter.countDigits("-0.25"));
    }

    @Test
    public void convertsScientificBigDecimalToPlainText() {
        assertEquals("10000000000",
                NumberFormatter.format(new BigDecimal("1E+10")));
    }

    @Test
    public void detectsIntegerLimit() {
        assertFalse(NumberFormatter.exceedsIntegerLimit(
                new BigDecimal("9999999999999999")));
        assertTrue(NumberFormatter.exceedsIntegerLimit(
                new BigDecimal("10000000000000000")));
    }
}
