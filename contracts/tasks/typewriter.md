# Typewriter 移植任务

顺序 09 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Typewriter.tsx:78](../../upstream/animal-island-ui-4.0.2/src/components/Typewriter/Typewriter.tsx#L78) · [状态、Props、事件、插槽与布局](../components/Typewriter.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Typewriter/index.ts)。
- 上游测试 [Typewriter.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Typewriter/Typewriter.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/typewriter/Typewriter.kt` |
| 组件入口 | `Typewriter` |
| Android Studio 预览 | `@Preview TypewriterPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/typewriter/TypewriterDemo.kt` |
| Gallery 路由 | `components/typewriter` |

在普通文本、Emoji、中英混排和包含子结构的样例间切换，提供播放、重播、慢放及自动播放控制。

## 动效清单与验收

- [typing](../motion-semantics.md#typing)

替换 trigger 或内容时取消旧轮次，验证 onDone 仅归属当前播放。关闭动画后完整内容立即可读，部件内容顺序一致。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
