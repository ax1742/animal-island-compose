# 动效语义卡

每张卡按触发、打断、减少动画和验收路径描述行为。Kotlin 预设提供时长、曲线和可复用的循环或关键帧原语。组件的画面属性、生命周期以及手势接入按单组件契约实现。

硬件动画缩放由 Compose 应用。演示的禁用和慢放作用于视觉预设。域事件的计时如倒计时、通知停留和异步验证继续由各自契约管理。

局部时序和几何均视为「非全局动效」，包括所有注明具体组件和数值的覆盖项。预设层统一管理参数，组件持有业务触发条件和布局测量结果。

## instant

**即时反馈** · 对应预设 `Instant`、`islandAction`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 输入状态改变时直接切换。静态属性无时间轴，保留点击、光标或装饰语义。Gallery 选项和辅助按钮将底色、按压、悬停和焦点反馈置于同一个 Shape 内。按压覆盖悬停与焦点，松开或取消后重新读取交互状态。Android 辅助控件的反馈色由 `actionPressed` 和 `actionHighlight` 提供，深色主题使用浅色叠层。 |
| 打断与结算 | 以当前目标覆盖旧状态。 |
| 减少动画 | 仍同步更新目标。 |
| 演示与验收 | 切换图像成功/失败或输入设备，确认焦点和状态及时更新。 |

来源 [Cursor.tsx](../upstream/animal-island-ui-4.0.2/src/components/Cursor/Cursor.tsx) · [Avatar.tsx](../upstream/animal-island-ui-4.0.2/src/components/Avatar/Avatar.tsx) · [background.module.less](../upstream/animal-island-ui-4.0.2/src/components/Background/background.module.less)

## press

**按压、悬停和回弹** · 对应预设 `Press`、`islandHardShadow`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 按压、抬起、移出更新颜色、阴影、位移和伸缩。Button 常规档 250ms，primary 的位移和阴影值见样式预设。 |
| 打断与结算 | 从当前插值反向。取消手势清除 pressed，disabled 覆盖余留交互。硬阴影只画在原轮廓外，随深度更新，零深度或全透明时跳过绘制。 |
| 减少动画 | 直接到对应状态，保留颜色和阴影反馈。 |
| 演示与验收 | 在同一按钮快速点击、按下拖出、立即禁用并用键盘激活。 |

来源 [button.module.less](../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less) · [switch.module.less](../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less)

## focus

**聚焦与输入表面** · 对应预设 `Focus`、`Press`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 按组件原 CSS 选择运行时 base 或本地 200ms，不同输入设备持有对应焦点可见性。 |
| 打断与结算 | 焦点换目标时旧控件立即交互失焦，视觉从当前值退出。 |
| 减少动画 | 保留清晰聚焦环，动画终态直接应用。 |
| 演示与验收 | 用 Tab 或物理键盘移动焦点、同时测试错误与禁用覆盖。 |

来源 [input.module.less](../upstream/animal-island-ui-4.0.2/src/components/Input/input.module.less) · [date-picker.module.less](../upstream/animal-island-ui-4.0.2/src/components/DatePicker/date-picker.module.less) · [switch.module.less](../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less)

## toggle

**开关切换** · 对应预设 `Toggle`、`SwitchSpin`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | checked 改变驱动滑块位置及颜色。loading 只更新滑块图样和可激活性，旋转周期 600ms。 |
| 打断与结算 | 连续改值时从当前滑块位置反转，移除 loading 时取消循环。 |
| 减少动画 | 立即定位，显示静态 busy 标记。 |
| 演示与验收 | 在 off/on/disabled/loading 与外部受控值间快速切换。 |

来源 [Switch.tsx](../upstream/animal-island-ui-4.0.2/src/components/Switch/Switch.tsx) · [switch.module.less](../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less)

## expand

**内容展开和收起** · 对应预设 `Expand`、`Press`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 可见高度使用 300ms，padding/符号/鱼装饰使用 base。内容高度从真实测量得出。 |
| 打断与结算 | 反向使用当前高度，期间测量变化更新目标，收起后焦点从隐藏区域迁移。 |
| 减少动画 | 一次布局应用最终高度，保留标题展开语义。 |
| 演示与验收 | 长答案、多行字号和快速展开后立即收起。 |

