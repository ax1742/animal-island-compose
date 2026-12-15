# Tag 移植任务

顺序 37 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Tag.tsx:66](../../upstream/animal-island-ui-4.0.2/src/components/Tag/Tag.tsx#L66) · [状态、Props、事件、插槽与布局](../components/Tag.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Tag/index.ts)。
- 样式 [tag.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tag/tag.module.less)。
- 上游测试 [Tag.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Tag/Tag.test.tsx)。

## 实现前置

- 局部 CSS 属性 `--animal-focus-yellow`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tag/Tag.kt` |
| 组件入口 | `Tag` |
| Android Studio 预览 | `@Preview TagPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tag/TagDemo.kt` |
| Gallery 路由 | `components/tag` |

多个 variant、色系、尺寸、可关闭/可点击、禁用及长文本。

## 动效清单与验收

- [hover](../motion-semantics.md#hover)
- [press](../motion-semantics.md#press)

关闭操作不串发标签点击，禁用阻止两类操作，键盘可独立激活。hover 与 pressed CSS 视觉反馈按变体验收。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
