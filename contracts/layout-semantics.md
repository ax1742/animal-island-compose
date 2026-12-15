# 布局语义

Android 版用 dp 对照视觉尺寸、sp 对照字形和行高。CSS 百分比、rem、内在尺寸、容器测量与视口按各自来源处理。采用原生约束保持语义，保留视觉轮廓与 Android 点击目标的独立性。

| 组件 | 容器、尺寸和插槽布局 | 焦点或读屏 |
| --- | --- | --- |
| [Avatar](components/Avatar.md) | 圆形或方形，按 size 保形。文字过宽时缩放，Group 按 gap 和 maxCount 叠放。 | 图片使用 alt，有文字的头像保留其文本，默认图标给出头像名称。 |
| [BackTop](components/BackTop.md) | 右下角固定，点击目标可大于图标，遵循安全区。 | 返回顶部按钮，隐藏时无焦点。 |
| [Background](components/Background.md) | 容器占用调用方分配的约束，图案原点与重复尺寸从 LESS 对照，不额外缩放内容。 | 背景装饰不进入无障碍树。 |
| [Badge](components/Badge.md) | 有锚点时叠在右上，独立使用时参与普通测量。保留内容宽度、自带边框和溢出文字。 | 数字纳入可读描述，纯点徽章由调用方提供状态名称。 |
| [Button](components/Button.md) | inline-flex 居中且单行，block 填满，middle 高 45dp。与上游对照时独立记录 Android 点击面积。 | 按钮角色、标签和焦点轮廓。上游 loading 使用指针屏蔽，原生 disabled 来自独立属性。 |
| [Calendar](components/Calendar.md) | 七列网格及事件跨列覆盖，受列宽约束时省略，支持跨月单元格。 | 日期的可读名称、可选择状态、键盘导航和事件名称。 |
| [Card](components/Card.md) | 内边距与圆角按样式组合，图案在卡片裁剪范围内。 | 纯容器由子内容提供语义。若点击由调用方开启，保留对应角色及可见焦点。 |
| [Carousel](components/Carousel.md) | 活动页参与容器测量，非活动页层叠。480dp 分支调整局部间距。 | 轮播区有名称，箭头和页码可操作，非活动页不参与可访问焦点。 |
| [Chart](components/Chart.md) | 绘制采用容器几何，窄画布缩放边距、按剩宽裁刻度文字，禁止滚动条闪现。 | 数据图表名称，原生语义或等效数据导航保留，交互信息有可读文字。 |
| [Checkbox](components/Checkbox.md) | 控件与标签成组，方向决定横/列排列，描边和飞溅可超出内部勾但不阻挡布局。 | 复选框角色、勾选与不可用状态，选项分组、键盘焦点。 |
| [CodeBlock](components/CodeBlock.md) | 保留预格式空白，长行横向滚动，复制按钮与滚动区域分开。 | 代码可读，复制按钮可聚焦并声明动作和结果。 |
| [Collapse](components/Collapse.md) | 宽度由父级限制，外框圆角，展开区改变测量高度及内边距。 | 标题按钮与展开语义，答案与标题关联，收起时清理 Compose 焦点。 |
| [CountUp](components/CountUp.md) | 数字与后缀按字号排列，自定义格式化改变测量宽度。庆祝粒子为叠层。 | 静止值对外可读，装饰或逐帧值可隐藏，避免读屏刷屏。 |
| [Countdown](components/Countdown.md) | 数字条单元裁剪并滚动，分隔符独立。480dp 分支调整字形与间距，抖动仅施于数字组。 | 读屏暴露完整计时字符串，动画数字面隐藏。 |
| [Cursor](components/Cursor.md) | 包裹指定节点，指针资源热点和设备支持由 Android 预设处理。 | 保持子内容可访问性。触摸时保留正常手势。 |
| [DatePicker](components/DatePicker.md) | 相对触发区定位，日期面板 280dp。遇边缘调整方向，限制弹层大小，日期与月份视图单独测量。 | 组合控件、弹层焦点、日期单元格与禁用日期。 |
| [Divider](components/Divider.md) | 横向或对应样式的分隔线，图标打断分隔并保留 iconGap，波层受自身剪裁。 | 装饰图标不单独获得语义，语义分隔由宿主按用途提供。 |
| [Drawer](components/Drawer.md) | 四边锚定、宽高和视口上限。遮罩、面板与后方内容的缩放独立，主体可滚动。 | Dialog 语义、焦点捕获与归还，闭合时排除焦点和点击。 |
| [Footer](components/Footer.md) | 在父级约束内对齐，文字增大可自然换行。 | 保留文本阅读顺序。 |
| [Form](components/Form.md) | 支持 horizontal/vertical/inline，labelCol/wrapperCol 比例及偏移可组合。隐藏字段保留登记语义。 | 标签与输入关联，错误消息和 required 语义，按字段顺序导航。 |
| [Image](components/Image.md) | 保留固定或自然比例，stamp 齿孔及边框局部绘制。预览按安全视口约束。 | alt 命名，用于预览时提供点击及关闭语义，背景不可误获焦点。 |
| [Input](components/Input.md) | 占容器可用宽度，胶囊尺寸按 size。清空区保留独立点击区，保持上游单行输入与 IME 行为。 | 原生编辑语义、标签、清除按钮名称；优先保留原有 selection 和 IME。 |
| [Loading](components/Loading.md) | 覆盖宿主可见区域，circle 以测量尺寸算半径，支持层级覆盖。 | 读取加载状态和 tip，装饰粒子与船隐藏。 |
| [Modal](components/Modal.md) | 视口减去 32dp 宽度及 64dp 高度余量，game 使用裁剪外形，内容可滚动。 | Dialog 语义、焦点圈定与归还，键盘关闭与名称描述。 |
| [NoData](components/NoData.md) | 按 size 排列并允许窄屏文本换行，额外动作随内容测量。 | 读出标题和描述，装饰标记为不可访问。 |
| [Notification](components/Notification.md) | 按 position 堆叠，屏幕上下边缘安全区，关闭图标单独命中。 | 按类型提供 alert/status 和可读名称，通知不劫持焦点。 |
| [Pagination](components/Pagination.md) | 窄屏处理按钮与附属区换行。虚拟省略号与页号不同语义，弹层按锚点定位。 | 导航、当前页、禁用边界、页容量选项及跳页输入的可读标签。 |
| [Progress](components/Progress.md) | 显示高度 14/24/32dp，百分比可省略，填充严格裁在轨道。 | progressBarRangeInfo 暴露范围和值，装饰图案不可访问。 |
| [Radio](components/Radio.md) | 横/列排列，标签和圆形控件同击中区域。 | 单选按钮及可选组语义，区分选中与键盘焦点。 |
| [Rate](components/Rate.md) | 按钮横排，点击面积可超出原始星形，连续星星的视图宽度随 count。 | 评分及每一档的可读标签，readonly 保留值。 |
| [Scrollbar](components/Scrollbar.md) | 允许指定宽高和 max。thumbSize=0 保留滚动并隐藏，负值夹到零，非有限回退。 | 保留底层滚动语义，隐藏的滚动条不影响内容可达性。 |
| [Select](components/Select.md) | default 上/下居中与边缘修正，game 支持侧向定位，浮层在安全区测量。 | 组合框/listbox 语义、可读选项、活动项聚焦和关闭焦点恢复。 |
| [Skeleton](components/Skeleton.md) | 按 rowWidths、行数、width/height、形状占位，排除 shimmer 绘制对测量的影响。 | 占位本身是装饰，真正内容加载后恢复访问。 |
| [Switch](components/Switch.md) | default 52×28dp，small 38×20dp，滑块保留两种尺寸和布局方向。 | switch 角色、checked、busy 与 disabled 各有语义，焦点不被装饰捕获。 |
| [Table](components/Table.md) | 列宽、横纵滚动、表头行为和分页各自约束，窄屏支持横向访问。 | 表格/行/列标题语义与键盘可达的实际单元格互动。 |
| [Tabs](components/Tabs.md) | 页签区域与面板测量分开，内容淡入按 activeKey 排序。 | tablist、tab 和 tabpanel 关联，活动标签与键盘焦点的关系可验证。 |
| [Tag](components/Tag.md) | 圆角内联，保持标签内容和 close 命中范围，字体撑高时不截断。 | 有 onClick 时赋予按钮语义，关闭独立命名，禁用控制可达性。 |
| [Time](components/Time.md) | 时钟固定布局分组，locale 或字号改变可见宽度。 | role timer 等效语义，低频可读内容保留，分隔装饰隐藏。 |
| [TimePicker](components/TimePicker.md) | 对齐触发器，限制面板可见高度，时间列各自滚动并保持选中项可达。 | 触发控件标签、候选列和当前项，关闭后返回焦点。 |
| [Title](components/Title.md) | 文本尺寸驱动主体布局，折角与背片在装饰层，保留正确边距。 | 装饰不可访问，作为标题使用时添加 heading 语义。 |
| [Tooltip](components/Tooltip.md) | 以锚点定位，宽度内容自适应且默认上限 240dp，容纳 CJK 文案。 | 工具提示文本可读取且绑定锚点。使用焦点或触摸操作替代仅 hover 的路径。 |
| [Typewriter](components/Typewriter.md) | 按文本和富内容自然布局，避免动画引发焦点移位。 | 向读屏提供稳定的完整文字，减少动画时直接显示全部。 |
| [Upload](components/Upload.md) | 文字列表或自适应卡片网格，拖放作为非触摸输入分支。进度填充与波浪裁剪。 | 上传、预览、删除及状态命名，键盘可达，反馈可读。 |
