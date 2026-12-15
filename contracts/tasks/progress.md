# Progress 移植任务

顺序 29 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Progress.tsx:24](../../upstream/animal-island-ui-4.0.2/src/components/Progress/Progress.tsx#L24) · [状态、Props、事件、插槽与布局](../components/Progress.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Progress/index.ts)。
- 样式 [progress.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Progress/progress.module.less)。
- 上游测试 [Progress.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Progress/Progress.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandStyles.progressFill`。
- 复用「共享波层相位与绘制」，由 [Divider](divider.md) 先行验收。[Progress.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Progress/Progress.tsx#L3)
- 复用「场景图映射」，由 [Background](background.md) 先行验收。[Progress.tsx:6](../../upstream/animal-island-ui-4.0.2/src/components/Progress/Progress.tsx#L6)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/progress/Progress.kt` |
| 组件入口 | `Progress` |
| Android Studio 预览 | `@Preview ProgressPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/progress/ProgressDemo.kt` |
| Gallery 路由 | `components/progress` |

显示三档高度、渐变与场景填充、波浪选项、格式化和可变 duration。

## 动效清单与验收

- [progress](../motion-semantics.md#progress)
- [wave](../motion-semantics.md#wave)

0→73→25→100 连续调整时从当前宽度反向，边界钳制和完成切色正确。波浪只在允许范围播放，读屏获取目标进度。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
