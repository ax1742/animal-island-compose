# Scrollbar 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Scrollbar`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/) · [完整 API 索引](../upstream-api.json)

- `ScrollbarProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/Scrollbar.tsx#L7)

入口默认值

- `Scrollbar` · `direction = 'vertical'`、`thumbSize = DEFAULT_THUMB_SIZE`、`showTrack = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | 滚动偏移由宿主状态驱动，thumbSize 的有限数验证遵循上游。 |
| Events | 滚动由平台手势、鼠标和键盘产生，Android 滑块若支持拖拽需走相同滚动位置。 |
| Slots | children。 |
| 布局与尺寸 | 允许指定宽高和 max。thumbSize=0 保留滚动并隐藏，负值夹到零，非有限回退。 |
| 无障碍 | 保留底层滚动语义，隐藏的滚动条不影响内容可达性。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 默认样式或角色方向 |
| hover | 滑块变色 |
| pressed | 拖动由平台交互映射 |
| focus | 宿主滚动区域可导航 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [scrollbar](../motion-semantics.md#scrollbar)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color-secondary`、`--animal-text-color`、`--animal-text-color-secondary`。
局部自定义属性 `--animal-scrollbar-size`、`--animal-scrollbar-thumb`、`--animal-scrollbar-thumb-hover`、`--animal-scrollbar-track`。

- [scrollbar.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/scrollbar.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
