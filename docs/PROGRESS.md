# 进度（2026-12-19）

## 阶段一：解决「微信小程序页面拿不到无障碍节点 → 拿到题目给 AI」（0.5，已完成）

| 交付物 | 状态 | 说明 |
|---|---|---|
| 调研报告 | DONE | `docs/research/01-phone-auto-answer-survey.md` |
| 取题主链路（截屏 → VLM） | DONE | 0.5 `Shot` / `Vision` / `Reader` |
| 真机验证 + 验收 | DONE | `docs/test/ux-acceptance-0.5.md`，10/10 |

## 阶段二：完成下一步（0.6-pages-json，本阶段完成）

| 交付物 | 状态 | 说明 |
|---|---|---|
| D1 窗口截屏 `takeScreenshotOfWindow`（API 34+） | DONE | `Shot.capture(svc,windowId,done)` 只截目标窗口（`窗口 #253`），失败按 `ShotPolicy.fallbackAllowed` 回退整屏；真机验证截屏不含悬浮窗、无需先移除 chip |
| D2 滚动连拍（多页取题） | DONE | `reader.xml` 加 `canPerformGestures="true"`；`dispatchGesture` 上滑 800ms 间隔连截，`Pages` 32×32 灰度签名去重停在页底，上限 6 页；面板缩略图 + 每页 JPEG 诊断；`Vision.body(List<byte[]>)` 多图请求 |
| D3 结构化 JSON 答案 | DONE | `Vision.DEFAULT_PROMPT` JSON 格式；`Answers` 纯 Java 解析（代码块/散文/map/转义）→ `答案卡：3-B 4-B 5-D 6-B` + 逐题依据；「查看原始返回」切换 |
| D4 host 测试 + 构建 + 真机安装 | DONE | 9 个测试 151 checks（Vision 21、ShotPolicy 27、Pages 22、Answers 28 新增/扩展）；`build.sh`/`build-ocr.sh` 更新；0.6 versionCode 7 非 debuggable 已装真机 |
| D5 真机验收 + 文档 + 提交 | DONE | `docs/test/ux-acceptance-0.6.md`（10/10 PASS，1 个 P0 已修）+ `shots-0.6/`；VISION-OCR/00-index/PROGRESS/README 更新；commit+push |

### 本阶段修复的 P0

- `res/xml/reader.xml` 缺 `android:canPerformGestures="true"` → `dispatchGesture` 静默不滚动、`滚动连拍` 误停 1 页。补齐后 `capabilities=161`，真机复测 3 页。

## 阶段三：完成下一步（0.7-fold-dedupe，本阶段完成）

| 交付物 | 状态 | 说明 |
|---|---|---|
| D1 视觉面板折叠 + 单屏文案 | DONE | `visionPreview` 顶部「关闭 / 展开提示词/网关/诊断」，提示词、网关地址、模型 ID、逐页诊断默认 `GONE`，密钥/同意/发送/查看原始返回在首屏；`Pages.bottomReason`：1 页 →「当前页只有一屏或已在页底」，≥2 页 →「画面未变化，已到页底」 |
| D2 多图答案去重/合并 | DONE | `Answers.numberKey`（`3`/`第3题`/`03`/`3.` → `3`）+ `Answers.merge`：同题号保留首次、空字段由重复项补齐、非空不同答案记冲突并保留首次；渲染追加「合并重复题 N 条，补齐 M 条，无冲突」或「；答案冲突 K 处（保留首次）：1: B / C」 |
| D3 截屏错误码真机验证 | DONE（按用户决定不做） | 「设置」App 实测分窗口 + 滚动连拍 3 页正常、B 站评论页正常截到（窗口 #65，均非 FLAG_SECURE）；错误码 2/3/6 真机文案按用户决定不专门验证（`ShotPolicyTest` 27 checks 覆盖映射）；误开银行类 App 已 `force-stop`，未读取/上传内容 |
| D4 host 测试 + 构建 + 真机安装 | DONE | 9 测试 171 checks（Pages 24、Answers 58）；0.7 versionCode 8 非 debuggable 已装真机 |
| D5 真机验收 + 文档 + 提交 | DONE | `docs/test/ux-acceptance-0.7.md` + `shots-0.7/`；VISION-OCR/00-index/PROGRESS/README 更新；commit+push |

### 遗留（未做 / 下阶段）

