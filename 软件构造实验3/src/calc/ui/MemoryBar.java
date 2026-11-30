package calc.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 记忆键行。
 *
 * <p>六个等宽按钮依次为 MC、MR、M+、M-、MS、M▾。没有记忆值时除 MS 外
 * 全部禁用；错误态下整行禁用，必须先用 C 或 CE 解除错误。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class MemoryBar extends JPanel {

    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final Consumer<String> commandHandler;

    /**
     * 创建记忆行。
     *
     * @param commandHandler 按钮命令处理器
     */
    public MemoryBar(Consumer<String> commandHandler) {
        super(new GridLayout(1, 6));
        this.commandHandler = commandHandler;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        setPreferredSize(new Dimension(0, 36));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        for (String label : new String[]{"MC", "MR", "M+", "M-", "MS", "M▾"}) {
            MemoryButton button = new MemoryButton(label);
            if ("M▾".equals(label)) {
                button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 12));
            }
            button.setToolTipText(tooltipFor(label));
            button.addActionListener(event -> this.commandHandler.accept(label));
            buttons.put(label, button);
            add(button);
        }
        setState(false, false);
    }

    /**
     * 更新记忆按钮的可用状态。
     *
     * @param hasMemory 是否有记忆值
     * @param error     是否处于错误态
     */
    public void setState(boolean hasMemory, boolean error) {
        for (Map.Entry<String, JButton> entry : buttons.entrySet()) {
            boolean enabled;
            if (error) {
                enabled = false;
            } else if ("MS".equals(entry.getKey())) {
                enabled = true;
            } else {
                enabled = hasMemory;
            }
            entry.getValue().setEnabled(enabled);
            entry.getValue().setCursor(enabled
                    ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
        }
    }

    /**
     * 返回指定记忆按钮。
     *
     * @param label 按钮文字
     * @return 按钮；不存在时返回 null
     */
    public JButton getButton(String label) {
        return buttons.get(label);
    }

    private String tooltipFor(String label) {
        switch (label) {
            case "MC":
                return "清除记忆";
            case "MR":
                return "读取记忆";
            case "M+":
                return "记忆加";
            case "M-":
                return "记忆减";
            case "MS":
                return "存入记忆";
            default:
                return "查看记忆";
        }
    }

    /**
     * 无边框、带悬停反馈的记忆按钮。
     */
    private static final class MemoryButton extends JButton {

        private MemoryButton(String text) {
            super(text);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(Theme.digitFont(Font.PLAIN, 12));
            setForeground(Theme.TEXT);
            setContentAreaFilled(false);
            setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            setFocusPainted(false);
            setRolloverEnabled(true);
            setOpaque(false);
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
            if (isEnabled() && (getModel().isRollover() || getModel().isPressed())) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getModel().isPressed()
                            ? Theme.FUNCTION_PRESSED : Theme.FUNCTION_HOVER);
                    g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 4, 4);
                } finally {
                    g2.dispose();
                }
            }
            super.paintComponent(graphics);
        }
    }
}
