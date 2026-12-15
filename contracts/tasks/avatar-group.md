# AvatarGroup 移植任务

顺序 36 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Avatar.tsx:157](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx#L157) · [状态、Props、事件、插槽与布局](../components/Avatar.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/index.ts)。
- 样式 [avatar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/avatar.module.less)。
- 上游测试 [Avatar.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.test.tsx)。
- 同一任务覆盖伴生入口 `Avatar.Group`。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-primary-color`、`--animal-primary-color-bg`。
- 前置 [Avatar](avatar.md)。组级覆盖、尺寸/轮廓和 Demo 使用 Avatar。Compose 共享其样式解析。 [Avatar.tsx:178](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx#L178)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/avatar_group/AvatarGroup.kt` |
| 组件入口 | `AvatarGroup` |
| Android Studio 预览 | `@Preview AvatarGroupPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/avatar_group/AvatarGroupDemo.kt` |
| Gallery 路由 | `components/avatar-group` |

多个 Avatar 的有序叠放、maxCount、间距、组级 size/shape 及子级显式覆盖。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

组级默认只传给未指定子级，保留顺序。溢出 +N 和 2dp 轮廓保持。组占位与独立头像命名均可读。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