来源 [collapse.module.less](../upstream/animal-island-ui-4.0.2/src/components/Collapse/collapse.module.less) · [Collapse.tsx](../upstream/animal-island-ui-4.0.2/src/components/Collapse/Collapse.tsx)

## modal

**模态框入场** · 对应预设 `ModalMask`、`ModalPanel`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 遮罩淡入 250ms，面板由 0.92 缩放到 1、300ms。两者 CSS ease。关闭立即卸载。 |
| 打断与结算 | 关闭取消相同会话的入场，重新打开从新会话开始。 |
| 减少动画 | 面板直达终态。Compose 默认同步取消遮罩淡入，作为 Android 减少动画扩展。 |
| 演示与验收 | 反复打开关闭，验证遮罩点击、焦点恢复及回到新会话。 |

来源 [modal.module.less](../upstream/animal-island-ui-4.0.2/src/components/Modal/modal.module.less) · [Modal.tsx](../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx)

## drawer

**抽屉及背景景深** · 对应预设 `DrawerMask`、`DrawerPanel`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 四向位移与遮罩各 360ms，曲线独立。可联动背景缩放到 0.94、裁出 14dp 圆角。 |
| 打断与结算 | 保持绘制生命周期，从当前位置反向。输入焦点与关闭时点同步。 |
| 减少动画 | 瞬时移动面板并跳过景深。 |
| 演示与验收 | 分别验证四向位置、打开时关闭、关闭时重开与背景焦点。 |

来源 [drawer.module.less](../upstream/animal-island-ui-4.0.2/src/components/Drawer/drawer.module.less) · [Drawer.tsx](../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx)

## dropdown

**带锚点的菜单** · 对应预设 `Dropdown`、`PassThroughHover`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Select 在测量后播放 200ms 入场，4.0.2 下拉层关闭直接卸载。Pagination 使用其本地 size-list 帧。 |
| 打断与结算 | 取消尚未进入的菜单，重开重新测量锚点。 |
| 减少动画 | 菜单以目标位置出现，关闭时立即从交互树排除。 |
| 演示与验收 | 测试锚点在左右边缘、快速反复打开并切换选项。 |

来源 [select.module.less](../upstream/animal-island-ui-4.0.2/src/components/Select/select.module.less) · [Select.tsx](../upstream/animal-island-ui-4.0.2/src/components/Select/Select.tsx) · [pagination.module.less](../upstream/animal-island-ui-4.0.2/src/components/Pagination/pagination.module.less)

## picker

**日期和时间弹层** · 对应预设 `PickerPanel`、`Focus`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 定位完成后从偏移 -6dp 和透明过渡，出入各 200ms。 |
| 打断与结算 | 重复打开时取消旧关闭请求，避免卸载当前面板。 |
| 减少动画 | 显示和移除直接完成，焦点和值事件一致。 |
| 演示与验收 | 切换日期范围、时间列、受控 open，关闭中重开。 |

来源 [date-picker.module.less](../upstream/animal-island-ui-4.0.2/src/components/DatePicker/date-picker.module.less) · [time-picker.module.less](../upstream/animal-island-ui-4.0.2/src/components/TimePicker/time-picker.module.less)

## tooltip

**浮动提示** · 对应预设 `Tooltip`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 定位的提示使用固定 250ms，hover 离开后等待上游 100ms 再转入隐藏状态。 |
| 打断与结算 | 触发器重新进入时取消旧计时。 |
| 减少动画 | 跳过平移淡入，保留防误触的 hover 延迟及可读文本。 |
| 演示与验收 | 触发区移动到提示内、点击模式重复切换、按键浏览。 |

来源 [tooltip.module.less](../upstream/animal-island-ui-4.0.2/src/components/Tooltip/tooltip.module.less) · [Tooltip.tsx](../upstream/animal-island-ui-4.0.2/src/components/Tooltip/Tooltip.tsx)

## notice

