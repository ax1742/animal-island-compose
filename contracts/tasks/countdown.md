# Countdown 移植任务

顺序 40 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Countdown.tsx:145](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/Countdown.tsx#L145) · [状态、Props、事件、插槽与布局](../components/Countdown.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/index.ts) · [motion.ts](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/motion.ts)。
- 样式 [countdown.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/countdown.module.less)。
- 上游测试 [Countdown.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/Countdown.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-border-color`、`--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-shadow-sm`、`--animal-spacing-sm`、`--animal-text-color`、`--animal-text-color-secondary`。
- 局部 CSS 属性 `--animal-countdown-reminder-color`。
- 已有 Kotlin 样式预设 `IslandBreakpoints.narrowViewportMax`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/countdown/Countdown.kt` |
| 组件入口 | `Countdown` |
| Android Studio 预览 | `@Preview CountdownPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/countdown/CountdownDemo.kt` |
| Gallery 路由 | `components/countdown` |

剩余时间、format、前缀、提醒阈值、普通/紧急 shake 及变更目标。

## 动效清单与验收

- [count](../motion-semantics.md#count)
- [shake](../motion-semantics.md#shake)

实时进度与帧分离，数字滚动可更新目标。跨阈值进入 1000/650ms 抖动，减少运动只保留语义与色彩，onFinish 每轮一次。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
