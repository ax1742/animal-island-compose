# Animal Island UI 4.0.2 复刻验收标准

参照版本为 [React 4.0.2 只读快照](../upstream/animal-island-ui-4.0.2/)，提交 `072f7710d8c38a6c998f18b1c53201c4ef624853`。组件、公开入口和实现路径见 [组件清单](component-inventory.md) 与 [映射表](../upstream-map.json)。每轮用一个中英双语 Gallery APK 集中复核。视觉和设备体验需单独确认。

## 判定条件

| 维度 | 通过条件 | 证据 |
| --- | --- | --- |
| 公开契约 | 公开入口、默认参数、变体和尺寸齐全。受控与非受控路径、事件参数与顺序、副作用和取消行为对应上游。DOM 专用接口注明 Android 对应语义。 | 上游源码路径、契约卡、Compose API 和行为测试 |
| 静态画面 | 对照相同主题、内容、有效宽度和默认字体缩放下的同状态。核查尺寸、对齐、换行、颜色、透明度、圆角、边框、阴影和字形。对窄屏、深色和字体放大单独留证。 | React 与 Compose 截图或录屏、差异记录 |
| 状态与输入 | 按 [状态矩阵](state-matrix.md) 验证组件实际支持的状态，覆盖触摸、键盘焦点、返回键、滚动与遮挡、拖放及鼠标悬停。校验 TalkBack 标签、控件状态与动作。 | 测试结果、设备或模拟器记录 |
| 动效 | 从 [动效语义](motion-semantics.md) 核对触发、方向、时长、曲线、叠层顺序、快速反向、取消和系统缩放为 0 时的终态。跨组件动效参数由 `tokens` 和 `motion` 提供。 | 同一状态脚本下的录屏或帧时间、状态与事件断言 |
| 异常、生命周期与回归 | 验证空数据、失败重试、移除、旋转或重建等适用场景。每次运行画廊构建和相关自动回归，校验 APK 签名和启动。 | Gradle 日志、测试结果和设备记录 |

组件只有在适用项目已验证、差异符合契约且证据齐全时才记为复刻通过。缺证的项目保持待验证。对 Android 系统文件选择器、原生焦点、字体度量等适配，记录触发场景、实际表现及原因。保持原生无障碍和平台输入行为。

## 当前复核范围

| 范围 | React 依据 | Compose 变更 | 需继续取证 |
| --- | --- | --- | --- |
| Button 按钮 | [按钮样式](../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less) | Gallery 和辅助控件共用按压轮廓，Button 本体沿用自己的阴影和交互状态。API 30 已核对默认、主按钮、深色、关闭动效。 | 多个屏幕密度下的按压画面及快速连续点击。 |
| DatePicker、TimePicker | [时间控件](../upstream/animal-island-ui-4.0.2/src/components/TimePicker/TimePicker.tsx) · [上游样式](../upstream/animal-island-ui-4.0.2/src/components/TimePicker/time-picker.module.less) | 日期选择加入确认、撤销草稿、年月切换、反向区间和六周网格。两个选择器共用触发面和面板色板。时间展示格式和提交值分离，补齐时分秒标题、暂存预览与此刻。 | 月/年导航与范围预览、键盘、系统辅助功能、大字体、横屏、时间格式的全部扩展语法。 |
| Upload 上传 | [运行逻辑](../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx) · [样式](../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less) | 批次接纳、预检拒绝与转换、默认模拟进度、取消、自定义回调和 multipart。文本、卡片、拖放三种样式消费 Upload 令牌。Gallery 可切换本地 HTTP、422 和请求方法。 | 同尺寸深浅主题截图。外部拖放和文件夹选择在不同 Android 版本验证。 |
| Modal、Drawer、Image 预览 | [Modal](../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx) · [Drawer](../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx) · [Image](../upstream/animal-island-ui-4.0.2/src/components/Image) | 等待原生窗口取得焦点后设置初始焦点，弹层退出完成后再还给触发点。嵌套 Modal 可从 Gallery 直接演示。 | 混合弹层顺序、外接键盘、TalkBack 与系统关闭动画组合。 |
| Chart、文字和表面样式 | [上游组件](../upstream/animal-island-ui-4.0.2/src/components) · [上游样式](../upstream/animal-island-ui-4.0.2/src/styles) | 已校准笛卡尔图形的刻度、边距、线宽、柱宽、标签基线及词云螺旋排布和窄屏卡片。 | 分图形继续核对圆形图、雷达、漏斗、地图、特殊提示状态以及不同字体缩放。 |

## 尚未达到验收标准的项目

| 状态 | 范围 | 剩余工作 |
| --- | --- | --- |
| 视觉实现有差异 | Chart 的细节、跨组件的文字与表面样式 | 继续核对非笛卡尔图形、特殊提示状态，逐步校准各组件字体度量、阴影、间距与响应式换行。 |
| Android 适配有差异 | Modal、Drawer、Image、Tooltip、Upload | Modal 的逐字动画使用富文本输入，通用内容插槽即时渲染。Drawer 通过背景插槽承接景深。悬停与文件选择采用原生输入与系统交互。 |
| 设备证据待补 | 混合弹层、Upload、Calendar、主题和动效 | 验证嵌套退场和焦点回归、系统文件选择后的上传、外部拖放与滚动竞争，以及深色、大字体、键盘、TalkBack 和关闭动画组合。 |

43 个组件族和 49 个公开入口均已纳入画廊。Table 固定列字段沿用 4.0.2 的声明，渲染行为以该版本源码为准。

画廊构建与行为回归结果见 [回归记录](../verification/gallery-regression.md)。

还原证据随每次 APK 构建记录归档。Compose 测试与上游测试的数字各自对应本端测试集。运行 React 测试可以锁定参考行为，Compose 的通过条件仍按上表核验。
