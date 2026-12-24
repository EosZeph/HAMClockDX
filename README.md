# HAMClockDX

HAMClockDX 是一款面向业余无线电爱好者的独立 Android 时钟应用。应用采用全屏横屏仪表盘，
可显示 UTC 和本地时间、电台信息、空间天气数据及短波传播状态，使用 Kotlin 和 Jetpack Compose
开发。当前版本为 `0.3.3`（`versionCode 6`）。

## 功能特性

- 提供四种时钟布局：HamClock 仪表盘、经典双栏、极简大字和复古面板。
- 提供深空和琥珀两种视觉主题。
- 支持通过全屏手势切换布局、数据面板模式及主题。
- 提供标准、比赛和传播三种数据面板模式。
- 提供呼号和梅登黑德网格字段，两项默认均为空。
- 支持离线呼号前缀识别，并显示对应 DXCC 实体名称和旗帜。
- 支持 NOAA SWPC 与 HamQSL 实时数据，并在离线时使用本地缓存。
- 可配置前台刷新间隔、时间显示、面板可见性和字体缩放。
- 使用 Android DataStore 在本地保存全部设置。
- 提供自适应启动图标和沉浸式横屏界面。

## 环境要求

- Android 7.1（API 25）或更高版本
- JDK 17
- Android SDK Platform 35
- Android Studio 或可正常运行的 Gradle 命令行环境

项目使用 Android Gradle Plugin 8.7.3、Kotlin 2.0.21 和 Gradle 8.9 Wrapper。
为了兼容 Android 7.1，项目对 Java 时间 API 启用了核心库脱糖。

## 构建

可直接使用 Android Studio 打开仓库根目录并配置 Android SDK，也可以为命令行构建配置
`JAVA_HOME` 和 `ANDROID_HOME`。

macOS 或 Linux：

```bash
./gradlew assembleDebug
```

Windows：

```powershell
.\gradlew.bat assembleDebug
```

Debug APK 输出位置：

```text
app/build/outputs/apk/debug/app-debug.apk
```

生成经过优化并使用 Android 调试证书签名的本地安装包：

```bash
./gradlew assembleLocalRelease
```

Windows：

```powershell
.\gradlew.bat assembleLocalRelease
```

可直接安装的本地 APK 输出位置：

```text
app/build/outputs/apk/localRelease/app-localRelease.apk
```

该构建会执行 R8 代码压缩和资源压缩，同时保留调试证书签名，适合本地侧载安装。
由于它使用本地调试签名证书，不应将其作为正式生产包发布。

生成未签名的正式发布候选包：

```bash
./gradlew assembleRelease
```

仓库中不包含正式签名密钥。分发正式签名 APK 前，请在版本控制范围之外配置私有签名密钥。

## 测试与代码检查

```bash
./gradlew testDebugUnitTest lintDebug
```

单元测试覆盖时间格式化和离线呼号识别功能。

## 数据与隐私

HAMClockDX 会从 NOAA SWPC 和 HamQSL 获取空间天气及传播数据。当网络服务不可用时，
应用会依次回退到本地缓存和演示数据。

应用设置、呼号、网格及网络缓存均保存在设备本地。应用不包含统计分析、广告、账号系统，
也不会申请位置权限。

## 项目结构

```text
app/src/main/java/com/hamclock/dx/
|-- core/       # 确定性的时间与呼号工具
|-- data/       # DataStore 持久化、网络数据与 DXCC 查询
|-- domain/     # 数据模型与仓库接口
`-- ui/         # Compose 布局、设置面板、主题和 ViewModel

app/src/test/   # JVM 单元测试
docs/           # 架构说明、图标方案与发布说明
gradle/wrapper/ # 可复现的 Gradle Wrapper
```

详细设计说明见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

## 仓库整洁规范

本机 SDK 配置、Gradle 缓存、IDE 文件、APK、签名密钥、截图和发布包均已通过 `.gitignore`
排除。可安装的 APK 和发布说明应通过 GitHub Releases 发布，不应提交到源码仓库。

完整发布检查清单见 [docs/RELEASING.md](docs/RELEASING.md)。
