package calc.core;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * 计算结果的统一格式化工具。
 *
 * <p>所有显示文本都由 {@link BigDecimal} 生成，不使用 {@code double} 直接
 * 格式化。结果统一保留最多 16 位有效数字，采用 HALF_UP 舍入，去掉末尾的
 * 零和孤立的小数点；整数部分超过 16 位时视为溢出。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class NumberFormatter {

    /** 本实验统一使用的有效数字位数。 */
    public static final int SIGNIFICANT_DIGITS = 16;

    /** 允许显示的最大整数位数。 */
    public static final int MAX_INTEGER_DIGITS = 16;

    /** 统一精度上下文。 */
    public static final MathContext CONTEXT =
            new MathContext(SIGNIFICANT_DIGITS, RoundingMode.HALF_UP);

    private NumberFormatter() {
    }

    /**
     * 把计算结果格式化为可显示、可再次解析的十进制字符串。
     *
     * @param value 计算结果
     * @return 去掉末尾零后的普通十进制字符串
     * @throws ArithmeticException 当值的整数部分超过 16 位时抛出“溢出”
     */
    public static String format(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("待格式化的数值不能为空");
        }
        if (value.signum() == 0) {
            return "0";
        }
        BigDecimal rounded = value.round(CONTEXT).stripTrailingZeros();
        if (integerDigits(rounded) > MAX_INTEGER_DIGITS) {
            throw new ArithmeticException("溢出");
        }
        return rounded.toPlainString();
    }

    /**
     * 判断一个值舍入后是否超过 16 位整数上限。
     *
     * @param value 待判断的值
     * @return 超过上限返回 true
     */
    public static boolean exceedsIntegerLimit(BigDecimal value) {
        return value != null
                && integerDigits(value.round(CONTEXT).stripTrailingZeros())
                > MAX_INTEGER_DIGITS;
    }

    /**
     * 计算 BigDecimal 的整数部分位数。
     *
     * @param value 已去尾零的值
     * @return 整数部分位数，纯小数返回 0 或负数
     */
    public static int integerDigits(BigDecimal value) {
        return value.precision() - value.scale();
    }

    /**
     * 把用户输入的字符串解析为首尾合法的 BigDecimal。
     *
     * @param text 输入文本
     * @return 数值
     */
    public static BigDecimal parse(String text) {
        if (text == null || text.isBlank() || "-".equals(text)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(text);
    }

    /**
     * 统计输入文本中的数字字符个数，正负号和小数点不计。
     *
     * @param text 输入文本
     * @return 数字字符个数
     */
    public static int countDigits(String text) {
        int count = 0;
        for (int index = 0; index < text.length(); index++) {
            if (Character.isDigit(text.charAt(index))) {
                count++;
            }
        }
        return count;
    }
}
