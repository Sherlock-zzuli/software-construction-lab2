package calc.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

/**
 * 计算器显示区。
 *
 * <p>上方是灰色的小字表达式，下方是右对齐的主显示，左上角用蓝色 M 标记
 * 提示存在记忆值。显示区底色为白色，底部有一条 1px 分隔线。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class DisplayPanel extends JPanel {

    private final JLabel memoryLabel = new JLabel("M");
    private final JLabel expressionLabel = new JLabel(" ");
    private final JLabel displayLabel = new JLabel("0");

    /**
     * 创建显示区。
     */
    public DisplayPanel() {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.DIVIDER),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        setPreferredSize(new Dimension(0, 120));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        memoryLabel.setFont(Theme.digitFont(Font.BOLD, 13));
        memoryLabel.setForeground(Theme.ACCENT);
        memoryLabel.setVisible(false);

        expressionLabel.setFont(Theme.digitFont(Font.PLAIN, 14));
        expressionLabel.setForeground(Theme.MUTED_TEXT);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel topLine = new JPanel(new BorderLayout());
        topLine.setOpaque(false);
        topLine.add(memoryLabel, BorderLayout.WEST);
        topLine.add(expressionLabel, BorderLayout.CENTER);

        displayLabel.setFont(Theme.digitFont(Font.PLAIN, 46));
        displayLabel.setForeground(Theme.TEXT);
        displayLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        displayLabel.setVerticalAlignment(SwingConstants.CENTER);

        add(topLine, BorderLayout.NORTH);
        add(displayLabel, BorderLayout.CENTER);
    }

    /**
     * 刷新显示内容。
     *
     * @param displayText    主显示文本
     * @param expressionText 表达式文本
     * @param memoryActive   是否存在记忆值
     */
    public void updateDisplay(String displayText, String expressionText,
                              boolean memoryActive) {
        String safeText = displayText == null || displayText.isBlank() ? "0" : displayText;
        displayLabel.setText(safeText);
        displayLabel.setFont(displayFontFor(safeText));
        expressionLabel.setText(expressionText == null ? " " : expressionText);
        expressionLabel.setFont(expressionFontFor(expressionLabel.getText()));
        memoryLabel.setVisible(memoryActive);
    }

    private Font displayFontFor(String text) {
        boolean chinese = !text.isEmpty() && !text.matches("[-0-9.]+");
        if (chinese) {
            int size = text.length() > 7 ? 26 : 32;
            return Theme.uiFont(Font.BOLD, size);
        }
        int length = text.length();
        int size;
        if (length <= 10) {
            size = 46;
        } else if (length <= 14) {
            size = 40;
        } else if (length <= 18) {
            size = 34;
        } else {
            size = 28;
        }
        return Theme.digitFont(Font.PLAIN, size);
    }

    private Font expressionFontFor(String text) {
        int size = text.length() > 32 ? 11 : 14;
        return Theme.digitFont(Font.PLAIN, size);
    }

    /**
     * 返回主显示文本，供界面自检使用。
     *
     * @return 主显示文本
     */
    public String getDisplayText() {
        return displayLabel.getText();
    }

    /**
     * 返回表达式文本，供界面自检使用。
     *
     * @return 表达式文本
     */
    public String getExpressionText() {
        return expressionLabel.getText().trim();
    }
}
