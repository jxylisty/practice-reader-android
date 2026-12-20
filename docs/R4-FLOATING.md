# 拾题 R4：悬浮窗整合

## 从哪里开始
- 桌面打开「拾题 R4」，根据系统提示启用它自己的无障碍服务。手机保留旧版。
- 在「本机选填验收」或「本机填空验收」打开 App 自带的练习页，点悬浮球，再点「开始读题」。
- 精确匹配当前自有原生窗口后，只填空白控件。已选项、已有内容和已回读状态保留。做完读取原控件状态，最近结果保存在本机。
- 其他页面走只读入口。节点不足时，用 Android 14+ 已有单窗口截图入口进行一次本机补读；受保护窗口沿用系统限制。模型发送仍需明确手动触发。选填不会跨出 App 的自有原生练习，也没有提交入口。
- 今版的单选、填空闭环是自有原生样例；任意题型、多页普遍性，以及先前独立百题样机的 39.5 秒，都不作为本版本的通用结论。

## Windows ARM64 构建
需要 JDK、Python 3、Android SDK platform 35 / build-tools 35.0.0。给定以下离线依赖后执行 python tools/build_r4_windows.py：

- SHITI_TESS_INPUT：上游 tess.aar 和 chi_sim.traineddata 所在目录，默认 upstream，使用本仓库原有 fetch-ocr.sh 所固定的输入。
- SHITI_ORT_AAR：Maven 项 com.microsoft.onnxruntime:onnxruntime-android:1.29.0 的 AAR。
- SHITI_RAPID_ASSETS：已验收的 RapidOCR PP-OCRv4 资源目录，其中包含 models/det.onnx、models/rec.onnx、frames/recognition-dictionary.utf8。模型尚未随 Git 发布；本构建校验这三个文件的 SHA-256。原有 Tesseract-only 构建仍可使用，不包含 RapidOCR。
- 只生成独立签名测试 APK，不能覆盖旧版，也不需要旧版的签名或账号。构建会运行 13 组、268 项主机检查，并验证 APK 签名与对齐。
