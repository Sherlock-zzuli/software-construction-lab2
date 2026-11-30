# 实验3 截图清单

所有截图均由本机 Windows 11 真实运行窗口捕获，未进行拼接、加字、P图或生成式重绘。程序截图在 EDT 上通过按钮 doClick() 触发真实事件后用 java.awt.Robot 截取；控制台截图用 Win32 CopyFromScreen 截取。

| 图号 | 文件名 | 内容 | 捕获时间 | 窗口标题 | 分辨率 | 捕获方式 | SHA-256 |
|---|---|---|---|---|---|---|---|
| 图3 | `03-main.png` | 主界面默认状态：表达式为空、主显示 0、键区与记忆行完整 | 2026-11-30T22:26:43+08:00 | 计算器（实验3） | 406×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，按窗口可见边界截取 | `b4a43ca7b5d5834ce20e88058147ab2174ee6bb4ef4168f0ba231b31f1d383d5` |
| 图4 | `04-arithmetic.png` | 四则运算：1234 + 5678 = 6912 | 2026-11-30T22:27:20+08:00 | 计算器（实验3） | 406×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，按窗口可见边界截取 | `abf38a57a3f75a65ccb2fea7e555fbee7fd0e6f13b27edd478a416c67ddb6888` |
| 图5 | `05-decimal-negative.png` | 小数与负数：12.5 × 4 = 50，再按 ± 得 -50 | 2026-11-30T22:27:25+08:00 | 计算器（实验3） | 406×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，按窗口可见边界截取 | `e2925a02367dad37b95fbff7c4e487a4b5f7f324d8661042ce569932509d510a` |
| 图6 | `06-percent.png` | 百分号与连续等号：主显示 220，历史记录含 1 + 2 = 3、3 + 2 = 5 | 2026-11-30T22:48:30+08:00 | 计算器（实验3）、历史记录 | 796×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，主窗口与历史面板可见边界并集 | `cc38f1f3054700003f9625443c7c74a720c13e7b86d8d9fe8e21612cf73b0a13` |
| 图7 | `07-divide-zero.png` | 除零错误：50 ÷ 0 显示“无法除以零”，仅 C/CE 可用 | 2026-11-30T22:27:36+08:00 | 计算器（实验3） | 406×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，按窗口可见边界截取 | `5129dbea2baec26bfecbdad5368c8b9b646a353416be0a85efe0e303a769a507` |
| 图8 | `08-memory.png` | 记忆：25 存入、加 5、MR 取回 30，显示 M 标记 | 2026-11-30T22:27:41+08:00 | 计算器（实验3） | 406×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，按窗口可见边界截取 | `620bb37ee33c7f2701b9d56421cda4a3d6e8343e9572983c56f16849d587cbb6` |
| 图9 | `09-history.png` | 历史面板：9+1=10、45÷5=9、60-15=45、20×3=60、12+8=20 | 2026-11-30T22:48:41+08:00 | 计算器（实验3）、历史记录 | 796×673 | ScreenshotHarness：EDT doClick + java.awt.Robot，主窗口与历史面板可见边界并集 | `b455521a1f4cd8ae3c5bb7e1aaeb370556503ed858fa2571d02ef32df437ce61` |
| 图10 | `10-junit.png` | JUnit 真实运行：cmd 回显 .\test.bat -batch，输出 OK (65 tests) | 2026-11-30T22:47:24+08:00 | 实验3 JUnit 测试 | 812×458 | Win32 CopyFromScreen：cmd /k + CaptureWindow（GetWindowRect/GetClientRect） | `3cc7b8d1dd6ddd759d4f4e33e5b9bc7c5e939183ddb4071d153dbd449324b7c3` |

说明：图11 在真实 `git push` 完成后追加；最终报告与压缩包中的本文件包含全部 9 张截图。
