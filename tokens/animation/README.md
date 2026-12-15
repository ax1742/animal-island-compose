# 动画令牌

Kotlin 源位于本模块的 `tokens.animation` 包。令牌分别表达公共主题值、组件局部时序、动画幅度和业务计时。

| 范围 | 值或规则 |
| --- | --- |
| 公共 CSS 属性 | fast 150ms、base 250ms、slow 350ms、`cubic-bezier(0.4, 0, 0.2, 1)`。 |
| CSS 关键字曲线 | 单独定义 CSS ease、ease-out、ease-in-out 和 step-end。Drawer、BackTop、CountUp 默认曲线保留各自定义。 |
| 组件局部覆盖 | Drawer 360ms、Collapse 高度 300ms、Picker 200ms、进度宽度 600ms、勾选描边 300ms + 延迟 200ms。每项与上游符号一同记录。 |
| 循环与延迟 | 区分循环周期、反向或交替、开始偏移和重复帧中的延迟。Wave 的 6/9s、Skeleton 的 1.6s 和 Countdown 的 1/0.65s 使用独立预设。 |
| 业务时钟 | 通知展示 4.5s、复制提示保留 2s、Tooltip 延迟关闭 100ms、Carousel 自动播放 3s（下限 1s）。视觉播放倍率与这些计时分开。 |
| 弹簧 | 4.0.2 没有共享弹簧参数。`AndroidSpring` 作为可选平台预设，采用 Compose 无回弹阻尼与中等刚度，需在具体契约授权使用。 |

[逐源映射](../../upstream-map.json) · [动效语义卡](../../contracts/motion-semantics.md)
