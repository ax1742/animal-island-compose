# Tag 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Tag`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Tag/) · [完整 API 索引](../upstream-api.json)

- `TagProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Tag/Tag.tsx#L24)

入口默认值

- `Tag` · `size = 'medium'`、`variant = 'soft'`、`color = 'default'`、`closable = false`、`disabled = false`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | variant、size、color、closable、disabled 由 props 驱动，关闭后移除由调用者决定。 |
| Events | onClick 和 onClose，关闭点击不会误触 Tag 本身，支持键盘。 |
| Slots | children、关闭按钮。 |
| 布局与尺寸 | 圆角内联，保持标签内容和 close 命中范围，字体撑高时不截断。 |
| 无障碍 | 有 onClick 时赋予按钮语义，关闭独立命名，禁用控制可达性。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 指定配色和 variant |
| hover | 轻微外观过渡 |
| pressed | 分离标签与关闭动作 |
| focus | 标签及关闭按各自角色 |
| disabled | 阻止标签与关闭激活 |
| loading | 不适用 |
| error | 不适用 |
| selected | 不适用 |

## 动效清单

- [hover](../motion-semantics.md#hover)
- [press](../motion-semantics.md#press)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

主题定制按局部样式规则处理。
局部自定义属性 `--animal-focus-yellow`。

- [tag.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Tag/tag.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。