**通知进退场** · 对应预设 `Notification`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 上下方向位移 ±16dp，同时变透明，进退均 250ms。展示时钟、pause 和卸载单独处理。 |
| 打断与结算 | 同一 key 更新时重新处理显示时钟，关闭时忽略旧计时回调。 |
| 减少动画 | 静态展示并按原展示时钟关闭。 |
| 演示与验收 | 在连续弹入、更新同 key、hover 暂停和点击关闭下验证队列。 |

来源 [notification.module.less](../upstream/animal-island-ui-4.0.2/src/components/Notification/notification.module.less) · [Notification.tsx](../upstream/animal-island-ui-4.0.2/src/components/Notification/Notification.tsx)

## page

**页签及轮播切换** · 对应预设 `Page`、`ModalMask`、`LeafWiggle`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Carousel 用 slow、18dp 位移与透明度。Tabs 内容本地 250ms CSS ease，叶片有 2s 循环。 |
| 打断与结算 | 由当前目标决定可交互页，旧页只保留视觉尾帧。自动轮播重启取消旧计时。 |
| 减少动画 | 立即切面板，停叶片装饰。原生扩展在减少动画下默认暂停自动翻页，直接操作仍可切页。 |
| 演示与验收 | 键盘连按箭头和自动切换并发，下一个页面只触发一次。 |

来源 [tabs.module.less](../upstream/animal-island-ui-4.0.2/src/components/Tabs/tabs.module.less) · [carousel.module.less](../upstream/animal-island-ui-4.0.2/src/components/Carousel/carousel.module.less) · [Carousel.tsx](../upstream/animal-island-ui-4.0.2/src/components/Carousel/Carousel.tsx)

## progress

**进度填充** · 对应预设 `Progress`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 目标进度驱动宽度，默认 600ms。来源允许 duration 覆盖，渐变按是否完成选择。 |
| 打断与结算 | 从当前宽度过渡到最新值，条形夹到有效范围。 |
| 减少动画 | 直接显示目标，语义值同步通知。 |
| 演示与验收 | 测试 0→73→25→100、duration=0 和禁用波浪。 |

来源 [progress.module.less](../upstream/animal-island-ui-4.0.2/src/components/Progress/progress.module.less) · [Progress.tsx](../upstream/animal-island-ui-4.0.2/src/components/Progress/Progress.tsx) · [upload.module.less](../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less)

## select-mark

**选中描边和星形反馈** · 对应预设 `SelectionStroke`、`Toggle`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 复选和单选的路径过渡 300ms、200ms 延迟。Rate 的 pop 为 slow，连续星星依次相差 60ms。 |
| 打断与结算 | 选中状态立即提交，取消时停止旧装饰与延时。 |
| 减少动画 | 显示已选静态路径或星形。 |
| 演示与验收 | 连选两项和取消，确认没有残留飞入或旧选中项。 |

来源 [checkbox.module.less](../upstream/animal-island-ui-4.0.2/src/components/Checkbox/checkbox.module.less) · [radio.module.less](../upstream/animal-island-ui-4.0.2/src/components/Radio/radio.module.less) · [rate.module.less](../upstream/animal-island-ui-4.0.2/src/components/Rate/rate.module.less) · [Rate.tsx](../upstream/animal-island-ui-4.0.2/src/components/Rate/Rate.tsx)

## splash

**选中飞溅** · 对应预设 `SelectionSplash`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 选中触发 CSS ease 600ms 的六向粒子或阴影关键帧，组件间可使用不同色。 |
| 打断与结算 | 立即丢弃上一轮同一粒子层，disabled 不启动。 |
| 减少动画 | 只保留选中标记。 |
| 演示与验收 | 观察新选中、重选、取消、禁用四个路径。 |

来源 [checkbox.module.less](../upstream/animal-island-ui-4.0.2/src/components/Checkbox/checkbox.module.less) · [radio.module.less](../upstream/animal-island-ui-4.0.2/src/components/Radio/radio.module.less) · [rate.module.less](../upstream/animal-island-ui-4.0.2/src/components/Rate/rate.module.less)

## preview

**大图预览** · 对应预设 `PreviewMask`、`PreviewPanel`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Image 以 200ms/250ms 淡入和缩放。Upload 内建预览单独按自身样式、类型和出入结构检查。 |
| 打断与结算 | 关闭与切图使旧会话及焦点请求失效。 |
| 减少动画 | 保留原图查看、关闭和遮罩，直接切换可见态。 |
| 演示与验收 | 快点关闭与重新打开，验证同一文件切换、遮罩和后退。 |

