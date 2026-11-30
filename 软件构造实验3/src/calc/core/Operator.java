package calc.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * 二元运算符枚举。
 *
 * <p>每个枚举常量既保存界面显示符号，也负责在给定的精度上下文中完成一次
 * 四则运算。计算核心不依赖任何 Swing 类型，因此可以被 JUnit 直接测试。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public enum Operator {

    /** 加法。 */
    ADD("+") {
        @Override
        public BigDecimal apply(BigDecimal left, BigDecimal right, MathContext context) {
            return left.add(right, context);
        }
    },

    /** 减法。 */
    SUBTRACT("−") {
        @Override
        public BigDecimal apply(BigDecimal left, BigDecimal right, MathContext context) {
            return left.subtract(right, context);
        }
    },

    /** 乘法。 */
    MULTIPLY("×") {
        @Override
        public BigDecimal apply(BigDecimal left, BigDecimal right, MathContext context) {
            return left.multiply(right, context);
        }
    },

    /** 除法。除数为零时抛出带中文提示的算术异常。 */
    DIVIDE("÷") {
        @Override
        public BigDecimal apply(BigDecimal left, BigDecimal right, MathContext context) {
            if (right.signum() == 0) {
                throw new ArithmeticException("无法除以零");
            }
            return left.divide(right, context);
        }
    };

    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    /**
     * 返回运算符在界面上的显示符号。
     *
     * @return 加号、减号、乘号或除号
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * 按指定精度执行一次运算。
     *
     * @param left    左操作数
     * @param right   右操作数
     * @param context 计算精度上下文
     * @return 运算结果
     */
    public abstract BigDecimal apply(BigDecimal left, BigDecimal right, MathContext context);

    /**
     * 创建本实验统一使用的 16 位有效数字、HALF_UP 精度上下文。
     *
     * @return 精度上下文
     */
    public static MathContext defaultContext() {
        return new MathContext(16, RoundingMode.HALF_UP);
    }
}
