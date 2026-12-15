# 阶段 2 · 抽象效果层

本阶段以 4.0.2 的 43 个公开组件族为规格单位。AvatarGroup、FormItem、SkeletonButton、SkeletonInput、SkeletonAvatar 等入口与所属组件一起记录。后续阶段 3 根据相互依赖与独立验收粒度拆分移植任务。

| 产出 | 可核查内容 |
| --- | --- |
| [设计令牌](../tokens/README.md) | 48 项公开 CSS 令牌（含四个动画令牌）、编译期私有别名、阶段 2 Kotlin 样式预设、原始字体资产及暗色扩展。 |
| [动画令牌](../tokens/animation/README.md) 与 [预设](../motion/README.md) | 时长、曲线、周期、延迟、幅度、减少动画策略。业务定时与视觉时序独立。 |
| [状态矩阵](state-matrix.md) | 每个组件八类状态的外观与行为，非适用状态显式标记。 |
| [布局语义](layout-semantics.md) | 容器、对齐、换行、滚动、弹层和无障碍。遮罩与面板、锚定弹层和通知宿主按组件卡落实。 |
| [动效语义卡](motion-semantics.md) | 33 张卡，覆盖触发、打断、减少动画与后续 APK 验收路径。即时反馈也有明确契约。 |
| [公开 API 索引](upstream-api.json) | 根入口的导出、导出类型、属性接口和能从公开入口提取的解构默认值。继承的 HTML 属性通过上游声明链接追溯。 |
| [样式与动效证据](upstream-effects.json) | 按源码文件和行号列出 CSS/Less 声明、关键帧、媒体查询和 JS 时序入口。此索引保留源表达式，最终行为以原选择器、优先级和组件状态为准。 |
| [同步映射](../upstream-map.json) | 公开令牌、局部样式预设、动效令牌、语义卡与全部组件的契约路径。 |

## 移植约束

- 全局令牌、组件局部值、Android 扩展分层记录。上游没有全局深色主题、全局弹簧或全局列表过渡。当前提供独立的 Android 深色方案与可选预设。
- 旧版 Android 的字体回退与 Web 的逐字 unicode-range 可能有差异。中英混排、字体放大、字距、字重、描边和阴影将在样板组件 APK 对照。
- 当前样式代码覆盖共享值和已核对的局部预设。其余外观已保留源码和效果声明索引，后续在组件任务中验证并补到样式层。参数与时序可编译，组件动效仍须接入对应 UI 后在 APK 上验证。
- 粘性定位由具体用例驱动。当前公开组件样式未声明统一 sticky 行为。滚动容器与遮罩焦点按各组件现有语义处理。

## 重建及验证

```sh
python3 tools/verify_phase2.py
./gradlew :motion:testDebugUnitTest :app:assembleDebug
```

上游效果索引可由 `python3 tools/extract_effects.py` 重建。刷新 API 索引需 TypeScript 5.7+，用 `node tools/extract_contract_api.cjs /path/to/typescript` 读取固定快照。正常 Gradle 构建使用已提交的 Android 字体。若要重建字体，可安装 `fonttools[woff]` 后运行 `python3 tools/prepare_fonts.py`。加 `--check` 只校验本地资产。
