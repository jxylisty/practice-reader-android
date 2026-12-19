# 题目速读 0.8 (parallel)

基于 `prototype/local-ocr` 分支的 0.7-fold-dedupe。0.8 解决 0.7 遗留的「多图耗时」：多页时改为逐页并发请求 + 客户端合并；同时把截屏链路的重活移出主线程、用手势回调替代固定等待。

## 0.8 新增

### 1. 多页并发请求 + 客户端合并

- `Reader.visionPreview` 发送逻辑：`frames.size()>1` 时**每页一个线程、各自调用 `requestVision(url, secret, id, ask, singletonList(jpeg))`**（单页单图请求），全部返回后在主线程 `finalizePages` 汇总；单页仍走单请求。
- 结果区头部显示 `（N 页并发，X ms）`（X 为点击发送到全部返回的墙钟时间）。
- `Answers.PageResult`（`ok(content)` / `fail(error)`）+ `Answers.renderPages(List<PageResult>)`：
  - 调 `parse` 后汇总所有页的题目，再走 `Answers.merge` 按题号去重/补齐/报冲突，渲染「答案卡：…」+ 逐题行 + 合并统计；
  - 单页失败只追加 `第 N 页请求失败：<原因>`，不影响其他页；空内容页计失败；非 JSON 页追加 `第 N 页未返回 JSON：<前 300 字>`；每页 `note` 追加 `第 N 页备注：…`；
  - 只有 1 页时直接委托 `render`；原始视图 `Answers.rawPages` 输出 `[页 1]\n…\n\n[页 2]\n…` 分段文本供「查看原始返回」核对。
- 基准（本机 ZeroGate 直连，`gemini-3-flash`）：3 图单请求 14.4 s vs 3 路并发单图 3.7 s；6 图单请求 9.1 s vs 6 路并发 7.9 s。真机 0.8：2 页并发 2797 ms、3 页并发 5578 ms（0.7 的 3 页单请求约 10–15 s）。

### 2. 截屏链路优化

- `Shot` 增加单线程 `HandlerThread("shot-io")`：`takeScreenshot*` 的 `onSuccess` 回调经主线程转发后，把 `HardwareBuffer` 复制、缩放、JPEG 压缩、32×32 签名全部放到 `io()` 线程执行，主线程只做 UI 更新。
- `Shot.swipeUp(svc, pts, Runnable end)`：用 `dispatchGesture` 的 `GestureResultCallback`（`onCompleted`/`onCancelled`）触发下一页，替代固定 800 ms 等待；回调后仍等 450 ms 再截屏。原 `swipeUp(svc, pts)` 保留。

## 保留的 0.7 能力

### 1. 视觉面板折叠（首屏直达发送区）

- `Reader.visionPreview` 顶部一行：`关闭` + `展开提示词/网关/诊断`（`setMinWidth(dp(190))`）。
- 提示词、网关地址、模型 ID、每页 JPEG 诊断放入 `detail` 容器，默认 `View.GONE`；点击按钮切换 `VISIBLE`/`GONE`，文案在「展开提示词/网关/诊断」↔「收起提示词/网关/诊断」间切换。
- 折叠态首屏顺序：关闭/展开 → 标题（`连续截屏：已截取 N 页（…）。图片只发送到你填写的网关，不保存、不自动点击。`）→ 横向缩略图 → 密钥输入框（圆点回显）→ HTTP 同意复选框 → `发送截图给视觉模型` → 结果区 → `查看原始返回`。
- 单屏文案：`Pages.bottomReason(capturedPages)`——已截 1 页即滚动无变化 → 「当前页只有一屏或已在页底」；≥2 页 → 「画面未变化，已到页底」。

### 2. 多图答案去重/合并

- `Answers.numberKey(raw)`：`3` / `第3题` / `03` / `3.` / `3、` / `3)` → `3`；无数字返回空（此类项不参与合并）。
- `Answers.merge(items)`：返回 `Merge{items, duplicates, filled, conflicts}`：
  - 同题号保留首次出现；后续重复项的 `answer/optionText/reason` 仅在首次对应字段为空时补齐（`filled++`）；
  - 非空且不同的 answer 记为冲突 `题号: 首次 / 冲突`（保留首次）；
  - 无题号项原样保留、不合并。
