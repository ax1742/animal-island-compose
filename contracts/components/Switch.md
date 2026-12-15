# Switch 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Switch`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Switch/) · [完整 API 索引](../upstream-api.json)

- `SwitchProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Switch/Switch.tsx#L6)

入口默认值

- `Switch` · `defaultChecked = false`、`size = 'default'`、`disabled = false`、`loading = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | checked/defaultChecked 双模式，loading 和 disabled 分开控制。 |
| Events | onChange 发出新布尔值，点击及键盘同一路径；loading 或 disabled 阻止切换。 |
| Slots | checkedChildren、unCheckedChildren、滑块和 spinner。 |
| 布局与尺寸 | default 52×28dp，small 38×20dp，滑块保留两种尺寸和布局方向。 |
| 无障碍 | switch 角色、checked、busy 与 disabled 各有语义，焦点不被装饰捕获。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 当前选择的轨道及滑块 |
| hover | 可用状态反馈 |
| pressed | 切换目标，中断可连续反向 |
| focus | 可见焦点 |
| disabled | 阻止激活，降低对比 |
| loading | 滑块转圈但原值保留，不当成 disabled 属性 |
| error | 不适用 |
| selected | 轨道着色及滑块到另一端 |

## 动效清单

- [toggle](../motion-semantics.md#toggle)
- [spin](../motion-semantics.md#spin)
- [focus](../motion-semantics.md#focus)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-motion-duration-base`、`--animal-motion-ease`。

- [switch.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
