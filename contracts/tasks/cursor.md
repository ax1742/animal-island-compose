# Cursor 移植任务

顺序 02 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Cursor.tsx:27](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/Cursor.tsx#L27) · [状态、Props、事件、插槽与布局](../components/Cursor.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/index.ts)。
- 样式 [cursor.css](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/cursor.css)。
- 上游测试 [Cursor.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/Cursor.test.tsx)。

## 实现前置

- 局部 CSS 属性 `--animal-cursor-hotspot`、`--animal-cursor-img`、`--animal-selection-bg`、`--animal-selection-fg`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/cursor/Cursor.kt` |
| 组件入口 | `Cursor` |
| Android Studio 预览 | `@Preview CursorPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/cursor/CursorDemo.kt` |
| Gallery 路由 | `components/cursor` |

展示 default 与各资源指针、forceAll 开关及含按钮和文本输入的子区。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

用鼠标或触控板检查热点及命中时的光标切换。触摸路径保持子控件焦点、滚动及点击语义。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
