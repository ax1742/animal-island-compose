# DatePicker 移植任务

顺序 16 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [DatePicker.tsx:91](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/DatePicker.tsx#L91) · [状态、Props、事件、插槽与布局](../components/DatePicker.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/index.ts)。
- 样式 [date-picker.module.less](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/date-picker.module.less)。
- 上游测试 [DatePicker.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/DatePicker.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandStyles.pickerTrigger`、`IslandOverlayOrder.Modal`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/date_picker/DatePicker.kt` |
| 组件入口 | `DatePicker` |
| Android Studio 预览 | `@Preview DatePickerPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/date_picker/DatePickerDemo.kt` |
| Gallery 路由 | `components/date-picker` |

单日、月份、区间、禁用日期与可清除控件并列，控制或放开 open 状态。

## 动效清单与验收

- [picker](../motion-semantics.md#picker)
- [focus](../motion-semantics.md#focus)

选中区间、清空、Enter 和 Esc 或返回键逐路检查。面板 200ms 出入，退出中重开不被过期任务卸载，超窄区域仍可操作。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
