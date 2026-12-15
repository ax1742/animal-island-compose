# Loading 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Loading`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Loading/) · [完整 API 索引](../upstream-api.json)

- `LoadingProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Loading/types.ts#L6)

入口默认值

- `Loading` · `type = 'snow'`、`showBoat = true`、`active = true`、`delay = 0`、`fadeDuration = 0.6`、`zIndex = 3000`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | active 为输入，展示延迟、关闭与 circle 半径是内部状态，旧计时器须随重入取消。 |
| Events | 无专有事件，结束由 active 变化驱动。 |
| Slots | tip、雪、夜空、可选船、圆形遮罩。 |
| 布局与尺寸 | 覆盖宿主可见区域，circle 以测量尺寸算半径，支持层级覆盖。 |
| 无障碍 | 读取加载状态和 tip，装饰粒子与船隐藏。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 隐藏或 active 下的遮罩，首帧防内容闪现 |
| hover | 不适用 |
| pressed | 不适用 |
| focus | 不适用 |
| disabled | 不适用 |
| loading | 等待 delay、雪景持续或圆形揭幕 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [loading](../motion-semantics.md#loading)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

主题定制按局部样式规则处理。
局部自定义属性 `--animal-loading-mask-duration`、`--animal-loading-mask-r`、`--animal-sailboat-wave-scroll`。

- [loading.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Loading/loading.module.less)
- [sailboat.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Loading/sailboat.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
