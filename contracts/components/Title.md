# Title 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Title`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Title/) · [完整 API 索引](../upstream-api.json)

- `TitleProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Title/Title.tsx#L24)

入口默认值

- `Title` · `size = 'middle'`、`color = 'default'`、`variant = 'ribbon'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | color、size、variant 决定外观。 |
| Events | 无专有事件。 |
| Slots | children、缎带或旗面装饰。 |
| 布局与尺寸 | 文本尺寸驱动主体布局，折角与背片在装饰层，保留正确边距。 |
| 无障碍 | 装饰不可访问，作为标题使用时添加 heading 语义。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按变体绘制 |
| hover | 标记的装饰层按 CSS 过渡 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [hover](../motion-semantics.md#hover)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@font-family`。

- [title.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Title/title.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
