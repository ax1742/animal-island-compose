# Image 移植任务

顺序 42 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Image.tsx:52](../../upstream/animal-island-ui-4.0.2/src/components/Image/Image.tsx#L52) · [状态、Props、事件、插槽与布局](../components/Image.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Image/index.ts) · [scrollLock.ts](../../upstream/animal-island-ui-4.0.2/src/internal/scrollLock.ts)。
- 样式 [image.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Image/image.module.less)。
- 上游测试 [Image.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Image/Image.test.tsx)。

## 实现前置

- 已有 Kotlin 样式预设 `IslandOverlayOrder.Modal`。
- 本次建立共享能力「浮层宿主与背景滚动拦截」。[Image.tsx:5](../../upstream/animal-island-ui-4.0.2/src/components/Image/Image.tsx#L5)
- 用 Image 预览首次验收共享浮层的返回键、焦点归还与背景滚动拦截。Drawer、Modal 和 Upload 复用。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/image/Image.kt` |
| 组件入口 | `Image` |
| Android Studio 预览 | `@Preview ImagePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/image/ImageDemo.kt` |
| Gallery 路由 | `components/image` |

默认、stamp、多个颜色、加载/失败、宽高比、lazy、preview 开关与可访问替代文字。

## 动效清单与验收

- [preview](../motion-semantics.md#preview)
- [hover](../motion-semantics.md#hover)

打开、关闭、切图和返回键后焦点恢复，预览方向、遮罩、齿孔与缩放通过对照。首次建立共享浮层宿主和滚动拦截契约。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
