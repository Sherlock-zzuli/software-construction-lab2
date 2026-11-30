package calc.ui;

import calc.core.HistoryEntry;
import calc.core.HistoryManager;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * 非模态历史记录面板。
 *
 * <p>最新记录显示在顶部，单击一条记录会把它的结果回填主显示；面板不阻塞
 * 主窗口，可以边看历史边继续计算。支持一键清空全部历史。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class HistoryDialog extends JDialog {

    private final HistoryManager historyManager;
    private final Consumer<HistoryEntry> selectionHandler;
    private final DefaultListModel<HistoryEntry> model = new DefaultListModel<>();
    private final JList<HistoryEntry> list = new JList<>(model);
    private final JLabel countLabel = new JLabel();

    /**
     * 创建历史面板。
     *
     * @param owner            主窗口
     * @param historyManager   历史管理器
     * @param selectionHandler 选中记录时的回调
     */
    public HistoryDialog(JFrame owner, HistoryManager historyManager,
                         Consumer<HistoryEntry> selectionHandler) {
        super(owner, "历史记录", false);
        this.historyManager = historyManager;
        this.selectionHandler = selectionHandler;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setIconImage(owner.getIconImage());
        setSize(390, 470);
        setMinimumSize(new Dimension(340, 360));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));
        JLabel title = new JLabel("历史记录");
        title.setFont(Theme.uiFont(Font.BOLD, 17));
        title.setForeground(Theme.TEXT);
        countLabel.setFont(Theme.uiFont(Font.PLAIN, 12));
        countLabel.setForeground(Theme.MUTED_TEXT);
        header.add(title, BorderLayout.WEST);
        header.add(countLabel, BorderLayout.EAST);

        list.setFont(Theme.uiFont(Font.PLAIN, 14));
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(34);
        list.setBackground(Color.WHITE);
        list.setForeground(Theme.TEXT);
        list.setCellRenderer(new HistoryRenderer());
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int index = list.locationToIndex(event.getPoint());
                if (index >= 0 && index < model.size()) {
                    Rectangle cellBounds = list.getCellBounds(index, index);
                    if (cellBounds == null || !cellBounds.contains(event.getPoint())) {
                        return;
                    }
                    list.setSelectedIndex(index);
                    selectionHandler.accept(model.get(index));
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(Theme.BACKGROUND);
        JButton clearButton = createFooterButton("清空");
        JButton closeButton = createFooterButton("关闭");
        clearButton.addActionListener(event -> {
            historyManager.clear();
            refresh();
        });
        closeButton.addActionListener(event -> dispose());
        footer.add(clearButton);
        footer.add(closeButton);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        refresh();
    }

    /**
     * 重新读取历史列表并刷新条数。
     */
    public void refresh() {
        model.clear();
        for (HistoryEntry entry : historyManager.getEntries()) {
            model.addElement(entry);
        }
        int count = model.size();
        countLabel.setText(count == 0 ? "暂无记录" : count + " 条记录");
        if (count == 0) {
            list.clearSelection();
        }
        repaint();
    }

    /**
     * 把面板放在主窗口右侧；右侧空间不足时放在左侧或屏幕内。
     *
     * @param owner 主窗口
     */
    public void placeBeside(JFrame owner) {
        Rectangle screen = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        int x = owner.getX() + owner.getWidth() + 16;
        int y = owner.getY() + 24;
        if (x + getWidth() > screen.width - 12) {
            x = owner.getX() - getWidth() - 16;
        }
        if (x < 12) {
            x = Math.max(12, owner.getX() + (owner.getWidth() - getWidth()) / 2);
        }
        if (y + getHeight() > screen.height - 12) {
            y = Math.max(12, screen.height - getHeight() - 12);
        }
        setLocation(x, y);
    }

    private JButton createFooterButton(String text) {
        JButton button = new JButton(text);
        button.setFont(Theme.uiFont(Font.PLAIN, 13));
        button.setFocusPainted(false);
        button.setBackground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 16, 5, 16)));
        return button;
    }

    /**
     * 历史记录列表渲染器，保持表达式与结果的完整文本。
     */
    private static final class HistoryRenderer extends DefaultListCellRenderer {

        @Override
        public java.awt.Component getListCellRendererComponent(JList<?> list,
                                                               Object value,
                                                               int index,
                                                               boolean selected,
                                                               boolean focus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, selected, focus);
            label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            label.setFont(Theme.digitFont(Font.PLAIN, 14));
            if (!selected) {
                label.setBackground(Color.WHITE);
                label.setForeground(Theme.TEXT);
            }
            return label;
        }
    }
}
