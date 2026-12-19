# 验收记录：题目速读 0.8-parallel（真机）

- 日期：2026-12-19
- 设备：vivo V2309A / Android 16 / 1260×2800（adb 序列号 `10AE3T115T005RJ`）
- 安装包：`build/PracticeReader-0.8-parallel-arm64.apk`（versionCode 9 / versionName 0.8-parallel，arm64-v8a，debug 签名，非 debuggable）
- 环境：微信小程序「考试系统」→「期中测试」→「查看试卷」在 `com.tencent.mm/.plugin.appbrand.ui.AppBrandUI00` 前台；`adb reverse tcp:7863 tcp:7863` 指向本机 ZeroGate（`http://127.0.0.1:7863/v1`，模型 `gemini-3-flash`，API Key 由环境变量提供，不入库）
- 执行方式：主控在真机上 `adb shell input tap` + `adb exec-out screencap -p` 逐条执行并截图取证；截图在 `docs/test/shots-0.8/`

## 本阶段变更点（对照验收项）

1. 多页并发请求（D2）：`发送截图给视觉模型` 在多页时改为**每页一个线程、各自请求一次 `requestVision`（单页单图）**；全部返回后在主线程用 `Answers.renderPages(List<PageResult>)` 合并：`Answers.merge` 按题号去重/补齐/报冲突，单页失败只显示「第 N 页请求失败：…」不拖垮其他页；面板头部显示 `（N 页并发，X ms）`。单页仍走单请求。
2. 原始返回：`Answers.rawPages` 生成 `[页 1]…[页 2]…` 分段文本，`查看原始返回` 切换。
3. 截屏链路（D1）：`Shot` 的位图复制/缩放/JPEG 压缩/32×32 签名移入单线程 `HandlerThread("shot-io")`，不再占用主线程；滚动后用 `dispatchGesture` 的 `GestureResultCallback`（onCompleted/onCancelled）回调替代固定 800ms 等待，回调后再等 450ms 截下一页。
4. 版本：`AndroidManifest` versionCode 9 / versionName 0.8-parallel；`build.sh`/`build-ocr.sh` 产物名 `PracticeReader-0.8-parallel-arm64.apk`。

## 基准数据（本机网关直连，非 App 路径）

| 方式 | 图片 | 总耗时 |
|---|---|---|
| 单请求 3 图（0.6/0.7 方式） | sw1/sw2/g0 | 14.4 s |
| 3 路并发单图请求 | sw1/sw2/g0 | 3.7 s |
| 单请求 6 图 | 6 张 | 9.1 s |
| 6 路并发单图请求 | 6 张 | 7.9 s |
| 单请求 4 图（含面板文字图，参考） | g3–g6 | 108 s（输入污染，模型拒答） |
| 4 路并发单图请求（同上） | g3–g6 | 7.4 s |

结论：并发逐页请求把 3 页总耗时从 14.4 s 降到 3.7 s（约 3.9×）；6 页并发 7.9 s。并发上限 = 页数（≤ `Vision.MAX_PAGES=6`），无需额外限流。

## 结果总览

| # | 场景 | 结果 | 证据 |
|---|---|---|---|
| 1 | 0.8 覆盖安装；`dumpsys package` 显示 `versionCode=9 / versionName=0.8-parallel`；无障碍服务 `capabilities=161`；进程存活、`logcat -b crash` 无 `app.practice` | PASS | adb 输出 |
| 2 | 新滚动节奏（手势完成回调 + 450ms）下「滚动连拍」：从 Q3–Q4 附近触发 → 2 页（Q1–Q2、Q3–Q4 附近），文案「连续截屏：已截取 2 页（画面未变化，已到页底）」 | PASS | `shots-0.8/01-rolling-2pages-panel.png` |
| 3 | 2 页点「发送截图给视觉模型」：并发 2 个单图请求，约 2.8 s 返回；「（2 页并发，2797 ms）」+「答案卡：1-B 3-B」+ 逐题依据 + 每页备注（模型说明第 2 题截断未计入） | PASS | `shots-0.8/02-2pages-parallel-2797ms.png` |
| 4 | 再次「滚动连拍」（从 Q4 附近）→ 3 页（覆盖 Q3–Q8），文案「连续截屏：已截取 3 页（画面未变化，已到页底）」 | PASS | `shots-0.8/03-rolling-3pages-panel.png` |
| 5 | 3 页点发送：并发 3 个单图请求，近 5.6 s 返回；「（3 页并发，5578 ms）」+「答案卡：4-B 5-D 6-B 7-B」+ 逐题依据（选项全文 + 页面正确答案标注） | PASS | `shots-0.8/04-3pages-parallel-5578ms.png` |
| 6 | 点「查看原始返回」：显示分段原始返回 `[页 1] {"questions":[{"number":"4",…}]}`、`[页 2] {"questions":[{"number":"5",…},{"number":"6",…}]}`、`[页 3] {"questions":[{"number":"7",…}]}`，与答案卡一致 | PASS | `shots-0.8/05-raw-pages.png` |
| 7 | 点「关闭」：面板移除、chip 恢复；`mCurrentFocus` 回到 `AppBrandUI00` | PASS | adb 输出 |
| 8 | 去重/合并/失败页/非 JSON 页/原始视图：host 测试 `AnswersTest` 69 checks（新增 11 项并行页测试） | PASS（host） | `AnswersTest` |
| 9 | 截屏链路优化（IO 线程 + 手势回调）：真机滚动 2 页/3 页均正常，无 ANR/崩溃；与 0.7 相比滚动节奏由固定 800ms 变为「手势完成 + 450ms」 | PASS | 场景 2/4 |
| 10 | 单页「截屏识题」路径未改动（`requestVision` 单图单请求） | 未改（沿用 0.7 验收） | — |

## 缺陷 / 观察项

| 严重级 | 描述 | 处置 |
|---|---|---|
| — | 无新增 P0/P1 | — |
| 观察 | 并发请求数 = 页数（最多 6）；若网关对并发有限制/限流，可能出现部分页 `HTTP 429` 等 → 面板按「第 N 页请求失败：HTTP 429」列出，其他页仍显示 | 已设计为逐页容错；可按需加并发上限 |
| 观察 | 多页模式下模型不总看全每页（个别页只报 1–2 题，并在 `第 N 页备注` 说明截断）——属输入截断而非并发导致 | 保留备注，便于人工核对 |
| 观察 | 键盘弹出仍压缩面板（0.7 观察项，未改） | 记入下阶段 |
| 观察 | 结果头部 `（N 页并发，X ms）` 中 X 为点击发送到全部返回的墙钟时间，含网络与模型时间 | — |

## 结论

- 0.8 多页并发优化完成：3 页从 0.7 的单请求串行约 14 s 降到约 5.6 s（本机网关），基准直连 3.7 s；截屏链路（IO 线程 + 手势回调）真机复测「滚动连拍」2 页/3 页正常。
- 构建：9 个 host 测试 180 checks（Alignment 12、Window 6、ClickGuard 11、OcrPolicy 8、Core 16、Vision 21、ShotPolicy 27、Pages 24、Answers 69）全过；`build/PracticeReader-0.8-parallel-arm64.apk` 8,143,976 字节。
- 遗留：键盘压缩面板；单页「截屏识题」仍为单请求；错误码 2/3/6 真机文案按用户决定不验证。
