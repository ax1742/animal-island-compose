# Animal Island Compose

**0.1.1 · 首个测试版 · 构建 26121301**  
Android 6.0+ · Kotlin · Jetpack Compose · MIT

[Animal Island UI 4.0.2](https://github.com/guokaigdg/animal-island-ui/tree/v4.0.2) 的独立 Android 移植。画廊收录 43 个组件族、49 个中英双语入口，支持中文与英文搜索、深浅主题和动效档位。入口覆盖不代表全部属性与视觉效果已逐项确认。

## 先试用

安装 `animal-island-demo-0.1.1-26121301.apk`。首页可搜索 Button 按钮、Card 卡片控件、DatePicker 日期选择器等。试用时可切换正常、慢放、关闭动画。日期选择先暂存，点击确定后再提交。上传示例提供模拟进度及本机回环 HTTP 服务，建议用测试文件。

应用 ID 为 `io.github.animalisland.compose.gallery`。分发包沿用内部画廊的测试签名，已关闭调试。r11 虽显示 0.1.12，但构建号是 13，本次升至 26121301。覆盖安装要求应用 ID 和签名一致。自行构建使用本机的测试密钥，签名可能不同。正式上架需配置独立的发布签名并规划升级路径。

## 在自己的项目里接入

从完整发布包取出 Maven 压缩包，解压后将 `island-maven/` 放在宿主工程根目录，保留内部目录结构。宿主需启用 Compose，建议先使用下表中的构建版本。仓库仅包含本项目的三个模块，AndroidX、Kotlin、OkHttp 等依赖由 Gradle 从 Google Maven、Maven Central 或本机缓存解析。

在宿主 `settings.gradle.kts` 的 `dependencyResolutionManagement.repositories` 中加入本地仓库，保留已有的 `google()` 和 `mavenCentral()`。

```kotlin
maven {
    url = uri(rootDir.resolve("island-maven"))
    content { includeGroup("io.github.animalisland.compose") }
}
```

在应用模块 `build.gradle.kts` 中添加依赖。ui-kit 自动传递 motion 与 tokens。

```kotlin
dependencies {
    implementation("io.github.animalisland.compose:ui-kit:0.1.1")
}
```

在任意 Compose 页面中调用按钮。

```kotlin
import androidx.compose.runtime.Composable
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText

@Composable
fun IslandGreeting(onClick: () -> Unit) {
    Button(onClick = onClick, type = ButtonType.Primary) {
        ButtonText("你好，小岛")
    }
}
```

如需网络图片或上传，宿主自行声明 `android.permission.INTERNET` 并配置服务端。普通本地组件不依赖 Demo 的网络配置。

## 从源码构建

| 项目 | 本版配置 |
| --- | --- |
| SDK | min 23，compile / target 36，Build Tools 35.0.0 |
| 工具链 | JDK 17 或 21，Gradle 8.13，AGP 8.13.2 |
| Kotlin / Compose | Kotlin 与 Compose 编译插件 2.3.0，BOM 2025.11.01 |
| 辅助脚本 | Python 3.11+，获取新上游快照还需要 Git 和网络 |

打开源码包中的 `animal-island-compose/`，设置 `ANDROID_HOME` 和 `JAVA_HOME`。日常开发运行 `./gradlew :app:assembleDebug`，Windows 使用 `gradlew.bat`。构建产物位于 `app/build/outputs/apk/debug/app-debug.apk`。

分发构建使用下面的顺序。第一步在 `build/island-maven/` 生成 Release AAR、源码 JAR、POM 和 Gradle 元数据。第二步让整个画廊只通过仓库坐标接入组件库。构建记录保存在 `verification/gallery/<revision>/`。同一工作区重跑需指定未使用的记录名。

```sh
./gradlew publishAllPublicationsToIslandRepository :motion:testDebugUnitTest :ui-kit:testDebugUnitTest
python3 tools/build_gallery.py --beta --revision beta-26121301
python3 tools/verify_gallery.py --revision beta-26121301
python3 tools/verify_phase3.py
python3 -m unittest discover -s tools -p 'test_*.py'
```

发布归档前，在源码根目录用 Bash 或 PowerShell 7 将运行时依赖报告写到 UTF-8 文本，再执行打包检查。脚本从 `beta-<构建号>` 读取分发证据，核对测试、许可证与校验值，在 `dist/` 下生成归档。生成的根目录可直接作为测试版附件分发。

```sh
./gradlew -q -PislandRepository=build/island-maven :app:dependencies --configuration betaRuntimeClasspath > build/runtime.txt
python3 tools/package_beta.py --runtime build/runtime.txt
```

版本统一配置在 `gradle.properties`。分发前更新 `islandVersion` 和 `islandBuild`，构建号为北京时间日期 yyMMdd 后接当日两位发布序号 01–99。同一天第二次分发示例为 26121302。构建重试沿用当前序号，已经分发的 Maven 坐标不覆盖。修改库代码后分发新版本需递增库版本。

## 上游同步

代码依赖顺序为 tokens → motion → ui-kit → app。活动映射记录在 `upstream-map.json`。源码含 4.0.2 和独立的 4.1.0 只读快照，后者仅用于差异演练。解压工具若丢失权限，可在 POSIX 系统运行 `chmod -R a-w upstream/animal-island-ui-4.0.2 upstream/animal-island-ui-4.1.0`。

```sh
python3 tools/verify_upstream.py
python3 tools/diff_upstream.py upstream/animal-island-ui-4.1.0
```

其他新版本先运行 `python3 tools/capture_upstream.py <版本号>` 获取独立快照，再将上述差异命令的目录改为实际版本。工具核对 Git 标签、npm gitHead 和文件清单，分析变更及其依赖，并列出回归任务。代码移植、契约审核和基线切换需单独执行。请勿覆盖活动快照。

## 已知边界与许可

测试版 API 可能调整。图表、字体、阴影和系统文件选择的表现受平台影响。窄屏日期范围使用单月翻页，日期格式仅支持常用模板。键盘、读屏、大字号与动效的实机效果仍待确认。

[更新日志](CHANGELOG.md) · [MIT 许可](LICENSE) · [第三方声明](THIRD_PARTY_NOTICES.md)

[仓库首页](README.md) · [组件索引](COMPONENTS.md)

源码内可继续查看 `contracts/component-inventory.md`、`contracts/parity-4.0.2.md`、`contracts/upstream-sync.md` 和 `AGENTS.md`。发布包提供 `SHA256SUMS`，在解压目录运行 `sha256sum -c SHA256SUMS` 可校验内容。Windows 使用 `Get-FileHash 文件名 -Algorithm SHA256` 对照清单。

## GitHub Pages

从 main 分支的 `/docs` 目录发布。默认 github.io 项目域名会自动解析仓库地址。自定义域名请配置 `docs/site.js` 中的 `customRepo`。组件变更后，运行 `python3 tools/site_catalog.py` 生成 README 使用的组件索引及网页目录，运行 `python3 tools/site_catalog.py --check` 复核。发新版时同步更新首页、站点版本号、Release 标签和下载附件名。
