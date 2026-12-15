# Checkbox 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Checkbox`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/) · [完整 API 索引](../upstream-api.json)

- `CheckboxProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/Checkbox.tsx#L16)

入口默认值

- `Checkbox` · `defaultValue = []`、`size = 'middle'`、`disabled = false`、`direction = 'horizontal'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 双模式。组选项和个体禁用按契约合并。 |
| Events | onChange 输出新的选择集合，点击与 Space 同路。 |
| Slots | option.label。 |
| 布局与尺寸 | 控件与标签成组，方向决定横/列排列，描边和飞溅可超出内部勾但不阻挡布局。 |
| 无障碍 | 复选框角色、勾选与不可用状态，选项分组、键盘焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 未选框与标签 |
| hover | 框线或标签色反馈 |
| pressed | 切换勾选 |
| focus | 可见焦点边框 |
| disabled | 禁用色，阻止交互与飞溅 |
| loading | 不适用 |
| error | 不适用 |
| selected | 已选描边和飞溅，取消可打断 |

## 动效清单

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@focus-yellow`、`@font-family`、`@font-size-base`、`@font-size-lg`、`@font-size-sm`、`@motion-duration-base`、`@motion-duration-fast`、`@motion-ease`、`@primary-color`、`@primary-color-active`、`@spacing-lg`、`@spacing-md`、`@spacing-sm`。

- [checkbox.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Checkbox/checkbox.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
