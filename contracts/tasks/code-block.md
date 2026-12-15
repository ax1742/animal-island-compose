# CodeBlock 移植任务

顺序 38 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [CodeBlock.tsx:204](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/CodeBlock.tsx#L204) · [状态、Props、事件、插槽与布局](../components/CodeBlock.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/index.ts)。
- 样式 [code-block.module.less](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/code-block.module.less)。
- 上游测试 [CodeBlock.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/CodeBlock.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-primary-color`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/code_block/CodeBlock.kt` |
| 组件入口 | `CodeBlock` |
| Android Studio 预览 | `@Preview CodeBlockPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/code_block/CodeBlockDemo.kt` |
| Gallery 路由 | `components/code-block` |

代码片段高亮、长行、复制开启/关闭、剪贴板成功和失败。

## 动效清单与验收

- [feedback](../motion-semantics.md#feedback)

保留缩进与可滚动长行，复制结果和 2s 提示按当前事件更新。快速重复复制取消过期提示，保留复制按钮语义。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
