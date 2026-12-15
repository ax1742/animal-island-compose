# Carousel 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Carousel`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/) · [完整 API 索引](../upstream-api.json)

- `CarouselProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/Carousel.tsx#L4)

入口默认值

- `Carousel` · `defaultActiveIndex = 0`、`autoplay = false`、`interval = 3_000`、`loop = true`、`showArrows = true`、`showDots = true`、`pauseOnHover = true`、`'aria-label' = '轮播图'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | activeIndex/defaultActiveIndex 双模式。定时器从活动索引派生并依赖暂停条件。 |
| Events | onChange，箭头、圆点、键盘、自动播切换。循环与边界按 loop 处理。 |
| Slots | children slides、箭头和圆点。 |
| 布局与尺寸 | 活动页参与容器测量，非活动页层叠。480dp 分支调整局部间距。 |
| 无障碍 | 轮播区有名称，箭头和页码可操作，非活动页不参与可访问焦点。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 显示活动页和控制器 |
| hover | 按配置暂停轮播并显示相应反馈 |
| pressed | 箭头和圆点触发切换 |
| focus | 键盘方向键与控件焦点 |
| disabled | 非循环边界由控件契约约束 |
| loading | 不适用 |
| error | 不适用 |
| selected | 活动页、活动圆点 |

## 动效清单

- [page](../motion-semantics.md#page)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-font-family`、`--animal-motion-duration-base`、`--animal-motion-duration-slow`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-shadow-sm`、`--animal-text-color`。

- [carousel.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Carousel/carousel.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
