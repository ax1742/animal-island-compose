# Drawer 移植任务

顺序 46 · 复合组件 · 已纳入画廊构建

**样板组件**。建立景深、模态宿主、手势打断与焦点归还参照。

## 上游来源和契约

- 入口 [Drawer.tsx:64](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx#L64) · [状态、Props、事件、插槽与布局](../components/Drawer.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/index.ts)。
- 样式 [drawer.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/drawer.module.less)。
- 上游测试 [Drawer.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandOverlayOrder.DrawerPanel`。
- 前置 [Cursor](cursor.md)。上游直接使用此组件。 [Drawer.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx#L3)
- 复用「浮层宿主与背景滚动拦截」，由 [Image](image.md) 先行验收。[Drawer.tsx:4](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx#L4)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/drawer/Drawer.kt` |
| 组件入口 | `Drawer` |
| Android Studio 预览 | `@Preview DrawerPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/drawer/DrawerDemo.kt` |
| Gallery 路由 | `components/drawer` |

四个 placement、标题与 footer、maskClosable、pushBackground、开关及内容滚动，配合可聚焦触发器。

## 动效清单与验收

- [drawer](../motion-semantics.md#drawer)
- [press](../motion-semantics.md#press)

360ms 开合反向从当前帧延续，关闭即停止面板拦截与焦点。验证多弹层下背景缩放、滚动恢复、返回、焦点归还和系统动画缩放。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
