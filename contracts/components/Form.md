# Form 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Form`、`FormItem`、`useForm`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Form/) · [完整 API 索引](../upstream-api.json)

- `FormProviderProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.tsx#L163)
- `FormInstance` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts#L82)
- `ColProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts#L124)
- `FormProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts#L129)
- `FormItemProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts#L171)

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | useForm 或调用方实例管理字段、依赖和错误。FormItem 可接入自定义取值与触发、归一化。 |
| Events | onFinish、onFinishFailed、onValuesChange、onReset，规则与依赖触发校验，不提交过期异步结果。 |
| Slots | children、label、help、反馈图标、无样式字段。 |
| 布局与尺寸 | 支持 horizontal/vertical/inline，labelCol/wrapperCol 比例及偏移可组合。隐藏字段保留登记语义。 |
| 无障碍 | 标签与输入关联，错误消息和 required 语义，按字段顺序导航。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 根据 layout 和初值绘制 |
| hover | 由子控件响应 |
| pressed | 提交或重置的触发区由宿主决定 |
| focus | 把错误字段定位到可见焦点 |
| disabled | 从表单传递禁用，保留覆盖规则 |
| loading | validating 与提示由字段校验负责 |
| error | 按 validateStatus 或规则结果显示 help |
| selected | 由字段控件解释值 |

## 动效清单

- [feedback](../motion-semantics.md#feedback)
- [focus](../motion-semantics.md#focus)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@error-color`、`@success-color`、`@warning-color`。

- [Form.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
