# Footer 移植任务

顺序 08 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Footer.tsx:16](../../upstream/animal-island-ui-4.0.2/src/components/Footer/Footer.tsx#L16) · [状态、Props、事件、插槽与布局](../components/Footer.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Footer/index.ts)。
- 样式 [footer.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Footer/footer.module.less)。
- 上游测试 [Footer.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Footer/Footer.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/footer/Footer.kt` |
| 组件入口 | `Footer` |
| Android Studio 预览 | `@Preview FooterPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/footer/FooterDemo.kt` |
| Gallery 路由 | `components/footer` |

默认年份、显式年份、覆盖文本及狭窄屏幕。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

验收顺序、对齐与自然换行。状态切换即时更新版权信息，读屏不重复。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
