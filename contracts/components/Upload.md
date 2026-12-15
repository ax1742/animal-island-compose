# Upload 组件契约

本卡为阶段 2 规格。默认值和 Web 类型来自固定源码，行为及 Android 对应入口在组件实现时验收。

## 上游入口与 Props

公开入口 `Upload`。 [组件源码](../../upstream/animal-island-ui-4.0.2/src/components/Upload/) · [完整 API 索引](../upstream-api.json)

- `UploadProgressConfig` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L19)
- `UploadShowUploadList` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L75)
- `UploadProps` · [上游声明](../../upstream/animal-island-ui-4.0.2/src/components/Upload/Upload.tsx#L84)

入口默认值

- `Upload` · `multiple = false`、`disabled = false`、`directory = false`、`listType = 'text'`、`showUploadList = true`、`progress = false`、`drag = false`、`method = 'POST'`

## 状态模式、事件与插槽

| 项目 | 契约 |
| --- | --- |
| 受控与状态所有权 | fileList/defaultFileList 双模式，单项状态与进度可中断。删除、取消、预览使用当前 uid，过期回调丢弃。 |
| Events | beforeUpload、customRequest、onChange、onExceed、onRemove、onPreview。宿主管理平台选择器与权限。 |
| Slots | 触发区、提示、文本行/图片卡、进度、操作图标和预览。 |
| 布局与尺寸 | 文字列表或自适应卡片网格，拖放作为非触摸输入分支。进度填充与波浪裁剪。 |
| 无障碍 | 上传、预览、删除及状态命名，键盘可达，反馈可读。 |

## 状态矩阵

| 状态 | 外观与行为 |
| --- | --- |
| default | 选择区与已有文件 |
| hover | 拖动及按钮反馈 |
| pressed | 选择、取消或预览 |
| focus | 入口和每项操作可聚焦 |
| disabled | 禁用新增和相应操作 |
| loading | 文件 uploading 与进度动画 |
| error | error 行与移除由上游契约控制 |
| selected | 拖放目标与预览打开单独表达 |

## 动效清单

- [loading](../motion-semantics.md#loading)
- [progress](../motion-semantics.md#progress)
- [wave](../motion-semantics.md#wave)
- [spin](../motion-semantics.md#spin)
- [preview](../motion-semantics.md#preview)
- [list](../motion-semantics.md#list)

组件声明的局部时序、曲线、关键帧与幅度是「非全局动效」，按语义卡在令牌和预设层记录。

## 样式来源

直接公共令牌 `--animal-primary-color`、`@focus-yellow`。

- [upload.module.less](../../upstream/animal-island-ui-4.0.2/src/components/Upload/upload.module.less)

局部尺寸、层级、样式表达式和动画声明可按源码路径在 [效果索引](../upstream-effects.json) 中查询。HTML 继承属性与 CSS 覆盖由对应 Android API 映射，涉及 DOM、表单提交和键盘的差异在组件任务验收。

## Android 实现对照

- `data` 字段中的 `UploadSelection` 通过 URI 流式传输，`ByteArray` 对应二进制表单字段；文件放在附加字段之前。浏览器凭证机制对应宿主提供的请求头。
- 失败时通过 `UploadHttpException` 读取 HTTP 状态码和最多 256 KiB 的错误响应。重定向以原始 HTTP 响应结束，宿主可在 `actionFor` 中解析最终地址。
- 本地文件的 uri、原始文件与转换文件身份分开保存。自定义请求以首次成功或失败回调为终态，移除时取消并忽略后续回调。
- Upload 图标使用上游依赖锁定的 Naive Icons 1.17.0 矢量。APK 与库均随附对应 MIT 许可文本。
