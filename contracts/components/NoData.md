# NoData 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `NoData`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/NoData/) · [完整 API 索引](../upstream-api.json)

- `NoDataProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/NoData/NoData.tsx#L11)

入口默认值

- `NoData` · `variant = 'default'`、`size = 'medium'`、`bordered = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 由 variant、size、bordered 和 children 决定内容。 |
| Events | 无专有事件。额外操作由调用方提供。 |
| Slots | icon、title、description、extra、children。 |
| 布局与尺寸 | 按 size 排列并允许窄屏文本换行，额外动作随内容测量。 |
| 无障碍 | 读出标题和描述，装饰标记为不可访问。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 空态与自定义插槽 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 额外操作由其定义 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 调用方可用提供的描述表达失败 |
| selected | 不适用 |

## 动效清单

- [instant](../motion-semantics.md#instant)

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-border-color-light`、`--animal-font-family`、`--animal-text-color`、`--animal-text-color-secondary`。

- [no-data.module.less](../../upstream/animal-island-ui-4.0.2/src/components/NoData/no-data.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