- `Answers.render` 末尾追加：`合并重复题 N 条，补齐 M 条，无冲突`；有冲突时 `合并重复题 N 条；答案冲突 K 处（保留首次）：1: B / C`；无重复时不多输出。
- 这样模型在多图请求里重复输出同一题（例如跨页重叠题）不会让答案卡重复或自相矛盾；冲突会显式列出供人工核对。

## 保留的 0.6 能力

### 窗口截屏（API 34+）

- `Shot.capture(svc, windowId, done)`：目标窗口 id ≥ 0 且 `Build.VERSION.SDK_INT >= 34` 时调用 `AccessibilityService.takeScreenshotOfWindow(windowId, ...)`，**只截目标应用窗口**，截屏不再包含悬浮窗 chip，因此**不再需要在截屏前移除悬浮窗**（0.5 的 220ms 隐藏等待仅在整屏路径保留）。
- 窗口截屏失败且可恢复（`ShotPolicy.fallbackAllowed`：1 INTERNAL_ERROR / 4 INVALID_DISPLAY / 5 INVALID_WINDOW）时自动回退整屏 `takeScreenshot(DEFAULT_DISPLAY)`；权限（2）、间隔（3）、受保护（6）不回退，直接提示。
- 目标窗口用 `WindowPolicy.choose(getWindows())` 选出唯一活跃/聚焦应用窗口（微信小程序为 `com.tencent.mm/AppBrandUI00`）；截屏结果诊断带窗口号：`窗口 #253 · 原图 1260x2800，缩放 1/1 → 1260x2800，JPEG 132 KB，质量 85`。
- Android 11–13 无窗口截屏 API：隐藏 chip → 220ms → 整屏，与 0.5 相同。

### 2. 滚动连拍（多页取题）

- chip 新增按钮 **「滚动连拍」**（位于「截屏识题」下方）。
- 流程：截第 1 页 → 用 `dispatchGesture` 上滑（`ShotPolicy.swipe(frame)`：x=窗口左+30% 宽，y 从 72% 到 28% 高，避开右侧 chip，时长 320ms）→ 等 800ms → 截下一页 → 重复。
- 停止条件：① 32×32 灰度签名（`Pages.signature`）与已截页的像素平均绝对差 ≤ 6（`Pages.SAME_THRESHOLD`）→ 视为未滚动；已截 1 页时文案「当前页只有一屏或已在页底」，≥2 页时「画面未变化，已到页底」（`Pages.bottomReason`）；② 达到 `Vision.MAX_PAGES=6` 页；③ `dispatchGesture` 被拒（提示无法滚动）；④ 某页截屏失败（保留已截页并注明原因）。
- `res/xml/reader.xml` 新增 `android:canPerformGestures="true"`（缺此项时 `dispatchGesture` 静默不滚动——0.6 开发中实测的 P0，已修）。
- 面板显示横向缩略图（每张 120dp 高）+ 每页 JPEG 大小/质量诊断；一次请求把 1..6 张 JPEG 全部作为 `image_url` data URL 发给视觉模型（`Vision.body(model,prompt,List<byte[]>)`，单张 ≤ 2MB，最多 8 张），提示词要求「多张图是同一份试卷的不同滚动位置，重复题目只保留一次」。
- 单张上限 `Vision.MAX_JPEG_BYTES=2,000,000`；`readTimeout` 多图 90s。

### 3. 结构化 JSON 答案

