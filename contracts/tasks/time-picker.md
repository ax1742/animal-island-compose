# TimePicker 移植任务

顺序 17 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [TimePicker.tsx:94](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/TimePicker.tsx#L94) · [状态、Props、事件、插槽与布局](../components/TimePicker.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/index.ts)。
- 样式 [time-picker.module.less](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/time-picker.module.less)。
- 上游测试 [TimePicker.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/TimePicker.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandStyles.pickerTrigger`、`IslandOverlayOrder.Modal`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/time_picker/TimePicker.kt` |
| 组件入口 | `TimePicker` |
| Android Studio 预览 | `@Preview TimePickerPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/time_picker/TimePickerDemo.kt` |
| Gallery 路由 | `components/time-picker` |

组合含秒和省略秒等格式、小时/分钟/秒步长、清空、受控 open、错误和警告。

## 动效清单与验收

- [picker](../motion-semantics.md#picker)
- [focus](../motion-semantics.md#focus)

时间列可滚动并对齐已选项，确认和清空分别回传格式化值与空值。快速关闭再打开会取消旧退出，触发器恢复焦点。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
