# FormItem 移植任务

顺序 20 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [FormItem.tsx:36](../../upstream/animal-island-ui-4.0.2/src/components/Form/FormItem.tsx#L36) · [状态、Props、事件、插槽与布局](../components/Form.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/index.ts) · [context.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/context.ts) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts) · [validators.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/validators.ts)。
- 样式 [Form.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.module.less)。
- 上游测试 [Form.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.test.tsx)。
- 同一任务覆盖伴生入口 `Form.Item`。

## 实现前置

- Less 编译期令牌 `@error-color`、`@success-color`、`@warning-color`。
- 前置 [Form](form.md)。字段读取表单的存储与验证协定。React 的 Form.Item 静态挂载只负责导出别名。 [FormItem.tsx:60](../../upstream/animal-island-ui-4.0.2/src/components/Form/FormItem.tsx#L60)
- 前置 [Form.Provider](form-provider.md)。任务 APK 验收两种作用域。单次运行只要求某一个宿主。 [FormItem.tsx:62](../../upstream/animal-island-ui-4.0.2/src/components/Form/FormItem.tsx#L62)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form_item/FormItem.kt` |
| 组件入口 | `FormItem` |
| Android Studio 预览 | `@Preview FormItemPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form_item/FormItemDemo.kt` |
| Gallery 路由 | `components/form-item` |

在 Form 和 FormProvider 两种宿主里演示 Input 和 Switch 绑定、错误文本、依赖校验、noStyle、hidden。

## 动效清单与验收

- [feedback](../motion-semantics.md#feedback)
- [focus](../motion-semantics.md#focus)

外部值、归一化、嵌套 NamePath 与子控件事件落在同一表单。检查动态注册、隐藏与离开作用域，旧校验不得覆盖最新输入，错误文本可访问。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
