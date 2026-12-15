# Skeleton 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Skeleton`、`SkeletonButton`、`SkeletonInput`、`SkeletonAvatar`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/) · [完整 API 索引](../upstream-api.json)

- `SkeletonProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L7)
- `SkeletonButtonProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L120)
- `SkeletonInputProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L149)
- `SkeletonAvatarProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx#L178)

入口默认值

- `Skeleton` · `loading = true`、`variant = 'text'`、`active = true`、`rows = 3`
- `SkeletonButton` · `size = 'middle'`、`active = true`
- `SkeletonInput` · `size = 'middle'`、`active = true`
- `SkeletonAvatar` · `size = 'middle'`、`shape = 'circle'`、`active = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | loading 决定占位和 children；active 控制 shimmer。Button/Input/Avatar 子类型声明独立尺码。 |
| Events | 无专有事件。 |
| Slots | children 或占位形状。 |
| 布局与尺寸 | 按 rowWidths、行数、width/height、形状占位，排除 shimmer 绘制对测量的影响。 |
| 无障碍 | 占位本身是装饰，真正内容加载后恢复访问。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 非加载显示 children |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 占位静态或流光 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [shimmer](../motion-semantics.md#shimmer)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `@border-radius-base`、`@border-radius-sm`。

- [skeleton.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Skeleton/skeleton.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
