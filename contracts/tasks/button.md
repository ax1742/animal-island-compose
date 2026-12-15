# Button 移植任务

顺序 01 · 基础原语 · 已纳入画廊构建

**样板组件**。建立变体、尺寸及按压反馈的画廊参照。

## 上游来源和契约

- 入口 [Button.tsx:31](../../upstream/animal-island-ui-4.0.2/src/components/Button/Button.tsx#L31) · [状态、Props、事件、插槽与布局](../components/Button.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Button/index.ts)。
- 样式 [button.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less)。
- 上游测试 [Button.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Button/Button.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-bg-color-secondary`、`--animal-border-color`、`--animal-border-radius-lg`、`--animal-border-radius-sm`、`--animal-border-width`、`--animal-error-color`、`--animal-error-color-active`、`--animal-error-color-hover`、`--animal-font-family`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-font-size-sm`、`--animal-height-lg`、`--animal-height-sm`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-primary-color-hover`、`--animal-shadow-base`、`--animal-shadow-sm`、`--animal-spacing-lg`、`--animal-spacing-sm`、`--animal-text-color`。
- 已有 Kotlin 样式预设 `IslandStyles.button`、`IslandStyles.primaryButtonShadows`、`IslandIconSize.buttonLoading`。
- 使用统一的画廊注册与构建入口。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/button/Button.kt` |
| 组件入口 | `Button` |
| Android Studio 预览 | `@Preview ButtonPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/button/ButtonDemo.kt` |
| Gallery 路由 | `components/button` |

在一张演示页切换五种 type 和三档 size，叠加 ghost、danger、block、leading icon、loading、disabled。事件计数器分别记录触摸和硬键盘激活。

## 动效清单与验收

- [press](../motion-semantics.md#press)
- [focus](../motion-semantics.md#focus)
- [spin](../motion-semantics.md#spin)

对照中号 45dp 与至少 48dp 的独立交互区。主按钮悬停抬起、按压下沉、阴影变化连续，拖出取消后恢复，慢放和关闭动画保留同一状态。验证 loading 与 disabled 的指针、键盘行为各自符合契约。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
