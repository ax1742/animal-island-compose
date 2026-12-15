# 阶段 3 · 组件清单与依赖顺序

官方 4.0.2 有 **43 个公开组件族，对应 49 张独立移植任务卡**。除了各族的主要入口，还有 AvatarGroup、FormItem、Form.Provider、SkeletonButton、SkeletonInput 和 SkeletonAvatar。已核对根包导出和挂在公开组件上的入口。Avatar.Group 与 Form.Item 的别名随同一任务交付，Notification 的工具函数和默认常量由 Notification 任务交付。4.0.2 未在库入口公开页面模板。

| 产出 | 内容 |
| --- | --- |
| [组件清单与排序](component-inventory.md) | 基础原语、表单、反馈、导航、数据展示、复合组件和页面模板的分组。在每组内保留检查过的任务顺序。 |
| [依赖图](component-dependencies.md) | 上游直接关系、局部作用域、Compose 复用前置，以及 Wave、场景图和浮层宿主的验证归属。 |
| [源码依赖索引](upstream-dependencies.json) | 8 条跨组件运行时引用、1 条独立类型引用和 9 条共享源码引用，各有文件和行号。 |
| [任务表](component-tasks.json) | 49 个任务的上游文件、令牌、契约、目标文件、Preview、画廊路由、动画卡和演示要点。 |
| [APK 验收约定](component-acceptance.md) | 统一画廊的构建入口、安装标识、签名与归档。 |
| [映射表](../upstream-map.json) | 各组件族挂接自己的任务 ID 和阶段 3 索引。 |

五个样板是 **Button、Switch、Collapse、Drawer、Chart**，分别覆盖样式与按压、受控状态、测量展开、景深弹层和图表响应。它们与其他组件共享画廊构建入口。任务卡保留各组件的实现依赖和演示要点。

## 验证范围

```sh
python3 tools/verify_phase3.py
./gradlew :motion:testDebugUnitTest :app:assembleDebug
```

第一条验证源码引用、任务与路由的唯一性、公开入口覆盖、前置顺序及生成任务卡。第二条构建统一画廊并运行 JVM 动效测试；本地依赖已缓存时可加 `--offline`。如需从固定快照核对源码依赖，可用 `node tools/extract_component_dependencies.cjs /path/to/typescript`。更新任务表后运行 `python3 tools/render_component_tasks.py` 重建任务卡与清单。

组件按前置关系进入画廊。后续回归使用 [统一画廊 APK](component-acceptance.md)。
