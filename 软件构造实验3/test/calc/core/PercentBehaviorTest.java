package calc.core;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * 百分号四种语义及其与等号组合的测试。
 *
 * @author 徐星宇
 * @version 1.0
 */
public class PercentBehaviorTest {

    private CalculatorEngine engine;

    @Before
    public void setUp() {
        engine = new CalculatorEngine();
    }

    @Test
    public void percentInAdditionUsesLeftOperand() {
        type("200");
        engine.setOperator(Operator.ADD);
        type("10");
        engine.percent();
        engine.equals();
        assertEquals("220", engine.getDisplayText());
    }

    @Test
    public void percentInSubtractionUsesLeftOperand() {
        type("200");
        engine.setOperator(Operator.SUBTRACT);
        type("10");
        engine.percent();
        engine.equals();
        assertEquals("180", engine.getDisplayText());
    }

    @Test
    public void percentInMultiplicationDividesCurrentByHundred() {
        type("200");
        engine.setOperator(Operator.MULTIPLY);
        type("10");
        engine.percent();
        engine.equals();
        assertEquals("20", engine.getDisplayText());
    }

    @Test
    public void percentInDivisionDividesCurrentByHundred() {
        type("200");
        engine.setOperator(Operator.DIVIDE);
        type("10");
        engine.percent();
        engine.equals();
        assertEquals("2000", engine.getDisplayText());
    }

    @Test
    public void percentWithoutPendingOperatorIsHundredth() {
        type("10");
        engine.percent();
        assertEquals("0.1", engine.getDisplayText());
    }

    @Test
    public void percentShowsTransformedOperandBeforeEquals() {
        type("200");
        engine.setOperator(Operator.ADD);
        type("10");
        engine.percent();
        assertEquals("20", engine.getDisplayText());
        assertEquals("200 + 20", engine.getExpressionText());
    }

    @Test
    public void percentOnZeroKeepsZero() {
        type("0");
        engine.setOperator(Operator.ADD);
        type("0");
        engine.percent();
        engine.equals();
        assertEquals("0", engine.getDisplayText());
    }

    @Test
    public void percentThenRepeatedEqualsReusesTransformedOperand() {
        type("100");
        engine.setOperator(Operator.ADD);
        type("10");
        engine.percent();
        engine.equals();
        assertEquals("110", engine.getDisplayText());
        engine.equals();
        assertEquals("120", engine.getDisplayText());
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
