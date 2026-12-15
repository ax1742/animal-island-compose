# Badge 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Badge`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Badge/) · [完整 API 索引](../upstream-api.json)

- `BadgeProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Badge/Badge.tsx#L21)

入口默认值

- `Badge` · `count = null`、`overflowCount = 99`、`showZero = false`、`dot = false`、`size = 'medium'`、`color = 'app-red'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 由 count、dot、overflowCount 和 showZero 派生。 |
| Events | 无专有事件。 |
| Slots | children 作为锚点。 |
| 布局与尺寸 | 有锚点时叠在右上，独立使用时参与普通测量。保留内容宽度、自带边框和溢出文字。 |
| 无障碍 | 数字纳入可读描述，纯点徽章由调用方提供状态名称。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 隐藏、数字、溢出、点按优先级展示 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [badge](../motion-semantics.md#badge)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-shadow-sm`。

- [badge.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Badge/badge.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
