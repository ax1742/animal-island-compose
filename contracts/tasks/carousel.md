# Carousel 移植任务

顺序 48 · 复合组件 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Carousel.tsx:29](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/Carousel.tsx#L29) · [状态、Props、事件、插槽与布局](../components/Carousel.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/index.ts)。
- 样式 [carousel.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/carousel.module.less)。
- 上游测试 [Carousel.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/Carousel.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-shadow-sm`、`--animal-text-color`。
- 已有 Kotlin 样式预设 `IslandBreakpoints.narrowViewportMax`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/carousel/Carousel.kt` |
| 组件入口 | `Carousel` |
| Android Studio 预览 | `@Preview CarouselPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/carousel/CarouselDemo.kt` |
| Gallery 路由 | `components/carousel` |

空、单、多页，受控/默认索引，loop、自动播放、暂停、箭头、圆点和滑动/键盘。

## 动效清单与验收

- [page](../motion-semantics.md#page)
- [press](../motion-semantics.md#press)

按高度和快切验证叠层裁切，手势接管当前目标，旧轮播计时不会改写最新页。减少运动保留手动换页。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
