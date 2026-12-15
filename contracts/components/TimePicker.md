# TimePicker 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `TimePicker`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/) · [完整 API 索引](../upstream-api.json)

- `TimePickerProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/TimePicker.tsx#L16)

入口默认值

- `TimePicker` · `placeholder = '请选择时间'`、`disabled = false`、`allowClear = false`、`size = 'middle'`、`format = 'HH:mm:ss'`、`hourStep = 1`、`minuteStep = 1`、`secondStep = 1`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 与 open/onOpenChange。小时、分钟、秒的步长和暂存值由内部面板管理。 |
| Events | onChange、onOpenChange 和清除，确认输出 HH:mm:ss，清除输出 null。 |
| Slots | 触发文本、清除、滚动列、确认区。 |
| 布局与尺寸 | 对齐触发器，限制面板可见高度，时间列各自滚动并保持选中项可达。 |
| 无障碍 | 触发控件标签、候选列和当前项，关闭后返回焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 占位或当前时间 |
| hover | 局部阴影及选项反馈 |
| pressed | 打开、选择或确认 |
| focus | 键盘导航和触发器焦点 |
| disabled | 阻止开关、选择或清空 |
| loading | 不适用 |
| error | error/warning 状态色 |
| selected | 激活列的当前条目 |

## 动效清单

- [picker](../motion-semantics.md#picker)
- [focus](../motion-semantics.md#focus)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [time-picker.module.less](../../upstream/animal-island-ui-4.0.2/src/components/TimePicker/time-picker.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。

### Android 触发区

触发器使用整个胶囊形区域，包括空白和时钟图标。读屏时合并为一个展开或收起操作，清除按钮单独激活。禁用时不展开。选项、清除按钮及面板操作的反馈遵循各自轮廓，底部硬阴影位于轮廓外侧。

### 4.0.2 时间值与面板

- 输入为 24 小时制时分或时分秒，各字段允许一至两位。format 只控制展示，未转义的 ss 开启秒列。确认统一输出 HH:mm:ss，隐藏秒列时保留原秒数。重复确认同一个字符串只关闭，不重复通知。清除只发送 null。
- 每次打开时从当前值初始化草稿。选中或点击“此刻”仅更新触发器的预览，按“确定”提交，外部关闭放弃草稿。列标题采用时、分、秒，选项带单位描述。
- 浅色采用上游的奶油色面板、橙黄色选中项和白色选中文字。暗色为 Android 扩展，面板、文字、边框、选中项采用成对的主题值。

展示模板支持 H、HH、h、hh、m、mm、s、ss、A、a 和中括号字面量。其他 dayjs 扩展格式未经逐项验证。列表触摸时使用最小行高，候选项在字体放大时可增高。通过系统日历读取本地“此刻”，仅取时、分、秒三个字段。
