# Countdown 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Countdown`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/) · [完整 API 索引](../upstream-api.json)

- `CountdownProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/Countdown.tsx#L17)

入口默认值

- `Countdown` · `format = 'HH:mm:ss'`、`size = 'middle'`、`variant = 'default'`、`bordered = false`、`reminder = false`、`shake = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 以目标时间与时钟差求剩余，reminder 和 shake 根据阈值派生。 |
| Events | onChange、onFinish，目标更新管理本次结束事件。 |
| Slots | prefix、可格式化数字分组。 |
| 布局与尺寸 | 数字条单元裁剪并滚动，分隔符独立。480dp 分支调整字形与间距，抖动仅施于数字组。 |
| 无障碍 | 读屏暴露完整计时字符串，动画数字面隐藏。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 回合有效时展示剩余时间 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 计时继续时仅改变当前数字 |
| error | 提醒色与加强抖动按阈值触发 |
| selected | 不适用 |

## 动效清单

- [count](../motion-semantics.md#count)
- [shake](../motion-semantics.md#shake)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-border-color`、`--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-shadow-sm`、`--animal-spacing-sm`、`--animal-text-color`、`--animal-text-color-secondary`。
局部自定义属性 `--animal-countdown-reminder-color`。

- [countdown.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Countdown/countdown.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
