# Form 移植任务

顺序 18 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Form.tsx:149](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.tsx#L149) · [状态、Props、事件、插槽与布局](../components/Form.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/index.ts) · [useForm.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/useForm.ts) · [context.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/context.ts) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts) · [validators.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/validators.ts)。
- 样式 [Form.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.module.less)。
- 上游测试 [Form.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.test.tsx)。
- 同一任务覆盖伴生入口 `useForm`、`Form.useForm`。

## 实现前置

- Less 编译期令牌 `@error-color`、`@success-color`、`@warning-color`。
- 交付可复用表单状态与上下文。公开入口分期落位，Form.Provider 和 FormItem 后续接入同一状态。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form/Form.kt` |
| 组件入口 | `Form` |
| Android Studio 预览 | `@Preview FormPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form/FormDemo.kt` |
| Gallery 路由 | `components/form` |

展示空表单容器、已注入表单实例、初值、提交、重置、布局以及简化自定义测试字段。

## 动效清单与验收

- [feedback](../motion-semantics.md#feedback)
- [focus](../motion-semantics.md#focus)

在同内容初值重复传入时保留编辑，校验成功/失败与异步过期结果分离，提交与重置得到一致事件。此卡同时落实 rememberFormState 的稳定状态契约。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