- `Vision.DEFAULT_PROMPT` 改为只输出 JSON：`{"questions":[{"number":"题号","answer":"正确选项字母","option_text":"所选选项全文","reason":"一句话依据"}],"note":"..."}`；`Vision.SYSTEM` 要求只依据图片内容作答、引用选项全文、不确定的 answer 留空并在 note 说明。
- `Answers`（纯 Java，host-testable）：
  - 内置递归下降 JSON 解析器（支持对象/数组/字符串/数字/true/false/null，`\uXXXX` 转义），不依赖 `org.json`，可在 host 直接测。
  - `parse`：去掉 ```json 代码块与前后散文，从第一个可平衡的 `{`/`[` 起始尝试解析；接受 `questions`/`items`/`answers` 数组、`{"1":"A","2":"C"}` 映射、`{"1":{"answer":"A"}}` 映射、纯字符串数组。
  - `normalizeAnswer`：`"B. 脾"`/`"选B"`/`"答案：B"` → `B`，多选 `"A、C"` → `AC`；找不到 A–H 字母返回空。
  - `card`：`3-B 4-B 5-D 6-B`；`render`：`答案卡：…` + 逐题 `3. B（肺） — 依据` + `备注：…`；JSON 为空 questions 时提示「未解析到题目（已收到 JSON，但 questions 为空）」；非 JSON 时回退显示原文。
- 面板结果区默认显示 `Answers.render`；新增按钮「查看原始返回」在原始文本与渲染结果间切换，便于核对模型是否编造。

## 保留的 0.5 / 0.4 能力

- 「截屏识题」单页路径、预览面板（提示词/地址/模型/密钥/HTTP 同意）、`Core.url` 地址策略、`adb reverse tcp:7863 tcp:7863` 访问本机 ZeroGate。
- 本地 Tesseract 离线 OCR（0.4）、无障碍节点读屏（读屏/读多页）、样例核对、WebView 样例、粘贴文字。
- 边界：不自动点击选项、不自动签到、不提交；不绕过 FLAG_SECURE（系统返回错误码时提示并中止）；图片仅发送到用户填写的网关、不落盘；密钥不保存。

## 构建

1. `bash fetch-ocr.sh` 下载并校验 `upstream/tess.aar` 与 `upstream/chi_sim.traineddata`。
2. 设 `ANDROID_HOME` 后运行 `bash build.sh` 或 `bash build-ocr.sh`。
3. 产物：`build/PracticeReader-0.8-parallel-arm64.apk`（仅 arm64-v8a，debug 签名，versionCode 9）。
4. host 测试（9 个）：AlignmentTest / WindowTest / ClickGuardTest / OcrPolicyTest / CoreTest / VisionTest(21) / ShotPolicyTest(27) / PagesTest(24) / AnswersTest(69)。

## 真机实测（vivo V2309A / Android 16 / 微信小程序「考试系统」）

- 0.8 多页并发：2 页「（2 页并发，2797 ms）」→「答案卡：1-B 3-B」；3 页「（3 页并发，5578 ms）」→「答案卡：4-B 5-D 6-B 7-B」；「查看原始返回」显示 `[页 1] / [页 2] / [页 3]` 分段 JSON；滚动连拍（手势完成回调 + 450 ms）2 页/3 页正常。
- 0.7 面板折叠：滚动连拍 6 页后面板首屏直接显示 密钥 / 同意 / 发送 / 查看原始返回，提示词与逐页诊断在「展开提示词/网关/诊断」内；6 页请求（JPEG 148/159/160/138/167/182 KB）返回「答案卡：7-B 8-D 9-D 10-C 11-C 12-D 13-D」。
- 0.6 窗口截屏：`截屏成功：窗口 #253 · 原图 1260x2800 … JPEG 132 KB，质量 85`，内容不含悬浮窗。
- 0.6 滚动连拍：页面中部触发 → 3 页（JPEG 120/145/171 KB），`连续截屏：已截取 3 页（画面未变化，已到页底）`；页底触发 → 1 页自动停。
- 0.6 结构化答案：3 页请求返回 JSON，渲染「答案卡：3-B 4-B 5-D 6-B」，逐题含选项全文与依据；「查看原始返回」确认原始 JSON 与卡片一致。
- 详见 `docs/test/ux-acceptance-0.6.md`、`ux-acceptance-0.7.md`、`ux-acceptance-0.8.md` 与 `docs/test/shots-0.6/`、`shots-0.7/`、`shots-0.8/`。

## 已知问题 / 待办

- 窗口截屏错误码回退路径、`FLAG_SECURE` 错误码 6、无权限 2、间隔过短 3 的真机文案未逐一触发验证（`ShotPolicyTest` 覆盖映射）；按用户决定不专门找受保护页面验证（产品边界：不绕过 FLAG_SECURE）。
- 并发请求数 = 页数（最多 6）；网关若限流，单页失败以「第 N 页请求失败：HTTP 429」列出，其他页照常显示（可按需加并发上限）。
- 多页模式个别页可能只识别出部分题（截断），结果中会显示 `第 N 页备注：…` 供人工核对。
- 键盘弹出仍会压缩面板（`SOFT_INPUT_ADJUST_RESIZE`），输入密钥时需按返回键收键盘；密钥框圆点回显。
- 旧文本预览面板仍带 `FLAG_SECURE`（与视觉面板不一致，有意设置）。
- v0.3 旧安装签名不同，升级需先卸载；vivo 安装需点「授权本次安装」。
- 仍为调试签名、仅 arm64-v8a；产品定位「练习/自测」，不得用于真实考试。
