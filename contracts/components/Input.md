# Input 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Input`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Input/) · [完整 API 索引](../upstream-api.json)

- `InputProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Input/Input.tsx#L6)

入口默认值

- `Input` · `size = 'middle'`、`allowClear = false`、`shadow = false`、`disabled = false`、`clearAriaLabel = '清除'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 保留 HTML 输入值语义，支持 value/onChange 或 defaultValue，焦点由实际输入拥有。 |
| Events | onChange、onClear 和原生输入事件，程序清空聚焦后按上游通知调用方。 |
| Slots | prefix、suffix、clear 图标、输入内容。 |
| 布局与尺寸 | 占容器可用宽度，胶囊尺寸按 size。清空区保留独立点击区，保持上游单行输入与 IME 行为。 |
| 无障碍 | 原生编辑语义、标签、清除按钮名称；优先保留原有 selection 和 IME。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 占位或文本，按 shadow 配置 |
| hover | 放大投影反馈 |
| pressed | 清除按钮触发清空 |
| focus | 聚焦环、清除按钮也可聚焦 |
| disabled | 禁用输入和清空，降低透明度 |
| loading | 不适用 |
| error | error/warning 反馈覆盖普通焦点投影 |
| selected | 文本选择由原生编辑语义保留 |

## 动效清单

- [focus](../motion-semantics.md#focus)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-error-color-active`、`--animal-font-family`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-font-size-sm`、`--animal-height-base`、`--animal-height-lg`、`--animal-height-sm`、`--animal-line-height-base`、`--animal-motion-duration-base`、`--animal-motion-duration-fast`、`--animal-motion-ease`、`--animal-warning-color-active`。

- [input.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Input/input.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
