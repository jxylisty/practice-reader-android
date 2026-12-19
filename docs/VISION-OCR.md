# 题目速读 0.5 (vision + OCR)

基于 `prototype/local-ocr` 分支的 0.4-ocr 原型。目标：解决「微信小程序考试页面拿不到无障碍节点 → 把题目交给 AI」的取题问题。

## 0.5 新增：截屏识题（无障碍截屏 → 多模态 VLM）

- 悬浮窗新增按钮 **「截屏识题」**：点击后临时隐藏悬浮窗，用 `AccessibilityService.takeScreenshot()`（Android 11+，`res/xml/reader.xml` 已声明 `android:canTakeScreenshot="true"`）截取当前屏幕，缩放到最长边 ≤ 3200（本机 1260×2800 → 1:1），JPEG 质量 85（> 2 MB 自动降质）。
- 弹出预览面板：显示截屏诊断信息（原图尺寸 / 缩放 / JPEG 大小 / 质量）、可编辑提示词、网关地址、视觉模型 ID、可选密钥。**图片只在你点击「发送截图给视觉模型」后才发出**，不保存到磁盘、不自动点击、不提交。
- 请求走 OpenAI 兼容 `/v1/chat/completions`，`messages[].content` 为 `[{type:text},{type:image_url,image_url:{url:data:image/jpeg;base64,...}}]`。
- 地址策略（`Core.url`）：`https` 任意；`http` 仅允许 localhost / 127.0.0.1（adb reverse）或 RFC1918 局域网地址；HTTP 明文必须勾选同意；HTTP + 非本机 + 密钥被拒绝。
- 密钥不保存；网关地址与模型 ID 保存到 `SharedPreferences("endpoint")`，默认 `http://127.0.0.1:7863/v1` + `gemini-3-flash`（配合 `adb reverse tcp:7863 tcp:7863`）。
- 真机实测（vivo V2309A / Android 16 / 微信小程序「考试系统」）：
  - 无障碍节点：`uiautomator dump` 只返回空 `FrameLayout`（小程序不暴露节点）；
  - `截屏识题`：`截屏成功：原图 1260x2800，缩放 1/1 → 1260x2800，JPEG 148 KB，质量 85`；
  - 经 `adb reverse` 发本机 ZeroGate `gemini-3-flash`，约 3 s 返回题目/选项/正确答案（B. 脾）与依据。
- 错误码提示按 AOSP 常量映射（2=无截屏权限，3=间隔过短，6=FLAG_SECURE）。

## 保留的 0.4-ocr 能力

- 「本地截图识别」：手动选一张本地截图，Tesseract4Android 4.9.0 + tessdata_fast chi_sim 离线 OCR，文本可编辑、不自动发送。
- 无障碍节点读屏（「读屏」「读多页」）、样例核对、WebView 样例、粘贴文字。

## 构建

1. 先执行 `bash fetch-ocr.sh` 下载并校验 `upstream/tess.aar` 与 `upstream/chi_sim.traineddata`（SHA-256 固定）。
2. 设置 `ANDROID_HOME` 指向 Android SDK（platforms/android-35、build-tools/35.0.0），运行：
   - `bash build.sh`（完整 vision + OCR）
   - `bash build-ocr.sh`（同名产物，build/ocr 下分步构建）
3. 产物：`build/PracticeReader-0.5-vision-ocr-arm64.apk`（仅 arm64-v8a，调试签名）。
4. host 测试：AlignmentTest / WindowTest / ClickGuardTest / OcrPolicyTest / CoreTest / VisionTest / ShotPolicyTest。

## 真机使用步骤（微信小程序）

1. `adb reverse tcp:7863 tcp:7863`（或填局域网 `http://<host-ip>:7863/v1`）。
2. 启用「题目速读悬浮窗」无障碍服务。
3. 点悬浮窗「截屏识题」→ 勾选 HTTP 同意 → 点「发送截图给视觉模型」。

## 边界与不变项

- 不自动点击选项、不自动签到、不提交；不绕过 FLAG_SECURE（系统返回错误码时提示并中止）。
- 不读取受保护窗口内容；不恢复黑屏截图。
- OCR 图片仅在设备内处理；截屏图片仅发送到用户填写的网关。

## 已知问题 / 待办

- 悬浮窗为 `TYPE_ACCESSIBILITY_OVERLAY`，在部分页面会被应用识别为无障碍悬浮窗；截屏前已临时隐藏悬浮窗。
- 多页题目需手动滚动后再次「截屏识题」；尚未做多图拼接或自动滚动。
- 旧版 v0.3 签名与本构建不匹配，升级需先卸载（`INSTALL_FAILED_UPDATE_INCOMPATIBLE`）。
- vivo 安装「未知来源」APK 需在系统弹窗里点「授权本次安装」。
- 原 README 中「没有截图权限、OCR、自动选项、自动签到或提交」的描述已过时：0.4 起有本地 OCR，0.5 起有无障碍截屏识题。
