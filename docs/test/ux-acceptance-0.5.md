# 验收记录：题目速读 0.5-vision-ocr（真机）

- 日期：2026-12-19
- 设备：vivo V2309A / Android 16 / 1260×2800（adb 序列号 `10AE3T115T005RJ`）
- 安装包：`build/PracticeReader-0.5-vision-ocr-arm64.apk`（versionCode 6 / versionName 0.5-vision-ocr，arm64-v8a，debug 签名）
- 环境：微信小程序「考试系统」在前台；`adb reverse tcp:7863 tcp:7863` 指向本机 ZeroGate（`http://127.0.0.1:7863/v1`，模型 `gemini-3-flash`，API Key 由环境变量提供，不入库）
- 执行方式：ux-tester 首轮因外部模型限流中断，仅落了基线截图；其余场景由主控在真机上以 `adb shell input tap/text/keyevent` + `adb exec-out screencap -p` 逐条执行并截图取证。

## 结果总览

| # | 场景 | 结果 | 证据 |
|---|---|---|---|
| 1 | 启动/基线：小程序 + 悬浮窗 6 按钮（读屏/读多页/截屏识题/样例核对/粘贴文字/关闭） | PASS | `shots-0.5/00-baseline.png` |
| 2 | 点「截屏识题」：`AccessibilityService.takeScreenshot()` 成功，诊断文案「原图 1260x2800，缩放 1/1 → 1260x2800，JPEG 148 KB，质量 85」；面板出现，地址/模型已从 SharedPreferences 回填 | PASS | `shots-0.5/01-capture-panel.png` |
| 3 | 未勾选「接受通过局域网/本机明文 HTTP…」点发送：左消息区显示「地址无效，或 HTTP 未确认同意」，不发请求 | PASS | `shots-0.5/02-no-consent.png` |
| 4 | 清空模型 ID 点发送：显示「请填写模型 ID 和提示词」，不发请求 | PASS | `shots-0.5/03-empty-model.png` |
| 5 | 填密钥（不回显? 实际为密码圆点）+ 勾选同意 + 点「发送截图给视觉模型」：先显示「请求中…」，约 3–4 秒后返回「根据您提供的图片，为您识别并解答题目如下：1. 单选题…题目/选项 A-D…正确选项：B. 脾；依据：五行中肝属木，木克土，我克者为“所胜”，土对应的脏腑为脾」 | PASS | `shots-0.5/04-key-filled.png`, `shots-0.5/05-answer-scrolled.png` |
| 6 | 重开面板：地址 `http://127.0.0.1:7863/v1` 与模型 `gemini-3-flash` 已持久化；密钥字段为空（`SharedPreferences("endpoint")` 只存 base/model，`run-as` 读 `shared_prefs/endpoint.xml` 确认无 key） | PASS | `shots-0.5/06-prefilled-address-model.png` |
| 7 | 面板「关闭」：覆盖窗移除、悬浮窗 chip 重新出现（在桌面观察到 6 按钮 chip） | PASS | `shots-0.5/07-chip-restored-on-launcher.png` |
| 8 | 在微信主界面点「读屏」：进入文本预览（该面板带 `FLAG_SECURE`，因此 `screencap` 看到中间黑块是预期）；关闭后回到微信，不崩溃；`logcat -b crash` 无 `app.practice` 记录；进程 pid 27988 存活 | PASS（黑块为预期） | `shots-0.5/08-read-nodes-panel-secure-black.png` |
| 9 | 连续多次点击截屏识题（launcher 场景）：二次截屏成功，JPEG 181 KB，质量 85；无异常 | PASS | `shots-0.5/01-capture-panel.png` 前后对比 |
| 10 | 返回/切桌面（Launcher 前台）时：悬浮窗仍在，`截屏识题` 对桌面也能成功截屏并展示面板 | PASS | `shots-0.5/07-chip-restored-on-launcher.png` |

## 缺陷 / 观察项

| 严重级 | 描述 | 复现步骤 | 期望 | 实际 | 备注 |
|---|---|---|---|---|---|
| P2 | 面板内输入框容易点错（地址/模型/密钥/提示词四个输入区上下紧邻，键盘弹出后视野变化大；首次测试时地址栏被误输入模型名，只能全删重输） | 点「截屏识题」→ 点第一输入框 → 键盘弹起后直接 input text | 输入聚焦明确、回填正确 | 实际点到了提示词/地址之间的位置，输入落到提示词框 | 测试操作问题为主，UI 可优化（可给各输入框加 label 或自动滚动） |
| P2 | 截屏/识屏后第一次截图出现「大块黑块」是 `screencap` 对带 `FLAG_SECURE` 的 overlay 面板/受保护窗口的正常表现；需在文档中明确「黑屏 ≠ 截屏失败」 | `screencap` 时如果悬浮窗预览面板（FLAG_SECURE）在最上层 | 无 | 图上黑块但实际面板内容正常显示在设备上 | 已在 `docs/VISION-OCR.md` 写入「不恢复黑屏截图」 |
| P3 | 应用内文本预览面板（读屏/粘贴文字/发送给 ZeroGate）仍保留 `FLAG_SECURE`，与 0.5 新增的视觉预览面板（无 FLAG_SECURE，便于调试/截图）不一致 | 点「读屏」 | 统一策略 | 旧面板黑屏（安全），新面板可截 | 考虑统一，但旧面板含用户文本，保留 FLAG_SECURE 合理 |
| P3 | 状态栏/通知栏有时会在截图面板中出现；面板高度自适应，结果区较长时需滚动 | — | — | — | 不影响功能 |

## 结论

- 0.5 主链路（截屏 → 预览确认 → 显式发送 → VLM 返回答案）在真机上 10/10 场景可达，无 P0/P1 缺陷。
- 仍为调试签名、仅 arm64-v8a；升级自 v0.3 需先卸载（签名不一致）。
- 未验证：多页题目连续截屏、`takeScreenshotOfWindow` 只截小程序窗口、`FLAG_SECURE` 页面错误码（2=无权限/3=间隔过短/5=无效窗口/6=受保护）在真机上的触发文案（代码已按 AOSP 常量映射）。
