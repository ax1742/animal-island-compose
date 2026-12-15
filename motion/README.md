# 统一动效预设

组件以 `islandAnimationSpec` 或 `IslandTransition.timing(theme).spec(settings)` 取得有限动效，用 `rememberIslandCyclePhase` 消费加载、波浪、流光等循环。`IslandFrames` 提供标量关键帧。组件渲染接口可以用 Compose Transition、Animatable 或 AnimatedVisibility，属性本身及插槽由对应组件契约定义。

- `IslandMotionSettings(enabled = false)` 使有限动效直接到终态，并为循环提供静态相位。Compose 自己应用 Android 的动画缩放，循环读取同一系统偏好以暂停装饰。可见性与 Activity 生命周期由调用方通过 `running` 输入，业务时钟独立。目前通用循环停用后从预设初相位重新启动。上游需要暂停后续播的 Wave 等场景，在组件任务中接入可保留相位的宿主状态。
- `previewDurationMultiplier` 缩放 tween 时长、延迟和循环偏移，支持后续画廊慢放演示。可选 spring 由 Compose 决定物理时序，遵循系统缩放和演示开关。
- 可中断转换从当前状态重新设定目标。对于 Drawer/Picker 等可逆弹层，焦点及是否拦截点击跟随逻辑状态，视觉退出期间仍可保留绘制。更新或移除旧实例时取消关联计时任务。
- 动画曲线、周期和幅度通过令牌命名。上游具有同数值的局部字面量也应保留覆盖范围。`ListChange` 只作为 Android 扩展预设，默认保持上游列表更新时序。

[触发、打断、减少动画与验收卡](../contracts/motion-semantics.md) · [动画参数 API](https://developer.android.com/reference/kotlin/androidx/compose/ui/MotionDurationScale)