- 截屏错误码 2（无权限）、3（间隔过短）、6（FLAG_SECURE）的真机文案按用户决定不专门验证（`ShotPolicyTest` 27 checks 覆盖映射；产品边界为不绕过 FLAG_SECURE）；Android 11–13 整屏回退路径仅代码路径。
- 键盘弹出仍会压缩面板（`SOFT_INPUT_ADJUST_RESIZE`），输入密钥时需按返回键收键盘；密钥框已圆点回显。
- 多图请求耗时随页数增加（6 页约 12 秒；`readTimeout` 90s）。
- 旧文本预览面板 `FLAG_SECURE` 与视觉面板不一致（P3，有意）
- v0.3 旧签名升级需卸载；APK 仅 arm64-v8a、debug 签名。
- `run-as` 读 shared_prefs 在非 debuggable 包上不可用（`package not debuggable`）；密钥不落盘由代码（仅 `putString("base")/putString("model")`）与 0.5 验收保证。
- 合规/风控：产品定位「练习/自测」，不自动点击/提交；不得用于真实考试。

## 阶段四：多页耗时优化（0.8-parallel，本阶段完成）

| 交付物 | 状态 | 说明 |
|---|---|---|
| D1 截屏链路优化 | DONE | `Shot` 增加 `HandlerThread("shot-io")`，位图复制/缩放/JPEG/签名移出主线程；`Shot.swipeUp(svc,pts,Runnable)` 用 `GestureResultCallback` 替代固定 800ms 等待（回调后 450ms 截下一页） |
| D2 多页并发请求 + 客户端合并 | DONE | 多页时每页一个线程各发单页单图请求；`Answers.PageResult` + `Answers.renderPages` 合并（按题号去重/补齐/冲突、`第 N 页请求失败/备注/未返回 JSON`、`rawPages` 分段原始返回）；结果头 `（N 页并发，X ms）` |
| 基准对比 | DONE | 本机网关直连：3 图单请求 14.4s vs 3 路并发 3.7s；6 图单请求 9.1s vs 6 路并发 7.9s |
| D3 host 测试 + 构建 + 真机验收 | DONE | 9 测试 180 checks（Answers 69）；`build/PracticeReader-0.8-parallel-arm64.apk` 8,143,976 字节；真机 2 页并发 2797 ms、3 页并发 5578 ms，`docs/test/ux-acceptance-0.8.md` + `shots-0.8/` |
| D4 文档 + 提交 | DONE | VISION-OCR/00-index/PROGRESS/README 更新；commit+push |

### 遗留（未做 / 下阶段）

- 键盘弹出仍会压缩面板（`SOFT_INPUT_ADJUST_RESIZE`），输入密钥时需按返回键收键盘；密钥框已圆点回显。
- 并发请求数 = 页数（最多 6）；网关若限流，单页失败以「第 N 页请求失败：HTTP 429」列出（可按需加并发上限）。
- 多页模式个别页可能只识别出部分题（截断），结果中 `第 N 页备注：…` 供人工核对。
- 截屏错误码 2/3/6 真机文案按用户决定不专门验证（`ShotPolicyTest` 27 checks 覆盖映射）。
- 旧文本预览面板 `FLAG_SECURE` 与视觉面板不一致（P3，有意）
- v0.3 旧签名升级需卸载；APK 仅 arm64-v8a、debug 签名。
- `run-as` 读 shared_prefs 在非 debuggable 包上不可用（`package not debuggable`）；密钥不落盘由代码（仅 `putString("base")/putString("model")`）与 0.5 验收保证。
- 合规/风控：产品定位「练习/自测」，不自动点击/提交；不得用于真实考试。

## 遗留（未做 / 下阶段，0.7 及之前）

- 观测项（P2）：不可滚动页点「滚动连拍」文案为「画面未变化，已到页底」（未区分首屏不可滚动）；视觉面板较长需下滑才能到密钥/同意/发送，键盘弹出会压缩面板（可折叠提示词/诊断）；多图请求耗时随页数增加（已设 90s 超时）。
- 未真机触发：`FLAG_SECURE` 错误码 6、无权限 2、间隔过短 3 的文案（映射已有测试）；Android 11–13 整屏回退路径仅代码路径。
- 旧文本预览面板 `FLAG_SECURE` 与视觉面板不一致（P3，有意）
- v0.3 旧签名升级需卸载；APK 仅 arm64-v8a、debug 签名。
- `run-as` 读 shared_prefs 在非 debuggable 包上不可用（`package not debuggable`）；密钥不落盘由代码（仅 `putString("base")/putString("model")`）与 0.5 验收保证。
- 合规/风控：产品定位「练习/自测」，不自动点击/提交；不得用于真实考试。

## 关键文件

- `docs/VISION-OCR.md`、`docs/research/01-phone-auto-answer-survey.md`、`docs/test/ux-acceptance-0.5.md`、`docs/test/ux-acceptance-0.6.md`、`docs/test/ux-acceptance-0.7.md`、`docs/test/ux-acceptance-0.8.md`
- `src/app/practice/{Shot,ShotPolicy,Pages,Vision,Answers,Reader,Core}.java`、`res/xml/reader.xml`
- `build/PracticeReader-0.8-parallel-arm64.apk`（8.14 MB，不入库）
