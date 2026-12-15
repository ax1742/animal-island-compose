# Animal Island UI 4.0.2 上游抽象架构

基线为官方 `v4.0.2` 标签，提交 `072f7710d8c38a6c998f18b1c53201c4ef624853`。本报告以 [只读源码快照](../upstream/animal-island-ui-4.0.2/) 为准，交叉检查了 ADR、库构建配置、公开导出、组件状态逻辑、实际样式和关键帧。[GitHub 固定提交](https://github.com/guokaigdg/animal-island-ui/tree/072f7710d8c38a6c998f18b1c53201c4ef624853)

**上游统一了三档动效时长、一条默认曲线，并复用了内部 Wave 动效。** Button、Input 和 Switch 等从 CSS 自定义属性读取通用时长及曲线，Tabs 和 Checkbox 等也直接使用编译期 Less 变量。弹层挂载、数字滚动、加载场景和多数关键帧由各组件控制。Compose 的 `motion/` 因此需要将两类来源一起收敛成可测试的预设，并保留它们不同的适用范围。

## 1. 依赖关系

箭头表示值、样式或行为流向其消费者。

```mermaid
flowchart TD
    Less["Less 编译期令牌"] --> Theme["默认主题 CSS 自定义属性"]
    Less --> Local["组件样式模块与局部预设"]
    Theme --> Local
    Theme --> Wave["内部 Wave 绘制与动效"]
    Local --> Components["React 组件"]
    Wave --> Components
    Logic["组件状态、生命周期与局部动效配置"] --> Components
    Components --> Public["库导出与 Demo"]
```

- [双层令牌 ADR](../upstream/animal-island-ui-4.0.2/docs/zh-CN/adr/0002-dual-design-token-system.md) 明确了 Less 到 CSS 自定义属性的单向关系。[库构建](../upstream/animal-island-ui-4.0.2/vite.config.ts)、[测试配置](../upstream/animal-island-ui-4.0.2/vitest.config.ts) 与 [Demo 构建](../upstream/animal-island-ui-4.0.2/vite.config.demo.ts) 都向 Less 编译单元注入 `variables.less`。
- [全局样式入口](../upstream/animal-island-ui-4.0.2/src/styles/index.less) 导入字体、默认主题和 reset。Vite 提供聚合 CSS，[包导出映射](../upstream/animal-island-ui-4.0.2/package.json) 将它暴露为 `animal-island-ui/style`。React 的公共组件与配套类型以 [src/index.ts](../upstream/animal-island-ui-4.0.2/src/index.ts) 为入口。源码包含 43 个组件目录，另有 AvatarGroup、FormItem 和 Skeleton 子组件等组合导出，阶段 3 需明确任务粒度。
- [demo/App.tsx](../upstream/animal-island-ui-4.0.2/demo/App.tsx) 和 [demo/ComponentPage.tsx](../upstream/animal-island-ui-4.0.2/demo/ComponentPage.tsx) 管理站点导航和组件示例。站点样式和布局可用作截图、交互参考，库 API 以公开导出为准。

## 2. 设计令牌与主题

| 范围 | 4.0.2 实际层级 | Compose 映射方向 |
| --- | --- | --- |
| 颜色、背景、边框、遮罩 | 主色 `#19c8b9`、正文 `#794f27`、默认背景 `#f8f8f0`。Less 声明缺省值，CSS 主题将 48 个属性放在 `:root`。焦点黄与浅阴影颜色是 Less 层值，`--animal-text-color-muted` 当前也映射至正文色。 | 默认值与运行时可覆盖的语义令牌分别记录。组件调用即便使用同一个颜色字面量，也要依据原始消费路径判断是否应随主题覆盖。 |
| 字体及字号 | Nunito、Noto Sans SC 及通用回退。拉丁和简体中文字体子集由 `unicode-range` 匹配。公共字号 12/14/16px，基础行高系数 1.5715。组件还会指定局部字重、行高和字距。 | 字号用 `sp`，行高由字号与比例换算。保留字体回退顺序与字重，再以拉丁、简中混排和系统字体放大做对照。 |
| 间距、圆角及控件高度 | 间距 4/8/12/16/24px，圆角 16/18/24px，边框 2px，公共高度 32/40/48px。Button 中号视觉高度固定为 45px，圆角及内边距也有自身规则。 | 初始以 CSS px 对照 dp。视觉轮廓和 Android 点击目标分别表达，组件覆盖独立于公共档位。 |
| 阴影与渐变 | 全局只有三档通用阴影。Button 的硬边下沉阴影、Input 的聚焦投影以及场景/图表渐变在局部样式或绘制中出现。 | 阴影模型保留偏移、模糊、扩散和颜色。对硬边效果保留定制绘制能力。渐变先按来源保留，跨组件语义一致时再提升为共享值。 |
| 图标与响应式 | 没有全库统一图标尺寸。Button 的加载图标为 28px，Collapse 的鱼图标为 20px。Countdown、Carousel、Chart 样式中分别声明 480px 布局分支，Chart 另按容器宽度计算绘制几何。 | 逐组件映射图标尺寸。为窗口尺寸与可测量容器宽度分别建契约，保留 Web 分支的判定来源。 |
| 层级与弹层宿主 | 没有全库层级令牌。局部 CSS 中，Tooltip 和 Select 为 100，Modal 为 1000，Drawer 面板为 1001，Notification 为 2000。实际遮挡还受 portal、宿主与 CSS 层叠上下文影响。 | 由契约定义遮罩、模态、锚定弹层、通知的逻辑顺序和关闭归属。Compose 的兄弟节点绘制顺序与独立窗口顺序分别验证。 |
| 暗色主题 | 库源码只提供 `themes/default.less`。在库样式和公开导出未发现暗色令牌表、自动暗色媒体查询或 ThemeProvider。应用可通过 CSS 作用域覆盖公开变量。 | 默认以官方主题验收。若加入系统深色适配，单独标注为 Compose 扩展并提供独立的主题与对比度验收。 |

令牌依据见 [variables.less](../upstream/animal-island-ui-4.0.2/src/styles/variables.less)、[themes/default.less](../upstream/animal-island-ui-4.0.2/src/styles/themes/default.less)、[fonts.less](../upstream/animal-island-ui-4.0.2/src/styles/fonts.less) 和 [CSS 属性文档](../upstream/animal-island-ui-4.0.2/docs/zh-CN/design-system/css-variables.md)。字体二进制当前为 WOFF2。移植时需评估 Android 可加载的等效字体文件及各字体、图标资产的许可与署名。

## 3. 样式预设、variant 和 size

4.0.2 的样式预设主要是组件自己的 CSS Module 类、局部 CSS 属性、选择器和分支。源码中没有全局 variant 解析器、通用 size 枚举或集中预设注册表。公共令牌提供共享值，各组件决定它们的组合和优先级。

| 组件 | 上游组合方式 | 需要固化的契约 |
| --- | --- | --- |
| Button | `type` 有 default、primary、dashed、text、link。`size` 有 small、middle、large。danger、ghost、block、loading 继续叠加样式。 | variant × size × 状态的组合优先级。primary 具有独立阴影，loading 用图标替换和 CSS 禁指针，disabled 则通过原生属性传递。需分别记录触摸、键盘和无障碍行为。 |
| Input | size 映射公共高度，局部 class 处理错误、警告与清空按钮。容器用 `:focus-within`。 | 记录前后槽、复合焦点、清空行为及状态覆盖顺序。 |
| Switch | size 是 small/default。checked、disabled、loading 决定滑块和点击逻辑。`checked` 与 `defaultChecked` 走不同状态路径。 | 受控与非受控、加载期间切换限制、键盘和 `role="switch"`。 |
| Select、Tooltip | Select 为 default/game，Tooltip 为 default/island。 | 两者各自记录定位、触发方式、定位后的尺寸约束和可访问性。Select 的 game 选中装饰与滚动规则需独立记录。 |
| Card、Modal | Card 用 `type` 和 `color` 组合局部类。Modal 的 variant 切换裁剪风格，打字机由独立的 `typewriter` 属性控制，并在每次打开时重播。 | 样式变体与内容插槽或动画行为分开建立契约。 |

样式和状态依据见 [Button](../upstream/animal-island-ui-4.0.2/src/components/Button/)、[Input](../upstream/animal-island-ui-4.0.2/src/components/Input/)、[Switch](../upstream/animal-island-ui-4.0.2/src/components/Switch/)、[Select](../upstream/animal-island-ui-4.0.2/src/components/Select/)、[Tooltip](../upstream/animal-island-ui-4.0.2/src/components/Tooltip/)、[Card](../upstream/animal-island-ui-4.0.2/src/components/Card/) 与 [Modal](../upstream/animal-island-ui-4.0.2/src/components/Modal/)。

## 4. 动画专项分析

### 4.1 公共令牌、共享效果和组件覆盖

全局动效令牌为 fast **150ms**、base **250ms**、slow **350ms**、默认 **cubic-bezier(0.4, 0, 0.2, 1)**。同一曲线也出现在多处局部字面量中，数值等同不能推出它们会响应主题覆盖。它们有对应的 runtime CSS 属性。上游没有统一的弹簧参数、关键帧目录、退出生命周期、打断调度或减少动画服务。以下局部效果可以映射为 Compose 预设，命名和复用范围在阶段 2 按契约确定。

| 来源与层级 | 上游如何消费 | 建议的 Compose 行为 |
| --- | --- | --- |
| 公共交互过渡 [Button](../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less)、[Input](../upstream/animal-island-ui-4.0.2/src/components/Input/input.module.less)、[Switch](../upstream/animal-island-ui-4.0.2/src/components/Switch/switch.module.less) | CSS 变量控制基本过渡。Button primary 悬停上移 1px，按下下移 2px，阴影同步变化。Button 加载旋转 2.5s，Switch 的 spinner 为 0.6s，二者为局部参数。 | 同一逻辑状态驱动位移、颜色和阴影，以当前插值状态反向。短按、移出取消、快速点击分别验收。加载循环使用对应组件预设。 |
| 编译期消费与选中关键帧 [Tabs](../upstream/animal-island-ui-4.0.2/src/components/Tabs/tabs.module.less)、[Checkbox](../upstream/animal-island-ui-4.0.2/src/components/Checkbox/checkbox.module.less)、[Radio](../upstream/animal-island-ui-4.0.2/src/components/Radio/radio.module.less) | 一般属性使用 Less 时长或曲线。Checkbox/Radio 的描边有 300ms 过渡、200ms 延迟和 600ms 飞溅。Tabs 的叶片摆动和内容淡入有本地关键帧。 | 基础过渡共享抽象。装饰关键帧记录触发边沿、延迟、循环与停止规则，区分一次性反馈与持续装饰。 |
| 高度展开 [Collapse](../upstream/animal-island-ui-4.0.2/src/components/Collapse/collapse.module.less) | `0fr ↔ 1fr` 的 grid 行在 300ms 内变化。指示器旋转、颜色和内边距用 250ms 公共档位。 | 高度、裁剪和装饰属性分别插值并共享目标。快速反向时延续当前画面，收起态管理可访问内容。 |
| 模态与景深 [Modal](../upstream/animal-island-ui-4.0.2/src/components/Modal/)、[Drawer](../upstream/animal-island-ui-4.0.2/src/components/Drawer/) | Modal 使用 250ms 遮罩淡入和 300ms 内容缩放，关闭立即卸载。Drawer 保留 DOM，以 360ms 的双向 transition 驱动遮罩与面板。可将后方页面缩到 0.94 并裁出 14px 圆角。 | 独立记录 Modal 和 Drawer 的挂载语义。Drawer 的背景、面板与遮罩同步反向，释放焦点与结束绘制分开管理。 |
| 锚定弹层与消息 [Select](../upstream/animal-island-ui-4.0.2/src/components/Select/)、[DatePicker](../upstream/animal-island-ui-4.0.2/src/components/DatePicker/)、[TimePicker](../upstream/animal-island-ui-4.0.2/src/components/TimePicker/)、[Notification](../upstream/animal-island-ui-4.0.2/src/components/Notification/) | Select 在定位后挂载并播放 200ms 入场。CSS 声明了退出关键帧，但 JSX 未挂接 closing 类，关闭时直接卸载。两个 Picker 各有 `CLOSE_ANIMATION_MS = 200` 和关闭计时清理。Notification 按位置选择 250ms 进出关键帧，展示时长与卸载计时独立。 | 每个弹层明确进入、交互关闭、退出与释放阶段。尽可能由同一个动效生命周期标识完成，重开时取消已过期的退出任务。 |
| 共享波浪 [Wave](../upstream/animal-island-ui-4.0.2/src/internal/Wave.tsx)、[wave.module.less](../upstream/animal-island-ui-4.0.2/src/internal/wave.module.less) | Divider、Progress、Upload 共用 SVG 遮罩的双层波浪与 ocean-drift，周期为 6s/9s，视口外或页面隐藏时暂停。调用方分别决定 `animated`，后两者以进度及配置控制是否运动。 | 将波形、着色和循环相位集中复用，调用组件保留启动条件和静态状态。 |
| 加载场景 [Loading](../upstream/animal-island-ui-4.0.2/src/components/Loading/)、[Skeleton](../upstream/animal-island-ui-4.0.2/src/components/Skeleton/) | Loading 用定时器控制显示和退场，再叠加 CSS 淡入、圆形遮罩和场景循环。Skeleton 独立使用 1.6s shimmer。 | 显示延迟、退场时序与常驻状态拆开。暂停循环时保持场景可读，重入时取消旧隐藏任务。 |
| 数值与内容 [Countdown](../upstream/animal-island-ui-4.0.2/src/components/Countdown/)、[CountUp](../upstream/animal-island-ui-4.0.2/src/components/CountUp/)、[Typewriter](../upstream/animal-island-ui-4.0.2/src/components/Typewriter/) | Countdown 的局部 `resolveShake` 归一化阈值、周期、幅度和可覆盖的曲线，普通/紧急周期为 1000/650ms。CountUp 用 rAF 和自己的 easing 注册表推进数值，可叠加庆祝动画。Typewriter 用独立间隔。 | 展示时钟、提醒阈值、数值动画和装饰效果分别记录。降低运动时保留值与关键信息，回调次数依契约验收。 |
| 滚动、换页与绘制 [BackTop](../upstream/animal-island-ui-4.0.2/src/components/BackTop/)、[Carousel](../upstream/animal-island-ui-4.0.2/src/components/Carousel/)、[Chart](../upstream/animal-island-ui-4.0.2/src/components/Chart/) | BackTop 内置 rAF 缓动滚动。Carousel 区分切换与自动轮播计时。Chart 具有本地入场关键帧和指针 rAF 合帧。动画状态由各组件管理。 | 滚动、切页和绘制分别建语义卡。主动手势、输入更新和取消各自有明确的状态归属。 |

### 4.2 减少动画、打断与事件时序

- `prefers-reduced-motion` 在部分 LESS 模块出现。Drawer 也通过 JS 跳过背景景深，Wave 提供静态层，Loading 的雪景用暂停保留可见画面。Button 转圈、Skeleton shimmer 与部分 JS 定时动画没有统一的同等入口。Modal 的减少动画媒体查询只关闭面板动画，遮罩仍有独立淡入。Compose 基础过渡应遵循系统动画缩放。自定义绘制循环及延时要显式定义暂停、跳到终态或静态替代，避免重复乘上系统缩放系数。
- 按压与焦点要区分输入方式。保留鼠标悬停、键盘焦点可见性和触摸按压各自的触发语义。组件完成事件、自动关闭和时钟更新应由其业务契约定义，装饰动画可以因设置改变呈现速度。
- 退出与快速重开应检查旧计时器、焦点恢复和点击拦截是否仍属于当前会话。Drawer 用反向 transition 与帧清理处理重开，Picker 用 timer 清理，Modal 的上游路径直接卸载。这三类有不同的验收基线。

## 5. 布局与交互边界

| 领域 | 上游证据 | 阶段 2 需明确 |
| --- | --- | --- |
| 布局、插槽和尺寸 | Button 是 inline-flex。Collapse 用 grid 行与 overflow。Table 组合 Pagination。Chart 用容器测量和窄尺寸处理。各 JSX 结构自行组合 children、图标、标题和页脚。 | 内在尺寸与父约束、跨行策略、滚动方向、裁剪范围、粘性行为，以及字体放大后的槽位测量。 |
| 弹层和焦点 | Modal、Drawer、Image 使用 portal。Modal 与 Drawer 均自行管理焦点进入、归还及 Escape。Drawer 关闭态通过 inert 和 aria-hidden 隔离。内部 scrollLock 由 Modal、Drawer、Image、Upload 引用。 | Dialog 或 Popup 的宿主、返回键、外部点击、焦点捕获与恢复，多个弹层同时打开时的滚动及交互所有权。 |
| 业务状态 | Switch 支持受控/非受控、Collapse 以 defaultExpanded 初始化内部状态、Modal/Drawer 依赖 open、Form 有独立的表单实例和校验层。 | 逐组件区分值、瞬时交互、外部事件和领域状态。为 default/hover/pressed/focus/disabled/loading/error/selected 写适用性与状态优先顺序。 |
| Web 专属语义 | Cursor 自定义网页光标，Button 暴露 HTML submit/reset，多个组件允许 CSS class/style。 | 指针设备路径、表单事件如何接入 Compose、样式覆盖可达范围，都由契约记录 Android 的对应行为及差异。 |

依赖抽查还确认了 `Modal → Button/Cursor/Typewriter`、`Drawer → Cursor`、`Upload → Progress/Wave`、`Table → Pagination`、`Chart → NoData/Button`。可复用布局与时序要结合这些真实调用点再决定抽象边界。来源见 [scrollLock](../upstream/animal-island-ui-4.0.2/src/internal/scrollLock.ts)、[Form](../upstream/animal-island-ui-4.0.2/src/components/Form/)、[Table](../upstream/animal-island-ui-4.0.2/src/components/Table/)、[Upload](../upstream/animal-island-ui-4.0.2/src/components/Upload/) 和 [Chart](../upstream/animal-island-ui-4.0.2/src/components/Chart/)。

## 6. Compose 分层与同步边界

| 目标 | 职责与同步规则 |
| --- | --- |
| `tokens/` 与 `tokens/animation/` | 保存全局令牌、运行时主题值、组件样式预设和必要的局部参数。动画令牌记录时长、曲线、延迟、重复、幅度，以及对应源码选择器或导出项。上游没有对应项的新增值标注 Android 扩展。 |
| `motion/` | 用动画令牌组装交互、展开、弹层、页面、循环和装饰预设，归一化打断与减少动画行为。布局、业务回调与组件槽位通过调用方传入。 |
| `contracts/` | 记录受控状态、事件、插槽、可访问性、布局和动画语义。局部动画如果不能使用共享预设，在卡片中注明「非全局动效」及源文件。 |
| `ui-kit/` 与 `app/` | 组件消费类型化令牌和预设，示例通过正常组件入口触发。冻结后，公共值或动效预设可以按映射更新，再按影响面重验。只有契约变化时才重开受影响的组件任务。 |
| `upstream-map.json` 与 `tools/` | 映射表区分设计令牌、样式预设、动画令牌、动效预设和组件。后续每条记录给出版本、源码路径或符号以及 Compose 目标。先通过只读快照校验，再比较新旧版本并判定受影响路径。 |

阶段 1 验收依据是固定快照可重查，双层令牌、主题边界、样式选择机制、全局与组件动效均有源码引用。本报告中的 Android 行为是阶段 2 的设计输入，组件规格卡、实现和视觉验收分别在后续阶段交付。
