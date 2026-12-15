# 组件依赖和移植顺序

依赖基线是上游 4.0.2 的公开入口与库源码。源码索引记录文件、行号以及运行时或类型引用。只把实际运行时引用和已确认的 Compose 前置放入任务排序，能力归属与组件依赖一起验收。

## 主要组合关系

箭头从前置组件指向使用方。图以共享 Button/Cursor 的组合为一组，其余边在表中列全。

```mermaid
flowchart TD
    Button --> Modal
    Cursor --> Modal
    Typewriter --> Modal
    Cursor --> Drawer
    Button --> Chart
    NoData --> Chart
```

| 使用方 | 上游运行时依赖 | 证据 |
| --- | --- | --- |
| Modal | Button、Cursor、Typewriter | [Modal.tsx](../upstream/animal-island-ui-4.0.2/src/components/Modal/Modal.tsx#L3) |
| Drawer | Cursor | [Drawer.tsx](../upstream/animal-island-ui-4.0.2/src/components/Drawer/Drawer.tsx#L3) |
| Chart | NoData、Button | [Chart.tsx](../upstream/animal-island-ui-4.0.2/src/components/Chart/Chart.tsx#L3) |
| Table | Pagination | [Table.tsx](../upstream/animal-island-ui-4.0.2/src/components/Table/Table.tsx#L2) |
| Upload | Progress | [Upload.tsx](../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L3) |

`ProgressProps` 的专有类型引用也进入源码索引。DatePicker、TimePicker、Calendar 各有本地实现，源码索引没有发现它们相互导入。相似的日期选取或定位逻辑可共用契约，其实现前置以任务表和已核对的源码调用为准。 [源码依赖索引](upstream-dependencies.json)

## 补充的任务前置

| 后置任务 | 前置任务 | 顺序依据 |
| --- | --- | --- |
| AvatarGroup | Avatar | 组级 size/shape 作为子级默认值，复用头像尺寸/轮廓规则，独立演示需有真实头像。 |
| FormProvider | Form | 复用 Form 任务交付的表单实例和上下文类型。Form.Provider 在上游以 Form 的静态属性暴露。 |
| FormItem | Form、FormProvider | 两种宿主是运行时可选路径，两条都进入 FormItem 的演示验收。上游 Form.Item 的静态挂载在 Compose 采用独立入口。 |
| SkeletonButton、SkeletonInput、SkeletonAvatar | Skeleton | 共享的骨架表面、裁剪与流光由 Skeleton 首先验收。三个独立尺寸和形状契约各有 APK。 |

```mermaid
flowchart TD
    Form --> FormProvider
    Form --> FormItem
    FormProvider --> FormItem
    Skeleton --> SkeletonButton
    Skeleton --> SkeletonInput
    Skeleton --> SkeletonAvatar
```

FormProvider → FormItem 这条边用于安排覆盖两种宿主的验收顺序。Avatar → AvatarGroup 单独列在表中，避免把子槽位和静态导出关系描述为跨目录运行时引用。

## 三项共享能力

| 上游源 | 首个验收任务 | 后续消费者 |
| --- | --- | --- |
| [场景图](../upstream/animal-island-ui-4.0.2/src/assets/image/sceneImages.ts) | [Background](tasks/background.md) | Progress |
| [共享 Wave](../upstream/animal-island-ui-4.0.2/src/internal/Wave.tsx) | [Divider](tasks/divider.md) | Progress、Upload |
| [滚动拦截](../upstream/animal-island-ui-4.0.2/src/internal/scrollLock.ts) | [Image](tasks/image.md) | Drawer、Modal、Upload |

共享能力随首个实际消费者实现和构建。Wave 的相位、冻结后的公共参数和浮层宿主的焦点所有权各有自己的验收路径。共享变更通过令牌、预设或契约驱动，已冻结组件重新验收时保留任务历史。

[含 49 项独立任务的完整顺序](component-inventory.md) · [任务前置的机器可读清单](component-tasks.json)