来源 [image.module.less](../upstream/animal-island-ui-4.0.2/src/components/Image/image.module.less) · [Image.tsx](../upstream/animal-island-ui-4.0.2/src/components/Image/Image.tsx) · [upload.module.less](../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less)

## list

**列表增删** · 对应预设 `ListChange`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 按 4.0.2 的实际挂载行为更新列表。ListChange 为可选 Compose 扩展，做 Android 过渡对照时才开启。 |
| 打断与结算 | 按稳定键中断，旧键的退出不可误移除新条目。 |
| 减少动画 | 直接重排，分派删除和焦点事件。 |
| 演示与验收 | 删除或重新插入同一 key，确认无旧任务删除新元素。 |

来源 [Upload.tsx](../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx) · [Table.tsx](../upstream/animal-island-ui-4.0.2/src/components/Table/Table.tsx)

## hover

**局部悬停及视觉变化** · 对应预设 `CardHover`、`Tag`、`UploadHover`、`PassThroughHover`、`Press`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 保留组件局部曲线与时长。Card 为 300ms ease，Tag/Title 与 Upload 拖放区常用 200ms ease，Upload 项目内局部 150ms。 |
| 打断与结算 | 移出目标或输入模式变化时立即改变目标，按压可接管。 |
| 减少动画 | 直接显示当前视觉状态。 |
| 演示与验收 | 鼠标移入/移出以及触摸点击对照，避免把装饰 hover 解释为业务动作。 |

来源 [card.module.less](../upstream/animal-island-ui-4.0.2/src/components/Card/card.module.less) · [tag.module.less](../upstream/animal-island-ui-4.0.2/src/components/Tag/tag.module.less) · [title.module.less](../upstream/animal-island-ui-4.0.2/src/components/Title/title.module.less) · [upload.module.less](../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less)

## chart

**图层入场和高亮** · 对应预设 `ChartReveal`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | animated 控制图表本地 250ms 淡入；数据命中更新由指针合帧。 |
| 打断与结算 | 新绘制/数据更新取消旧动画或高亮目标，避免残留提示。 |
| 减少动画 | 图层和图例即时变化，保留输入响应。 |
| 演示与验收 | 测试窄画布、重新加载数据、指针高速移动及图例切换。 |

来源 [chart.module.less](../upstream/animal-island-ui-4.0.2/src/components/Chart/chart.module.less) · [Chart.tsx](../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.tsx)

## loading

**加载覆盖层** · 对应预设 `LoadingEnter`、`LoadingExit`、`LoadingReveal`、`SnowFall`、`SailboatBob`、`SailboatWave`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 显示延迟独立，淡入 200ms，默认淡出或圆形展开 600ms。雪幕以 6–12s 及负偏移分散，船和波纹为独立循环。 |
| 打断与结算 | inactive 中重入需取消隐藏任务。循环随宿主停止。 |
| 减少动画 | 保留可见静态雪/船或占位，遮罩直接完成退场。 |
| 演示与验收 | 模拟初始 active、延迟前取消、退场中重开、暂停动画。 |

来源 [Loading.tsx](../upstream/animal-island-ui-4.0.2/src/components/Loading/Loading.tsx) · [loading.module.less](../upstream/animal-island-ui-4.0.2/src/components/Loading/loading.module.less) · [sailboat.module.less](../upstream/animal-island-ui-4.0.2/src/components/Loading/sailboat.module.less)

## scroll

**滚动到顶部** · 对应预设 `ScrollToTop`、`Expand`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 偏移达阈值后显示火箭，本地 300ms 视觉过渡。滚动为 300ms 局部二次缓动，可由 duration 覆盖。 |
| 打断与结算 | 用户手势接管滚动，重复触发从当前滚动点重新定位。 |
| 减少动画 | 直接回到顶部，位置通知与焦点交互照常。 |
| 演示与验收 | 快速连点、滚动中拖拽与动态更换目标。 |

