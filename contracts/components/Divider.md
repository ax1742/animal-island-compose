# Divider 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Divider`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Divider/) · [完整 API 索引](../upstream-api.json)

- `DividerProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Divider/Divider.tsx#L8)

入口默认值

- `Divider` · `type = 'dashed-brown'`、`animated = true`、`iconSize = 24`、`iconGap = 8`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | type 和 animated 来自 props，wave 的可见性由调用方及 viewport 决定。 |
| Events | 无专有事件。 |
| Slots | 可选 icon。 |
| 布局与尺寸 | 横向或对应样式的分隔线，图标打断分隔并保留 iconGap，波层受自身剪裁。 |
| 无障碍 | 装饰图标不单独获得语义，语义分隔由宿主按用途提供。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 type 绘制虚线、样式或波浪 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [wave](../motion-semantics.md#wave)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [divider.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Divider/divider.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
