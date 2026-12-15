# Pagination 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Pagination`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/) · [完整 API 索引](../upstream-api.json)

- `PaginationProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/Pagination.tsx#L6)

入口默认值

- `Pagination` · `defaultCurrent = 1`、`defaultPageSize = 10`、`showSizeChanger = false`、`showQuickJumper = false`、`showTotal = false`、`disabled = false`、`variant = 'orange'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | current 与 pageSize 各有受控/默认值，更新边界及页大小时夹紧并同步事件。 |
| Events | onChange、onShowSizeChange，规格下拉、跳页提交与上一/下一页。 |
| Slots | 总量文本、页号、页容量选择、跳页输入。 |
| 布局与尺寸 | 窄屏处理按钮与附属区换行。虚拟省略号与页号不同语义，弹层按锚点定位。 |
| 无障碍 | 导航、当前页、禁用边界、页容量选项及跳页输入的可读标签。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 当前页及有效范围 |
| hover | 按钮或省略号提示 |
| pressed | 点击页码或跳页 |
| focus | 键盘操作控件和列表 |
| disabled | 全局或边界禁用 |
| loading | 不适用 |
| error | 非法跳页按范围处理 |
| selected | 当前页/页容量加亮 |

## 动效清单

- [press](../motion-semantics.md#press)
- [dropdown](../motion-semantics.md#dropdown)
- [game-cursor](../motion-semantics.md#game-cursor)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [pagination.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Pagination/pagination.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
