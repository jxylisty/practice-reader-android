# 题目速读 0.3 （安卓 8+）
装入 APK，打开「题目速读」并从「打开无障碍设置」启用服务。先试「打开样例练习」：点「读屏」，如检测到题块，点「保存样例首题的首选项文本」，关闭预览后点样例页面的「切换 A / B 顺序」，再点「样例核对」。只提示同一题、同一选项文本现在对应的字母；不会替你点击。样例换窗、目标超过 60 秒、内容缺失或多个匹配时不定位。若滚到其他题，滚回原题才可能匹配。

「读多页」最多 8 页、7.5 秒和 1.2 万字符。用安卓提供的节点层级加可见坐标分组，按确切规范化文字匹配；图像、重叠、缺题干的页面不保证可分组。滚动影响页面当前位置。没有截图权限、OCR、自动选项、自动签到或提交。预览内原文可编辑，只有点发送才走网关。示例 http://192.168.x.x:7863/v1 仅局域网匿名测试，密钥要求证书有效的 HTTPS，不落盘。

验证：合成夹具检查字母互换、多行、滚动后几何变化、重复歧义、位置重叠、版本过期及不完整题目。未验证安卓真机 UI 或用户的 ZeroGate。源码构建需要 JDK、Python 3、zip、Android SDK API 35、Build Tools 35.0.0；设 ANDROID_HOME 后运行 bash build.sh。APK 仅供调试使用。
 
## 0.3 窗口诊断和本地网页验证
「读屏」明确选择单一活跃应用窗口；若系统未给出活跃应用，才选单一有焦点的应用窗口。窗口不明确、窗口不提供根节点、已读到节点但没有可读文字会分开提示。统计不等于识别原因；未能验证任何雨课堂页面。没有文本时可点「粘贴文字」，不会自动读剪贴板。对检测到密码或 Android 标为敏感的节点，不继续扫描。拒绝其他窗口或隐藏内容，不读取截图。
 
「打开 WebView 样例」是一页离线内置 HTML；可用悬浮窗检查读屏。按钮「确认选择模拟题 A」要求二次确认，只操作这个内置页面，读取真实选中状态并提示；不提交，也不对第三方窗口调用点击。没有加入 OCR。

0.3.1：本地样例使用安卓无障碍 ACTION_CLICK，而非 JavaScript。仅在内置样例处于前台、目标窗口一致且目标单选节点唯一、可见、可点击并启用时允许一次点击；重新读取节点核实勾选，不核实时不会重复点击。
 
0.4-ocr：独立 arm64-v8a 测试版。主界面「本地截图识别 → 选择一张本地截图」使用系统文件选择器；一次处理一张明确选中的图片。Tesseract 简体中文模型随 APK 提供，全程在设备内运行；图片不上传、不留存、不用于自动点击。识别文本只显示在可编辑框中，需你校对和手动复制到预览；不读受保护窗口，也不恢复黑屏截图。分辨率超限或图像接近纯色会拒绝。依赖许可证和权威来源见 THIRD_PARTY.md。
 
构建：先执行 bash fetch-ocr.sh 下载并核对两项依赖，再设置 Android SDK 后按 build-ocr.sh 打包。仅需下载构建依赖时联网，识别时不需要。没有真机 OCR 结果之前请将安装包视为试验版。

## 0.5 截屏识题（解决微信小程序拿不到节点）

微信小程序（AppBrandUI）的 WebView 不向无障碍服务暴露内部节点，`uiautomator dump` 也只返回空 FrameLayout；因此 0.5 新增 **截屏识题**：悬浮窗点「截屏识题」→ `AccessibilityService.takeScreenshot()`（Android 11+，`canTakeScreenshot="true"`）→ 预览面板显示截屏诊断与可编辑提示词 → 手动点「发送截图给视觉模型」走 OpenAI 兼容网关（`image_url` data URL，可配 `adb reverse` 访问本机 ZeroGate）。图片不落盘、不自动点击、不提交；`FLAG_SECURE` 页面会报错误码并中止。

真机实测：vivo V2309A / Android 16 / 微信小程序「考试系统」截屏 1260x2800 JPEG 148KB，经本机 ZeroGate `gemini-3-flash` 约 3 秒返回题目、选项与正确答案。实现与验证记录见 `docs/VISION-OCR.md`，调研见 `docs/research/01-phone-auto-answer-survey.md`。

## 0.6 窗口截屏、滚动连拍与结构化 JSON 答案

- **窗口截屏**：Android 14+ 用 `takeScreenshotOfWindow(windowId)` 只截目标应用窗口（免隐藏悬浮窗），失败自动回退整屏；Android 11–13 仍走整屏。
- **滚动连拍**：悬浮窗新增「滚动连拍」——`dispatchGesture` 上滑 + 连续 `takeScreenshotOfWindow`，32×32 灰度签名去重检测页底（「画面未变化，已到页底」），最多 6 页；面板显示缩略图，一次请求发多张 `image_url`。需要 `res/xml/reader.xml` 的 `android:canPerformGestures="true"`。
- **结构化 JSON 答案**：提示词要求只输出 `{"questions":[{"number","answer","option_text","reason"}],"note"}`；`Answers` 解析后显示「答案卡：3-B 4-B 5-D 6-B」+ 逐题依据，可切「查看原始返回」。
- 产物：`build/PracticeReader-0.6-pages-json-arm64.apk`（versionCode 7，arm64-v8a）。验收见 `docs/test/ux-acceptance-0.6.md`，实现见 `docs/VISION-OCR.md`。

## 0.7 面板折叠与多图答案去重

- **视觉面板折叠**：截屏预览面板默认收起提示词、网关地址、模型 ID 与每页 JPEG 诊断（顶部「展开提示词/网关/诊断」切换），首屏直接可见密钥、HTTP 同意、「发送截图给视觉模型」与「查看原始返回」。
- **单屏滚动文案**：「滚动连拍」第一页就滚不动时提示「当前页只有一屏或已在页底」，多页后到页底仍为「画面未变化，已到页底」。
- **多图去重/合并**：`Answers.merge` 按题号（`3`/`第3题`/`03`/`3.`）合并重复题——保留首次、空字段由重复项补齐，不同答案记为冲突（`1: B / C`）并保留首次；渲染追加「合并重复题 N 条，补齐 M 条，无冲突」或冲突提示。
- 产物：`build/PracticeReader-0.7-fold-dedupe-arm64.apk`（versionCode 8，arm64-v8a）。验收见 `docs/test/ux-acceptance-0.7.md`，实现见 `docs/VISION-OCR.md`。

## 0.8 多页并发与截屏链路优化

- **多页并发请求**：多页时每页一个线程各发一次单页单图请求（不再把所有图塞进一个请求），全部返回后 `Answers.renderPages` 合并——按题号去重/补齐/冲突提示，单页失败显示「第 N 页请求失败：…」不影响其他页；结果头显示「（N 页并发，X ms）」。基准：3 图单请求 14.4 s → 3 路并发 3.7 s。
- **原始返回**：「查看原始返回」显示 `[页 1] … [页 2] …` 分段 JSON。
- **截屏链路**：位图复制/缩放/JPEG/签名移到 `HandlerThread("shot-io")`；滚动用 `GestureResultCallback` 替代固定 800 ms 等待（回调后 450 ms 截下一页）。
- 产物：`build/PracticeReader-0.8-parallel-arm64.apk`（versionCode 9，arm64-v8a）。验收见 `docs/test/ux-acceptance-0.8.md`。
