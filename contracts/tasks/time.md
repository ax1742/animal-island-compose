# Time 移植任务

顺序 39 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Time.tsx:37](../../upstream/animal-island-ui-4.0.2/src/components/Time/Time.tsx#L37) · [状态、Props、事件、插槽与布局](../components/Time.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Time/index.ts)。
- 样式 [time.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Time/time.module.less)。
- 上游测试 [Time.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Time/Time.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-font-family`、`--animal-font-size-sm`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-bg`、`--animal-shadow-sm`、`--animal-spacing-md`、`--animal-spacing-xs`、`--animal-text-color-disabled`、`--animal-text-color-secondary`。
- 局部 CSS 属性 `--animal-time-color`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/time/Time.kt` |
| 组件入口 | `Time` |
| Android Studio 预览 | `@Preview TimePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/time/TimeDemo.kt` |
| Gallery 路由 | `components/time` |

固定演示时钟辅助比对日期/星期、locale、布局变体、分隔符。

## 动效清单与验收

- [clock](../motion-semantics.md#clock)

进入使用 slow，分隔符 1s 阶跃闪烁，时钟业务值持续更新。关闭运动后保留稳定分隔及读屏文本。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
