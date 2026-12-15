# 设计令牌

默认值来自上游 4.0.2。48 个公开 CSS 属性映射到 `IslandTokens`，其中四个属于动画令牌。公共颜色、字体、字号、行高、间距、边框、阴影和高度由应用通过 `LocalIslandTokens` 覆盖。Less 期常量及局部字面量保留原有生效边界，鼠标悬停和触摸按压使用不同状态。其中 `@focus-yellow` 和 `@shadow-color-light` 属于 Less 内部令牌。

| 层 | 典型用法 |
| --- | --- |
| 运行时主题 | `IslandThemes.Default` 对照上游，`IslandThemes.Dark` 提供 Android 深色语义配色。按 `IslandTokens.copy` 局部覆盖，可在画廊对照默认主题。 |
| 静态来源 | `IslandSourceDefaults` 提供编译期私有值。上游对局部纯字面量颜色的使用不能随运行时令牌自动覆盖。 |
| 样式预设 | `IslandStyles` 保留 Button 45dp 中号、Input 和 Picker 的差异、主按钮硬边阴影及 Progress 两档渐变。其余组件的局部声明可在效果索引中按源路径查找。 |
| 尺寸及层级 | `IslandIconSize`、`IslandBreakpoints` 和 `IslandOverlayOrder` 保留已核对的物理数值。窗口层级和同一宿主的 `zIndex` 需各自按契约落实。 |
| Android 扩展 | 深色方案与 48dp Android 点击面积采用独立语义。组件需要同时考虑视觉尺寸与触摸尺寸。 |

字体使用与 4.0.2 快照一致的 Nunito 500/700/900 拉丁子集与 Noto Sans SC 400/500/700 简体中文子集。转换工具核对字符映射、字宽、字重、字号单位和版权字段。字体许可随 `tokens/src/main/assets/licenses/` 打包。Compose 当前暴露独立 `FontFamily`，默认主字体是 Nunito 并由 Android 执行缺字回退，需对照检查中英混排字形、旧版 Android 回退和字号放大。Noto Sans SC 的独立拉丁后备子集留在上游快照。

- [完整值与来源](../upstream-map.json)。
- [组件效果索引](../contracts/upstream-effects.json)。
- [动画令牌](animation/README.md)。

字体许可来源 [Nunito OFL](https://github.com/google/fonts/blob/main/ofl/nunito/OFL.txt) · [Noto Sans SC OFL](https://github.com/google/fonts/blob/main/ofl/notosanssc/OFL.txt)
