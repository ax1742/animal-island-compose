# Notification 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Notification`、`notificationOpen`、`notificationDestroy`、`NOTIFICATION_DEFAULT_DURATION`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Notification/) · [完整 API 索引](../upstream-api.json)

- `NotificationViewProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Notification/Notification.tsx#L16)
- `NotificationConfig` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Notification/types.ts#L16)

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 全局静态入口维护通知 key 和位置。关闭、移除、更新时保持实例及计时器归属。 |
| Events | notificationOpen/Destroy、onClick、onClose，自定义 btn 可行动。 |
| Slots | message、description、icon、btn、closeIcon。 |
| 布局与尺寸 | 按 position 堆叠，屏幕上下边缘安全区，关闭图标单独命中。 |
| 无障碍 | 按类型提供 alert/status 和可读名称，通知不劫持焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 相应位置显示卡片和计时 |
| hover | 暂停自动关闭并提供反馈 |
| pressed | 触发点击、按钮或关闭 |
| focus | 关闭和附加操作独立聚焦 |
| disabled | 不适用 |
| loading | 不适用 |
| error | error 类型走对应内容和语义 |
| selected | 不适用 |

## 动效清单

- [notice](../motion-semantics.md#notice)
- [hover](../motion-semantics.md#hover)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [notification.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Notification/notification.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
