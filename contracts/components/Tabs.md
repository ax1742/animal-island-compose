# Tabs 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Tabs`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/) · [完整 API 索引](../upstream-api.json)

- `TabItem` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/Tabs.tsx#L4)
- `TabsProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/Tabs.tsx#L10)

入口默认值

- `Tabs` · `shadow = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | activeKey/defaultActiveKey 双模式，缺省项和禁用项跟随上游选择规则。 |
| Events | onChange 与键盘切换，禁用项跳过。 |
| Slots | items 的 label、内容、装饰叶子。 |
| 布局与尺寸 | 页签区域与面板测量分开，内容淡入按 activeKey 排序。 |
| 无障碍 | tablist、tab 和 tabpanel 关联，活动标签与键盘焦点的关系可验证。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 显示当前面板与页签 |
| hover | 标签/叶片按配置反馈 |
| pressed | 选择允许的 tab |
| focus | 键盘焦点与左右导航 |
| disabled | 不允许激活 |
| loading | 不适用 |
| error | 不适用 |
| selected | 活动标签、叶片与内容淡入 |

## 动效清单

- [page](../motion-semantics.md#page)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-font-size-base`、`--animal-line-height-base`、`--animal-text-color-secondary`、`@bg-color`、`@border-color-light`、`@border-radius-lg`、`@border-width`、`@font-family`、`@font-size-base`、`@motion-duration-base`、`@motion-ease`、`@shadow-color-light`、`@spacing-lg`、`@spacing-sm`、`@spacing-xl`、`@spacing-xs`、`@text-color`。

- [tabs.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tabs/tabs.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
