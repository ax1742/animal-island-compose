# Button 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Button`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Button/) · [完整 API 索引](../upstream-api.json)

- `ButtonProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Button/Button.tsx#L9)

入口默认值

- `Button` · `type = 'default'`、`size = 'middle'`、`danger = false`、`ghost = false`、`block = false`、`loading = false`、`disabled = false`、`htmlType = 'button'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | loading 与 disabled 由调用方分别传入。type、size、danger、ghost、block 决定样式组合。 |
| Events | 沿用点击及键盘激活。HTML submit/reset 映射为宿主表单动作，原生表单由契约决定。 |
| Slots | leading icon、文字或自定义 children、loading 甜甜圈。 |
| 布局与尺寸 | inline-flex 居中且单行，block 填满，middle 高 45dp。与上游对照时独立记录 Android 点击面积。 |
| 无障碍 | 按钮角色、标签和焦点轮廓。上游 loading 使用指针屏蔽，原生 disabled 来自独立属性。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 按 variant 与 size 绘制 |
| hover | default/primary/dashed 抬起 1dp，按 variant 切换颜色或阴影 |
| pressed | primary 下移 2dp，硬阴影的垂直偏移从默认的 5dp 收到 1dp。阴影与本体共用圆角轮廓，其他样式按对应 CSS 取值。 |
| focus | 可见的主色双边留白轮廓 |
| disabled | 压低透明度并取消阴影和激活 |
| loading | 替换领先图标为转圈，仅由对应输入契约决定激活行为 |
| error | danger 是样式选择，保留独立错误态的缺省语义 |
| selected | 不适用 |

## 动效清单

- [press](../motion-semantics.md#press)
- [focus](../motion-semantics.md#focus)
- [spin](../motion-semantics.md#spin)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-bg-color`、`--animal-bg-color-secondary`、`--animal-border-color`、`--animal-border-radius-lg`、`--animal-border-radius-sm`、`--animal-border-width`、`--animal-error-color`、`--animal-error-color-active`、`--animal-error-color-hover`、`--animal-font-family`、`--animal-font-size-base`、`--animal-font-size-lg`、`--animal-font-size-sm`、`--animal-height-lg`、`--animal-height-sm`、`--animal-motion-duration-base`、`--animal-motion-ease`、`--animal-primary-color`、`--animal-primary-color-active`、`--animal-primary-color-hover`、`--animal-shadow-base`、`--animal-shadow-sm`、`--animal-spacing-lg`、`--animal-spacing-sm`、`--animal-text-color`。

- [button.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Button/button.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。

主按钮在 Small、Middle、Large 三种尺寸下使用对应的按钮圆角。无模糊阴影在同一轮廓外侧绘制。Danger 沿用这套形状和位移。Ghost 主按钮静止时透明且无阴影，悬停和按下时恢复对应的阴影偏移。

画廊中的组件入口和演示选项使用独立的按压反馈。按住时，应检查反馈层是否沿按钮底色的圆角收边。松开时按原有规则触发导航或切换。

### Android 按压回归

- 进入按钮页，示例与触发次数位于参数区上方。按住主按钮时计数不变，松开增加一次，拖出取消不增加。
- 在默认主题、深色主题下分别检查按压。切换主题、关闭动效、恢复正常速度后，选项松手即恢复目标底色。辅助按钮与选择器共用 `islandAction`，保留平台点击、焦点和无障碍语义。组件本体沿用上游各个变体的反馈规则。
- [轮廓测试](../../tools/verify_press.py) 只适用于有明确底色且不位移的辅助按钮。[状态帧回归](../../tools/verify_button_frames.py) 核对指定设备配置下的硬阴影、计数区域和主题切换。

滚动容器可能延后派发按压交互。辅助控件同时观察物理触摸的抬起与取消，不消费事件。手指离开、列表接管或按压被取消后不能保留按压色。键盘激活时，焦点与按压仍由 Foundation 提供。
