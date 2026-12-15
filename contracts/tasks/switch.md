# Switch 移植任务

顺序 11 · 表单 · 已纳入画廊构建

**样板组件**。建立受控/非受控、忙碌和可打断状态的参照。

## 上游来源和契约

- 入口 [Switch.tsx:30](../../upstream/animal-island-ui-4.0.2/src/components/Switch/Switch.tsx#L30) · [状态、Props、事件、插槽与布局](../components/Switch.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Switch/index.ts)。
- 样式 [switch.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less)。
- 上游测试 [Switch.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Switch/Switch.test.tsx)。

## 实现前置

- 运行时令牌 `--animal-motion-duration-base`、`--animal-motion-ease`。

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/switch/Switch.kt` |
| 组件入口 | `Switch` |
| Android Studio 预览 | `@Preview SwitchPreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/switch/SwitchDemo.kt` |
| Gallery 路由 | `components/switch` |

并排受控和非受控实例，展示 on/off、禁用、loading、两档尺寸和 checked/unChecked 文案。

## 动效清单与验收

- [toggle](../motion-semantics.md#toggle)
- [spin](../motion-semantics.md#spin)
- [focus](../motion-semantics.md#focus)

连续切换验证滑块从当前位置反向，外部值刷新不覆盖内部回调次数。读屏区分开关值与 busy。关闭动画立即到端点，加载仍有可读静态标记。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
