# SkeletonButton 移植任务

顺序 26 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Skeleton.tsx:133](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L133) · [状态、Props、事件、插槽与布局](../components/Skeleton.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/index.ts)。
- 样式 [skeleton.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/skeleton.module.less)。
- 上游测试 [Skeleton.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.test.tsx)。

## 实现前置

- Less 编译期令牌 `@border-radius-base`、`@border-radius-sm`。
- 前置 [Skeleton](skeleton.md)。复用 Skeleton 任务交付的骨架表面、遮罩及循环。尺寸仍来自本入口。 [Skeleton.tsx:137](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L137)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton_button/SkeletonButton.kt` |
| 组件入口 | `SkeletonButton` |
| Android Studio 预览 | `@Preview SkeletonButtonPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton_button/SkeletonButtonDemo.kt` |
| Gallery 路由 | `components/skeleton-button` |

三档尺寸和 active 切换，与实际按钮原始占位轮廓并列。

## 动效清单与验收

- [shimmer](../motion-semantics.md#shimmer)

按源对照 80×32、100×45、130×48dp 和圆角。复用 Skeleton 流光，装饰不抢焦点、允许尺寸覆盖。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
