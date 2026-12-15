# Loading 移植任务

顺序 24 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Loading.tsx:14](../../upstream/animal-island-ui-4.0.2/src/components/Loading/Loading.tsx#L14) · [状态、Props、事件、插槽与布局](../components/Loading.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Loading/index.ts) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Loading/types.ts) · [Sailboat.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Loading/Sailboat.tsx)。
- 样式 [loading.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Loading/loading.module.less) · [sailboat.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Loading/sailboat.module.less)。
- 上游测试 [Loading.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Loading/Loading.test.tsx)。

## 实现前置

- 局部 CSS 属性 `--animal-loading-mask-duration`、`--animal-loading-mask-r`、`--animal-sailboat-wave-scroll`。
- 已有 Kotlin 样式预设 `IslandOverlayOrder.Loading`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/loading/Loading.kt` |
| 组件入口 | `Loading` |
| Android Studio 预览 | `@Preview LoadingPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/loading/LoadingDemo.kt` |
| Gallery 路由 | `components/loading` |

雪、船、圆形揭示、活动时延、退场时长与 zIndex。提供快速重开按钮。

## 动效清单与验收

- [loading](../motion-semantics.md#loading)

初始 active 不露背后内容，延迟前取消不闪，退场中重开不卸载现遮罩。循环减少后保留静态可读场景，宿主仍可控。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
