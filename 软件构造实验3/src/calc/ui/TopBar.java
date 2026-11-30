package calc.ui;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 顶部栏。
 *
 * <p>左侧是菜单按钮，中间显示当前模式“标准”和小计算器图标，右侧是历史
 * 按钮。菜单中的科学模式置灰，并明确提示本实验仅实现标准模式。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class TopBar extends JPanel {

    private final JButton historyButton;
    private final Runnable aboutAction;
    private final Runnable exitAction;

    /**
     * 创建顶部栏。
     *
     * @param historyAction 打开历史记录的动作
     * @param aboutAction   打开“关于”的动作
     * @param exitAction    退出动作
     */
    public TopBar(Runnable historyAction, Runnable aboutAction, Runnable exitAction) {
        super(new BorderLayout());
        this.aboutAction = aboutAction;
        this.exitAction = exitAction;
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(0, 44));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setBorder(BorderFactory.createEmptyBorder(2, 8, 0, 8));

        JButton menuButton = createFlatButton("", "主菜单");
        menuButton.setIcon(new MenuIcon());
        menuButton.setPreferredSize(new Dimension(38, 34));
        JPopupMenu menu = buildMenu();
        menuButton.addActionListener(event ->
                menu.show(menuButton, 0, menuButton.getHeight()));

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        center.setOpaque(false);
        JLabel iconLabel = new JLabel(new CalculatorIcon());
        JLabel modeLabel = new JLabel("标准");
        modeLabel.setFont(Theme.uiFont(Font.PLAIN, 14));
        modeLabel.setForeground(Theme.TEXT);
        center.add(iconLabel);
        center.add(modeLabel);

        historyButton = createFlatButton("历史", "查看历史记录");
        historyButton.setFont(Theme.uiFont(Font.PLAIN, 13));
        historyButton.setPreferredSize(new Dimension(64, 34));
        historyButton.addActionListener(event -> historyAction.run());

        add(menuButton, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        add(historyButton, BorderLayout.EAST);
    }

    /**
     * 返回历史按钮，供截图工具通过真实按钮事件打开历史面板。
     *
     * @return 历史按钮
     */
    public JButton getHistoryButton() {
        return historyButton;
    }

    private JPopupMenu buildMenu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setFont(Theme.uiFont(Font.PLAIN, 13));

        JMenuItem standard = new JMenuItem("标准");
        standard.setFont(Theme.uiFont(Font.PLAIN, 13));
        standard.setEnabled(true);

        JMenuItem scientific = new JMenuItem("科学（本实验仅实现标准模式）");
        scientific.setFont(Theme.uiFont(Font.PLAIN, 13));
        scientific.setEnabled(false);

        JMenuItem about = new JMenuItem("关于");
        about.setFont(Theme.uiFont(Font.PLAIN, 13));
        about.addActionListener(event -> aboutAction.run());

        JMenuItem exit = new JMenuItem("退出");
        exit.setFont(Theme.uiFont(Font.PLAIN, 13));
        exit.addActionListener(event -> exitAction.run());

        menu.add(standard);
        menu.add(scientific);
        menu.addSeparator();
        menu.add(about);
        menu.addSeparator();
        menu.add(exit);
        return menu;
    }

    private JButton createFlatButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFont(Theme.uiFont(Font.PLAIN, 16));
        button.setForeground(Theme.TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentY(Component.CENTER_ALIGNMENT);
        return button;
    }

    /**
     * 三条横线的菜单图标，避免某些字体把 ☰ 显示成方框。
     */
    private static final class MenuIcon implements Icon {

        private static final int WIDTH = 18;
        private static final int HEIGHT = 14;

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEXT);
                g2.fillRoundRect(x + 1, y + 2, WIDTH - 2, 2, 2, 2);
                g2.fillRoundRect(x + 1, y + 6, WIDTH - 2, 2, 2, 2);
                g2.fillRoundRect(x + 1, y + 10, WIDTH - 2, 2, 2, 2);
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

    /**
     * 用代码绘制的小计算器图标，避免依赖外部图片资源。
     */
    private static final class CalculatorIcon implements Icon {
        private static final int SIZE = 19;

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x5C5C5C));
                g2.drawRoundRect(x + 1, y, SIZE - 2, SIZE - 1, 4, 4);
                g2.fillRoundRect(x + 3, y + 2, SIZE - 6, 4, 1, 1);
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        g2.fillRect(x + 4 + column * 4, y + 9 + row * 3, 3, 2);
                    }
                }
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return SIZE;
        }

        @Override
        public int getIconHeight() {
            return SIZE;
        }
    }
}
