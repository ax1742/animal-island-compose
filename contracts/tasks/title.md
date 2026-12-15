# Title 移植任务

顺序 07 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Title.tsx:98](../../upstream/animal-island-ui-4.0.2/src/components/Title/Title.tsx#L98) · [状态、Props、事件、插槽与布局](../components/Title.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Title/index.ts)。
- 样式 [title.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Title/title.module.less)。
- 上游测试 [Title.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Title/Title.test.tsx)。

## 实现前置

- Less 编译期令牌 `@font-family`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/title/Title.kt` |
| 组件入口 | `Title` |
| Android Studio 预览 | `@Preview TitlePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/title/TitleDemo.kt` |
| Gallery 路由 | `components/title` |

遍历尺寸、颜色和 ribbon 等变体，加入中英混排和放大字体。

## 动效清单与验收

- [hover](../motion-semantics.md#hover)

检查前片、折角、背片绘制顺序及 CSS 有声明的装饰过渡。读屏只读取标题文本，键盘聚焦归实际交互入口。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
