# BackTop 移植任务

顺序 34 · 导航 · 已纳入画廊构建

## 上游来源和契约

- 入口 [BackTop.tsx:21](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/BackTop.tsx#L21) · [状态、Props、事件、插槽与布局](../components/BackTop.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/index.ts)。
- 样式 [back-top.module.less](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/back-top.module.less)。
- 上游测试 [BackTop.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/BackTop.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandOverlayOrder.Modal`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/back_top/BackTop.kt` |
| 组件入口 | `BackTop` |
| Android Studio 预览 | `@Preview BackTopPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/back_top/BackTopDemo.kt` |
| Gallery 路由 | `components/back-top` |

页面滚动与指定滚动容器两种目标，切换阈值和 duration。

## 动效清单与验收

- [scroll](../motion-semantics.md#scroll)
- [press](../motion-semantics.md#press)

超过阈值后火箭出现，触发 300ms 缓动。滚动中手势接管、快速连点、减少动画直接到顶，焦点与读屏目标正确。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
