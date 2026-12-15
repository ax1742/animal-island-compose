# Card 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Card`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Card/) · [完整 API 索引](../upstream-api.json)

- `CardProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Card/Card.tsx#L37)

入口默认值

- `Card` · `type = 'default'`、`color = 'default'`、`pattern = 'none'`、`hoverable = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 由 type、color、pattern、hoverable 决定视觉。 |
| Events | 透传容器互动，由调用方声明点击。hoverable 仅改变外观。 |
| Slots | children。 |
| 布局与尺寸 | 内边距与圆角按样式组合，图案在卡片裁剪范围内。 |
| 无障碍 | 纯容器由子内容提供语义。若点击由调用方开启，保留对应角色及可见焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 色系背景与实/虚线边缘 |
| hover | 仅 hoverable 时按 CSS 改变外观 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [hover](../motion-semantics.md#hover)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [card.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Card/card.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
