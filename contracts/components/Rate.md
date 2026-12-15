# Rate 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Rate`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Rate/) · [完整 API 索引](../upstream-api.json)

- `RateProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Rate/Rate.tsx#L8)

入口默认值

- `Rate` · `defaultValue = 0`、`count = 5`、`size = 'middle'`、`readonly = false`、`allowClear = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 双模式，hover 预览是独立状态，readonly 和 allowClear 改变交互。 |
| Events | onChange，清零与重复点击遵循 allowClear。 |
| Slots | 星形图标序列。 |
| 布局与尺寸 | 按钮横排，点击面积可超出原始星形，连续星星的视图宽度随 count。 |
| 无障碍 | 评分及每一档的可读标签，readonly 保留值。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 未选与当前分数 |
| hover | 预览悬停档和填色 |
| pressed | 选中或清零、序列弹出 |
| focus | 按键选择当前焦点档 |
| disabled | readonly 阻止更改 |
| loading | 不适用 |
| error | 不适用 |
| selected | 选择星形与飞溅 |

## 动效清单

- [select-mark](../motion-semantics.md#select-mark)
- [splash](../motion-semantics.md#splash)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-spacing-sm`、`--animal-spacing-xs`、`--animal-text-color`、`--animal-text-color-disabled`、`--animal-warning-color`、`--animal-warning-color-active`。

- [rate.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Rate/rate.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
