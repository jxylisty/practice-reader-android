# 文档索引（practice-reader-android）

| 文档 | 内容 |
|---|---|
| `README.md` | 项目总览、构建与真机使用步骤、0.5 截屏识题说明 |
| `docs/VISION-OCR.md` | 0.5 截屏识题实现细节、地址策略、真机实测结果、已知问题 |
| `docs/research/01-phone-auto-answer-survey.md` | 手机自动做题/搜题方案调研（开源、闭源、取题路径对比、Top 3 建议、风险） |
| `docs/test/ux-acceptance-0.5.md` | 0.5 真机验收记录（10 场景、缺陷清单、证据截图） |
| `docs/test/shots-0.5/` | 验收截图（00 基线 ~ 08 读屏预览黑块） |
| `docs/PROGRESS.md` | 阶段进度与遗留 |
| `THIRD_PARTY.md` | 离线 OCR 依赖与许可证 |

## 关键代码入口

- `src/app/practice/Reader.java`：无障碍悬浮窗（读屏/读多页/截屏识题/样例核对/粘贴文字）
- `src/app/practice/Shot.java`：`AccessibilityService.takeScreenshot()` 封装（API 30+）
- `src/app/practice/Vision.java`：OpenAI 兼容多模态请求体构造（JPEG data URL）
- `src/app/practice/Core.java`：网关 URL 校验（HTTPS / 本机与局域网 HTTP）
- `src/app/practice/ShotPolicy.java`：截屏能力与错误码映射
- `src/app/practice/Ocr.java` / `OcrPolicy.java`：本地 Tesseract 离线 OCR
- `res/xml/reader.xml`：无障碍服务配置（`canTakeScreenshot="true"`）
- `tests/`：7 个 host 测试（Alignment/Window/ClickGuard/OcrPolicy/Core/Vision/ShotPolicy）
