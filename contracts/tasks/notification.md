# Notification 移植任务

顺序 31 · 反馈 · 已纳入画廊构建

## 上游来源和契约

- 入口 [NotificationPortal.tsx:181](../../upstream/animal-island-ui-4.0.2/src/components/Notification/NotificationPortal.tsx#L181) · [状态、Props、事件、插槽与布局](../components/Notification.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Notification/index.ts) · [Notification.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Notification/Notification.tsx) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Notification/types.ts)。
- 样式 [notification.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Notification/notification.module.less)。
- 上游测试 [Notification.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Notification/Notification.test.tsx)。
- 同一任务覆盖伴生入口 `notificationOpen`、`notificationDestroy`、`NOTIFICATION_DEFAULT_DURATION`。

## 实现前置

- 已有 Kotlin 样式预设 `IslandOverlayOrder.Notification`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/notification/Notification.kt` |
| 组件入口 | `Notification` |
| Android Studio 预览 | `@Preview NotificationPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/notification/NotificationDemo.kt` |
| Gallery 路由 | `components/notification` |

按六个位置和四种状态触发，覆盖同 key 更新、duration=0、destroy 单条/全部、自定义按钮。

## 动效清单与验收

- [notice](../motion-semantics.md#notice)
- [hover](../motion-semantics.md#hover)

250ms 进退场方向正确，hover 暂停，过期计时不可移除当前通知。onClose 计数、alert/status 和批量关闭按契约验证。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
