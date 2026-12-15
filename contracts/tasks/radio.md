# Radio 移植任务

顺序 13 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Radio.tsx:37](../../upstream/animal-island-ui-4.0.2/src/components/Radio/Radio.tsx#L37) · [状态、Props、事件、插槽与布局](../components/Radio.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Radio/index.ts)。
- 样式 [radio.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Radio/radio.module.less)。
- 上游测试 [Radio.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Radio/Radio.test.tsx)。

## 实现前置

- Less 编译期令牌 `@focus-yellow`、`@font-family`、`@font-size-base`、`@font-size-lg`、`@font-size-sm`、`@motion-duration-base`、`@motion-duration-fast`、`@motion-ease`、`@primary-color`、`@primary-color-active`、`@spacing-lg`、`@spacing-md`、`@spacing-sm`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/radio/Radio.kt` |
| 组件入口 | `Radio` |
| Android Studio 预览 | `@Preview RadioPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/radio/RadioDemo.kt` |
| Gallery 路由 | `components/radio` |

检查受控/非受控切换、组选项变化、横纵排列、选项禁用。

## 动效清单与验收

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

一次只保留单选值，键盘导航遵循契约。切换到另一选项后前一项的描边和飞溅可取消。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
