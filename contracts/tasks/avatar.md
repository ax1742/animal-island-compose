# Avatar 移植任务

顺序 35 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Avatar.tsx:42](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx#L42) · [状态、Props、事件、插槽与布局](../components/Avatar.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/index.ts)。
- 样式 [avatar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/avatar.module.less)。
- 上游测试 [Avatar.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-primary-color`、`--animal-primary-color-bg`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/avatar/Avatar.kt` |
| 组件入口 | `Avatar` |
| Android Studio 预览 | `@Preview AvatarPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/avatar/AvatarDemo.kt` |
| Gallery 路由 | `components/avatar` |

普通图片、本地失败场景、文本和图标回退、圆方形、字号和尺寸组合。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

onError 返回 false 保留来源策略，默认回退，换源复位。文字适应边界，按 alt 和替代文本检查读屏。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
