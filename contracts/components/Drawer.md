# Drawer 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Drawer`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/) · [完整 API 索引](../upstream-api.json)

- `DrawerProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx#L28)

入口默认值

- `Drawer` · `placement = 'right'`、`width = 378`、`height = 300`、`maskClosable = true`、`pushBackground = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | open 受控，开放/关闭视觉可同时保留。pushBackground 由调用方选择。 |
| Events | onClose 来自遮罩、关闭按钮、Escape 或返回键；按 maskClosable 控制。 |
| Slots | title、body、footer。 |
| 布局与尺寸 | 四边锚定、宽高和视口上限。遮罩、面板与后方内容的缩放独立，主体可滚动。 |
| 无障碍 | Dialog 语义、焦点捕获与归还，闭合时排除焦点和点击。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 open 进入或保持闭合 |
| hover | 关闭按钮反馈 |
| pressed | 点击允许区域请求关闭 |
| focus | 焦点入面板，关闭归还 |
| disabled | 闭合时使面板焦点和点击无效 |
| loading | 不适用 |
| error | 不适用 |
| selected | 打开态面板可见 |

## 动效清单

- [drawer](../motion-semantics.md#drawer)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [drawer.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Drawer/drawer.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
