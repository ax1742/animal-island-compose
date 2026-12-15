# NoData 移植任务

顺序 23 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [NoData.tsx:43](../../upstream/animal-island-ui-4.0.2/src/components/NoData/NoData.tsx#L43) · [状态、Props、事件、插槽与布局](../components/NoData.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/NoData/index.ts)。
- 样式 [no-data.module.less](../../upstream/animal-island-ui-4.0.2/src/components/NoData/no-data.module.less)。
- 上游测试 [NoData.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/NoData/NoData.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-bg-color`、`--animal-border-color-light`、`--animal-font-family`、`--animal-text-color`、`--animal-text-color-secondary`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/no_data/NoData.kt` |
| 组件入口 | `NoData` |
| Android Studio 预览 | `@Preview NoDataPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/no_data/NoDataDemo.kt` |
| Gallery 路由 | `components/no-data` |

空态尺寸、带边框、图标、标题、描述和附加操作，加入长描述。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

验证默认和替换插槽、窄屏换行及键盘能到达附加操作。无额外动画时状态立即更新。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
