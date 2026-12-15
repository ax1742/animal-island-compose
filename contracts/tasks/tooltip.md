# Tooltip 移植任务

顺序 30 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Tooltip.tsx:71](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/Tooltip.tsx#L71) · [状态、Props、事件、插槽与布局](../components/Tooltip.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/index.ts)。
- 样式 [tooltip.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/tooltip.module.less)。
- 上游测试 [Tooltip.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/Tooltip.test.tsx)。

## 实现前置

- Less 编译期令牌 `@border-radius-sm`、`@border-width`、`@font-family`、`@font-size-sm`、`@motion-duration-base`、`@motion-ease`、`@shadow-base`。
- 已有 Kotlin 样式预设 `IslandIconSize.tooltipArrow`、`IslandIconSize.islandTooltipArrow`、`IslandOverlayOrder.AnchoredHint`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tooltip/Tooltip.kt` |
| 组件入口 | `Tooltip` |
| Android Studio 预览 | `@Preview TooltipPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tooltip/TooltipDemo.kt` |
| Gallery 路由 | `components/tooltip` |

default/island、多锚点方向、hover、click 和窄屏长 CJK 提示。

## 动效清单与验收

- [tooltip](../motion-semantics.md#tooltip)

测试目标移入提示再移出、延迟取消、键盘发现、点触关闭。文字正常测量，箭头位置与 250ms 过渡匹配。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
