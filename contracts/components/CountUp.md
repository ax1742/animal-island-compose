# CountUp 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `CountUp`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/) · [完整 API 索引](../upstream-api.json)

- `CountUpProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/CountUp.tsx#L35)

入口默认值

- `CountUp` · `start = 0`、`duration = 2`、`isCounting = false`、`decimalSeparator = '.'`、`thousandsSeparator = ''`、`easing = 'easeOutCubic'`、`updateInterval = 0`、`size = 'middle'`、`variant = 'default'`、`bordered = false`、`celebrate = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | start/end、isCounting、formatter 受输入驱动，当前值、延时和庆祝由内部维护。 |
| Events | onUpdate 与 onComplete 各依实际运行发出，重播取消旧任务。 |
| Slots | prefix、suffix、render children、庆祝内容。 |
| 布局与尺寸 | 数字与后缀按字号排列，自定义格式化改变测量宽度。庆祝粒子为叠层。 |
| 无障碍 | 静止值对外可读，装饰或逐帧值可隐藏，避免读屏刷屏。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 未启动或显示末值 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 计数中的插值值 |
| error | 无效数值按源码归一化，保持可测量 |
| selected | 完成后可播庆祝 |

## 动效清单

- [count](../motion-semantics.md#count)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-shadow-sm`、`--animal-spacing-sm`、`--animal-text-color`。

- [count-up.module.less](../../upstream/animal-island-ui-4.0.2/src/components/CountUp/count-up.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
