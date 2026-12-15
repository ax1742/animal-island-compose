# Image 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Image`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Image/) · [完整 API 索引](../upstream-api.json)

- `ImageProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Image/Image.tsx#L24)

入口默认值

- `Image` · `alt = ''`、`color = 'white'`、`variant = 'default'`、`lazy = false`、`preview = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | src、尺寸、变体和预览开关由调用方给定，加载、错误及放大预览内部管理。 |
| Events | onLoad、onError，预览的开关及 Escape。 |
| Slots | 图像、缺图、邮票装饰、放大预览。 |
| 布局与尺寸 | 保留固定或自然比例，stamp 齿孔及边框局部绘制。预览按安全视口约束。 |
| 无障碍 | alt 命名，用于预览时提供点击及关闭语义，背景不可误获焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 显示图像或占位 |
| hover | 可预览时按 CSS 缩放和图标淡入 |
| pressed | 开启预览 |
| focus | 聚焦预览操作与关闭入口 |
| disabled | preview=false 仅移除打开操作 |
| loading | 原生加载或延后加载 |
| error | onError 及源缺省回退 |
| selected | 预览打开 |

## 动效清单

- [preview](../motion-semantics.md#preview)
- [hover](../motion-semantics.md#hover)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

样式以组件的局部规则和共享 reset 为依据。

- [image.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Image/image.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
