package calc.ui;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 自绘的圆角计算器按钮。
 *
 * <p>普通 Swing 按钮在 Windows 外观下是直角且高度不可控，本类用 4px 圆角、
 * 1px 边框和悬停/按下变色还原 Windows 11 标准模式的键帽效果。按钮文字仍由
 * Swing 绘制，因此可以使用系统的字体回退。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class CalcButton extends JButton {

    private static final int RADIUS = 4;

    private final Color baseColor;
    private final Color hoverColor;
    private final Color pressedColor;
    private final Color borderColor;

    /**
     * 创建一个圆角按钮。
     *
     * @param text         按钮文字
     * @param baseColor    常态背景色
     * @param hoverColor   悬停背景色
     * @param pressedColor 按下背景色
     * @param borderColor  边框颜色
     */
    public CalcButton(String text, Color baseColor, Color hoverColor,
                      Color pressedColor, Color borderColor) {
        super(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;
        this.borderColor = borderColor;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(null);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel model = getModel();
            Color fill = baseColor;
            if (!isEnabled()) {
                fill = baseColor;
            } else if (model.isPressed()) {
                fill = pressedColor;
            } else if (model.isRollover()) {
                fill = hoverColor;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }
}
