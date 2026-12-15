# Pagination 移植任务

顺序 33 · 导航 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Pagination.tsx:187](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/Pagination.tsx#L187) · [状态、Props、事件、插槽与布局](../components/Pagination.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/index.ts)。
- 样式 [pagination.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/pagination.module.less)。
- 上游测试 [Pagination.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/Pagination.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandOverlayOrder.PaginationOptions`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/pagination/Pagination.kt` |
| 组件入口 | `Pagination` |
| Android Studio 预览 | `@Preview PaginationPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/pagination/PaginationDemo.kt` |
| Gallery 路由 | `components/pagination` |

多页、边界、每页条数、showQuickJumper、showTotal、两种状态控制、禁用。

## 动效清单与验收

- [press](../motion-semantics.md#press)
- [dropdown](../motion-semantics.md#dropdown)
- [game-cursor](../motion-semantics.md#game-cursor)

页号改变、页大小和总量联动夹紧。键盘可操作规格浮层和跳页，菜单入场及游戏装饰切换不妨碍事件。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
