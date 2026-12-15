# Background 移植任务

顺序 03 · 基础原语 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Background.tsx:47](../../upstream/animal-island-ui-4.0.2/src/components/Background/Background.tsx#L47) · [状态、Props、事件、插槽与布局](../components/Background.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Background/index.ts) · [sceneImages.ts](../../upstream/animal-island-ui-4.0.2/src/assets/image/sceneImages.ts)。
- 样式 [background.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Background/background.module.less)。
- 上游测试 [Background.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Background/Background.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。
- 本次建立共享能力「场景图映射」。[Background.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Background/Background.tsx#L3)
- 建立场景图的资源映射和引用方式，Progress 随后复用。资源移植前核对本快照许可与署名。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/background/Background.kt` |
| 组件入口 | `Background` |
| Android Studio 预览 | `@Preview BackgroundPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/background/BackgroundDemo.kt` |
| Gallery 路由 | `components/background` |

网格遍历主题纹理，小宽/大宽容器、子文本及图片叠加。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

缩放窗口比较纹理周期、原点、透明背景及裁剪。子内容尺寸和滚动不因图案变化而改变。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
