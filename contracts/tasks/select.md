# Select 移植任务

顺序 15 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Select.tsx:50](../../upstream/animal-island-ui-4.0.2/src/components/Select/Select.tsx#L50) · [状态、Props、事件、插槽与布局](../components/Select.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Select/index.ts)。
- 样式 [select.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Select/select.module.less)。
- 上游测试 [Select.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Select/Select.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-motion-duration-fast`、`--animal-motion-ease`。
- 已有 Kotlin 样式预设 `IslandOverlayOrder.AnchoredHint`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/select/Select.kt` |
| 组件入口 | `Select` |
| Android Studio 预览 | `@Preview SelectPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/select/SelectDemo.kt` |
| Gallery 路由 | `components/select` |

展示 default/game、可搜索、clear、无结果、触发器靠近屏幕四边、选项较多及受控值。

## 动效清单与验收

- [dropdown](../motion-semantics.md#dropdown)
- [game-cursor](../motion-semantics.md#game-cursor)

菜单位置测量后入场，关闭按 4.0.2 直接移除。有鼠标/键盘/触摸时检查活动项与已选区分、clear 与 onSearch 次数、焦点恢复。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
