package calc.core;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 记忆与历史功能测试。
 *
 * @author 徐星宇
 * @version 1.0
 */
public class MemoryHistoryTest {

    private CalculatorEngine engine;

    @Before
    public void setUp() {
        engine = new CalculatorEngine();
    }

    @Test
    public void storesAndRecallsMemory() {
        type("25");
        engine.memoryStore();
        engine.clear();
        engine.memoryRecall();
        assertEquals("25", engine.getDisplayText());
        assertTrue(engine.hasMemory());
    }

    @Test
    public void memoryAddAccumulatesCurrentValue() {
        type("25");
        engine.memoryStore();
        engine.clear();
        type("5");
        engine.memoryAdd();
        engine.memoryRecall();
        assertEquals("30", engine.getDisplayText());
    }

    @Test
    public void memorySubtractAccumulatesNegativeValue() {
        type("25");
        engine.memoryStore();
        engine.clear();
        type("5");
        engine.memorySubtract();
        engine.memoryRecall();
        assertEquals("20", engine.getDisplayText());
    }

    @Test
    public void memoryClearRemovesMarker() {
        type("25");
        engine.memoryStore();
        engine.memoryClear();
        assertFalse(engine.hasMemory());
        engine.memoryRecall();
        assertEquals("25", engine.getDisplayText());
    }

    @Test
    public void memorySurvivesAllClear() {
        type("25");
        engine.memoryStore();
        engine.clear();
        assertTrue(engine.hasMemory());
        assertEquals("25", engine.getMemoryText());
    }

    @Test
    public void memoryRecallCanBeUsedAsRightOperand() {
        type("5");
        engine.memoryStore();
        engine.clear();
        type("10");
        engine.setOperator(Operator.ADD);
        engine.memoryRecall();
        engine.equals();
        assertEquals("15", engine.getDisplayText());
    }

    @Test
    public void historyRecordsSuccessfulEquals() {
        type("2");
        engine.setOperator(Operator.ADD);
        type("3");
        engine.equals();
        HistoryManager history = engine.getHistoryManager();
        assertEquals(1, history.size());
        HistoryEntry entry = history.getEntries().get(0);
        assertEquals("2 + 3", entry.getExpression());
        assertEquals("5", entry.getResultText());
        assertEquals("2 + 3 = 5", entry.getDisplayText());
    }

    @Test
    public void repeatedEqualsAddsEveryResultToHistory() {
        type("1");
        engine.setOperator(Operator.ADD);
        type("2");
        engine.equals();
        engine.equals();
        HistoryManager history = engine.getHistoryManager();
        assertEquals(2, history.size());
        assertEquals("3 + 2 = 5", history.getEntries().get(0).getDisplayText());
    }

    @Test
    public void failedDivisionIsNotRecorded() {
        type("50");
        engine.setOperator(Operator.DIVIDE);
        type("0");
        engine.equals();
        assertEquals(0, engine.getHistoryManager().size());
    }

    @Test
    public void historyKeepsAtMostFiftyEntries() {
        for (int index = 0; index < 55; index++) {
            engine.clear();
            type("1");
            engine.setOperator(Operator.ADD);
            type("1");
            engine.equals();
        }
        assertEquals(50, engine.getHistoryManager().size());
    }

    @Test
    public void historyCanBeCleared() {
        type("2");
        engine.setOperator(Operator.ADD);
        type("3");
        engine.equals();
        engine.getHistoryManager().clear();
        assertTrue(engine.getHistoryManager().isEmpty());
    }

    @Test
    public void recallHistoryReplacesDisplayValue() {
        type("7");
        engine.setOperator(Operator.MULTIPLY);
        type("8");
        engine.equals();
        BigDecimal result = engine.getHistoryManager().getEntries().get(0).getResultValue();
        engine.clear();
        engine.recallHistory(result);
        assertEquals("56", engine.getDisplayText());
    }

    @Test
    public void memoryRecallWithoutStoreDoesNothing() {
        type("7");
        engine.memoryRecall();
        assertEquals("7", engine.getDisplayText());
        assertFalse(engine.hasMemory());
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
