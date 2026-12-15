# Table 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Table`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Table/) · [完整 API 索引](../upstream-api.json)

- `TableProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Table/Table.tsx#L15)

入口默认值

- `Table` · `columns = []`、`dataSource = []`、`rowKey = 'key'`、`striped = true`、`showHeader = true`、`loading = false`、`emptyText = '暂无数据'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | dataSource、列定义、rowKey 与分页配置来自调用方，内部分页用组件契约。 |
| Events | onRow 返回行事件；分页调用 Pagination 的事件链。 |
| Slots | 表头、单元格 render、加载、空态、页签。 |
| 布局与尺寸 | 列宽、横纵滚动、表头行为和分页各自约束，窄屏支持横向访问。 |
| 无障碍 | 表格/行/列标题语义与键盘可达的实际单元格互动。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按列和数据绘制 |
| hover | 行 hover 由上游局部样式或调用方控制 |
| pressed | onRow 定义点击 |
| focus | 独立的单元格操作焦点 |
| disabled | 不适用 |
| loading | spinner 盖层，区别空态 |
| error | 无数据展示 emptyText，业务错误由宿主表达 |
| selected | 不适用 |

## 动效清单

- [spin](../motion-semantics.md#spin)
- [instant](../motion-semantics.md#instant)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [table.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Table/table.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
