# Modal 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Modal`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Modal/) · [完整 API 索引](../upstream-api.json)

- `ModalProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L39)

入口默认值

- `Modal` · `variant = 'game'`、`width = 520`、`maskClosable = true`、`typeSpeed = 80`、`typewriter = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | open 受控，打开时重新启动打字机，关闭时立即卸载。 |
| Events | onClose、onOk，受遮罩关闭配置和宿主事件控制。 |
| Slots | title、body、footer。footer undefined 渲染默认按钮，null 隐藏。 |
| 布局与尺寸 | 视口减去 32dp 宽度及 64dp 高度余量，game 使用裁剪外形，内容可滚动。 |
| 无障碍 | Dialog 语义、焦点圈定与归还，键盘关闭与名称描述。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 variant 渲染内容框 |
| hover | 内部按钮反馈 |
| pressed | 遮罩和底部动作分别触发 |
| focus | 打开请求焦点，关闭恢复 |
| disabled | 由子控件决定 |
| loading | 不适用 |
| error | 不适用 |
| selected | 打开态 |

## 动效清单

- [modal](../motion-semantics.md#modal)
- [typing](../motion-semantics.md#typing)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-mask-bg`。

- [modal.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Modal/modal.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
