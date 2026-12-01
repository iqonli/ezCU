# 00ezCU

复制 HTTP/HTTPS 链接。支持系统打开方式、外部下载应用列表、文本分享菜单和文本选中菜单。无主界面、无桌面入口、无自定义图标、无权限、无第三方运行时依赖。

在菜单选择「00ezCpURL」即可复制，立即退出并以原生 Toast 显示内容预览（尝试在显示后 1 秒取消，实际时长由系统决定）。分享多个链接时按行复制；文本选中菜单复制完整原文。Android 系统自身的剪贴板提示可能另外出现。

## 构建

GitHub Actions → Build ezCU → Run workflow。使用 JDK 17、Gradle 8.13、SDK 36，签名别名 iqonli-1。

仓库 Secrets：MCX_KEYSTORE_B64、MCX_STORE_PASSWORD、MCX_KEY_PASSWORD。可选 MCX_EXPECTED_CERT_SHA256 用于验证签名证书。构建产物为 ezCU-1.0.3.apk，保留 3 天。

本地调试：gradle assembleDebug。
