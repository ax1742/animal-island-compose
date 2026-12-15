# Divider 移植任务

顺序 05 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Divider.tsx:25](../../upstream/animal-island-ui-4.0.2/src/components/Divider/Divider.tsx#L25) · [状态、Props、事件、插槽与布局](../components/Divider.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Divider/index.ts) · [Wave.tsx](../../upstream/animal-island-ui-4.0.2/src/internal/Wave.tsx) · [wave.module.less](../../upstream/animal-island-ui-4.0.2/src/internal/wave.module.less)。
- 样式 [divider.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Divider/divider.module.less)。
- 上游测试 [Divider.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Divider/Divider.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。
- 本次建立共享能力「共享波层相位与绘制」。[Divider.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Divider/Divider.tsx#L3)
- 以 Divider 为共享 Wave 首个调用点。补齐 motion 层的相位存储与恢复，并在本 APK 内观察。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/divider/Divider.kt` |
| 组件入口 | `Divider` |
| Android Studio 预览 | `@Preview DividerPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/divider/DividerDemo.kt` |
| Gallery 路由 | `components/divider` |

展示所有 type、图标、iconSize、iconGap 及 ocean-wave 开关。

## 动效清单与验收

- [wave](../motion-semantics.md#wave)

首次落实共享波层。波浪 6/9 秒双向运动、离屏暂停、静态模式保留波形，重新可见时检查相位续播与重复接缝。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
