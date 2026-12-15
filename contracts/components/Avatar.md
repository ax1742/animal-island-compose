# Avatar 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Avatar`、`AvatarGroup`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/) · [完整 API 索引](../upstream-api.json)

- `AvatarProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx#L23)
- `AvatarGroupProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx#L143)

入口默认值

- `Avatar` · `shape = 'circle'`、`size = 'middle'`、`gap = 4`
- `AvatarGroup` · `gap = 8`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 图像加载与失败由内部记录，src 替换后重新解析。AvatarGroup 从 children 与 maxCount 派生可见项和溢出数。 |
| Events | onError 的返回值可阻止默认失败回退。Group 保持子项顺序。 |
| Slots | 图片、icon、自定义内容、溢出气泡。 |
| 布局与尺寸 | 圆形或方形，按 size 保形。文字过宽时缩放，Group 按 gap 和 maxCount 叠放。 |
| 无障碍 | 图片使用 alt，有文字的头像保留其文本，默认图标给出头像名称。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 图片或内容及占位 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 图像待加载时保持框尺寸 |
| error | 失败后按回调决定回退图标或内容 |
| selected | 不适用 |

## 动效清单

- [instant](../motion-semantics.md#instant)

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-primary-color`、`--animal-primary-color-bg`。

- [avatar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Avatar/avatar.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
