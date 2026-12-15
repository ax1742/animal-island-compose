<p align="center">
  <img src="docs/assets/header.svg" width="100%" alt="Animal Island Compose · Kotlin / Jetpack Compose" />
</p>

<h1 align="center">Animal Island Compose</h1>

<p align="center">
  把 <a href="https://github.com/guokaigdg/animal-island-ui/tree/v4.0.2">Animal Island UI</a> 的圆润轮廓、彩色硬阴影和按压回弹带到 Android。
</p>

<p align="center">
  <strong>v0.1.1 Beta</strong>　·　Android 6.0+　·　Kotlin 2.3.0　·　MIT
</p>

<p align="center">
  <a href="#体验画廊">体验画廊</a>　·　<a href="#接入组件库">快速接入</a>　·　<a href="COMPONENTS.md">组件索引</a>　·　<a href="BUILDING.md">从源码构建</a>　·　<a href="CHANGELOG.md">更新日志</a>
</p>

## 体验画廊

打开本仓库的 **Releases → v0.1.1**，下载 `animal-island-demo-0.1.1-26121301.apk`。在首页搜索中文或英文名称，即可体验 43 个组件族的 49 个示例。每页都可以切换主题、慢放或关闭动画。

<p align="center">
  <img src="docs/assets/gallery.png" width="29%" alt="画廊目录与双语搜索" />　
  <img src="docs/assets/button.png" width="29%" alt="Button 按钮示例" />　
  <img src="docs/assets/time-picker.png" width="29%" alt="TimePicker 时间面板" />
</p>

<p align="center"><sub>Android 开发版模拟器截图 · 目录与按钮来自 r10，时间面板来自 r9。当前 Beta 的细节可能有变化。</sub></p>

| 从这里开始 | 可以试试 |
| --- | --- |
| [Button 按钮](contracts/components/Button.md) | 长按主按钮，再拖出边界松手，观察阴影和点击计数 |
| [DatePicker 日期选择器](contracts/components/DatePicker.md) | 加载跨月预设，尝试改选起点，比较取消和确认后的回调 |
| [Chart 图表](contracts/components/Chart.md) | 在不同图形中选取数据，切换提示方式 |
| [Upload 上传](contracts/components/Upload.md) | 使用测试文件体验模拟进度、取消与本机 HTTP 失败场景 |

[浏览全部 49 个示例与 Kotlin 源码 →](COMPONENTS.md)

## 接入组件库

在 **Releases → v0.1.1** 下载 `animal-island-maven-0.1.1.zip`，把解压得到的 `island-maven/` 放到已开启 Compose 的 Android 工程根目录。本版通过本地 Maven 仓库分发。

**1. 配置仓库**　合并到 `settings.gradle.kts` 中现有的仓库配置。

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri(rootDir.resolve("island-maven"))
            content { includeGroup("io.github.animalisland.compose") }
        }
    }
}
```

**2. 添加依赖**　在应用模块的 `build.gradle.kts` 引入组件库。Gradle 会同时解析动效和设计令牌模块。

```kotlin
dependencies {
    implementation("io.github.animalisland.compose:ui-kit:0.1.1")
}
```

**3. 放一个按钮**　在 Compose 页面中调用 `IslandGreeting`。

```kotlin
import androidx.compose.runtime.Composable
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText

@Composable
fun IslandGreeting(onClick: () -> Unit) {
    Button(onClick = onClick, type = ButtonType.Primary) {
        ButtonText("你好，小岛！")
    }
}
```

网络图片和真实上传需由宿主声明网络权限。依赖版本、命令行构建和分发流程见 [BUILDING.md](BUILDING.md)。

## 源码导览

| 目录 | 内容 |
| --- | --- |
| [tokens](tokens/) | 颜色、字体、尺寸、组件样式与动画参数 |
| [motion](motion/) | 按压、进出场、循环和减少动画等可复用逻辑 |
| [ui-kit](ui-kit/) | Kotlin 组件实现和逻辑测试 |
| [app](app/) | 中文与英文演示、主题开关和独立路由 |
| [contracts](contracts/) | [组件契约](contracts/component-inventory.md)、[动效语义](contracts/motion-semantics.md)与[适配边界](contracts/parity-4.0.2.md) |

项目独立移植自 React 版 4.0.2。保留 4.1.0 快照用于[差异分析](verification/upstream-4.0.2-to-4.1.0.md)，当前发布版仍使用 4.0.2。维护方式见[上游同步](contracts/upstream-sync.md)。

## 测试版说明

本次构建号为 `26121301`。画廊使用测试签名。API 仍可能调整，部分图表、字形、阴影、系统文件选择和大字号表现与 Web 有差异。欢迎参考[贡献指南](CONTRIBUTING.md)提交 Issue，附上组件、机型、Android 版本和复现步骤。

## 许可与致谢

感谢 [guokaigdg](https://github.com/guokaigdg) 和 [Animal Island UI](https://github.com/guokaigdg/animal-island-ui) 的贡献者。本项目为独立的 Android 移植，使用 [MIT 许可](LICENSE)。字体、图标和其他依赖保留各自的[第三方声明](THIRD_PARTY_NOTICES.md)。
