# 组件状态矩阵

矩阵链接到 43 张规格卡。状态有可同时成立的组合。禁用与加载是否拦截输入取决于每个组件的契约。错误和选中是独立业务状态，键盘焦点可与其并存。空白适用项以「不适用」显示。

| 组件 | default | hover | pressed | focus | disabled | loading | error | selected |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| [Avatar](components/Avatar.md) | 图片或内容及占位 | 不适用 | 不适用 | 不适用 | 不适用 | 图像待加载时保持框尺寸 | 失败后按回调决定回退图标或内容 | 不适用 |
| [BackTop](components/BackTop.md) | 阈值下隐藏，超过时显示 | 火箭放大和滤镜反馈 | 下移并缩小 | 主色轮廓 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Background](components/Background.md) | 按 type 渲染纹理 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Badge](components/Badge.md) | 隐藏、数字、溢出、点按优先级展示 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Button](components/Button.md) | 按 variant 与 size 绘制 | default/primary/dashed 抬起 1dp，按 variant 切换颜色或阴影 | primary 下移 2dp 并压低阴影，其余按本地 CSS | 可见的主色双边留白轮廓 | 压低透明度并取消阴影和激活 | 替换领先图标为转圈，仅由对应输入契约决定激活行为 | danger 是样式选择，保留独立错误态的缺省语义 | 不适用 |
| [Calendar](components/Calendar.md) | 当前月面板和今日标记 | 可选日与导航高亮 | 点击日期或拖动预览 | 日期焦点分明 | 遮蔽或禁用动作按源码判定 | 不适用 | 不适用 | 选择日期或事件范围，区别拖拽预览 |
| [Card](components/Card.md) | 色系背景与实/虚线边缘 | 仅 hoverable 时按 CSS 改变外观 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Carousel](components/Carousel.md) | 显示活动页和控制器 | 按配置暂停轮播并显示相应反馈 | 箭头和圆点触发切换 | 键盘方向键与控件焦点 | 非循环边界由控件契约约束 | 不适用 | 不适用 | 活动页、活动圆点 |
| [Chart](components/Chart.md) | 按 type 绘制数据和轴 | 命中高亮、工具提示 | 触发命中和选取 | 图例控件与数据访问途径 | 隐藏系列不参与选取 | 加载面板 | 无有效数据走 emptyText，区分渲染错误 | 选中或高亮的数据项按配置区分 |
| [Checkbox](components/Checkbox.md) | 未选框与标签 | 框线或标签色反馈 | 切换勾选 | 可见焦点边框 | 禁用色，阻止交互与飞溅 | 不适用 | 不适用 | 已选描边和飞溅，取消可打断 |
| [CodeBlock](components/CodeBlock.md) | 带复制选项的代码视图 | 复制控件视觉反馈 | 触发剪贴板写入 | 复制按钮键盘激活 | copyable 为 false 时移除复制入口 | 不适用 | 失败时保留可重试入口 | 不适用 |
| [Collapse](components/Collapse.md) | 折叠或默认展开 | 标题、链接局部反馈 | 开关目标可反向 | 标题与答案链接各自可聚焦 | 禁用降低透明度并阻止切换 | 不适用 | 不适用 | 展开区可见，符号和鱼旋转 |
| [CountUp](components/CountUp.md) | 未启动或显示末值 | 不适用 | 不适用 | 不适用 | 不适用 | 计数中的插值值 | 无效数值按源码归一化，保持可测量 | 完成后可播庆祝 |
| [Countdown](components/Countdown.md) | 回合有效时展示剩余时间 | 不适用 | 不适用 | 不适用 | 不适用 | 计时继续时仅改变当前数字 | 提醒色与加强抖动按阈值触发 | 不适用 |
| [Cursor](components/Cursor.md) | 支持指针的设备显示指定图样 | 随命中类型切换指针 | 由子节点处理 | 由子节点处理 | 不适用 | 不适用 | 不适用 | 不适用 |
| [DatePicker](components/DatePicker.md) | 占位或当前值 | 触发阴影和可选日背景 | 点选只改草稿，点确定再提交 | 跟随选择与键盘返回触发器 | 禁用触发或日期，清空不可用时隐藏 | 不适用 | error/warning 范围和焦点按状态类 | 待选优先，悬停预览不提交 |
| [Divider](components/Divider.md) | 按 type 绘制虚线、样式或波浪 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Drawer](components/Drawer.md) | 按 open 进入或保持闭合 | 关闭按钮反馈 | 点击允许区域请求关闭 | 焦点入面板，关闭归还 | 闭合时使面板焦点和点击无效 | 不适用 | 不适用 | 打开态面板可见 |
| [Footer](components/Footer.md) | 默认版权或自定义内容 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Form](components/Form.md) | 根据 layout 和初值绘制 | 由子控件响应 | 提交或重置的触发区由宿主决定 | 把错误字段定位到可见焦点 | 从表单传递禁用，保留覆盖规则 | validating 与提示由字段校验负责 | 按 validateStatus 或规则结果显示 help | 由字段控件解释值 |
| [Image](components/Image.md) | 显示图像或占位 | 可预览时按 CSS 缩放和图标淡入 | 开启预览 | 聚焦预览操作与关闭入口 | preview=false 仅移除打开操作 | 原生加载或延后加载 | onError 及源缺省回退 | 预览打开 |
| [Input](components/Input.md) | 占位或文本，按 shadow 配置 | 放大投影反馈 | 清除按钮触发清空 | 聚焦环、清除按钮也可聚焦 | 禁用输入和清空，降低透明度 | 不适用 | error/warning 反馈覆盖普通焦点投影 | 文本选择由原生编辑语义保留 |
| [Loading](components/Loading.md) | 隐藏或 active 下的遮罩，首帧防内容闪现 | 不适用 | 不适用 | 不适用 | 不适用 | 等待 delay、雪景持续或圆形揭幕 | 不适用 | 不适用 |
| [Modal](components/Modal.md) | 按 variant 渲染内容框 | 内部按钮反馈 | 遮罩和底部动作分别触发 | 打开请求焦点，关闭恢复 | 由子控件决定 | 不适用 | 不适用 | 打开态 |
| [NoData](components/NoData.md) | 空态与自定义插槽 | 不适用 | 不适用 | 额外操作由其定义 | 不适用 | 不适用 | 调用方可用提供的描述表达失败 | 不适用 |
| [Notification](components/Notification.md) | 相应位置显示卡片和计时 | 暂停自动关闭并提供反馈 | 触发点击、按钮或关闭 | 关闭和附加操作独立聚焦 | 不适用 | 不适用 | error 类型走对应内容和语义 | 不适用 |
| [Pagination](components/Pagination.md) | 当前页及有效范围 | 按钮或省略号提示 | 点击页码或跳页 | 键盘操作控件和列表 | 全局或边界禁用 | 不适用 | 非法跳页按范围处理 | 当前页/页容量加亮 |
| [Progress](components/Progress.md) | 显示轨道及当前值 | 不适用 | 不适用 | 不适用 | 不适用 | 按进度改变填充，动画过程中照常暴露目标 | 异常进度按来源钳制，完成切换渐变 | 不适用 |
| [Radio](components/Radio.md) | 未选状态及组选项 | 边框或标签色反馈 | 选择一项 | 键盘焦点轮廓 | 组件或数据项禁用 | 不适用 | 不适用 | 单选中的勾和飞溅 |
| [Rate](components/Rate.md) | 未选与当前分数 | 预览悬停档和填色 | 选中或清零、序列弹出 | 按键选择当前焦点档 | readonly 阻止更改 | 不适用 | 不适用 | 选择星形与飞溅 |
| [Scrollbar](components/Scrollbar.md) | 默认样式或角色方向 | 滑块变色 | 拖动由平台交互映射 | 宿主滚动区域可导航 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Select](components/Select.md) | 占位或当前选项 | 触发/选项高亮 | 选择或清空 | 搜索或触发器入口，键盘改变活动项 | 禁用取消触发和清空 | 不适用 | 无匹配显示 notFoundContent | 已选显示装饰条且与活动项区分 |
| [Skeleton](components/Skeleton.md) | 非加载显示 children | 不适用 | 不适用 | 不适用 | 不适用 | 占位静态或流光 | 不适用 | 不适用 |
| [Switch](components/Switch.md) | 当前选择的轨道及滑块 | 可用状态反馈 | 切换目标，中断可连续反向 | 可见焦点 | 阻止激活，降低对比 | 滑块转圈但原值保留，不当成 disabled 属性 | 不适用 | 轨道着色及滑块到另一端 |
| [Table](components/Table.md) | 按列和数据绘制 | 行 hover 由上游局部样式或调用方控制 | onRow 定义点击 | 独立的单元格操作焦点 | 不适用 | spinner 盖层，区别空态 | 无数据展示 emptyText，业务错误由宿主表达 | 不适用 |
| [Tabs](components/Tabs.md) | 显示当前面板与页签 | 标签/叶片按配置反馈 | 选择允许的 tab | 键盘焦点与左右导航 | 不允许激活 | 不适用 | 不适用 | 活动标签、叶片与内容淡入 |
| [Tag](components/Tag.md) | 指定配色和 variant | 轻微外观过渡 | 分离标签与关闭动作 | 标签及关闭按各自角色 | 阻止标签与关闭激活 | 不适用 | 不适用 | 不适用 |
| [Time](components/Time.md) | 当前时间 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 起始占位与挂载后时间互换 | 不适用 |
| [TimePicker](components/TimePicker.md) | 占位或当前时间 | 局部阴影及选项反馈 | 打开、选择或确认 | 键盘导航和触发器焦点 | 阻止开关、选择或清空 | 不适用 | error/warning 状态色 | 激活列的当前条目 |
| [Title](components/Title.md) | 按变体绘制 | 标记的装饰层按 CSS 过渡 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Tooltip](components/Tooltip.md) | 隐藏或按 trigger 显示 | 进入显示，移出按延迟关闭 | click trigger 切换 | 可通过焦点发现提示 | 不适用 | 不适用 | 不适用 | 不适用 |
| [Typewriter](components/Typewriter.md) | 显示当前字符或完整内容 | 不适用 | 不适用 | 不适用 | 不适用 | 逐字符呈现 | 不适用 | 不适用 |
| [Upload](components/Upload.md) | 选择区与已有文件 | 拖动及按钮反馈 | 选择、取消或预览 | 入口和每项操作可聚焦 | 禁用新增和相应操作 | 文件 uploading 与进度动画 | error 行与移除由上游契约控制 | 拖放目标与预览打开单独表达 |
