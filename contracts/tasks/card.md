# Card 移植任务

顺序 04 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Card.tsx:55](../../upstream/animal-island-ui-4.0.2/src/components/Card/Card.tsx#L55) · [状态、Props、事件、插槽与布局](../components/Card.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Card/index.ts)。
- 样式 [card.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Card/card.module.less)。
- 上游测试 [Card.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Card/Card.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/card/Card.kt` |
| 组件入口 | `Card` |
| Android Studio 预览 | `@Preview CardPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/card/CardDemo.kt` |
| Gallery 路由 | `components/card` |

切换实边与虚线、配色、pattern 和 hoverable，放入长文本和附属操作。

## 动效清单与验收

- [hover](../motion-semantics.md#hover)

核对圆角下的纹理裁切、边框和阴影。鼠标移入后移出可从当前帧反向，切关闭动画直接到目标。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
