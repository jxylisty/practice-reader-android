# 文档索引（practice-reader-android）

| 文档 | 内容 |
|---|---|
| `README.md` | 项目总览、构建与真机使用步骤、0.3–0.8 功能说明 |
| `docs/VISION-OCR.md` | 0.5–0.8 截屏识题实现细节：窗口截屏、滚动连拍、结构化 JSON 答案、面板折叠、多图去重合并、多页并发请求、地址策略、真机实测、已知问题 |
| `docs/research/01-phone-auto-answer-survey.md` | 手机自动做题/搜题方案调研（开源、闭源、取题路径对比、Top 3 建议、风险） |
| `docs/test/ux-acceptance-0.5.md` | 0.5 真机验收记录（10 场景、缺陷清单、证据截图） |
| `docs/test/ux-acceptance-0.6.md` | 0.6 真机验收记录（10 场景、P0 已修、观察项、网关直连复核） |
| `docs/test/ux-acceptance-0.7.md` | 0.7 真机验收记录（10 场景：面板折叠、多图去重合并、错误码验证状态） |
| `docs/test/ux-acceptance-0.8.md` | 0.8 真机验收记录（10 场景：多页并发 + 基准对比、IO 线程与手势回调） |
| `docs/test/shots-0.5/` | 0.5 验收截图（00 基线 ~ 08 读屏预览黑块） |
| `docs/test/shots-0.6/` | 0.6 验收截图（00 基线 7 按钮 ~ 07 关闭后 chip 恢复） |
| `docs/test/shots-0.7/` | 0.7 验收截图（01 折叠面板 6 页 ~ 05 关闭后 chip 恢复） |
| `docs/test/shots-0.8/` | 0.8 验收截图（01 两页面板 ~ 05 原始分段返回） |
| `docs/PROGRESS.md` | 阶段进度与遗留 |
| `THIRD_PARTY.md` | 离线 OCR 依赖与许可证 |

## 关键代码入口

- `src/app/practice/Reader.java`：无障碍悬浮窗（读屏/读多页/截屏识题/滚动连拍/样例核对/粘贴文字）；`shotQuestion/nextShot/finishShots/visionPreview/requestVision`
- `src/app/practice/Shot.java`：`takeScreenshotOfWindow`（API 34+，失败回退 `takeScreenshot`）+ `dispatchGesture` 上滑 + JPEG 压缩与 32×32 签名
- `src/app/practice/ShotPolicy.java`：截屏能力、窗口截屏回退判定、上滑坐标、错误码映射
- `src/app/practice/Pages.java`：滚动去重签名（`signature/diff/same/repeats`）、页数上限与 `bottomReason` 文案
- `src/app/practice/Vision.java`：结构化 JSON 提示词、多图 OpenAI 兼容请求体（1..8 张 JPEG data URL）
- `src/app/practice/Answers.java`：纯 Java JSON 解析（含代码块/散文/map 形态）→ 按题号去重/补齐/冲突提示 → 答案卡 + 逐题渲染
- `src/app/practice/Core.java`：网关 URL 校验（HTTPS / 本机与局域网 HTTP）
- `src/app/practice/Ocr.java` / `OcrPolicy.java`：本地 Tesseract 离线 OCR
- `res/xml/reader.xml`：无障碍服务配置（`canTakeScreenshot="true"` `canPerformGestures="true"` `canRetrieveWindowContent="true"`）
- `tests/`：9 个 host 测试（Alignment/Window/ClickGuard/OcrPolicy/Core/Vision/ShotPolicy/Pages/Answers）
