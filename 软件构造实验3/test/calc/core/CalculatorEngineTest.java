package calc.core;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 计算引擎的按键序列与状态机测试。
 *
 * <p>期望值均由人工按 Windows 标准模式规则计算后写成常量，不调用引擎
 * 自身推算，避免“用实现验证实现”。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class CalculatorEngineTest {

    private CalculatorEngine engine;

    @Before
    public void setUp() {
        engine = new CalculatorEngine();
    }

    @Test
    public void initialDisplayIsZero() {
        assertEquals("0", engine.getDisplayText());
        assertEquals("", engine.getExpressionText());
        assertFalse(engine.isError());
    }

    @Test
    public void addsTwoIntegers() {
        type("1234");
        engine.setOperator(Operator.ADD);
        type("5678");
        engine.equals();
        assertEquals("6912", engine.getDisplayText());
    }

    @Test
    public void subtractsToNegativeResult() {
        type("3");
        engine.setOperator(Operator.SUBTRACT);
        type("5");
        engine.equals();
        assertEquals("-2", engine.getDisplayText());
    }

    @Test
    public void multipliesDecimals() {
        type("12.5");
        engine.setOperator(Operator.MULTIPLY);
        type("4");
        engine.equals();
        assertEquals("50", engine.getDisplayText());
    }

    @Test
    public void dividesWithSixteenSignificantDigits() {
        type("2");
        engine.setOperator(Operator.DIVIDE);
        type("3");
        engine.equals();
        assertEquals("0.6666666666666667", engine.getDisplayText());
    }

    @Test
    public void evaluatesFromLeftToRightWithoutPrecedence() {
        type("2");
        engine.setOperator(Operator.ADD);
        type("3");
        engine.setOperator(Operator.MULTIPLY);
        type("4");
        engine.equals();
        assertEquals("20", engine.getDisplayText());
    }

    @Test
    public void chainsAddAndSubtractFromLeftToRight() {
        type("10");
        engine.setOperator(Operator.SUBTRACT);
        type("3");
        engine.setOperator(Operator.ADD);
        type("5");
        engine.equals();
        assertEquals("12", engine.getDisplayText());
    }

    @Test
    public void repeatedEqualsRepeatsLastOperation() {
        type("1");
        engine.setOperator(Operator.ADD);
        type("2");
        engine.equals();
        assertEquals("3", engine.getDisplayText());
        engine.equals();
        assertEquals("5", engine.getDisplayText());
    }

    @Test
    public void tripleEqualsKeepsAdding() {
        type("1");
        engine.setOperator(Operator.ADD);
        type("2");
        engine.equals();
        engine.equals();
        engine.equals();
        assertEquals("7", engine.getDisplayText());
    }

    @Test
    public void digitAfterEqualsStartsNewCalculation() {
        type("2");
        engine.setOperator(Operator.ADD);
        type("3");
        engine.equals();
        type("7");
        assertEquals("7", engine.getDisplayText());
        assertEquals("", engine.getExpressionText());
    }

    @Test
    public void operatorAfterEqualsUsesPreviousResult() {
        type("2");
        engine.setOperator(Operator.ADD);
        type("3");
        engine.equals();
        engine.setOperator(Operator.MULTIPLY);
        type("4");
        engine.equals();
        assertEquals("20", engine.getDisplayText());
    }

    @Test
    public void divideByZeroShowsChineseMessage() {
        type("50");
        engine.setOperator(Operator.DIVIDE);
        type("0");
        engine.equals();
        assertTrue(engine.isError());
        assertEquals("无法除以零", engine.getDisplayText());
        assertEquals("50 ÷ 0 =", engine.getExpressionText());
    }

    @Test
    public void errorStateIgnoresDigitsAndOperators() {
        type("50");
        engine.setOperator(Operator.DIVIDE);
        type("0");
        engine.equals();
        type("7");
        engine.setOperator(Operator.ADD);
        assertEquals("无法除以零", engine.getDisplayText());
    }

    @Test
    public void clearRestoresFromError() {
        type("50");
        engine.setOperator(Operator.DIVIDE);
        type("0");
        engine.equals();
        engine.clear();
        assertFalse(engine.isError());
        assertEquals("0", engine.getDisplayText());
        type("8");
        assertEquals("8", engine.getDisplayText());
    }

    @Test
    public void clearEntryRestoresFromErrorAndKeepsPendingOperation() {
        type("50");
        engine.setOperator(Operator.DIVIDE);
        type("0");
        engine.equals();
        engine.clearEntry();
        assertFalse(engine.isError());
        assertEquals("0", engine.getDisplayText());
        type("5");
        engine.equals();
        assertEquals("10", engine.getDisplayText());
    }

    @Test
    public void negativeSquareRootShowsInvalidInput() {
        type("9");
        engine.toggleSign();
        engine.sqrt();
        assertTrue(engine.isError());
        assertEquals("无效输入", engine.getDisplayText());
    }

    @Test
    public void squareRootOfNineIsThree() {
        type("9");
        engine.sqrt();
        assertEquals("3", engine.getDisplayText());
    }

    @Test
    public void squareOfTwelveIsOneHundredFortyFour() {
        type("12");
        engine.square();
        assertEquals("144", engine.getDisplayText());
    }

    @Test
    public void reciprocalOfFourIsQuarter() {
        type("4");
        engine.reciprocal();
        assertEquals("0.25", engine.getDisplayText());
    }

    @Test
    public void reciprocalOfZeroShowsDivideByZero() {
        engine.reciprocal();
        assertEquals("无法除以零", engine.getDisplayText());
    }

    @Test
    public void toggleSignOnTypedNumber() {
        type("42");
        engine.toggleSign();
        assertEquals("-42", engine.getDisplayText());
        engine.toggleSign();
        assertEquals("42", engine.getDisplayText());
    }

    @Test
    public void toggleSignAfterEqualsNegatesResult() {
        type("12.5");
        engine.setOperator(Operator.MULTIPLY);
        type("4");
        engine.equals();
        engine.toggleSign();
        assertEquals("-50", engine.getDisplayText());
    }

    @Test
    public void backspaceRemovesLastDigit() {
        type("123");
        engine.backspace();
        assertEquals("12", engine.getDisplayText());
        engine.backspace();
        assertEquals("1", engine.getDisplayText());
        engine.backspace();
        assertEquals("0", engine.getDisplayText());
    }

    @Test
    public void clearEntryKeepsAccumulator() {
        type("10");
        engine.setOperator(Operator.ADD);
        type("5");
        engine.clearEntry();
        type("3");
        engine.equals();
        assertEquals("13", engine.getDisplayText());
    }

    @Test
    public void clearResetsExpressionButKeepsHistory() {
        type("1");
        engine.setOperator(Operator.ADD);
        type("2");
        engine.equals();
        engine.clear();
        assertEquals("0", engine.getDisplayText());
        assertEquals("", engine.getExpressionText());
        assertEquals(1, engine.getHistoryManager().size());
    }

    @Test
    public void rejectsSeventeenthInputDigit() {
        type("12345678901234569");
        assertEquals("1234567890123456", engine.getDisplayText());
    }

    @Test
    public void allowsOnlyOneDecimalPoint() {
        type("1.2.3");
        assertEquals("1.23", engine.getDisplayText());
    }

    @Test
    public void dotOnEmptyEntryStartsWithZero() {
        engine.inputDot();
        assertEquals("0.", engine.getDisplayText());
        type("5");
        assertEquals("0.5", engine.getDisplayText());
    }

    @Test
    public void overflowAfterAdditionIsReported() {
        type("9999999999999999");
        engine.setOperator(Operator.ADD);
        type("1");
        engine.equals();
        assertTrue(engine.isError());
        assertEquals("溢出", engine.getDisplayText());
    }

    @Test
    public void expressionTextIsShownAfterEquals() {
        type("12");
        engine.setOperator(Operator.ADD);
        type("8");
        engine.equals();
        assertEquals("12 + 8 =", engine.getExpressionText());
    }

    @Test
    public void divisionResultHasHalfUpRounding() {
        type("1");
        engine.setOperator(Operator.DIVIDE);
        type("6");
        engine.equals();
        assertEquals("0.1666666666666667", engine.getDisplayText());
    }

    @Test
    public void currentValueExposesParsedDisplayNumber() {
        type("12.5");
        assertEquals(new BigDecimal("12.5"), engine.getCurrentValue());
    }

    private void type(String text) {
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character == '.') {
                engine.inputDot();
            } else {
                engine.inputDigit(character);
            }
        }
    }
}
