# Time 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Time`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Time/) · [完整 API 索引](../upstream-api.json)

- `TimeProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Time/Time.tsx#L16)

入口默认值

- `Time` · `variant = 'default'`、`weekdayFormat = 'dddd'`、`locale = 'en'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 按时钟和 locale 派生日期、星期、时间；动画只影响装饰。 |
| Events | 无专有事件。 |
| Slots | 日期、星期、时间、分隔点。 |
| 布局与尺寸 | 时钟固定布局分组，locale 或字号改变可见宽度。 |
| 无障碍 | role timer 等效语义，低频可读内容保留，分隔装饰隐藏。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 当前时间 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 起始占位与挂载后时间互换 |
| selected | 不适用 |

## 动效清单

- [clock](../motion-semantics.md#clock)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-font-family`、`--animal-font-size-sm`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-bg`、`--animal-shadow-sm`、`--animal-spacing-md`、`--animal-spacing-xs`、`--animal-text-color-disabled`、`--animal-text-color-secondary`。
局部自定义属性 `--animal-time-color`。

- [time.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Time/time.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
