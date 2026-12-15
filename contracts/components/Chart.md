# Chart 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Chart`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Chart/) · [完整 API 索引](../upstream-api.json)

- `ChartProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Chart/types.ts#L133)

入口默认值

- `Chart` · `type = 'column'`、`height = 300`、`colors = CHART_COLORS`、`legend = true`、`tooltip = true`、`highlight = true`、`selectable = true`、`stacked = false`、`smooth = false`、`showAxes = true`、`showLabels = false`、`valueFormatter = defaultFormat`、`loading = false`、`emptyText = '暂无数据'`、`animated = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | series 和格式化函数来自调用方，图例可见性、指针、选中在内部派生，受输入变更校正。 |
| Events | onDataClick，图例和提示互动按类型执行。 |
| Slots | 标题、描述、图例、提示、自定义 formatter、空态和加载区。 |
| 布局与尺寸 | 绘制采用容器几何，窄画布缩放边距、按剩宽裁刻度文字，禁止滚动条闪现。 |
| 无障碍 | 数据图表名称，原生语义或等效数据导航保留，交互信息有可读文字。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 type 绘制数据和轴 |
| hover | 命中高亮、工具提示 |
| pressed | 触发命中和选取 |
| focus | 图例控件与数据访问途径 |
| disabled | 隐藏系列不参与选取 |
| loading | 加载面板 |
| error | 无有效数据走 emptyText，区分渲染错误 |
| selected | 选中或高亮的数据项按配置区分 |

## 动效清单

- [chart](../motion-semantics.md#chart)
- [tooltip](../motion-semantics.md#tooltip)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-bg-color-secondary`、`--animal-border-color-light`、`--animal-font-family`、`--animal-primary-color`、`--animal-text-color`、`--animal-text-color-disabled`、`--animal-text-color-secondary`。

- [chart.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Chart/chart.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。

## 笛卡尔坐标与词云

- 数值轴选取 1、2、2.5、5 或 10 的十进制步长。单侧显式界限保留指定位置，双侧显式界限等分为四段。正负数据跨零时显示独立零线，横轴分类保留缺测槽位。
- 曲线使用横向三次贝塞尔控制点，缺测位置断开。柱宽、圆角、面积透明度和山峰切线跟随 4.0.2 的几何参数。
- 词云按权重排序，按 Unicode 字符计算占位，沿固定螺旋寻找无碰撞位置。窄屏或放大字体时逐级缩小词条字号，完整数据保留在数据明细。
- 卡片采用上游的 480dp 窄屏断点。绘图区坐标标签采用原生字形和基线，系统字体放大继续生效。

上游依据见 [geometry.ts](../../upstream/animal-island-ui-4.0.2/src/components/Chart/geometry.ts)、[Cartesian.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Cartesian.tsx) 与 [Specialty.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Chart/Specialty.tsx)。
