# CountUp 移植任务

顺序 41 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [CountUp.tsx:118](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/CountUp.tsx#L118) · [状态、Props、事件、插槽与布局](../components/CountUp.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/index.ts)。
- 样式 [count-up.module.less](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/count-up.module.less)。
- 上游测试 [CountUp.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/CountUp.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-shadow-sm`、`--animal-spacing-sm`、`--animal-text-color`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/count_up/CountUp.kt` |
| 组件入口 | `CountUp` |
| Android Studio 预览 | `@Preview CountUpPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/count_up/CountUpDemo.kt` |
| Gallery 路由 | `components/count-up` |

不同 start/end、小数/分隔符、渐进方向、更新节流、自定义 formatter/easing、回调与 celebrate。

## 动效清单与验收

- [count](../motion-semantics.md#count)

重播和改目标取消旧轮次，默认 2s，duration=0 可立即到终点，逐帧事件与完成庆祝分离，关闭运动保持最终值和读屏文本。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
