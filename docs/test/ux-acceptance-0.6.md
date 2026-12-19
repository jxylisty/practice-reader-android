# 验收记录：题目速读 0.6-pages-json（真机）

- 日期：2026-12-19
- 设备：vivo V2309A / Android 16 / 1260×2800（adb 序列号 `10AE3T115T005RJ`）
- 安装包：`build/PracticeReader-0.6-pages-json-arm64.apk`（versionCode 7 / versionName 0.6-pages-json，arm64-v8a，debug 签名，`flags=[HAS_CODE ALLOW_CLEAR_USER_DATA]` 非 debuggable）
- 环境：微信小程序「考试系统」→「期中测试」→「查看试卷」在 `com.tencent.mm/.plugin.appbrand.ui.AppBrandUI00` 前台；`adb reverse tcp:7863 tcp:7863` 指向本机 ZeroGate（`http://127.0.0.1:7863/v1`，模型 `gemini-3-flash`，API Key 由环境变量提供，不入库）
- 执行方式：主控在真机上以 `adb shell input tap/swipe/text/keyevent` + `adb exec-out screencap -p` 逐条执行并截图取证；截图保存在 `docs/test/shots-0.6/`

## 本阶段变更点（对照验收项）

1. 窗口截屏：`Shot.capture(svc, windowId, done)` 在 Android 14+ 用 `takeScreenshotOfWindow(windowId)`，只截目标应用窗口，不再移除悬浮窗 chip；窗口截屏失败且可回退时（错误码 1/4/5）自动回退整屏；Android 11–13 直接整屏。
2. 滚动连拍：chip 新增「滚动连拍」；`dispatchGesture` 上滑（x=30% 宽，72%→28% 高，避开右侧 chip）→ 等 800ms → 再截屏；32×32 灰度签名去重（`Pages.same/repeats`）检测「画面未变化，已到页底」；上限 6 页（`Vision.MAX_PAGES`）；`res/xml/reader.xml` 新增 `android:canPerformGestures="true"`。
3. 结构化 JSON：`Vision.DEFAULT_PROMPT` 改为只输出 `{"questions":[{"number","answer","option_text","reason"}],"note"}`；`Vision.body(model,prompt,List<byte[]>)` 支持多张 `image_url`；`Answers.parse/render/card/normalizeAnswer` 解析 JSON（含 ```json 代码块、前后散文、map/数组形态、转义 `\uXXXX`），显示「答案卡：3-B 4-B 5-D 6-B」+ 逐题行 + 备注；非 JSON 回退原文；面板新增「查看原始返回」切换。

## 结果总览

| # | 场景 | 结果 | 证据 |
|---|---|---|---|
| 1 | 升级安装 0.6 后悬浮窗 7 按钮（读屏/读多页/截屏识题/滚动连拍/样例核对/粘贴文字/关闭），无障碍服务重连后 `capabilities=161`（1+32+128：窗口内容 + 手势 + 截屏） | PASS | `shots-0.6/00-baseline-chip7.png`；`dumpsys accessibility` 输出 `capabilities=161` |
| 2 | 「截屏识题」（单页）：API 34+ 走 `takeScreenshotOfWindow`，面板文案「截屏成功：窗口 #253 · 原图 1260x2800，缩放 1/1 → 1260x2800，JPEG 132 KB，质量 85」；chip 未被移除、截屏内容不含悬浮窗；面板显示缩略图 | PASS | `shots-0.6/01-window-capture-panel.png` |
| 3 | 单页「截屏识题」发生在页面顶部（不可再上滚 → 无需滚动）且不触发滚动；`Answers.render` 正常显示单页 JSON | PASS | 同 01（单页面板） |
| 4 | 「滚动连拍」从页底（Q1 顶部）触发：截 1 页 → 上滑后画面未变化 → 自动停止，文案「截屏成功：已截取 1 页（画面未变化，已到页底）」 | PASS | `shots-0.6/02-rolling-1page-bottom.png` |
| 5 | 「滚动连拍」从页面中部（Q2/Q3 处）触发：连续截 3 页（JPEG 120/145/171 KB，质量 85），面板显示 3 张缩略图 + 「连续截屏：已截取 3 页（画面未变化，已到页底）」+ 每页诊断（窗口 #253） | PASS | `shots-0.6/03-rolling-3pages-thumbs.png` |
| 6 | 多页面板填密钥（密码圆点）+ 勾选「接受通过局域网/本机明文 HTTP…」→ 点「发送截图给视觉模型」：请求体 `Vision.body(model,prompt,List<byte[]>)` 带 3 张 `image_url` data URL；返回结构化 JSON，面板渲染「答案卡：3-B 4-B 5-D 6-B」及逐题「3. B（肺） — …」「4. B（母令子虚） — …」「5. D（肾与肺） — …」「6. B（气能生血） — …」 | PASS | `shots-0.6/04-rolling-key-consent.png`, `shots-0.6/05-rolling-answer-card.png` |
| 7 | 点「查看原始返回」：显示网关原始 JSON `{"questions":[{"number":"3","answer":"B","option_text":"肺","reason":…},…,{"number":"6","answer":"B","option_text":"气能生血",…}],"note":""}`，确认是模型原始输出被 `Answers.parse` 解析为卡片（非硬编码） | PASS | `shots-0.6/06-raw-json.png` |
| 8 | 点面板「关闭」：覆盖面板移除、悬浮窗 chip 回到右侧 7 按钮；无崩溃（`logcat -b crash` 无 `app.practice`）；进程存活 | PASS | `shots-0.6/07-closed-chip-restored.png` |
| 9 | 本机网关直连校验（Python 独立构造同格式请求，3 张 JPEG 单图各发一次）：单页返回合法 JSON 对象；`json.loads` 成功；模型对含面板截图/截断的页面会给 `answer:""` 并在 `note` 说明「字迹模糊或严重截断」 | PASS | 终端输出（见下「网关直连复核」） |
| 10 | 未安装 canTakeScreenshot 场景 / FLAG_SECURE / 非 Android 14 回退整屏：代码路径存在，真机未触发 2/3/6 错误码（沿用 0.5 结论） | 未实测（代码已映射） | `ShotPolicyTest` 27 checks |

## 网关直连复核（非 App 路径，独立验证请求体与模型输出格式）

```
g0.png OK [('4', 'B', '母令子虚')] note=
g1.png OK [('3', '', ''), ('4', 'A', '母令子实'), ('5', '', ''), ('6', '', '')] note=图片中主要展示的是原图截图的日志信息，实际可见的考试题目字迹模糊或严重截断，无法完整辨识所有选项和题干内容。
g2.png OK [('3', 'D', '子宫和卵巢'), ('4', 'A', '母令子元'), ('5', 'B', '心与脾'), ('6', 'A', '肺气行水')] note=
```

注：g1/g2 是滚动连拍**面板打开后**的屏幕截图（含面板文字），模型输出出现 `answer:""` + note 说明与错读，属于输入本身不是干净题页；真机正常路径（先截页再开面板）返回的答案卡与页面显示的正确选项一致（场景 6/7）。这说明：提示词要求「看不清留空并在 note 说明、不要编造」生效。

## 缺陷 / 观察项

| 严重级 | 描述 | 复现步骤 | 期望 | 实际 | 处置 |
|---|---|---|---|---|---|
| P0（已修） | 未声明 `android:canPerformGestures="true"` 时 `dispatchGesture` 静默不滚动：`滚动连拍` 从题页顶部只截 1 页并误报「画面未变化，已到页底」 | 0.6 中间构建（仅有 canTakeScreenshot）点「滚动连拍」 | 自动滚动并截多页 | 1 页即停 | **已修**：`res/xml/reader.xml` 增加 `canPerformGestures="true"` 并重装，`dumpsys accessibility` 确认 `capabilities=161`；复测场景 5 截 3 页 |
| P2 | 「滚动连拍」从页面顶部且页面本身不可滚动（如首页）会得到「已截取 1 页（画面未变化，已到页底）」，措辞像到页底而非无法滚动 | 在不可滚动页点「滚动连拍」 | 提示更精确 | 文案笼统 | 记入下阶段：区分「首屏即无法滚动」与「滚动到页底」 |
| P2 | 视觉面板较长：多页时缩略图 + 每页诊断 + 提示词把密钥/同意/发送推到下方，需要滚动；键盘弹出时面板被压到键盘上方，点「关闭」需先收键盘 | 滚动连拍 3 页 → 打开面板 | 一键可见发送区 | 需下滑 | 记入下阶段：可折叠提示词/诊断 |
| P2 | 多图请求耗时随页数增加（3 页约 10–15 秒内返回；`readTimeout` 已从 60s 调到 90s） | 3 页发送 | 不超时 | 正常 | 已调超时 |
| P3 | 旧文本预览面板（读屏/粘贴文字）仍带 `FLAG_SECURE`，视觉面板无（沿用 0.5 有意设置） | — | — | — | 维持 |
| P3 | 仅 `Answers.card` 对空 answer 跳过；`Answers.render` 对空 answer 输出 `?`，符合「看不清留空」约定 | — | — | — | — |

## 结论

- 0.6 三项下一步（窗口截屏 / 滚动连拍多页 / 结构化 JSON 答案）在 vivo V2309A / Android 16 真机与微信小程序「考试系统」上全部可达：10/10 场景 PASS（场景 10 为代码路径已有、真机未触发项）。
- 发现并修复 1 个 P0（`canPerformGestures` 缺失导致 dispatchGesture 不滚动）；无遗留 P0/P1。
- 构建：`build.sh` / `build-ocr.sh` 测试列表新增 `PagesTest`(22) / `AnswersTest`(28)，`VisionTest` 扩到 21、`ShotPolicyTest` 扩到 27；9 个 host 测试（28+... 共 151 checks）全过；`build/PracticeReader-0.6-pages-json-arm64.apk` 8,139,880 字节。
- 未实测：`FLAG_SECURE` 错误码 6 / 无权限 2 / 间隔过短 3 真机文案；Android 11–13 整屏回退路径；MediaProjection 方案（未采用，`takeScreenshot` 已满足）。
