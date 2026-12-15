# Select 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Select`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Select/) · [完整 API 索引](../upstream-api.json)

- `SelectProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Select/Select.tsx#L12)

入口默认值

- `Select` · `defaultValue = ''`、`placeholder = '请选择'`、`disabled = false`、`variant = 'default'`、`allowClear = false`、`clearAriaLabel = '清除'`、`showSearch = false`、`filterOption = true`、`optionFilterProp = 'label'`、`notFoundContent = '暂无数据'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 双模式。搜索内容、菜单、active option 由内部管理并随关闭清空。 |
| Events | onChange、onSearch、onClear，方向键、高亮和选中可区分。 |
| Slots | 触发值、搜索输入、清空、option 内容、自定义空态。 |
| 布局与尺寸 | default 上/下居中与边缘修正，game 支持侧向定位，浮层在安全区测量。 |
| 无障碍 | 组合框/listbox 语义、可读选项、活动项聚焦和关闭焦点恢复。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 占位或当前选项 |
| hover | 触发/选项高亮 |
| pressed | 选择或清空 |
| focus | 搜索或触发器入口，键盘改变活动项 |
| disabled | 禁用取消触发和清空 |
| loading | 不适用 |
| error | 无匹配显示 notFoundContent |
| selected | 已选显示装饰条且与活动项区分 |

## 动效清单

- [dropdown](../motion-semantics.md#dropdown)
- [game-cursor](../motion-semantics.md#game-cursor)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-motion-duration-fast`、`--animal-motion-ease`。

- [select.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Select/select.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
