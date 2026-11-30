package calc.ui;

import calc.core.CalculatorEngine;
import calc.core.HistoryEntry;
import calc.core.Operator;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/**
 * 计算器主窗口。
 *
 * <p>窗口只负责组件布局、按钮/键盘事件到引擎命令的转发以及界面刷新，
 * 不包含任何数值规则。所有按钮监听都通过 {@link CalculatorEngine} 完成
 * 计算，再用显示区、记忆行和历史面板展示结果。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public class CalculatorFrame extends JFrame {

    private final CalculatorEngine engine = new CalculatorEngine();
    private final DisplayPanel displayPanel = new DisplayPanel();
    private final KeypadPanel keypadPanel;
    private final MemoryBar memoryBar;
    private final TopBar topBar;
    private HistoryDialog historyDialog;
    private int keyBindingIndex;

    /**
     * 创建并初始化计算器窗口。
     */
    public CalculatorFrame() {
        super("计算器（实验3）");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(Theme.createAppIcon());
        setMinimumSize(new Dimension(360, 600));
        setSize(420, 680);
        setLocationRelativeTo(null);

        keypadPanel = new KeypadPanel(this::performCommand);
        memoryBar = new MemoryBar(this::performCommand);
        topBar = new TopBar(this::openHistory, this::showAbout, this::exitApplication);

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setBackground(Theme.BACKGROUND);
        north.add(topBar);
        north.add(displayPanel);
        north.add(memoryBar);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(north, BorderLayout.NORTH);
        root.add(keypadPanel, BorderLayout.CENTER);
        setContentPane(root);

        installKeyboardBindings();
        refreshUi();
    }

    /**
     * 通过真实按钮触发命令，供截图工具和界面自检使用。
     *
     * <p>本方法必须在事件分发线程上调用。找不到按钮时抛出异常，避免
     * 截图工具静默截到错误状态。</p>
     *
     * @param command 按钮命令
     */
    public void clickButton(String command) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("clickButton 必须在 EDT 上调用");
        }
        if ("history".equals(command)) {
            topBar.getHistoryButton().doClick();
            return;
        }
        JButton memoryButton = memoryBar.getButton(command);
        if (memoryButton != null) {
            memoryButton.doClick();
            return;
        }
        JButton keypadButton = keypadPanel.getButton(command);
        if (keypadButton == null) {
            throw new IllegalArgumentException("未知按钮命令：" + command);
        }
        keypadButton.doClick();
    }

    /**
     * 返回主显示文本，供截图工具确认真实计算状态。
     *
     * @return 主显示文本
     */
    public String displayText() {
        return displayPanel.getDisplayText();
    }

    /**
     * 打开非模态历史面板。面板已经打开时只刷新并置前。
     */
    public void openHistory() {
        if (historyDialog != null && historyDialog.isDisplayable()) {
            historyDialog.refresh();
            historyDialog.toFront();
            return;
        }
        historyDialog = new HistoryDialog(this, engine.getHistoryManager(), entry -> {
            engine.recallHistory(entry.getResultValue());
            refreshUi();
        });
        historyDialog.placeBeside(this);
        historyDialog.setVisible(true);
    }

    private void performCommand(String command) {
        if (command.startsWith("digit:")) {
            engine.inputDigit(command.charAt("digit:".length()));
        } else if (command.startsWith("op:")) {
            engine.setOperator(Operator.valueOf(command.substring("op:".length())));
        } else {
            switch (command) {
                case "dot":
                    engine.inputDot();
                    break;
                case "equals":
                    engine.equals();
                    break;
                case "percent":
                    engine.percent();
                    break;
                case "reciprocal":
                    engine.reciprocal();
                    break;
                case "square":
                    engine.square();
                    break;
                case "sqrt":
                    engine.sqrt();
                    break;
                case "toggleSign":
                    engine.toggleSign();
                    break;
                case "backspace":
                    engine.backspace();
                    break;
                case "clear":
                    engine.clear();
                    break;
                case "clearEntry":
                    engine.clearEntry();
                    break;
                case "MC":
                    engine.memoryClear();
                    break;
                case "MR":
                    engine.memoryRecall();
                    break;
                case "M+":
                    engine.memoryAdd();
                    break;
                case "M-":
                    engine.memorySubtract();
                    break;
                case "MS":
                    engine.memoryStore();
                    break;
                case "M▾":
                    showMemoryMenu();
                    break;
                default:
                    throw new IllegalArgumentException("未知命令：" + command);
            }
        }
        refreshUi();
    }

    private void refreshUi() {
        displayPanel.updateDisplay(engine.getDisplayText(), engine.getExpressionText(),
                engine.hasMemory());
        memoryBar.setState(engine.hasMemory(), engine.isError());
        keypadPanel.setErrorState(engine.isError());
        if (historyDialog != null && historyDialog.isDisplayable()) {
            historyDialog.refresh();
        }
    }

    private void showMemoryMenu() {
        JPopupMenu menu = new JPopupMenu();
        if (engine.hasMemory()) {
            JMenuItem value = new JMenuItem("记忆：" + engine.getMemoryText());
            value.setEnabled(false);
            value.setFont(Theme.digitFont(Font.PLAIN, 13));
            menu.add(value);
            menu.addSeparator();
            JMenuItem clear = new JMenuItem("清除记忆（MC）");
            clear.setFont(Theme.uiFont(Font.PLAIN, 13));
            clear.addActionListener(event -> {
                engine.memoryClear();
                refreshUi();
            });
            menu.add(clear);
        } else {
            JMenuItem empty = new JMenuItem("暂无记忆");
            empty.setEnabled(false);
            empty.setFont(Theme.uiFont(Font.PLAIN, 13));
            menu.add(empty);
        }
        JButton invoker = memoryBar.getButton("M▾");
        menu.show(invoker, 0, -menu.getPreferredSize().height - 4);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
                "计算器（实验3）\n"
                        + "Java Swing 仿 Windows 11 计算器标准模式\n"
                        + "支持四则运算、百分号、一元运算、记忆、历史与键盘输入。",
                "关于", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exitApplication() {
        dispose();
        System.exit(0);
    }

    private void installKeyboardBindings() {
        bind(KeyStroke.getKeyStroke('0'), "digit:0");
        bind(KeyStroke.getKeyStroke('1'), "digit:1");
        bind(KeyStroke.getKeyStroke('2'), "digit:2");
        bind(KeyStroke.getKeyStroke('3'), "digit:3");
        bind(KeyStroke.getKeyStroke('4'), "digit:4");
        bind(KeyStroke.getKeyStroke('5'), "digit:5");
        bind(KeyStroke.getKeyStroke('6'), "digit:6");
        bind(KeyStroke.getKeyStroke('7'), "digit:7");
        bind(KeyStroke.getKeyStroke('8'), "digit:8");
        bind(KeyStroke.getKeyStroke('9'), "digit:9");
        bind(KeyStroke.getKeyStroke('.'), "dot");
        bind(KeyStroke.getKeyStroke('+'), "op:ADD");
        bind(KeyStroke.getKeyStroke('-'), "op:SUBTRACT");
        bind(KeyStroke.getKeyStroke('*'), "op:MULTIPLY");
        bind(KeyStroke.getKeyStroke('/'), "op:DIVIDE");
        bind(KeyStroke.getKeyStroke('%'), "percent");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "equals");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "backspace");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "clearEntry");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "toggleSign");

        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0, 0), "digit:0");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD1, 0), "digit:1");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD2, 0), "digit:2");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD3, 0), "digit:3");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD4, 0), "digit:4");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD5, 0), "digit:5");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD6, 0), "digit:6");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD7, 0), "digit:7");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD8, 0), "digit:8");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD9, 0), "digit:9");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_DECIMAL, 0), "dot");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, 0), "op:ADD");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, 0), "op:SUBTRACT");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_MULTIPLY, 0), "op:MULTIPLY");
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_DIVIDE, 0), "op:DIVIDE");
    }

    private void bind(KeyStroke keyStroke, String command) {
        JRootPane rootPane = getRootPane();
        String actionKey = "calc-key-" + (++keyBindingIndex);
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, actionKey);
        rootPane.getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                performCommand(command);
            }
        });
    }
}
