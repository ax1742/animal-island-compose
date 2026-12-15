# BackTop 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `BackTop`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/) · [完整 API 索引](../upstream-api.json)

- `BackTopProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/BackTop.tsx#L6)

入口默认值

- `BackTop` · `visibilityHeight = 400`、`duration = 300`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 从指定滚动源读取偏移，越过 visibilityHeight 时可见。 |
| Events | 指针、Enter 和 Space 触发同一 onClick 入口并送出返回顶部行为。 |
| Slots | 火箭图标。 |
| 布局与尺寸 | 右下角固定，点击目标可大于图标，遵循安全区。 |
| 无障碍 | 返回顶部按钮，隐藏时无焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 阈值下隐藏，超过时显示 |
| hover | 火箭放大和滤镜反馈 |
| pressed | 下移并缩小 |
| focus | 主色轮廓 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [scroll](../motion-semantics.md#scroll)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [back-top.module.less](../../upstream/animal-island-ui-4.0.2/src/components/BackTop/back-top.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
