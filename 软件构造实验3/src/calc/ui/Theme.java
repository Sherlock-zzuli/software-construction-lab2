package calc.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * 界面统一使用的颜色、字体与尺寸常量。
 *
 * <p>集中管理主题后，按钮、显示区和记忆行不会各自硬编码颜色；高 DPI 下
 * Java 会按逻辑像素缩放布局，而字号使用 point 单位随系统缩放。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class Theme {

    /** 窗口背景色。 */
    public static final Color BACKGROUND = new Color(0xF3F3F3);

    /** 数字键背景色。 */
    public static final Color NUMBER_BACKGROUND = Color.WHITE;

    /** 数字键悬停背景色。 */
    public static final Color NUMBER_HOVER = new Color(0xFAFAFA);

    /** 数字键按下背景色。 */
    public static final Color NUMBER_PRESSED = new Color(0xEDEDED);

    /** 功能键背景色。 */
    public static final Color FUNCTION_BACKGROUND = new Color(0xF5F5F5);

    /** 功能键悬停背景色。 */
    public static final Color FUNCTION_HOVER = new Color(0xEBEBEB);

    /** 功能键按下背景色。 */
    public static final Color FUNCTION_PRESSED = new Color(0xDCDCDC);

    /** 等号键背景色。 */
    public static final Color EQUALS_BACKGROUND = new Color(0x0067C0);

    /** 等号键悬停背景色。 */
    public static final Color EQUALS_HOVER = new Color(0x1976D2);

    /** 等号键按下背景色。 */
    public static final Color EQUALS_PRESSED = new Color(0x005A9E);

    /** 普通按钮边框色。 */
    public static final Color BORDER = new Color(0xDCDCDC);

    /** 主文字颜色。 */
    public static final Color TEXT = new Color(0x1A1A1A);

    /** 次要文字颜色。 */
    public static final Color MUTED_TEXT = new Color(0x6B6B6B);

    /** 禁用文字颜色。 */
    public static final Color DISABLED_TEXT = new Color(0x9A9A9A);

    /** 强调蓝。 */
    public static final Color ACCENT = new Color(0x0067C0);

    /** 显示区分隔线颜色。 */
    public static final Color DIVIDER = new Color(0xE5E5E5);

    /** 中文界面字体名称。 */
    public static final String UI_FONT_NAME = "Microsoft YaHei UI";

    /** 数字字体名称。 */
    public static final String DIGIT_FONT_NAME = "Segoe UI";

    private Theme() {
    }

    /**
     * 创建中文界面字体。
     *
     * @param style 字体样式
     * @param size  字号
     * @return 字体
     */
    public static Font uiFont(int style, int size) {
        return new Font(UI_FONT_NAME, style, size);
    }

    /**
     * 创建数字与运算符字体。
     *
     * @param style 字体样式
     * @param size  字号
     * @return 字体
     */
    public static Font digitFont(int style, int size) {
        return new Font(DIGIT_FONT_NAME, style, size);
    }

    /**
     * 绘制窗口图标，避免使用 Java 默认咖啡杯图标。
     *
     * @return 32×32 的 ARGB 图标图像
     */
    public static BufferedImage createAppIcon() {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(EQUALS_BACKGROUND);
            g2.fillRoundRect(2, 2, 28, 28, 8, 8);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(7, 6, 18, 20, 3, 3);
            g2.fillRoundRect(9, 8, 14, 5, 1, 1);
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    g2.fillRect(9 + column * 5, 16 + row * 3, 3, 2);
                }
            }
        } finally {
            g2.dispose();
        }
        return image;
    }
}
