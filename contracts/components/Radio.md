# Radio 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Radio`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Radio/) · [完整 API 索引](../upstream-api.json)

- `RadioProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Radio/Radio.tsx#L16)

入口默认值

- `Radio` · `size = 'middle'`、`disabled = false`、`direction = 'horizontal'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 双模式，选项和组禁用合并。 |
| Events | onChange 输出一项，方向键或 Space 按契约操作。 |
| Slots | 选项 label。 |
| 布局与尺寸 | 横/列排列，标签和圆形控件同击中区域。 |
| 无障碍 | 单选按钮及可选组语义，区分选中与键盘焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 未选状态及组选项 |
| hover | 边框或标签色反馈 |
| pressed | 选择一项 |
| focus | 键盘焦点轮廓 |
| disabled | 组件或数据项禁用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 单选中的勾和飞溅 |

## 动效清单

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@focus-yellow`、`@font-family`、`@font-size-base`、`@font-size-lg`、`@font-size-sm`、`@motion-duration-base`、`@motion-duration-fast`、`@motion-ease`、`@primary-color`、`@primary-color-active`、`@spacing-lg`、`@spacing-md`、`@spacing-sm`。

- [radio.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Radio/radio.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
