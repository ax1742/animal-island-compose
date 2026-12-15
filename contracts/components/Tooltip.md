# Tooltip 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Tooltip`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/) · [完整 API 索引](../upstream-api.json)

- `TooltipProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/Tooltip.tsx#L52)

入口默认值

- `Tooltip` · `placement = 'top'`、`trigger = 'hover'`、`variant = 'default'`、`bordered = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | trigger、placement、variant 控制显示，内部状态处理 hover 退出和重复触发。 |
| Events | 在各触发模式保留 children 自带事件与键盘焦点。 |
| Slots | title、children、箭头。 |
| 布局与尺寸 | 以锚点定位，宽度内容自适应且默认上限 240dp，容纳 CJK 文案。 |
| 无障碍 | 工具提示文本可读取且绑定锚点。使用焦点或触摸操作替代仅 hover 的路径。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 隐藏或按 trigger 显示 |
| hover | 进入显示，移出按延迟关闭 |
| pressed | click trigger 切换 |
| focus | 可通过焦点发现提示 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [tooltip](../motion-semantics.md#tooltip)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@border-radius-sm`、`@border-width`、`@font-family`、`@font-size-sm`、`@motion-duration-base`、`@motion-ease`、`@shadow-base`。

- [tooltip.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tooltip/tooltip.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
