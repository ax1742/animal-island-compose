# Calendar 移植任务

顺序 43 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Calendar.tsx:258](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/Calendar.tsx#L258) · [状态、Props、事件、插槽与布局](../components/Calendar.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/index.ts)。
- 样式 [calendar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/calendar.module.less)。
- 上游测试 [Calendar.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/Calendar.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-font-family`。
- 局部 CSS 属性 `--animal-calendar-accent`、`--animal-calendar-accent-soft`、`--animal-calendar-accent-tint`、`--animal-calendar-bar-height`、`--animal-calendar-bar-left`、`--animal-calendar-bar-top`、`--animal-calendar-bar-width`、`--animal-calendar-cell-height`、`--animal-calendar-col-width`、`--animal-calendar-header-height`、`--animal-calendar-number-size`、`--animal-calendar-row-height`、`--animal-calendar-scale`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/calendar/Calendar.kt` |
| 组件入口 | `Calendar` |
| Android Studio 预览 | `@Preview CalendarPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/calendar/CalendarDemo.kt` |
| Gallery 路由 | `components/calendar` |

按今日、跨月、受控值、受控面板、事件选择与范围拖曳切换。

## 动效清单与验收

- [calendar](../motion-semantics.md#calendar)
- [press](../motion-semantics.md#press)

七列轨道与跨日事件可裁切，日和导航反馈按 150ms。拖曳取消不会提交范围，键盘和读屏可辨识当前日期与已选择状态。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
