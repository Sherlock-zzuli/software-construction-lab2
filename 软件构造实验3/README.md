# Java Swing 计算器（实验3）

本项目是《软件构造》实验3的完整实现：参照 Windows 11 计算器标准模式，用
Java Swing 完成顶部栏、显示区、记忆行、功能键区和数字键盘区，并以独立计算
引擎实现四则运算、百分号、一元运算、记忆、历史和键盘输入，配套 JUnit 4
单元测试、PlantUML 类图和本机真实运行截图。

## 1. 功能

- 四则运算：加、减、乘、除，立即执行、从左到右，不按数学优先级。
- 重复等号：连续按 `=` 重复上一次运算符和右操作数。
- 小数与正负号：同一输入只允许一个小数点；`±` 切换当前输入或结果符号。
- 百分号：加减法按左操作数取百分比，乘除法把当前值除以 100。
- 一元运算：倒数、平方、平方根；0 的倒数提示“无法除以零”，负数开方
  提示“无效输入”。
- 清除：`C` 清除当前计算但保留记忆；`CE` 只清当前输入；`⌫` 删除末位。
- 错误态：除零、负数开方、16 位整数溢出均显示中文提示，除 `C`、`CE`
  外按键无效。
- 精度：BigDecimal + MathContext(16, HALF_UP)，去掉末尾零，整数超过
  16 位判定为溢出。
- 记忆：MS、MR、M+、M-、MC、M▾；有记忆时显示区左上角显示蓝色 `M`。
- 历史：每次按等号记录“表达式 = 结果”，最多 50 条，新的在上；历史面板
  非模态，点击条目可把结果取回主显示，支持清空。
- 键盘：`0`–`9`、`.`、`+`、`-`、`*`、`/`、`Enter`、`Esc`、`Backspace`、
  `Delete`、`%`、`F9`，使用 InputMap/ActionMap 绑定，不使用全局键盘钩子。
- 界面：默认 420×680，最小 360×600，可缩放；BorderLayout + GridLayout，
  4px 圆角键帽、悬停/按下变色，窗口图标由代码绘制。

## 2. 目录结构

```text
软件构造实验3/
├─ src/calc/core/                 计算核心（不依赖 Swing）
│  ├─ CalculatorEngine.java      状态机与按键语义
│  ├─ Operator.java              四则运算符
│  ├─ NumberFormatter.java       16 位有效数字格式化与溢出检查
│  ├─ HistoryEntry.java          一条历史记录
│  └─ HistoryManager.java        最多 50 条历史
├─ src/calc/ui/                   界面层（不含计算规则）
│  ├─ CalculatorFrame.java       主窗口、命令分发、键盘绑定
│  ├─ DisplayPanel.java          表达式与主显示
│  ├─ MemoryBar.java             记忆键行
│  ├─ KeypadPanel.java           6×4 键区
│  ├─ TopBar.java                菜单、模式、历史按钮
│  ├─ HistoryDialog.java         非模态历史面板
│  ├─ CalcButton.java            自绘圆角按钮
│  └─ Theme.java                 颜色、字体、窗口图标
├─ src/calc/app/CalculatorApp.java  程序入口
├─ test/calc/core/                4 个 JUnit 测试类、65 个测试方法
├─ lib/                           junit-4.13.2.jar、hamcrest-core-1.3.jar
├─ uml/                           2 个 .puml 源文件与 2 张 PNG 类图
├─ screenshots/                   图3~图11 真实截图与 manifest.md
├─ tools/                         截图工具、控制台捕获脚本
├─ compile.bat / run.bat / test.bat
└─ README.md
```

## 3. 环境要求

- Windows 10/11，JDK 17（本机验证版本 OpenJDK 17.0.20.1）
- JUnit 4.13.2 与 hamcrest-core-1.3 已放入 `lib/`
- 不需要额外 Swing 依赖

## 4. 编译、运行与测试

双击脚本，或在项目根目录执行：

```bat
compile.bat
run.bat
test.bat
```

对应的命令行等价形式：

