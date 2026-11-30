package calc.core;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 一条不可变的历史记录。
 *
 * <p>记录保存“左操作数 运算符 右操作数”的文本、格式化后的结果文本和
 * 可用于回填的 {@link BigDecimal} 数值。界面只读取这些值，不重新计算。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class HistoryEntry {

    private final String expression;
    private final String resultText;
    private final BigDecimal resultValue;
    private final LocalDateTime createdAt;

    /**
     * 创建一条历史记录。
     *
     * @param expression 不含等号的表达式，例如 {@code 1234 + 5678}
     * @param result     计算结果
     */
    public HistoryEntry(String expression, BigDecimal result) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("历史表达式不能为空");
        }
        if (result == null) {
            throw new IllegalArgumentException("历史结果不能为空");
        }
        this.expression = expression;
        this.resultText = NumberFormatter.format(result);
        this.resultValue = new BigDecimal(resultText);
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 返回表达式文本。
     *
     * @return 不含等号的表达式
     */
    public String getExpression() {
        return expression;
    }

    /**
     * 返回格式化后的结果文本。
     *
     * @return 结果字符串
     */
    public String getResultText() {
        return resultText;
    }

    /**
     * 返回结果的数值形式，用于回填主显示。
     *
     * @return 结果数值
     */
    public BigDecimal getResultValue() {
        return resultValue;
    }

    /**
     * 返回记录创建时间。
     *
     * @return 创建时间
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 返回历史列表中的单行文本。
     *
     * @return 形如“1234 + 5678 = 6912”的文本
     */
    public String getDisplayText() {
        return expression + " = " + resultText;
    }

    @Override
    public String toString() {
        return getDisplayText();
    }
}
