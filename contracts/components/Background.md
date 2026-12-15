# Background 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Background`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Background/) · [完整 API 索引](../upstream-api.json)

- `BackgroundProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Background/Background.tsx#L40)

入口默认值

- `Background` · `type = 'default'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 由 type 决定背景和重复图案。 |
| Events | 无专有事件。 |
| Slots | children。 |
| 布局与尺寸 | 容器占用调用方分配的约束，图案原点与重复尺寸从 LESS 对照，不额外缩放内容。 |
| 无障碍 | 背景装饰不进入无障碍树。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 type 渲染纹理 |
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

- [background.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Background/background.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
