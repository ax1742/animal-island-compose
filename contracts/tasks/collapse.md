# Collapse 移植任务

顺序 21 · 反馈 · 已纳入画廊构建

**样板组件**。建立测量驱动的开合、布局与焦点参照。

## 上游来源和契约

- 入口 [Collapse.tsx:20](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/Collapse.tsx#L20) · [状态、Props、事件、插槽与布局](../components/Collapse.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/index.ts)。
- 样式 [collapse.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/collapse.module.less)。
- 上游测试 [Collapse.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/Collapse.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-border-color`、`--animal-border-radius-base`、`--animal-border-width`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-motion-duration-base`、`--animal-motion-duration-fast`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-primary-color-hover`、`--animal-spacing-lg`、`--animal-spacing-md`、`--animal-spacing-sm`、`--animal-spacing-xl`、`--animal-spacing-xs`、`--animal-text-color`、`--animal-text-color-secondary`。
- 已有 Kotlin 样式预设 `IslandIconSize.collapseFish`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/collapse/Collapse.kt` |
| 组件入口 | `Collapse` |
| Android Studio 预览 | `@Preview CollapsePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/collapse/CollapseDemo.kt` |
| Gallery 路由 | `components/collapse` |

展示短和长答案、默认开闭、disabled、可聚焦答案，以及改变内容高度的操作。

## 动效清单与验收

- [expand](../motion-semantics.md#expand)

按住慢放后做连续开合。高度从当前帧反向，图标和内边距独立使用对应时序。收起时移除不可见焦点，标题展开语义保留。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
