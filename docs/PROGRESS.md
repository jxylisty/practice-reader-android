# 进度（2026-12-19）

## 本阶段目标：解决「微信小程序页面拿不到无障碍节点 → 拿到题目给 AI」

| 交付物 | 状态 | 说明 |
|---|---|---|
| 调研报告（开源/闭源/技术路径） | DONE | `docs/research/01-phone-auto-answer-survey.md`（555 行，10+ 开源、14 闭源/系统功能、10 路径对比） |
| 根因确认 | DONE | 小程序 AppBrandUI 不向第三方无障碍服务暴露节点（`uiautomator dump` 仅空 FrameLayout）；微信 8.0.52+ 节点混淆 + ROM 过滤 |
| 取题主链路（截屏 → VLM） | DONE | `截屏识题` 按钮 + `Shot.java` + `Vision.java` + 预览面板 + `canTakeScreenshot` |
| 真机验证 | DONE | vivo V2309A / Android 16：截屏 1260x2800 JPEG 148 KB → `gemini-3-flash` 约 3 s 返回 B. 脾及依据 |
| 构建修复 | DONE | `build.sh` 补 tess 依赖/新增类测试；`build-ocr.sh` 加新测试；版本 0.5-vision-ocr（versionCode 6） |
| 验收记录 | DONE | `docs/test/ux-acceptance-0.5.md` + `docs/test/shots-0.5/`，10/10 场景通过，无 P0/P1 |
| host 测试 | DONE | Alignment 12、Window 6、ClickGuard 11、OcrPolicy 8、Core 16、Vision 10、ShotPolicy 13 |

## 遗留（未做 / 下阶段）

- 多页题目连续截屏/自动滚动；`takeScreenshotOfWindow` 只截小程序窗口（API 34+）未验证。
- 地址/模型/密钥输入框的 UX 优化（P2）：标签明确、键盘遮挡处理。
- 旧文本预览面板 `FLAG_SECURE` 与新视觉面板策略不一致（P3，有意为之）。
- 真机未触发 `FLAG_SECURE` 错误码 6 的文案（代码已按 AOSP 常量映射）。
- v0.3 旧安装签名不同，升级需卸载；APK 仅 arm64-v8a、debug 签名。
- 合规/风控：产品定位「练习/自测」，不自动点击/提交；不得用于真实考试。

## 关键文件

- `docs/VISION-OCR.md`、`docs/research/01-phone-auto-answer-survey.md`、`docs/test/ux-acceptance-0.5.md`
- `src/app/practice/{Shot,Vision,ShotPolicy,Reader,Core}.java`、`res/xml/reader.xml`
- `build/PracticeReader-0.5-vision-ocr-arm64.apk`（8.1 MB，不入库）