```bat
javac -encoding UTF-8 -sourcepath src -d build\classes src\calc\app\CalculatorApp.java
java -Dfile.encoding=UTF-8 -cp build\classes calc.app.CalculatorApp
javac -encoding UTF-8 -cp "build\classes;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" -d build\test-classes test\calc\core\*.java
java -Dfile.encoding=UTF-8 -cp "build\classes;build\test-classes;lib\junit-4.13.2.jar;lib\hamcrest-core-1.3.jar" org.junit.runner.JUnitCore calc.core.CalculatorEngineTest calc.core.PercentBehaviorTest calc.core.NumberFormatterTest calc.core.MemoryHistoryTest
```

`test.bat` 真实运行的最终输出为：

```text
OK (65 tests)

ALL TESTS PASSED.
```

## 5. 测试设计

| 测试类 | 方法数 | 覆盖重点 |
|---|---:|---|
| CalculatorEngineTest | 32 | 四则、立即执行、连续运算、重复等号、小数、负号、退格/C/CE、一元运算、错误态、16 位输入、溢出、表达式 |
| PercentBehaviorTest | 8 | 加/减/乘/除四种百分号语义、等号前显示、重复等号 |
| NumberFormatterTest | 12 | 尾零、HALF_UP、零、16 位整数、17 位溢出、小数、科学计数法、解析与计数 |
| MemoryHistoryTest | 13 | 记忆存取/加减/清除/跨 C 保留、历史记录、50 条上限、清空、回填 |
| **合计** | **65** | 全部通过 |

所有期望值均按 Windows 标准模式语义人工计算后写成常量，不调用引擎自身
推算。测试覆盖的核心规则与界面无关，可以直接在无图形环境下运行。

## 6. 真实截图

报告图3~图11 均为 2026-11-30 在本机 Windows 11（1493×933 物理分辨率，
100% 缩放）真实运行捕获：

- 图3~图9：`tools/ScreenshotHarness.java` 启动真实 `CalculatorFrame`，在
  EDT 上通过按钮 `doClick()` 触发事件，再用 `java.awt.Robot` 截取屏幕
  窗口（含 Windows 标题栏），按窗口可见边界去除透明缩放边框。
- 图10：`cmd /k` 启动 `tools/junit_capture_k.bat`，真实运行 `.\test.bat
  -batch`，用 `tools/capture_window.ps1` 的 Win32 `CopyFromScreen` 截取。
- 图11：在课程远程仓库的临时克隆中提交实验3子目录，真实执行
  `git remote -v`、`git branch --show-current`、`git log --oneline -3` 和
  `git push origin main` 后截取。

每张图的 SHA-256、分辨率、窗口标题和捕获时间见
`screenshots/manifest.md`。截图未进行拼接、加字、P图或生成式重绘。

## 7. 设计说明

- 核心与界面分离：`calc.core` 不导入任何 `javax.swing`；`CalculatorFrame`
  的监听器只把按钮/键盘命令转给 `CalculatorEngine`，再读取
  `getDisplayText()`、`getExpressionText()` 刷新界面。
- 状态机：`entry`、`accumulator`、`pendingOperator`、`lastOperand`、
  `lastOperator`、`errorState`、`memory` 共同描述当前计算；立即执行语义
  在按下下一个运算符时结算，重复等号复用最后的运算符与右操作数。
- 精度：所有结果先以 MathContext(16, HALF_UP) 舍入，再由
  `NumberFormatter` 去掉末尾零并检查整数位数，不直接格式化 `double`。
- 键帽：`CalcButton` 自绘 4px 圆角、1px 边框和悬停/按下背景；`GridLayout`
  保证 6×4 键区随窗口缩放；字体使用 point 单位，高 DPI 下由 Java 统一缩放。

## 8. 远程仓库

实验3工程位于课程远程仓库的 `软件构造实验3/` 子目录，与仓库中已有内容
并列保存，未覆盖原有文件：

<https://github.com/Sherlock-zzuli/software-construction-lab2>

分支：`main`。

## 9. 说明

本项目的截图仅用于《软件构造》实验3报告，均来自本机真实程序运行。系统
计算器没有出现在任何报告截图中，也没有被用来替代本程序截图。
