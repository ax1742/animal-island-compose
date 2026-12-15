# Form.Provider 移植任务

顺序 19 · 表单 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Form.tsx:190](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.tsx#L190) · [状态、Props、事件、插槽与布局](../components/FormProvider.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/index.ts) · [context.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/context.ts) · [types.ts](../../upstream/animal-island-ui-4.0.2/src/components/Form/types.ts)。
- 样式 [Form.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.module.less)。
- 上游测试 [Form.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.test.tsx)。

## 实现前置

- Less 编译期令牌 `@error-color`、`@success-color`、`@warning-color`。
- 前置 [Form](form.md)。共享由 Form 任务交付的表单状态与上下文。 [Form.tsx:168](../../upstream/animal-island-ui-4.0.2/src/components/Form/Form.tsx#L168)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form_provider/FormProvider.kt` |
| 组件入口 | `FormProvider` |
| Android Studio 预览 | `@Preview FormProviderPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form_provider/FormProviderDemo.kt` |
| Gallery 路由 | `components/form-provider` |

两个提供器同时存在，嵌套提供器接入不同表单实例，放入最小读取上下文的演示内容。

## 动效清单与验收

- [instant](../motion-semantics.md#instant)

验证局部实例切换、嵌套作用域与退出后的恢复，检查 vertical、left、middle 等来源默认值。容器自身无可见边框或进入动效，读屏访问实际子槽。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
