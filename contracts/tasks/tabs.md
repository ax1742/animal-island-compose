# Tabs 移植任务

顺序 32 · 导航 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Tabs.tsx:24](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/Tabs.tsx#L24) · [状态、Props、事件、插槽与布局](../components/Tabs.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/index.ts)。
- 样式 [tabs.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/tabs.module.less)。
- 上游测试 [Tabs.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/Tabs.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-font-size-base`、`--animal-line-height-base`、`--animal-text-color-secondary`。
- Less 编译期令牌 `@bg-color`、`@border-color-light`、`@border-radius-lg`、`@border-width`、`@font-family`、`@font-size-base`、`@motion-duration-base`、`@motion-ease`、`@shadow-color-light`、`@spacing-lg`、`@spacing-sm`、`@spacing-xl`、`@spacing-xs`、`@text-color`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tabs/Tabs.kt` |
| 组件入口 | `Tabs` |
| Android Studio 预览 | `@Preview TabsPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tabs/TabsDemo.kt` |
| Gallery 路由 | `components/tabs` |

多个含禁用项和自定义内容的标签，受控/默认、leafAnimation、shadow 与长文本。

## 动效清单与验收

- [page](../motion-semantics.md#page)
- [press](../motion-semantics.md#press)

测试键盘导航和禁用项跳过。快速换页无旧内容抢焦点，叶片和面板动画独立，关闭运动后即时切页。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
