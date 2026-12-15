# Upload 移植任务

顺序 49 · 复合组件 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Upload.tsx:199](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L199) · [状态、Props、事件、插槽与布局](../components/Upload.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Upload/index.ts)。
- 样式 [upload.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less)。
- 上游测试 [Upload.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-primary-color`。
- Less 编译期令牌 `@focus-yellow`。
- 已有 Kotlin 样式预设 `IslandOverlayOrder.Modal`、`IslandUploadStyles`。
- 前置 [Progress](progress.md)。上游直接使用此组件。 [Upload.tsx:3](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L3)
- 复用「共享波层相位与绘制」，由 [Divider](divider.md) 先行验收。[Upload.tsx:5](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L5)
- 复用「浮层宿主与背景滚动拦截」，由 [Image](image.md) 先行验收。[Upload.tsx:6](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L6)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/upload/Upload.kt` |
| 组件入口 | `Upload` |
| Android Studio 预览 | `@Preview UploadPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/upload/UploadDemo.kt` |
| Gallery 路由 | `components/upload` |

文字列表和图片卡、拖放或平台选择器、限制、受控文件列表，模拟进度支持重放。可用系统文件选择器向设备内 HTTP 接收器发送 multipart 请求，演示上传成功、HTTP 422、预览和删除。

## 动效清单与验收

- [loading](../motion-semantics.md#loading)
- [progress](../motion-semantics.md#progress)
- [wave](../motion-semantics.md#wave)
- [spin](../motion-semantics.md#spin)
- [preview](../motion-semantics.md#preview)
- [list](../motion-semantics.md#list)

前置校验、同 uid 更新、删除后迟到回调与超量事件按契约。Progress 与波浪实际可触发，失败与删除可读，预览共享浮层保持焦点和返回行为。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
