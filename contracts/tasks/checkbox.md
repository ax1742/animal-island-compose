# Checkbox 移植任务

顺序 12 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Checkbox.tsx:37](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/Checkbox.tsx#L37) · [状态、Props、事件、插槽与布局](../components/Checkbox.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/index.ts)。
- 样式 [checkbox.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/checkbox.module.less)。
- 上游测试 [Checkbox.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/Checkbox.test.tsx)。

## 实现前置

- Less 编译期令牌 `@focus-yellow`、`@font-family`、`@font-size-base`、`@font-size-lg`、`@font-size-sm`、`@motion-duration-base`、`@motion-duration-fast`、`@motion-ease`、`@primary-color`、`@primary-color-active`、`@spacing-lg`、`@spacing-md`、`@spacing-sm`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/checkbox/Checkbox.kt` |
| 组件入口 | `Checkbox` |
| Android Studio 预览 | `@Preview CheckboxPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/checkbox/CheckboxDemo.kt` |
| Gallery 路由 | `components/checkbox` |

复选组横/纵排列、受控/默认值、个别与整组禁用，使用键盘和触摸。

## 动效清单与验收

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

组选中结果与事件一致，描边延迟及飞溅从选中触发，取消选中或禁用时迟到效果停止。可访问状态和焦点清晰。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
