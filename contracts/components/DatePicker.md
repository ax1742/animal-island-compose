# DatePicker 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `DatePicker`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/) · [完整 API 索引](../upstream-api.json)

- `DatePickerProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/DatePicker.tsx#L16)

入口默认值

- `DatePicker` · `range = false`、`picker = 'date'`、`placeholder = '请选择日期'`、`disabled = false`、`allowClear = false`、`size = 'middle'`、`format = picker === 'month' ? 'YYYY-MM' : 'YYYY-MM-DD'`、`showToday = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | value/defaultValue 及 open/onOpenChange，内部记录面板当前日期和范围的暂存端点。 |
| Events | onChange、onOpenChange，键盘打开和导航，允许清空时输出契约空值。 |
| Slots | 触发文本、清空操作、月份/日期面板。 |
| 布局与尺寸 | 相对触发区定位，日期面板 280dp。遇边缘调整方向，限制弹层大小，日期与月份视图单独测量。 |
| 无障碍 | 组合控件、弹层焦点、日期单元格与禁用日期。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 占位或当前值 |
| hover | 触发阴影和可选日背景 |
| pressed | 切换面板或选择日期 |
| focus | 跟随选择与键盘返回触发器 |
| disabled | 禁用触发或日期，清空不可用时隐藏 |
| loading | 不适用 |
| error | error/warning 范围和焦点按状态类 |
| selected | 已选日期或范围加亮 |

## 动效清单

- [picker](../motion-semantics.md#picker)
- [focus](../motion-semantics.md#focus)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [date-picker.module.less](../../upstream/animal-island-ui-4.0.2/src/components/DatePicker/date-picker.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。

### Android 触发区

触发器使用整个胶囊形区域，包括空白和日历图标。读屏时合并为一个展开或收起操作，清除按钮单独激活。禁用时不展开。选项、清除按钮及面板操作的反馈遵循各自轮廓，底部硬阴影位于轮廓外侧。

### 日期草稿与导航

单日、月份和区间均先暂存再确认。月份按所在月第一日返回。区间选择优先于月份入口，首击设起点，较早日期替换起点，完整区间才会提交。悬停预览不修改草稿。确认时只提交有效草稿，随后请求关闭。空草稿、不完整区间及取消关闭不改变已提交值。清除仅通知空值。受控值由调用方持有。

日期标题可进入年份、月份选择。月份或年份翻页遇月底向当月最后一天收敛，年份限制为 1 至 9999。范围模式在窄屏复用单月导航，在宽屏展示两个相邻月份。系统返回、弹层外点击与禁用应舍弃草稿。

### 本轮逻辑边界

Android 使用 IslandDate 和 DatePickerValue 表达无时区的公历日期。月份值统一取当月首日。展示模板支持常用年月日、英文星期、午夜时间和方括号字面量。禁选回调在点选和提交时都检查端点，包括今天和月份首日。区间中的其他日期不做额外拦截。无效年月日由构造函数拒绝。
