package calc.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 主键盘区。
 *
 * <p>严格采用 6 行 × 4 列的 GridLayout，顺序为：
 * %、CE、C、⌫；1/x、x²、√x、÷；7、8、9、×；4、5、6、−；
 * 1、2、3、+；±、0、.、=。数字键白底，功能键浅灰，等号键蓝底白字。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class KeypadPanel extends JPanel {

    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final Consumer<String> commandHandler;

    /**
     * 创建键盘区。
     *
     * @param commandHandler 按钮命令处理器
     */
    public KeypadPanel(Consumer<String> commandHandler) {
        super(new GridLayout(6, 4, 4, 4));
        this.commandHandler = commandHandler;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 10, 8));
        setMinimumSize(new Dimension(340, 380));

        addFunction("%", "percent", 16);
        addFunction("CE", "clearEntry", 16);
        addFunction("C", "clear", 16);
        addFunction("⌫", "backspace", 18);
        JButton backspaceButton = buttons.get("backspace");
        backspaceButton.setText("");
        backspaceButton.setIcon(new BackspaceIcon());

        addFunction("1/x", "reciprocal", 16);
        addFunction("x²", "square", 16);
        addFunction("√x", "sqrt", 16);
        addFunction("÷", "op:DIVIDE", 20);

        addNumber("7", "digit:7");
        addNumber("8", "digit:8");
        addNumber("9", "digit:9");
        addFunction("×", "op:MULTIPLY", 20);

        addNumber("4", "digit:4");
        addNumber("5", "digit:5");
        addNumber("6", "digit:6");
        addFunction("−", "op:SUBTRACT", 20);

        addNumber("1", "digit:1");
        addNumber("2", "digit:2");
        addNumber("3", "digit:3");
        addFunction("+", "op:ADD", 20);

        addFunction("±", "toggleSign", 18);
        addNumber("0", "digit:0");
        addFunction(".", "dot", 20);
        addEquals();
    }

    /**
     * 错误态下只保留 C 和 CE 可用。
     *
     * @param error 是否处于错误态
     */
    public void setErrorState(boolean error) {
        for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
            boolean allowed = !error
                    || "clear".equals(entry.getKey())
                    || "clearEntry".equals(entry.getKey());
            entry.getValue().setEnabled(allowed);
        }
    }

    /**
     * 返回指定命令对应的按钮。
     *
     * @param command 按钮命令
     * @return 按钮；不存在时返回 null
     */
    public JButton getButton(String command) {
        return buttons.get(command);
    }

    private void addNumber(String text, String command) {
        addButton(text, command, Theme.NUMBER_BACKGROUND, Theme.NUMBER_HOVER,
                Theme.NUMBER_PRESSED, Theme.BORDER, Theme.TEXT, 20);
    }

    private void addFunction(String text, String command, int fontSize) {
        addButton(text, command, Theme.FUNCTION_BACKGROUND, Theme.FUNCTION_HOVER,
                Theme.FUNCTION_PRESSED, Theme.BORDER, Theme.TEXT, fontSize);
    }

    private void addEquals() {
        addButton("=", "equals", Theme.EQUALS_BACKGROUND, Theme.EQUALS_HOVER,
                Theme.EQUALS_PRESSED, Theme.EQUALS_BACKGROUND, java.awt.Color.WHITE, 24);
    }

    private void addButton(String text, String command, java.awt.Color base,
                           java.awt.Color hover, java.awt.Color pressed,
                           java.awt.Color border, java.awt.Color foreground,
                           int fontSize) {
        CalcButton button = new CalcButton(text, base, hover, pressed, border);
        button.setFont(Theme.digitFont(Font.PLAIN, fontSize));
        button.setForeground(foreground);
        button.setActionCommand(command);
        button.setFocusable(false);
        button.addActionListener(event -> this.commandHandler.accept(command));
        buttons.put(command, button);
        add(button);
    }

    /**
     * 自绘退格图标，避免“⌫”在部分字体下显示成方框。
     */
    private static final class BackspaceIcon implements javax.swing.Icon {

        private static final int WIDTH = 24;
        private static final int HEIGHT = 18;

        @Override
        public void paintIcon(java.awt.Component component, java.awt.Graphics graphics,
                              int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEXT);
                g2.setStroke(new java.awt.BasicStroke(1.7f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                int[] xs = {x + 2, x + 8, x + 21, x + 21, x + 8};
                int[] ys = {y + HEIGHT / 2, y + 2, y + 2,
                        y + HEIGHT - 2, y + HEIGHT - 2};
                g2.drawPolygon(xs, ys, xs.length);
                g2.drawLine(x + 10, y + 6, x + 16, y + 12);
                g2.drawLine(x + 16, y + 6, x + 10, y + 12);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return WIDTH;
        }

        @Override
        public int getIconHeight() {
            return HEIGHT;
        }
    }
}
