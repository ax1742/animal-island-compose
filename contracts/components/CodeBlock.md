# CodeBlock 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `CodeBlock`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/) · [完整 API 索引](../upstream-api.json)

- `CodeBlockProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/CodeBlock.tsx#L162)

入口默认值

- `CodeBlock` · `copyable = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 从 code 派生代码行与渲染。复制状态临时维护。 |
| Events | onCopy 接收复制结果对应文本，复制失败按实现分支处理。 |
| Slots | 代码文本或其渲染内容、可选复制按钮。 |
| 布局与尺寸 | 保留预格式空白，长行横向滚动，复制按钮与滚动区域分开。 |
| 无障碍 | 代码可读，复制按钮可聚焦并声明动作和结果。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 带复制选项的代码视图 |
| hover | 复制控件视觉反馈 |
| pressed | 触发剪贴板写入 |
| focus | 复制按钮键盘激活 |
| disabled | copyable 为 false 时移除复制入口 |
| loading | 不适用 |
| error | 失败时保留可重试入口 |
| selected | 不适用 |

## 动效清单

- [feedback](../motion-semantics.md#feedback)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-primary-color`。

- [code-block.module.less](../../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/code-block.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
