const catalog = [
  {
    "name": "Button",
    "zh": "按钮",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/button/Button.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/button/ButtonDemo.kt",
    "route": "components/button",
    "contract": "contracts/components/Button.md"
  },
  {
    "name": "Cursor",
    "zh": "光标",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/cursor/Cursor.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/cursor/CursorDemo.kt",
    "route": "components/cursor",
    "contract": "contracts/components/Cursor.md"
  },
  {
    "name": "Background",
    "zh": "背景",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/background/Background.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/background/BackgroundDemo.kt",
    "route": "components/background",
    "contract": "contracts/components/Background.md"
  },
  {
    "name": "Card",
    "zh": "卡片控件",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/card/Card.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/card/CardDemo.kt",
    "route": "components/card",
    "contract": "contracts/components/Card.md"
  },
  {
    "name": "Divider",
    "zh": "分隔线",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/divider/Divider.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/divider/DividerDemo.kt",
    "route": "components/divider",
    "contract": "contracts/components/Divider.md"
  },
  {
    "name": "Scrollbar",
    "zh": "滚动条",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/scrollbar/Scrollbar.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/scrollbar/ScrollbarDemo.kt",
    "route": "components/scrollbar",
    "contract": "contracts/components/Scrollbar.md"
  },
  {
    "name": "Title",
    "zh": "标题",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/title/Title.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/title/TitleDemo.kt",
    "route": "components/title",
    "contract": "contracts/components/Title.md"
  },
  {
    "name": "Footer",
    "zh": "页脚",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/footer/Footer.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/footer/FooterDemo.kt",
    "route": "components/footer",
    "contract": "contracts/components/Footer.md"
  },
  {
    "name": "Typewriter",
    "zh": "打字机",
    "group": "基础",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/typewriter/Typewriter.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/typewriter/TypewriterDemo.kt",
    "route": "components/typewriter",
    "contract": "contracts/components/Typewriter.md"
  },
  {
    "name": "Input",
    "zh": "输入框",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/input/Input.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/input/InputDemo.kt",
    "route": "components/input",
    "contract": "contracts/components/Input.md"
  },
  {
    "name": "Switch",
    "zh": "开关",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/switch/Switch.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/switch/SwitchDemo.kt",
    "route": "components/switch",
    "contract": "contracts/components/Switch.md"
  },
  {
    "name": "Checkbox",
    "zh": "复选框",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/checkbox/Checkbox.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/checkbox/CheckboxDemo.kt",
    "route": "components/checkbox",
    "contract": "contracts/components/Checkbox.md"
  },
  {
    "name": "Radio",
    "zh": "单选框",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/radio/Radio.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/radio/RadioDemo.kt",
    "route": "components/radio",
    "contract": "contracts/components/Radio.md"
  },
  {
    "name": "Rate",
    "zh": "评分",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/rate/Rate.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/rate/RateDemo.kt",
    "route": "components/rate",
    "contract": "contracts/components/Rate.md"
  },
  {
    "name": "Select",
    "zh": "下拉选择",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/select/Select.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/select/SelectDemo.kt",
    "route": "components/select",
    "contract": "contracts/components/Select.md"
  },
  {
    "name": "DatePicker",
    "zh": "日期选择器",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/date_picker/DatePicker.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/date_picker/DatePickerDemo.kt",
    "route": "components/date-picker",
    "contract": "contracts/components/DatePicker.md"
  },
  {
    "name": "TimePicker",
    "zh": "时间选择器",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/time_picker/TimePicker.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/time_picker/TimePickerDemo.kt",
    "route": "components/time-picker",
    "contract": "contracts/components/TimePicker.md"
  },
  {
    "name": "Form",
    "zh": "表单",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form/Form.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form/FormDemo.kt",
    "route": "components/form",
    "contract": "contracts/components/Form.md"
  },
  {
    "name": "Form.Provider",
    "zh": "表单上下文",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form_provider/FormProvider.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form_provider/FormProviderDemo.kt",
    "route": "components/form-provider",
    "contract": "contracts/components/FormProvider.md"
  },
  {
    "name": "FormItem",
    "zh": "表单项",
    "group": "表单",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/form_item/FormItem.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/form_item/FormItemDemo.kt",
    "route": "components/form-item",
    "contract": "contracts/components/Form.md"
  },
  {
    "name": "Collapse",
    "zh": "折叠面板",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/collapse/Collapse.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/collapse/CollapseDemo.kt",
    "route": "components/collapse",
    "contract": "contracts/components/Collapse.md"
  },
  {
    "name": "Badge",
    "zh": "徽标",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/badge/Badge.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/badge/BadgeDemo.kt",
    "route": "components/badge",
    "contract": "contracts/components/Badge.md"
  },
  {
    "name": "NoData",
    "zh": "空状态",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/no_data/NoData.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/no_data/NoDataDemo.kt",
    "route": "components/no-data",
    "contract": "contracts/components/NoData.md"
  },
  {
    "name": "Loading",
    "zh": "加载",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/loading/Loading.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/loading/LoadingDemo.kt",
    "route": "components/loading",
    "contract": "contracts/components/Loading.md"
  },
  {
    "name": "Skeleton",
    "zh": "骨架屏",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton/Skeleton.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton/SkeletonDemo.kt",
    "route": "components/skeleton",
    "contract": "contracts/components/Skeleton.md"
  },
  {
    "name": "SkeletonButton",
    "zh": "按钮骨架",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton_button/SkeletonButton.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton_button/SkeletonButtonDemo.kt",
    "route": "components/skeleton-button",
    "contract": "contracts/components/Skeleton.md"
  },
  {
    "name": "SkeletonInput",
    "zh": "输入框骨架",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton_input/SkeletonInput.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton_input/SkeletonInputDemo.kt",
    "route": "components/skeleton-input",
    "contract": "contracts/components/Skeleton.md"
  },
  {
    "name": "SkeletonAvatar",
    "zh": "头像骨架",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/skeleton_avatar/SkeletonAvatar.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/skeleton_avatar/SkeletonAvatarDemo.kt",
    "route": "components/skeleton-avatar",
    "contract": "contracts/components/Skeleton.md"
  },
  {
    "name": "Progress",
    "zh": "进度条",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/progress/Progress.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/progress/ProgressDemo.kt",
    "route": "components/progress",
    "contract": "contracts/components/Progress.md"
  },
  {
    "name": "Tooltip",
    "zh": "文字提示",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tooltip/Tooltip.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tooltip/TooltipDemo.kt",
    "route": "components/tooltip",
    "contract": "contracts/components/Tooltip.md"
  },
  {
    "name": "Notification",
    "zh": "通知",
    "group": "反馈",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/notification/Notification.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/notification/NotificationDemo.kt",
    "route": "components/notification",
    "contract": "contracts/components/Notification.md"
  },
  {
    "name": "Tabs",
    "zh": "标签页",
    "group": "导航",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tabs/Tabs.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tabs/TabsDemo.kt",
    "route": "components/tabs",
    "contract": "contracts/components/Tabs.md"
  },
  {
    "name": "Pagination",
    "zh": "分页",
    "group": "导航",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/pagination/Pagination.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/pagination/PaginationDemo.kt",
    "route": "components/pagination",
    "contract": "contracts/components/Pagination.md"
  },
  {
    "name": "BackTop",
    "zh": "返回顶部",
    "group": "导航",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/back_top/BackTop.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/back_top/BackTopDemo.kt",
    "route": "components/back-top",
    "contract": "contracts/components/BackTop.md"
  },
  {
    "name": "Avatar",
    "zh": "头像",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/avatar/Avatar.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/avatar/AvatarDemo.kt",
    "route": "components/avatar",
    "contract": "contracts/components/Avatar.md"
  },
  {
    "name": "AvatarGroup",
    "zh": "头像组",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/avatar_group/AvatarGroup.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/avatar_group/AvatarGroupDemo.kt",
    "route": "components/avatar-group",
    "contract": "contracts/components/Avatar.md"
  },
  {
    "name": "Tag",
    "zh": "标签",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/tag/Tag.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/tag/TagDemo.kt",
    "route": "components/tag",
    "contract": "contracts/components/Tag.md"
  },
  {
    "name": "CodeBlock",
    "zh": "代码块",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/code_block/CodeBlock.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/code_block/CodeBlockDemo.kt",
    "route": "components/code-block",
    "contract": "contracts/components/CodeBlock.md"
  },
  {
    "name": "Time",
    "zh": "时钟",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/time/Time.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/time/TimeDemo.kt",
    "route": "components/time",
    "contract": "contracts/components/Time.md"
  },
  {
    "name": "Countdown",
    "zh": "倒计时",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/countdown/Countdown.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/countdown/CountdownDemo.kt",
    "route": "components/countdown",
    "contract": "contracts/components/Countdown.md"
  },
  {
    "name": "CountUp",
    "zh": "数字递增",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/count_up/CountUp.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/count_up/CountUpDemo.kt",
    "route": "components/count-up",
    "contract": "contracts/components/CountUp.md"
  },
  {
    "name": "Image",
    "zh": "图片",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/image/Image.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/image/ImageDemo.kt",
    "route": "components/image",
    "contract": "contracts/components/Image.md"
  },
  {
    "name": "Calendar",
    "zh": "日历",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/calendar/Calendar.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/calendar/CalendarDemo.kt",
    "route": "components/calendar",
    "contract": "contracts/components/Calendar.md"
  },
  {
    "name": "Table",
    "zh": "表格",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/table/Table.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/table/TableDemo.kt",
    "route": "components/table",
    "contract": "contracts/components/Table.md"
  },
  {
    "name": "Chart",
    "zh": "图表",
    "group": "数据展示",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/chart/Chart.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/chart/ChartDemo.kt",
    "route": "components/chart",
    "contract": "contracts/components/Chart.md"
  },
  {
    "name": "Drawer",
    "zh": "抽屉",
    "group": "复合",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/drawer/Drawer.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/drawer/DrawerDemo.kt",
    "route": "components/drawer",
    "contract": "contracts/components/Drawer.md"
  },
  {
    "name": "Modal",
    "zh": "模态弹窗",
    "group": "复合",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/modal/Modal.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/modal/ModalDemo.kt",
    "route": "components/modal",
    "contract": "contracts/components/Modal.md"
  },
  {
    "name": "Carousel",
    "zh": "轮播",
    "group": "复合",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/carousel/Carousel.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/carousel/CarouselDemo.kt",
    "route": "components/carousel",
    "contract": "contracts/components/Carousel.md"
  },
  {
    "name": "Upload",
    "zh": "上传",
    "group": "复合",
    "impl": "ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/upload/Upload.kt",
    "demo": "app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/upload/UploadDemo.kt",
    "route": "components/upload",
    "contract": "contracts/components/Upload.md"
  }
];
