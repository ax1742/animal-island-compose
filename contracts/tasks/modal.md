# Modal 移植任务

顺序 47 · 复合组件 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Modal.tsx:67](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L67) · [状态、Props、事件、插槽与布局](../components/Modal.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Modal/index.ts)。
- 样式 [modal.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Modal/modal.module.less)。
- 上游测试 [Modal.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-mask-bg`。
- 已有 Kotlin 样式预设 `IslandOverlayOrder.Modal`。
- 前置 [Button](button.md)。上游直接使用此组件。 [Modal.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L3)
- 前置 [Cursor](cursor.md)。上游直接使用此组件。 [Modal.tsx:4](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L4)
- 前置 [Typewriter](typewriter.md)。上游直接使用此组件。 [Modal.tsx:5](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L5)
- 复用「浮层宿主与背景滚动拦截」，由 [Image](image.md) 先行验收。[Modal.tsx:6](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L6)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/modal/Modal.kt` |
| 组件入口 | `Modal` |
| Android Studio 预览 | `@Preview ModalPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/modal/ModalDemo.kt` |
| Gallery 路由 | `components/modal` |

default/game、遮罩关闭、防遮罩关闭、默认/自定义/无 footer、typewriter 重播和长内容。

## 动效清单与验收

- [modal](../motion-semantics.md#modal)
- [typing](../motion-semantics.md#typing)

分别验收 250ms 遮罩与 300ms 缩放，关闭立即卸载。可逆动效不改变 Modal 的卸载语义，恢复焦点和原页面滚动。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
