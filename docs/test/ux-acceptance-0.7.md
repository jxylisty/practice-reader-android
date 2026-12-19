# 验收记录：题目速读 0.7-fold-dedupe（真机）

- 日期：2026-12-19
- 设备：vivo V2309A / Android 16 / 1260×2800（adb 序列号 `10AE3T115T005RJ`）
- 安装包：`build/PracticeReader-0.7-fold-dedupe-arm64.apk`（versionCode 8 / versionName 0.7-fold-dedupe，arm64-v8a，debug 签名，非 debuggable）
- 环境：微信小程序「考试系统」→「期中测试」→「查看试卷」在 `com.tencent.mm/.plugin.appbrand.ui.AppBrandUI00` 前台；`adb reverse tcp:7863 tcp:7863` 指向本机 ZeroGate（`http://127.0.0.1:7863/v1`，模型 `gemini-3-flash`，API Key 由环境变量提供，不入库）
- 执行方式：主控在真机上 `adb shell input tap` + `adb exec-out screencap -p` 逐条执行并截图取证；截图在 `docs/test/shots-0.7/`

## 本阶段变更点（对照验收项）

1. 面板折叠（D1）：`Reader.visionPreview` 顶部改为 `关闭` + `展开提示词/网关/诊断` 两个按钮；提示词、网关地址、模型 ID、每页 JPEG 诊断默认收起（`View.GONE`），密钥、同意勾选、「发送截图给视觉模型」、「查看原始返回」直接排在首屏。展开按钮文案在「展开提示词/网关/诊断」/「收起提示词/网关/诊断」间切换。
2. 滚动连拍文案（D1）：`Pages.bottomReason(capturedPages)`：已截 1 页即「当前页只有一屏或已在页底」；≥2 页仍为「画面未变化，已到页底」。
3. 多图答案去重/合并（D2）：`Answers.numberKey`（`3`/`第3题`/`03`/`3.` → `3`）+ `Answers.merge`：同题号保留首次，空字段由后续重复项补齐，不同非空答案记为冲突（保留首次并列出 `题号: 首次 / 冲突`）；`Answers.render(Parsed)` 在卡片/逐题后追加 `合并重复题 N 条，补齐 M 条，无冲突` 或 `…；答案冲突 K 处（保留首次）：…`。

## 结果总览

| # | 场景 | 结果 | 证据 |
|---|---|---|---|
| 1 | 0.7 覆盖安装成功；`dumpsys package` 显示 `versionCode=8 / versionName=0.7-fold-dedupe`；无障碍服务重连后 `capabilities=161`（1+32+128） | PASS | `adb` 输出；`shots-0.7/01-rolling-6pages-collapsed.png` 的 chip |
| 2 | 「滚动连拍」从试卷中部（Q8–Q10 处）触发：连截 6 页达上限停止，文案「连续截屏：已截取 6 页（已达 6 页上限）」；面板默认收起状态首屏可见：关闭 / 展开提示词/网关/诊断 / 标题 / 缩略图行（含横向滚动）/ 密钥输入框 / 同意复选框 / 「发送截图给视觉模型」/「查看原始返回」 | PASS | `shots-0.7/01-rolling-6pages-collapsed.png` |
| 3 | 点「展开提示词/网关/诊断」：按钮变「收起提示词/网关/诊断」，显示 6 页逐页诊断（窗口 #253 · 原图 1260x2800，JPEG 148/159/160/138/167/182 KB，质量 85）与默认 JSON 提示词全文 | PASS | `shots-0.7/02-details-expanded.png` |
| 4 | 点「收起提示词/网关/诊断」后面板回到折叠态；在折叠态密钥框输入密钥（圆点回显，不回显明文）、勾选 HTTP 同意 → 点「发送截图给视觉模型」；约 12 秒返回 | PASS | 截屏过程见 03 |
| 5 | 6 页请求返回结构化 JSON，`Answers.render` 显示「答案卡：7-B 8-D 9-D 10-C 11-C 12-D 13-D」+ 7 条逐题（选项全文 + 「图片显示正确答案为 …」依据），无重复题提示（模型按提示词未重复输出） | PASS | `shots-0.7/03-answer-card.png` |
| 6 | 点「查看原始返回」：显示网关原始 JSON（`{"questions":[{"number":"7","answer":"B","option_text":"固摄作用",…},…]}`），与答案卡一致 | PASS | `shots-0.7/04-raw-json.png` |
| 7 | 点面板「关闭」：面板移除、chip 回到右侧 7 按钮，前台回到小程序；进程存活（`dumpsys window` 聚焦 `AppBrandUI00`） | PASS | `shots-0.7/05-closed-chip-restored.png` |
| 8 | 「设置」App 点「截屏识题」：分窗口截屏正常取得设置窗口（含滚动连拍 3 页），说明系统设置窗口非 FLAG_SECURE | PASS（附带） | 过程截屏（scratch，未入库） |
| 9 | 去重/合并/冲突渲染：host 测试 58 checks（含 `第3题`/`03`/`3.` 归一、空字段补齐、冲突保留首次并输出 `1: B / C`、无题号项不合并） | PASS（host） | `AnswersTest` 58 checks |
| 10 | 截屏错误码 2/3/6（无权限 / 间隔过短 / FLAG_SECURE）真机文案 | 按用户决定不验证（非阻塞） | 见下 |

