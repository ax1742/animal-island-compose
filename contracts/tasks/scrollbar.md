# Scrollbar 移植任务

顺序 06 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Scrollbar.tsx:34](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/Scrollbar.tsx#L34) · [状态、Props、事件、插槽与布局](../components/Scrollbar.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/index.ts)。
- 样式 [scrollbar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/scrollbar.module.less)。
- 上游测试 [Scrollbar.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/Scrollbar.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color-secondary`、`--animal-text-color`、`--animal-text-color-secondary`。
- 局部 CSS 属性 `--animal-scrollbar-size`、`--animal-scrollbar-thumb`、`--animal-scrollbar-thumb-hover`、`--animal-scrollbar-track`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/scrollbar/Scrollbar.kt` |
| 组件入口 | `Scrollbar` |
| Android Studio 预览 | `@Preview ScrollbarPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/scrollbar/ScrollbarDemo.kt` |
| Gallery 路由 | `components/scrollbar` |

并排放横向、纵向和双轴容器，提供 thumbSize 正值、零、负值与非有限输入。

## 动效清单与验收

- [scrollbar](../motion-semantics.md#scrollbar)

零和负值下可触摸、滚轮和键盘滚动。检查溢出边界、轨道开关与 200ms 滑块颜色反馈。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
