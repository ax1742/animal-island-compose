# Rate 移植任务

顺序 14 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Rate.tsx:37](../../upstream/animal-island-ui-4.0.2/src/components/Rate/Rate.tsx#L37) · [状态、Props、事件、插槽与布局](../components/Rate.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Rate/index.ts)。
- 样式 [rate.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Rate/rate.module.less)。
- 上游测试 [Rate.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Rate/Rate.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-spacing-sm`、`--animal-spacing-xs`、`--animal-text-color`、`--animal-text-color-disabled`、`--animal-warning-color`、`--animal-warning-color-active`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/rate/Rate.kt` |
| 组件入口 | `Rate` |
| Android Studio 预览 | `@Preview RatePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/rate/RateDemo.kt` |
| Gallery 路由 | `components/rate` |

展示不同星数、尺寸、readonly、allowClear 及受控和默认值。

## 动效清单与验收

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

鼠标 hover 的预览值与已选值分离。测试快速连续评分、重选清零、60ms 交错弹出及关闭动画后的星形和读屏反馈。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
