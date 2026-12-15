# 第三方声明

Animal Island Compose 是独立的 Android 移植项目。工程新增代码使用 MIT 许可，版权归 Animal Island Compose contributors。源文件中的第三方版权及许可继续适用。

| 来源 | 使用范围 | 随附许可 |
| --- | --- | --- |
| [Animal Island UI](https://github.com/guokaigdg/animal-island-ui/tree/v4.0.2) © 2026 guokaigdg | 组件、样式与随源素材的 Android 移植 | MIT，`ui-kit/src/main/assets/licenses/animal-island-ui-4.0.2.txt` |
| Naive Icons 1.17.0 © 2026 Naive Icons | 图标 | MIT，`ui-kit/src/main/assets/licenses/naive-icons-1.17.0.txt` |
| Nunito | 由上游 WOFF2 子集转换的 TTF | SIL OFL 1.1，`tokens/src/main/assets/licenses/nunito-ofl.txt` |
| Noto Sans SC | 由上游 WOFF2 子集转换的 TTF | SIL OFL 1.1，`tokens/src/main/assets/licenses/noto-sans-sc-ofl.txt` |

发布包根目录的 `licenses/`、AAR 及 APK 的 `assets/licenses/` 保留相应许可全文。源码另含 4.1.0 对照快照及其原始 LICENSE，未用于构建组件。上游项目名与商标仅用于说明来源，无官方背书。

构建和运行依赖包括 Gradle、Android Gradle Plugin、Kotlin、AndroidX、Compose、OkHttp 和 Okio。版本由项目版本目录及 Maven 元数据记录，运行时依赖树见发布包的 `checks/runtime.txt`。第三方代码沿用其各自许可，测试依赖不随组件库发布。

Gradle Wrapper、AndroidX、Kotlin、OkHttp 与 Okio 的 Apache License 2.0 文本随源码放在 `gradle/Apache-2.0.txt`。归档还保留 OkHttp Public Suffix List 所附的来源声明。请保留各依赖自身的许可文件。