## 缺陷 / 观察项

| 严重级 | 描述 | 处置 |
|---|---|---|
| P1（已修） | D1 首次实现把「展开/收起」按钮误加到 `l.addView(detailBtn)` 重复位置（编译前发现），改为只放顶部一行且 `setMinWidth(dp(190))` 保证中文文案完整显示 | 已修，真机截图 02 确认 |
| — | 无新增 P0/P1 | — |
| 观察 | 键盘弹出时面板仍被压缩（`SOFT_INPUT_ADJUST_RESIZE`），输入密钥时需按返回键收键盘再点发送/同意；密钥框已有圆点回显 | 记入下阶段（与 0.6 相同） |
| 观察 | 多图请求（6 页）耗时约 12 秒；`readTimeout` 90s 足够 | — |
| 观察 | 展开诊断后需向下滚动才能看到提示词文本的末尾（6 页诊断占用空间） | 可接受 |

## 截屏错误码真机验证（D3）

- 尝试：用「设置」App 验证——截屏正常取得内容（分窗口 + 滚动连拍 3 页），并非 FLAG_SECURE 页面。
- 尝试其他 App 时因打开了银行类 App 被用户制止（已 `force-stop com.icbc` / `com.yitong.mbank`，未读取/上传任何内容）。
- 尝试 B 站视频评论页：普通页面，`截屏识题` 正常截到（窗口 #65，JPEG 245 KB），窗口 flag 无 FLAG_SECURE。
- **用户决定不做该项验证（非阻塞）**：`FLAG_SECURE` 是系统/应用明确禁止截屏，产品边界为「不绕过 FLAG_SECURE，遇到错误码 6 只提示并中止」，无需为验证文案而专门找受保护页面。
- 此前状态：错误码 2/3/6 的文案映射由 `ShotPolicyTest` 27 checks 覆盖，真机未触发。

## 结论

- 0.7 两项下一步（面板折叠、多图答案去重/合并）已完成：场景 1–8 PASS（场景 9 为 host 测试；场景 10 按用户决定不验证）。
- 构建：9 个 host 测试 171 checks（Alignment 12、Window 6、ClickGuard 11、OcrPolicy 8、Core 16、Vision 21、ShotPolicy 27、Pages 24、Answers 58）全过；`build/PracticeReader-0.7-fold-dedupe-arm64.apk` 8,143,976 字节。
- 遗留：截屏错误码 2/3/6 真机文案未触发（按用户决定不做，`ShotPolicyTest` 覆盖映射）；单屏页「当前页只有一屏或已在页底」文案真机待验（host 已测）。
