# Progress 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Progress`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Progress/) · [完整 API 索引](../upstream-api.json)

- `ProgressProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Progress/types.ts#L20)

入口默认值

- `Progress` · `size = 'middle'`、`wave = false`、`animated = true`、`showInfo = true`、`duration = 0.6`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | percent 来自调用方并规范化到 0..100，duration 与 animated 分别控制填充和波层行为。 |
| Events | infoFormat 格式化文字。 |
| Slots | 百分比文案、填充场景 variant、可选 wave。 |
| 布局与尺寸 | 显示高度 14/24/32dp，百分比可省略，填充严格裁在轨道。 |
| 无障碍 | progressBarRangeInfo 暴露范围和值，装饰图案不可访问。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 显示轨道及当前值 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 按进度改变填充，动画过程中照常暴露目标 |
| error | 异常进度按来源钳制，完成切换渐变 |
| selected | 不适用 |

## 动效清单

- [progress](../motion-semantics.md#progress)
- [wave](../motion-semantics.md#wave)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [progress.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Progress/progress.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
