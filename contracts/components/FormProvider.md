# Form.Provider 作用域契约

`Form.Provider` 是挂在 `Form` 上的公开组件入口。在 Compose 侧规划为 `FormProvider` 独立入口，和 `Form` 共享同一个表单状态类型和上下文。[上游实现](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.tsx#L158) · [表单设计规范](../../upstream/animal-island-ui-4.0.2/docs/zh-CN/design-system/components/Form.md)

| 项目 | 契约 |
| --- | --- |
| Props 与插槽 | `form` 是调用方提供的表单实例，`children` 为必需的内容槽。 |
| 状态所有权 | 提供器暴露调用方的实例。嵌套时子树读取最近作用域，退出后父域状态仍可访问。 |
| 布局 | 提供器无需绘制容器。其上下文为字段提供默认 vertical 布局、左对齐、中号、可用、显示冒号且无 requiredMark。 |
| 事件 | 对表单实例的读写和回调由实例负责。提供器本身不触发校验、提交和重置。 |
| 无障碍 | 焦点和语义由 children 提供。实例替换无需因不可见的容器而迁移焦点。 |
| 动效 | 实例和作用域更新是即时反馈。用户仍可从子控件观察本身的状态过渡。 |

状态矩阵的 default 为提供指定实例与插槽。提供器自身的 hover、pressed、focus、disabled、loading、error 和 selected 均不适用，子控件保留其契约。 [即时反馈语义](../motion-semantics.md#instant) · [表单族契约](Form.md)
