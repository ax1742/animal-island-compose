# Animal Island UI 4.0.2 组件清单与移植顺序

共 43 个组件族，49 个画廊演示入口。任务顺序按类别排列后检查组件依赖和共享能力的首个实现任务。样板用于建立可复用的实现与核验方式，各入口共同纳入画廊构建。

[依赖图](component-dependencies.md) · [验收约定](component-acceptance.md) · [机器可读任务表](component-tasks.json)

## 五个样板

| 任务 | 作为样板的职责 |
| --- | --- |
| [Button](tasks/button.md) | 建立变体、尺寸及按压反馈的画廊参照 |
| [Switch](tasks/switch.md) | 建立受控/非受控、忙碌和可打断状态的参照 |
| [Collapse](tasks/collapse.md) | 建立测量驱动的开合、布局与焦点参照 |
| [Chart](tasks/chart.md) | 建立容器响应、Canvas 绘制、数据语义和密集输入参照 |
| [Drawer](tasks/drawer.md) | 建立景深、模态宿主、手势打断与焦点归还参照 |

## 基础原语 · 9 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 01 | [Button](tasks/button.md) | `components/button` | — |
| 02 | [Cursor](tasks/cursor.md) | `components/cursor` | — |
| 03 | [Background](tasks/background.md) | `components/background` | — |
| 04 | [Card](tasks/card.md) | `components/card` | — |
| 05 | [Divider](tasks/divider.md) | `components/divider` | — |
| 06 | [Scrollbar](tasks/scrollbar.md) | `components/scrollbar` | — |
| 07 | [Title](tasks/title.md) | `components/title` | — |
| 08 | [Footer](tasks/footer.md) | `components/footer` | — |
| 09 | [Typewriter](tasks/typewriter.md) | `components/typewriter` | — |

## 表单 · 11 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 10 | [Input](tasks/input.md) | `components/input` | — |
| 11 | [Switch](tasks/switch.md) | `components/switch` | — |
| 12 | [Checkbox](tasks/checkbox.md) | `components/checkbox` | — |
| 13 | [Radio](tasks/radio.md) | `components/radio` | — |
| 14 | [Rate](tasks/rate.md) | `components/rate` | — |
| 15 | [Select](tasks/select.md) | `components/select` | — |
| 16 | [DatePicker](tasks/date-picker.md) | `components/date-picker` | — |
| 17 | [TimePicker](tasks/time-picker.md) | `components/time-picker` | — |
| 18 | [Form](tasks/form.md) | `components/form` | — |
| 19 | [Form.Provider](tasks/form-provider.md) | `components/form-provider` | [Form](tasks/form.md) |
| 20 | [FormItem](tasks/form-item.md) | `components/form-item` | [Form](tasks/form.md)、[Form.Provider](tasks/form-provider.md) |

## 反馈 · 11 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 21 | [Collapse](tasks/collapse.md) | `components/collapse` | — |
| 22 | [Badge](tasks/badge.md) | `components/badge` | — |
| 23 | [NoData](tasks/no-data.md) | `components/no-data` | — |
| 24 | [Loading](tasks/loading.md) | `components/loading` | — |
| 25 | [Skeleton](tasks/skeleton.md) | `components/skeleton` | — |
| 26 | [SkeletonButton](tasks/skeleton-button.md) | `components/skeleton-button` | [Skeleton](tasks/skeleton.md) |
| 27 | [SkeletonInput](tasks/skeleton-input.md) | `components/skeleton-input` | [Skeleton](tasks/skeleton.md) |
| 28 | [SkeletonAvatar](tasks/skeleton-avatar.md) | `components/skeleton-avatar` | [Skeleton](tasks/skeleton.md) |
| 29 | [Progress](tasks/progress.md) | `components/progress` | — |
| 30 | [Tooltip](tasks/tooltip.md) | `components/tooltip` | — |
| 31 | [Notification](tasks/notification.md) | `components/notification` | — |

## 导航 · 3 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 32 | [Tabs](tasks/tabs.md) | `components/tabs` | — |
| 33 | [Pagination](tasks/pagination.md) | `components/pagination` | — |
| 34 | [BackTop](tasks/back-top.md) | `components/back-top` | — |

## 数据展示 · 11 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 35 | [Avatar](tasks/avatar.md) | `components/avatar` | — |
| 36 | [AvatarGroup](tasks/avatar-group.md) | `components/avatar-group` | [Avatar](tasks/avatar.md) |
| 37 | [Tag](tasks/tag.md) | `components/tag` | — |
| 38 | [CodeBlock](tasks/code-block.md) | `components/code-block` | — |
| 39 | [Time](tasks/time.md) | `components/time` | — |
| 40 | [Countdown](tasks/countdown.md) | `components/countdown` | — |
| 41 | [CountUp](tasks/count-up.md) | `components/count-up` | — |
| 42 | [Image](tasks/image.md) | `components/image` | — |
| 43 | [Calendar](tasks/calendar.md) | `components/calendar` | — |
| 44 | [Table](tasks/table.md) | `components/table` | [Pagination](tasks/pagination.md) |
| 45 | [Chart](tasks/chart.md) | `components/chart` | [NoData](tasks/no-data.md)、[Button](tasks/button.md) |

## 复合组件 · 4 项

| 顺序 | 任务 | 画廊路由 | 组件前置 |
| --- | --- | --- | --- |
| 46 | [Drawer](tasks/drawer.md) | `components/drawer` | [Cursor](tasks/cursor.md) |
| 47 | [Modal](tasks/modal.md) | `components/modal` | [Button](tasks/button.md)、[Cursor](tasks/cursor.md)、[Typewriter](tasks/typewriter.md) |
| 48 | [Carousel](tasks/carousel.md) | `components/carousel` | — |
| 49 | [Upload](tasks/upload.md) | `components/upload` | [Progress](tasks/progress.md) |

## 页面模板 · 0 项

4.0.2 库入口未公开页面模板。演示站的首页、导航、图标展示、Skill 与组件页面属于参考素材。
