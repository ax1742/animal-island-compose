# Badge 移植任务

顺序 22 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Badge.tsx:63](../../upstream/animal-island-ui-4.0.2/src/components/Badge/Badge.tsx#L63) · [状态、Props、事件、插槽与布局](../components/Badge.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Badge/index.ts)。
- 样式 [badge.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Badge/badge.module.less)。
- 上游测试 [Badge.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Badge/Badge.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-shadow-sm`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/badge/Badge.kt` |
| 组件入口 | `Badge` |
| Android Studio 预览 | `@Preview BadgePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/badge/BadgeDemo.kt` |
| Gallery 路由 | `components/badge` |

遍历有无锚点、圆点、0/showZero、99/100、size 及配色。

## 动效清单与验收

- [badge](../motion-semantics.md#badge)

锚点右上叠放与独立模式分别测尺寸。显示事件触发 250ms 缩放，关闭动画直接可见。数字溢出格式和读屏描述一致。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
