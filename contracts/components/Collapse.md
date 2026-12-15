# Collapse 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Collapse`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/) · [完整 API 索引](../upstream-api.json)

- `CollapseProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/Collapse.tsx#L5)

入口默认值

- `Collapse` · `defaultExpanded = false`、`disabled = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | defaultExpanded 初始化内部状态。disabled 阻止开合，展开值由组件持有。 |
| Events | 标题按键触发内部切换，上游无受控展开回调。 |
| Slots | question、answer、指示符和鱼饰。 |
| 布局与尺寸 | 宽度由父级限制，外框圆角，展开区改变测量高度及内边距。 |
| 无障碍 | 标题按钮与展开语义，答案与标题关联，收起时清理 Compose 焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 折叠或默认展开 |
| hover | 标题、链接局部反馈 |
| pressed | 开关目标可反向 |
| focus | 标题与答案链接各自可聚焦 |
| disabled | 禁用降低透明度并阻止切换 |
| loading | 不适用 |
| error | 不适用 |
| selected | 展开区可见，符号和鱼旋转 |

## 动效清单

- [expand](../motion-semantics.md#expand)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-border-color`、`--animal-border-radius-base`、`--animal-border-width`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-motion-duration-base`、`--animal-motion-duration-fast`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-primary-color-hover`、`--animal-spacing-lg`、`--animal-spacing-md`、`--animal-spacing-sm`、`--animal-spacing-xl`、`--animal-spacing-xs`、`--animal-text-color`、`--animal-text-color-secondary`。

- [collapse.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Collapse/collapse.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