来源 [BackTop.tsx](../upstream/animal-island-ui-4.0.2/src/components/BackTop/BackTop.tsx) · [back-top.module.less](../upstream/animal-island-ui-4.0.2/src/components/BackTop/back-top.module.less)

## count

**计数与数字滚动** · 对应预设 `CountValue`、`DigitRoll`、`CountPop`、`CountRing`、`CountSparkle`、`CountBadge`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | CountUp 默认 2s easeOutCubic 及局部庆祝。Countdown 以真实时间推进数字，滚动本地 350ms，使用主题曲线。 |
| 打断与结算 | 改变数值或目标时取消旧动画，业务回调按契约去重。 |
| 减少动画 | 数字显示当前真实值或最终计数。庆祝可只保留静态文字。 |
| 演示与验收 | 给新目标时验证旧回调取消、到达终点与冻结/恢复。 |

来源 [CountUp.tsx](../upstream/animal-island-ui-4.0.2/src/components/CountUp/CountUp.tsx) · [count-up.module.less](../upstream/animal-island-ui-4.0.2/src/components/CountUp/count-up.module.less) · [countdown.module.less](../upstream/animal-island-ui-4.0.2/src/components/Countdown/countdown.module.less)

## shake

**倒计时提醒抖动** · 对应预设 `CountdownShake`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 普通/紧急周期 1000/650ms，分别 ±1.5/2.5dp 和 ±0.6/0.9 度。沿用上游 6/12/18/24/30 百分比节点。 |
| 打断与结算 | 阈值变化更换周期，完成/离屏取消循环并回到中位。 |
| 减少动画 | 保留提醒色和文本，省略抖动。 |
| 演示与验收 | 从普通阈值进入紧急阶段，离屏与结束无残余偏移。 |

来源 [motion.ts](../upstream/animal-island-ui-4.0.2/src/components/Countdown/motion.ts) · [countdown.module.less](../upstream/animal-island-ui-4.0.2/src/components/Countdown/countdown.module.less)

## badge

**徽章缩放入场** · 对应预设 `Badge`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 挂载时播放 250ms 入场，可单独检查数字、溢出与圆点。 |
| 打断与结算 | 取消当前出现时允许回退，无旧实例更新。 |
| 减少动画 | 立即呈现徽章。 |
| 演示与验收 | 在点、数字 0、99、100 和隐藏之间切换。 |

来源 [badge.module.less](../upstream/animal-island-ui-4.0.2/src/components/Badge/badge.module.less)

## wave

**共享波层** · 对应预设 `WaveFront`、`WaveBack`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 同一 128dp 周期的两层波浪反向移动，6/9s，进度组件根据当前目标和 animated 选择播放。 |
| 打断与结算 | 不可见或宿主暂停即停循环，组件负责观察是否在绘制区。 |
| 减少动画 | 保留两层静波形。 |
| 演示与验收 | 在 Divider、Progress、Upload 中分别验证相位和静态终态。 |

来源 [Wave.tsx](../upstream/animal-island-ui-4.0.2/src/internal/Wave.tsx) · [wave.module.less](../upstream/animal-island-ui-4.0.2/src/internal/wave.module.less)

## shimmer

**骨架流光** · 对应预设 `Shimmer`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | active 时沿遮罩移动，周期 1600ms ease-in-out。 |
| 打断与结算 | loading 结束取消循环并显示内容；重新进入从静态起点切换。 |
| 减少动画 | 保留可辨识的无流光占位。 |
| 演示与验收 | 切换 loading、active、rows 和各子组件形状。 |

来源 [skeleton.module.less](../upstream/animal-island-ui-4.0.2/src/components/Skeleton/skeleton.module.less) · [Skeleton.tsx](../upstream/animal-island-ui-4.0.2/src/components/Skeleton/Skeleton.tsx)

## typing

**逐字呈现** · 对应预设 `Instant`、`islandAction`、`IslandTimings.TypewriterStepMs`、`IslandTimings.ModalTypewriterStepMs`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Typewriter 默认 90ms/步，Modal 默认传入 80ms/步。速率属于组件级文本呈现预设。 |
| 打断与结算 | trigger 或文本变动取消旧播放，回调与当前轮次绑定。 |
| 减少动画 | 展示完整文本，完成事件按当前轮次交付。 |
| 演示与验收 | 回放富文本、Emoji 和混排，验证完成回调恰好一次。 |

