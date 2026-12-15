# Skeleton 移植任务

顺序 25 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Skeleton.tsx:40](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L40) · [状态、Props、事件、插槽与布局](../components/Skeleton.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/index.ts)。
- 样式 [skeleton.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/skeleton.module.less)。
- 上游测试 [Skeleton.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.test.tsx)。

## 实现前置

- Less 编译期令牌 `@border-radius-base`、`@border-radius-sm`。
- 交付内部占位表面，负责静态/流光和裁剪。三种骨架子入口通过该表面复用。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton/Skeleton.kt` |
| 组件入口 | `Skeleton` |
| Android Studio 预览 | `@Preview SkeletonPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton/SkeletonDemo.kt` |
| Gallery 路由 | `components/skeleton` |

text、circle、rect、paragraph，切换 rows、宽度覆盖、children、loading 和 active。

## 动效清单与验收

- [shimmer](../motion-semantics.md#shimmer)

对照 1.6s 流光及占位尺寸。loading=false 有 children 时切回内容，空 children 按源规则处理，样式先后保持，关闭动画保留占位。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
