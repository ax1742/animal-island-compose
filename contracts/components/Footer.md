# Footer 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Footer`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Footer/) · [完整 API 索引](../upstream-api.json)

- `FooterProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Footer/Footer.tsx#L5)

入口默认值

- `Footer` · `text = 'All Rights Reserved.'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | text 与 year 可由参数传入，其余由时间与静态文本派生。 |
| Events | 无专有事件。 |
| Slots | 版权文本和年份。 |
| 布局与尺寸 | 在父级约束内对齐，文字增大可自然换行。 |
| 无障碍 | 保留文本阅读顺序。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 默认版权或自定义内容 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [instant](../motion-semantics.md#instant)

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [footer.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Footer/footer.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
