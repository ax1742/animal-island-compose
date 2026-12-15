# Table 移植任务

顺序 44 · 数据展示 · 已纳入画廊构建

## 上游来源和契约

- 入口 [Table.tsx:35](../../upstream/animal-island-ui-4.0.2/src/components/Table/Table.tsx#L35) · [状态、Props、事件、插槽与布局](../components/Table.md)。
- 相关源码 [index.ts](../../upstream/animal-island-ui-4.0.2/src/components/Table/index.ts)。
- 样式 [table.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Table/table.module.less)。
- 上游测试 [Table.test.tsx](../../upstream/animal-island-ui-4.0.2/src/components/Table/Table.test.tsx)。

## 实现前置

- 使用阶段 2 的基础主题约定，局部值以该组件源码和契约为准。
- 前置 [Pagination](pagination.md)。上游直接使用此组件。 [Table.tsx:2](../../upstream/animal-island-ui-4.0.2/src/components/Table/Table.tsx#L2)

## Compose 入口与演示

| 项目 | 规划值 |
| --- | --- |
| 组件文件 | `ui-kit/src/main/kotlin/io/github/animalisland/compose/uikit/table/Table.kt` |
| 组件入口 | `Table` |
| Android Studio 预览 | `@Preview TablePreview` |
| Demo 文件 | `app/src/main/kotlin/io/github/animalisland/compose/gallery/demos/table/TableDemo.kt` |
| Gallery 路由 | `components/table` |

横竖超限、列宽、空态、加载、条纹、表头、rowKey/onRow，以及独立 Pagination 组合。

## 动效清单与验收

- [spin](../motion-semantics.md#spin)
- [instant](../motion-semantics.md#instant)

多次换页后 key 与行事件不串，横纵滚动可达，loading 旋转与空态分离，键盘能到达每行可操作区。

演示页需提供与本卡相符的状态切换、重播/慢放和动画开关。即时反馈项展示状态前后，不添加上游未有的装饰时间轴。

## 画廊构建

从双语画廊首页进入本页。构建命令和整包回归见 [画廊构建与回归](../component-acceptance.md)。
