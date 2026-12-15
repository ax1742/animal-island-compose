# Cursor 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Cursor`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/) · [完整 API 索引](../upstream-api.json)

- `CursorProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/Cursor.tsx#L6)

入口默认值

- `Cursor` · `type = 'default'`、`forceAll = true`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | type 和 forceAll 由调用端控制，结合子节点语义或强制规则决定指针。 |
| Events | 无自定义事件，事件仍归 children。 |
| Slots | children。 |
| 布局与尺寸 | 包裹指定节点，指针资源热点和设备支持由 Android 预设处理。 |
| 无障碍 | 保持子内容可访问性。触摸时保留正常手势。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 支持指针的设备显示指定图样 |
| hover | 随命中类型切换指针 |
| pressed | 由子节点处理 |
| focus | 由子节点处理 |
| disabled | 不适用 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [instant](../motion-semantics.md#instant)

## 样式来源

主题定制按局部样式规则处理。
局部自定义属性 `--animal-cursor-hotspot`、`--animal-cursor-img`、`--animal-selection-bg`、`--animal-selection-fg`。

- [cursor.css](../../upstream/animal-island-ui-4.0.2/src/components/Cursor/cursor.css)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
