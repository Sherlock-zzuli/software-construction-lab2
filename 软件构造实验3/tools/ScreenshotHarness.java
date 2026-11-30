package calc.tools;

import calc.ui.CalculatorFrame;
import calc.ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 实验3截图工具（仅用于实验报告，不参与主程序编译）。
 *
 * <p>启动真实的 {@link CalculatorFrame}，在事件分发线程上通过
 * {@code doClick()} 触发真实按钮，等待界面稳定后用 {@link Robot}
 * 截取包含 Windows 标题栏的屏幕区域。所有数值都由真实计算引擎产生，
 * 不进行任何离屏绘制、拼接或后期修改。</p>
 *
 * <p>用法：{@code java calc.tools.ScreenshotHarness <mode> <outputDir>}，
 * mode 支持 main、arithmetic、decimal、percent、divide-zero、memory、
 * history。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class ScreenshotHarness {

    private static CalculatorFrame frame;
    private static Robot robot;
    private static File outputDir;

    private ScreenshotHarness() {
    }

    /**
     * 程序入口。
     *
     * @param args 第一个参数为模式，第二个参数为输出目录
     * @throws Exception 初始化或截图失败时抛出
     */
    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "main";
        outputDir = new File(args.length > 1 ? args[1] : "screenshots");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IllegalStateException("无法创建截图目录：" + outputDir.getAbsolutePath());
        }
        robot = new Robot();
        robot.setAutoDelay(50);

        SwingUtilities.invokeAndWait(() -> {
            installLookAndFeel();
            frame = new CalculatorFrame();
            frame.setVisible(true);
        });
        Thread.sleep(1200);

        switch (mode) {
            case "main":
                captureFrame("03-main.png");
                break;
            case "arithmetic":
                type("1234");
                click("op:ADD");
                type("5678");
                click("equals");
                captureFrame("04-arithmetic.png");
                break;
            case "decimal":
                type("12.5");
                click("op:MULTIPLY");
                type("4");
                click("equals");
                click("toggleSign");
                captureFrame("05-decimal-negative.png");
                break;
            case "percent":
                type("1");
                click("op:ADD");
                type("2");
                click("equals");
                click("equals");
                click("clear");
                type("200");
                click("op:ADD");
                type("10");
                click("percent");
                click("equals");
                click("history");
                Thread.sleep(900);
                arrangeHistorySidecar();
                captureUnion("06-percent.png");
                break;
            case "divide-zero":
                type("50");
                click("op:DIVIDE");
                type("0");
                click("equals");
                captureFrame("07-divide-zero.png");
                break;
            case "memory":
                type("25");
                click("MS");
                click("clear");
                type("5");
                click("M+");
                click("MR");
                captureFrame("08-memory.png");
                break;
            case "history":
                prepareHistory();
                click("history");
                Thread.sleep(900);
                arrangeHistorySidecar();
                captureUnion("09-history.png");
                break;
            case "layout-check":
                printLayoutMetrics();
                break;
            case "keyboard-check":
                checkKeyboard();
                break;
            default:
                throw new IllegalArgumentException("未知截图模式：" + mode);
        }

        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
        System.out.println("截图完成：" + outputDir.getAbsolutePath());
        System.exit(0);
    }

    private static void prepareHistory() throws Exception {
        calculate("12", "op:ADD", "8", "20");
        click("clear");
        calculate("20", "op:MULTIPLY", "3", "60");
        click("clear");
        calculate("60", "op:SUBTRACT", "15", "45");
        click("clear");
        calculate("45", "op:DIVIDE", "5", "9");
        click("clear");
        calculate("9", "op:ADD", "1", "10");
    }

    /**
     * 把历史面板贴到主窗口右侧并拉满高度，截图时让两个真实窗口无缝隙拼接，
     * 避免把桌面壁纸截进报告。窗口尺寸只是用户可调整的正常属性。
     */
    private static void arrangeHistorySidecar() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible() && window != frame) {
                    window.setSize(404, 680);
                    window.setLocation(frame.getX() + 406, frame.getY());
                }
            }
        });
        Thread.sleep(600);
    }

    private static void calculate(String left, String operator, String right,
                                  String expected) throws Exception {
        type(left);
        click(operator);
        type(right);
        click("equals");
        if (!expected.equals(displayText())) {
            throw new IllegalStateException("截图序列结果不是 " + expected
                    + "，实际为 " + displayText());
        }
    }

    private static String displayText() throws Exception {
        final String[] value = new String[1];
        SwingUtilities.invokeAndWait(() -> value[0] = frame.displayText());
        return value[0];
    }

    private static void type(String text) throws Exception {
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if (character == '.') {
                click("dot");
            } else {
                click("digit:" + character);
            }
        }
    }

    private static void click(String command) throws Exception {
        SwingUtilities.invokeAndWait(() -> frame.clickButton(command));
        Thread.sleep(110);
    }

    private static void captureFrame(String fileName) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.toFront();
            frame.setAlwaysOnTop(true);
        });
        Thread.sleep(1000);
        BufferedImage image = robot.createScreenCapture(visibleBounds(frame));
        save(image, fileName);
        SwingUtilities.invokeAndWait(() -> frame.setAlwaysOnTop(false));
    }

    private static void captureUnion(String fileName) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible()) {
                    window.toFront();
                    window.setAlwaysOnTop(true);
                }
            }
        });
        Thread.sleep(1100);
        Rectangle union = null;
        for (Window window : Window.getWindows()) {
            if (window.isVisible()) {
                Rectangle bounds = visibleBounds(window);
                union = union == null ? bounds : union.union(bounds);
            }
        }
        if (union == null) {
            throw new IllegalStateException("没有可见窗口");
        }
        BufferedImage image = robot.createScreenCapture(union);
        save(image, fileName);
        SwingUtilities.invokeAndWait(() -> {
            for (Window window : Window.getWindows()) {
                if (window.isVisible()) {
                    window.setAlwaysOnTop(false);
                }
            }
        });
    }

    /**
     * 只截取窗口可见区域，去掉 Windows 11 的透明缩放边框，保留完整标题栏。
     *
     * @param window 目标窗口
     * @return 包含标题栏的屏幕矩形
     */
    private static Rectangle visibleBounds(Window window) {
        Rectangle bounds = window.getBounds();
        if (!(window instanceof javax.swing.RootPaneContainer)) {
            return bounds;
        }
        javax.swing.JRootPane root = ((javax.swing.RootPaneContainer) window).getRootPane();
        int sideBorder = Math.max(0, (bounds.width - root.getWidth()) / 2);
        int titleBar = window.getInsets().top;
        return new Rectangle(bounds.x + sideBorder, bounds.y,
                root.getWidth(), titleBar + root.getHeight());
    }

    private static void save(BufferedImage image, String fileName) throws Exception {
        File file = new File(outputDir, fileName);
        ImageIO.write(image, "png", file);
        System.out.println("已保存：" + file.getAbsolutePath()
                + "（" + image.getWidth() + "×" + image.getHeight() + "）");
    }

    private static void printLayoutMetrics() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            System.out.println("frame=" + frame.getSize());
            System.out.println("content=" + frame.getContentPane().getSize());
            frame.setSize(frame.getMinimumSize());
            frame.validate();
            System.out.println("minimum frame=" + frame.getSize());
            System.out.println("minimum content=" + frame.getContentPane().getSize());
        });
        Thread.sleep(500);
        SwingUtilities.invokeAndWait(() -> {
            frame.setSize(420, 680);
            frame.validate();
        });
    }

    /**
     * 用 java.awt.Robot 从真实键盘事件验证 InputMap/ActionMap 绑定。
     */
    private static void checkKeyboard() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            frame.toFront();
            frame.requestFocus();
            frame.setAlwaysOnTop(true);
        });
        Thread.sleep(900);
        robot.mouseMove(frame.getX() + 200, frame.getY() + 80);
        robot.mousePress(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(java.awt.event.InputEvent.BUTTON1_DOWN_MASK);
        Thread.sleep(300);

        press(KeyEvent.VK_1);
        pressWithShift(KeyEvent.VK_EQUALS);
        press(KeyEvent.VK_2);
        press(KeyEvent.VK_ENTER);
        assertDisplay("3", "键盘 1 + 2 Enter");

        press(KeyEvent.VK_ESCAPE);
        assertDisplay("0", "键盘 Esc");

        press(KeyEvent.VK_2);
        pressWithShift(KeyEvent.VK_8);
        press(KeyEvent.VK_3);
        press(KeyEvent.VK_ENTER);
        assertDisplay("6", "键盘 2 * 3 Enter");

        press(KeyEvent.VK_9);
        press(KeyEvent.VK_F9);
        assertDisplay("-9", "键盘 F9 正负号");
        press(KeyEvent.VK_BACK_SPACE);
        assertDisplay("0", "键盘 Backspace");

        press(KeyEvent.VK_2);
        press(KeyEvent.VK_0);
        press(KeyEvent.VK_0);
        pressWithShift(KeyEvent.VK_EQUALS);
        press(KeyEvent.VK_1);
        press(KeyEvent.VK_0);
        pressWithShift(KeyEvent.VK_5);
        press(KeyEvent.VK_ENTER);
        assertDisplay("220", "键盘 200 + 10% Enter");

        System.out.println("键盘验证通过：数字、四则、Enter、Esc、F9、Backspace、百分号");
        SwingUtilities.invokeAndWait(() -> frame.setAlwaysOnTop(false));
    }

    private static void press(int keyCode) throws Exception {
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
        Thread.sleep(90);
    }

    private static void pressWithShift(int keyCode) throws Exception {
        robot.keyPress(KeyEvent.VK_SHIFT);
        robot.keyPress(keyCode);
        robot.keyRelease(keyCode);
        robot.keyRelease(KeyEvent.VK_SHIFT);
        Thread.sleep(90);
    }

    private static void assertDisplay(String expected, String action) throws Exception {
        String actual = displayText();
        if (!expected.equals(actual)) {
            throw new IllegalStateException(action + " 期望显示 " + expected
                    + "，实际为 " + actual);
        }
        System.out.println(action + " -> " + actual);
    }

    private static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("系统外观不可用：" + ex.getMessage());
        }
        Font uiFont = Theme.uiFont(Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("MenuItem.font", uiFont);
        UIManager.put("PopupMenu.font", uiFont);
        UIManager.put("OptionPane.messageFont", uiFont);
        UIManager.put("OptionPane.buttonFont", uiFont);
    }
}
