package calc.core;

import java.math.BigDecimal;

/**
 * 计算器状态机。
 *
 * <p>引擎负责全部数值语义：立即执行（不按数学优先级）、重复等号、百分号、
 * 一元运算、错误态、记忆和历史。它不导入任何 Swing 类型，界面层只负责把
 * 按钮与键盘命令转交给本类，再读取显示文本刷新组件。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class CalculatorEngine {

    /** 用户一次输入允许的最大数字位数。 */
    public static final int MAX_INPUT_DIGITS = 16;

    private final HistoryManager historyManager;

    private BigDecimal memory;
    private BigDecimal accumulator = BigDecimal.ZERO;
    private Operator pendingOperator;
    private BigDecimal lastOperand;
    private Operator lastOperator;

    private String entry = "0";
    private boolean entering = true;
    private boolean justEvaluated;
    private boolean errorState;
    private String errorMessage = "";
    private String expressionText = "";

    /**
     * 创建使用默认历史管理器的计算引擎。
     */
    public CalculatorEngine() {
        this(new HistoryManager());
    }

    /**
     * 创建使用指定历史管理器的计算引擎。
     *
     * @param historyManager 历史管理器
     */
    public CalculatorEngine(HistoryManager historyManager) {
        if (historyManager == null) {
            throw new IllegalArgumentException("历史管理器不能为空");
        }
        this.historyManager = historyManager;
    }

    /**
     * 输入一个数字字符。
     *
     * @param digit 0～9 的字符
     */
    public void inputDigit(char digit) {
        if (errorState || digit < '0' || digit > '9') {
            return;
        }
        startNewInputIfNeeded();
        String candidate;
        if ("0".equals(entry)) {
            candidate = String.valueOf(digit);
        } else if ("-0".equals(entry)) {
            candidate = "-" + digit;
        } else {
            candidate = entry + digit;
        }
        if (NumberFormatter.countDigits(candidate) > MAX_INPUT_DIGITS) {
            return;
        }
        entry = candidate;
        entering = true;
        updateExpression();
    }

    /**
     * 输入小数点；同一输入中只允许出现一个小数点。
     */
    public void inputDot() {
        if (errorState) {
            return;
        }
        if (justEvaluated) {
            resetForFreshInput();
        }
        if (!entering) {
            entry = "0.";
            entering = true;
        } else if (!entry.contains(".")) {
            entry = entry + ".";
        }
        updateExpression();
    }

    /**
     * 设置二元运算符。若已有待执行运算，先按从左到右的顺序立即结算。
     *
     * @param operator 新运算符
     */
    public void setOperator(Operator operator) {
        if (errorState || operator == null) {
            return;
        }
        if (pendingOperator != null) {
            if (entering) {
                BigDecimal right = parseEntry();
                try {
                    BigDecimal result = calculate(accumulator, pendingOperator, right);
                    entry = NumberFormatter.format(result);
                    accumulator = result;
                } catch (ArithmeticException ex) {
                    expressionText = buildExpression(accumulator, pendingOperator, right);
                    setError(ex.getMessage());
                    return;
                }
            } else {
                pendingOperator = operator;
                expressionText = NumberFormatter.format(accumulator)
                        + " " + operator.getSymbol();
                return;
            }
        } else {
            accumulator = parseEntry();
        }
        pendingOperator = operator;
        lastOperand = null;
        lastOperator = null;
        entering = false;
        justEvaluated = false;
        expressionText = NumberFormatter.format(accumulator)
                + " " + operator.getSymbol();
    }

    /**
     * 执行等号操作：结算待执行运算，或按上次运算符与操作数重复计算。
     */
    public void equals() {
        if (errorState) {
            return;
        }
        if (pendingOperator != null) {
            if (!entering) {
                return;
            }
            BigDecimal left = accumulator;
            BigDecimal right = parseEntry();
            String expression = buildExpression(left, pendingOperator, right);
            try {
                BigDecimal result = calculate(left, pendingOperator, right);
                historyManager.add(expression, result);
                lastOperator = pendingOperator;
                lastOperand = right;
                entry = NumberFormatter.format(result);
                accumulator = result;
                pendingOperator = null;
                entering = false;
                justEvaluated = true;
                expressionText = expression + " =";
            } catch (ArithmeticException ex) {
                expressionText = expression + " =";
                setError(ex.getMessage());
            }
            return;
        }
        if (justEvaluated && lastOperator != null && lastOperand != null) {
            BigDecimal left = parseEntry();
            String expression = buildExpression(left, lastOperator, lastOperand);
            try {
                BigDecimal result = calculate(left, lastOperator, lastOperand);
                historyManager.add(expression, result);
                entry = NumberFormatter.format(result);
                accumulator = result;
                entering = false;
                expressionText = expression + " =";
            } catch (ArithmeticException ex) {
                expressionText = expression + " =";
                setError(ex.getMessage());
            }
        }
    }

    /**
     * 百分号运算。
     *
     * <p>加减法中，百分数相对于左操作数计算；乘除法中，当前值除以 100。
     * 等号再完成最后的二元运算。</p>
     */
    public void percent() {
        if (errorState) {
            return;
        }
        BigDecimal value = parseEntry();
        try {
            BigDecimal result;
            if (pendingOperator == Operator.ADD || pendingOperator == Operator.SUBTRACT) {
                result = normalize(accumulator.multiply(value, NumberFormatter.CONTEXT)
                        .movePointLeft(2));
            } else {
                result = normalize(value.movePointLeft(2));
            }
            entry = NumberFormatter.format(result);
            entering = true;
            justEvaluated = false;
            updateExpression();
        } catch (ArithmeticException ex) {
            setError(ex.getMessage());
        }
    }

    /**
     * 求当前显示的倒数；0 的倒数进入“无法除以零”错误态。
     */
    public void reciprocal() {
        if (errorState) {
            return;
        }
        BigDecimal value = parseEntry();
        String expression = "1/(" + entry + ")";
        if (value.signum() == 0) {
            expressionText = expression;
            setError("无法除以零");
            return;
        }
        try {
            applyUnaryResult(normalize(BigDecimal.ONE.divide(
                    value, NumberFormatter.CONTEXT)), expression);
        } catch (ArithmeticException ex) {
            expressionText = expression;
            setError(ex.getMessage());
        }
    }

    /**
     * 计算当前值的平方。
     */
    public void square() {
        if (errorState) {
            return;
        }
        BigDecimal value = parseEntry();
        String expression = entry + "²";
        try {
            applyUnaryResult(normalize(value.multiply(value,
                    NumberFormatter.CONTEXT)), expression);
        } catch (ArithmeticException ex) {
            expressionText = expression;
            setError(ex.getMessage());
        }
    }

    /**
     * 计算当前值的平方根；负数显示“无效输入”。
     */
    public void sqrt() {
        if (errorState) {
            return;
        }
        BigDecimal value = parseEntry();
        String expression = "√(" + entry + ")";
        if (value.signum() < 0) {
            expressionText = expression;
            setError("无效输入");
            return;
        }
        try {
            applyUnaryResult(normalize(value.sqrt(NumberFormatter.CONTEXT)), expression);
        } catch (ArithmeticException ex) {
            expressionText = expression;
            setError(ex.getMessage());
        }
    }

    /**
     * 切换当前输入或结果的正负号。
     */
    public void toggleSign() {
        if (errorState) {
            return;
        }
        if (justEvaluated) {
            if (isZeroEntry()) {
                return;
            }
            entry = entry.startsWith("-") ? entry.substring(1) : "-" + entry;
            accumulator = parseEntry();
            return;
        }
        if (!entering || isZeroEntry()) {
            return;
        }
        entry = entry.startsWith("-") ? entry.substring(1) : "-" + entry;
        updateExpression();
    }

    /**
     * 删除当前输入的最后一个字符。
     */
    public void backspace() {
        if (errorState) {
            return;
        }
        if (justEvaluated) {
            justEvaluated = false;
            pendingOperator = null;
            lastOperand = null;
            lastOperator = null;
            accumulator = BigDecimal.ZERO;
            entering = true;
            expressionText = "";
        }
        if (!entering) {
            return;
        }
        if (entry.endsWith(".")) {
            entry = entry.substring(0, entry.length() - 1);
        } else if (entry.length() > 1) {
            entry = entry.substring(0, entry.length() - 1);
        } else {
            entry = "0";
        }
        if ("-".equals(entry) || entry.isEmpty()) {
            entry = "0";
        }
        updateExpression();
    }

    /**
     * 全部清除：重置当前计算和错误态，但保留记忆与历史。
     */
    public void clear() {
        accumulator = BigDecimal.ZERO;
        pendingOperator = null;
        lastOperand = null;
        lastOperator = null;
        entry = "0";
        entering = true;
        justEvaluated = false;
        errorState = false;
        errorMessage = "";
        expressionText = "";
    }

    /**
     * 清除当前输入；错误态下同时解除错误，但保留尚未完成的运算。
     */
    public void clearEntry() {
        if (errorState) {
            errorState = false;
            errorMessage = "";
            entry = "0";
            entering = true;
            justEvaluated = false;
            if (pendingOperator == null) {
                expressionText = "";
            } else {
                expressionText = NumberFormatter.format(accumulator)
                        + " " + pendingOperator.getSymbol();
            }
            return;
        }
        entry = "0";
        entering = true;
        justEvaluated = false;
        if (pendingOperator != null) {
            updateExpression();
        } else {
            accumulator = BigDecimal.ZERO;
            lastOperand = null;
            lastOperator = null;
            expressionText = "";
        }
    }

    /**
     * 把当前显示值存入记忆。
     */
    public void memoryStore() {
        if (errorState) {
            return;
        }
        memory = parseEntry();
    }

    /**
     * 把当前显示值加到记忆中。
     */
    public void memoryAdd() {
        changeMemory(BigDecimal.ONE);
    }

    /**
     * 从记忆中减去当前显示值。
     */
    public void memorySubtract() {
        changeMemory(BigDecimal.ONE.negate());
    }

    /**
     * 把记忆值取回主显示。
     */
    public void memoryRecall() {
        if (errorState || memory == null) {
            return;
        }
        entry = NumberFormatter.format(memory);
        if (pendingOperator == null) {
            accumulator = new BigDecimal(entry);
            lastOperand = null;
            lastOperator = null;
            justEvaluated = true;
            entering = false;
            expressionText = "";
        } else {
            entering = true;
            justEvaluated = false;
            updateExpression();
        }
    }

    /**
     * 清除记忆。
     */
    public void memoryClear() {
        memory = null;
    }

    /**
     * 判断当前是否有记忆值。
     *
     * @return 有记忆返回 true
     */
    public boolean hasMemory() {
        return memory != null;
    }

    /**
     * 返回记忆值的显示文本。
     *
     * @return 没有记忆时返回空字符串
     */
    public String getMemoryText() {
        return memory == null ? "" : NumberFormatter.format(memory);
    }

    /**
     * 把历史记录中的结果回填到主显示。
     *
     * @param value 历史结果
     */
    public void recallHistory(BigDecimal value) {
        if (errorState || value == null) {
            return;
        }
        entry = NumberFormatter.format(value);
        accumulator = new BigDecimal(entry);
        pendingOperator = null;
        lastOperand = null;
        lastOperator = null;
        entering = false;
        justEvaluated = true;
        expressionText = "";
    }

    /**
     * 返回主显示文本。
     *
     * @return 数值或错误提示
     */
    public String getDisplayText() {
        return errorState ? errorMessage : entry;
    }

    /**
     * 返回显示区上方的表达式文本。
     *
     * @return 表达式；没有表达式时为空字符串
     */
    public String getExpressionText() {
        return expressionText;
    }

    /**
     * 判断是否处于错误态。
     *
     * @return 错误态返回 true
     */
    public boolean isError() {
        return errorState;
    }

    /**
     * 返回当前历史管理器。
     *
     * @return 历史管理器
     */
    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    /**
     * 返回当前显示的数值，错误态下返回 null。
     *
     * @return 当前值
     */
    public BigDecimal getCurrentValue() {
        return errorState ? null : parseEntry();
    }

    private void changeMemory(BigDecimal sign) {
        if (errorState) {
            return;
        }
        BigDecimal base = memory == null ? BigDecimal.ZERO : memory;
        try {
            BigDecimal delta = parseEntry().multiply(sign, NumberFormatter.CONTEXT);
            memory = normalize(base.add(delta, NumberFormatter.CONTEXT));
        } catch (ArithmeticException ex) {
            setError(ex.getMessage());
        }
    }

    private void applyUnaryResult(BigDecimal result, String unaryExpression) {
        String formatted = NumberFormatter.format(result);
        entry = formatted;
        if (pendingOperator == null) {
            accumulator = new BigDecimal(formatted);
            lastOperand = null;
            lastOperator = null;
            entering = false;
            justEvaluated = true;
            expressionText = unaryExpression;
        } else {
            entering = true;
            justEvaluated = false;
            updateExpression();
        }
    }

    private void startNewInputIfNeeded() {
        if (justEvaluated) {
            resetForFreshInput();
        }
        if (!entering) {
            entry = "0";
            entering = true;
        }
    }

    private void resetForFreshInput() {
        accumulator = BigDecimal.ZERO;
        pendingOperator = null;
        lastOperand = null;
        lastOperator = null;
        justEvaluated = false;
        expressionText = "";
    }

    private void setError(String message) {
        errorState = true;
        errorMessage = message == null || message.isBlank() ? "无效输入" : message;
    }

    private BigDecimal calculate(BigDecimal left, Operator operator, BigDecimal right) {
        BigDecimal raw = operator.apply(left, right, NumberFormatter.CONTEXT);
        return new BigDecimal(NumberFormatter.format(raw));
    }

    private BigDecimal normalize(BigDecimal value) {
        return new BigDecimal(NumberFormatter.format(value));
    }

    private BigDecimal parseEntry() {
        return NumberFormatter.parse(entry);
    }

    private boolean isZeroEntry() {
        return parseEntry().signum() == 0;
    }

    private void updateExpression() {
        if (pendingOperator == null) {
            if (!justEvaluated) {
                expressionText = "";
            }
            return;
        }
        String base = NumberFormatter.format(accumulator)
                + " " + pendingOperator.getSymbol();
        expressionText = entering ? base + " " + entry : base;
    }

    private String buildExpression(BigDecimal left, Operator operator, BigDecimal right) {
        return NumberFormatter.format(left) + " " + operator.getSymbol()
                + " " + NumberFormatter.format(right);
    }
}
