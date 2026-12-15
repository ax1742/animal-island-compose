# Chart 移植任务

顺序 45 · 数据展示 · 已纳入画廊构建

**样板组件**。建立容器响应、Canvas 绘制、数据语义和密集输入参照。

## 上游来源和契约

- 入口 [Chart.tsx:33](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.tsx#L33) · [状态、Props、事件、插槽与布局](../components/Chart.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Chart/index.ts) · [Cartesian.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Cartesian.tsx) · [Polar.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Polar.tsx) · [Specialty.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Specialty.tsx) · [geometry.ts](../../upstream/animal-island-ui-4.0.2/src/components/Chart/geometry.ts) · [interaction.ts](../../upstream/animal-island-ui-4.0.2/src/components/Chart/interaction.ts) · [ChartTooltip.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/ChartTooltip.tsx) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Chart/types.ts)。
- 样式 [chart.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Chart/chart.module.less)。
- 上游测试 [Chart.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-bg-color-secondary`、`--animal-border-color-light`、`--animal-font-family`、`--animal-primary-color`、`--animal-text-color`、`--animal-text-color-disabled`、`--animal-text-color-secondary`。
- 已有 Kotlin 样式预设 `IslandBreakpoints.narrowViewportMax`。
- 前置 [NoData](no-data.md)。上游直接使用此组件。 [Chart.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.tsx#L3)
- 前置 [Button](button.md)。上游直接使用此组件。 [Chart.tsx:4](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.tsx#L4)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/chart/Chart.kt` |
| 组件入口 | `Chart` |
| Android Studio 预览 | `@Preview ChartPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/chart/ChartDemo.kt` |
| Gallery 路由 | `components/chart` |

19 种 ChartType 均有独立样本，一张演示页令 width 切到窄容器，提供隐藏图例、数据点锁定、空态、加载、animated。

## 动效清单与验收

- [chart](../motion-semantics.md#chart)
- [tooltip](../motion-semantics.md#tooltip)

核对 4.0.2 的窄地图及刻度裁切、长标签、K 线上涨配色和单边轴范围。动画仅改变展示，不重算业务数据。密集输入和换系列不能产生陈旧命中、提示或回调。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
