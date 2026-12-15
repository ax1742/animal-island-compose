# Typewriter 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Typewriter`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Typewriter/) · [完整 API 索引](../upstream-api.json)

- `TypewriterProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Typewriter/Typewriter.tsx#L3)

入口默认值

- `Typewriter` · `speed = 90`、`autoPlay = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | children、speed、trigger 和 autoPlay 决定运行。内部记录已展示字符和完成。 |
| Events | onDone 按当前轮次触发一次；重播取消旧任务。 |
| Slots | children 文本及保留的子结构。 |
| 布局与尺寸 | 按文本和富内容自然布局，避免动画引发焦点移位。 |
| 无障碍 | 向读屏提供稳定的完整文字，减少动画时直接显示全部。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 显示当前字符或完整内容 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 逐字符呈现 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [typing](../motion-semantics.md#typing)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。


局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