来源 [Typewriter.tsx](../upstream/animal-island-ui-4.0.2/src/components/Typewriter/Typewriter.tsx) · [Modal.tsx](../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx)

## spin

**加载旋转** · 对应预设 `ButtonSpin`、`SwitchSpin`、`UploadSpin`、`TableSpin`、`TableDash`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Button 2500ms、Switch 600ms、Upload 800ms、Table 旋转 1000ms 及描边 1500ms。 |
| 打断与结算 | loading 失效、宿主不可见时停止，重复进入无旧动画。 |
| 减少动画 | 保留静态图标及 busy 语义。 |
| 演示与验收 | 切换入场、离屏、返回和系统缩放为 0。 |

来源 [button.module.less](../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less) · [switch.module.less](../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less) · [upload.module.less](../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less) · [table.module.less](../upstream/animal-island-ui-4.0.2/src/components/Table/table.module.less)

## calendar

**日期强调** · 对应预设 `Calendar`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 日期、导航、事件的局部过渡多数为 150ms，拖拽范围直接跟随。 |
| 打断与结算 | 新起点或取消时清理预览，选中日期保持有效。 |
| 减少动画 | 即时显示高亮和范围。 |
| 演示与验收 | 在跨月、当前月和拖拽起止间验证。 |

来源 [calendar.module.less](../upstream/animal-island-ui-4.0.2/src/components/Calendar/calendar.module.less)

## clock

**时钟淡入及分隔符** · 对应预设 `ClockEnter`、`ClockBlink`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 入场使用 slow，默认 350ms。分隔符按 1s 步进，实时时钟独立。 |
| 打断与结算 | 离屏停装饰、值由真实时钟重新计算。 |
| 减少动画 | 维持静态分隔，时间照常更新。 |
| 演示与验收 | 切换变体和格式并核对静态分隔、时钟增量。 |

来源 [time.module.less](../upstream/animal-island-ui-4.0.2/src/components/Time/time.module.less) · [Time.tsx](../upstream/animal-island-ui-4.0.2/src/components/Time/Time.tsx)

## game-cursor

**菜单游戏光标装饰** · 对应预设 `Cursor`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | Select 的光标 500ms ease-out，Pagination 的 cursor-slide-in 按 CSS 本地关键帧。 |
| 打断与结算 | 选中目标变化时只保留当前项的装饰。 |
| 减少动画 | 直接显示选择装饰。 |
| 演示与验收 | 用键盘和鼠标连续选多项，检查定位及裁剪。 |

来源 [select.module.less](../upstream/animal-island-ui-4.0.2/src/components/Select/select.module.less) · [pagination.module.less](../upstream/animal-island-ui-4.0.2/src/components/Pagination/pagination.module.less)

## feedback

**复制和校验状态** · 对应预设 `Instant`、`islandAction`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 状态变化及告知记入契约。CodeBlock 的两秒文本反馈是提示停留，Form 的异步校验是业务时序。 |
| 打断与结算 | 取消旧提示计时或校验结果，保留最后输入对应状态。 |
| 减少动画 | 继续传达结果及错误，停留时长由业务策略决定。 |
| 演示与验收 | 快速重复复制和改动异步校验字段。 |

来源 [CodeBlock.tsx](../upstream/animal-island-ui-4.0.2/src/components/CodeBlock/CodeBlock.tsx) · [FormItem.tsx](../upstream/animal-island-ui-4.0.2/src/components/Form/FormItem.tsx)

## scrollbar

**滚动条滑块反馈** · 对应预设 `Scrollbar`

| 项目 | 契约 |
| --- | --- |
| 触发与效果 | 滑块颜色过渡 200ms，实际滚动由 Android 滚动状态驱动。 |
| 打断与结算 | 移出时由当前值回退，拖拽归滚动源。 |
| 减少动画 | 滑块颜色即时切换。 |
| 演示与验收 | 验证隐藏滑块与可滚动、水平/垂直输入。 |

来源 [scrollbar.module.less](../upstream/animal-island-ui-4.0.2/src/components/Scrollbar/scrollbar.module.less)
