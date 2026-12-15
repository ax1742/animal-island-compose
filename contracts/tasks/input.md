# Input 移植任务

顺序 10 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Input.tsx:27](../../upstream/animal-island-ui-4.0.2/src/components/Input/Input.tsx#L27) · [状态、Props、事件、插槽与布局](../components/Input.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Input/index.ts)。
- 样式 [input.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Input/input.module.less)。
- 上游测试 [Input.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Input/Input.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-error-color-active`、`--animal-font-family`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-font-size-sm`、`--animal-height-base`、`--animal-height-lg`、`--animal-height-sm`、`--animal-line-height-base`、`--animal-motion-duration-base`、`--animal-motion-duration-fast`、`--animal-motion-ease`、`--animal-warning-color-active`。
- 已有 Kotlin 样式预设 `IslandStyles.input`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/input/Input.kt` |
| 组件入口 | `Input` |
| Android Studio 预览 | `@Preview InputPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/input/InputDemo.kt` |
| Gallery 路由 | `components/input` |

展示受控与非受控、多尺寸、prefix/suffix、清空、禁用、普通/警告/错误样例。

## 动效清单与验收

- [focus](../motion-semantics.md#focus)
- [press](../motion-semantics.md#press)

验证输入、光标、选择、中文 IME、清空和回调顺序。切换聚焦时按上游优先级显示错误阴影与焦点，快速切换无旧视觉残留。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
