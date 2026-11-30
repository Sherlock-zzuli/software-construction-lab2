package calc.app;

import calc.ui.CalculatorFrame;
import calc.ui.Theme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Font;

/**
 * 计算器程序入口。
 *
 * <p>在事件分发线程上安装 Windows 系统外观、统一字体，然后创建主窗口。
 * 程序不启动任何后台计算线程，所有 Swing 操作都在 EDT 上完成。</p>
 *
 * @author 徐星宇
 * @version 1.0
 */
public final class CalculatorApp {

    private CalculatorApp() {
    }

    /**
     * 程序主方法。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args) {
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            CalculatorFrame frame = new CalculatorFrame();
            frame.setVisible(true);
        });
    }

    private static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            System.err.println("系统外观不可用，使用默认外观：" + ex.getMessage());
        }
        Font uiFont = Theme.uiFont(Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("MenuItem.font", uiFont);
        UIManager.put("PopupMenu.font", uiFont);
        UIManager.put("OptionPane.messageFont", uiFont);
        UIManager.put("OptionPane.buttonFont", uiFont);
        UIManager.put("List.font", uiFont);
        UIManager.put("ToolTip.font", Theme.uiFont(Font.PLAIN, 12));
        UIManager.put("OptionPane.okButtonText", "确定");
        UIManager.put("OptionPane.cancelButtonText", "取消");
    }
}
