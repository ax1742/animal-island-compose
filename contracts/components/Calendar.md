# Calendar 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Calendar`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/) · [完整 API 索引](../upstream-api.json)

- `CalendarProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/Calendar.tsx#L22)

入口默认值

- `Calendar` · `events = []`、`showEventTime = true`、`draggableEvents = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value 和 panelValue 分别支持受控与默认值。拖拽暂存范围，日期事件由 props 同步。 |
| Events | onChange、onPanelChange、onEventCreate。取消的拖拽不提交。 |
| Slots | 日期单元格、日历事件文本。 |
| 布局与尺寸 | 七列网格及事件跨列覆盖，受列宽约束时省略，支持跨月单元格。 |
| 无障碍 | 日期的可读名称、可选择状态、键盘导航和事件名称。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 当前月面板和今日标记 |
| hover | 可选日与导航高亮 |
| pressed | 点击日期或拖动预览 |
| focus | 日期焦点分明 |
| disabled | 遮蔽或禁用动作按源码判定 |
| loading | 不适用 |
| error | 不适用 |
| selected | 选择日期或事件范围，区别拖拽预览 |

## 动效清单

- [calendar](../motion-semantics.md#calendar)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-font-family`。
局部自定义属性 `--animal-calendar-accent`、`--animal-calendar-accent-soft`、`--animal-calendar-accent-tint`、`--animal-calendar-bar-height`、`--animal-calendar-bar-left`、`--animal-calendar-bar-top`、`--animal-calendar-bar-width`、`--animal-calendar-cell-height`、`--animal-calendar-col-width`、`--animal-calendar-header-height`、`--animal-calendar-number-size`、`--animal-calendar-row-height`、`--animal-calendar-scale`。

- [calendar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Calendar/calendar.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
