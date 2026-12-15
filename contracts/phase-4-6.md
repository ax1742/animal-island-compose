# Compose 移植交付与验收

工程锁定 Animal Island UI React 4.0.2。上游 v4.0.2 提交为 `072f7710d8c38a6c998f18b1c53201c4ef624853`。4.1.0 为独立只读候选快照。

| 阶段 | 产出 | 验收入口 |
| --- | --- | --- |
| 4 逐组件移植 | 43 个组件族、49 个路由的 Kotlin 实现、预览和双语 Demo。 | [组件清单](component-inventory.md) · [构建记录](../verification/gallery-regression.md) |
| 5 回归 | 一份画廊 Debug APK，统一检查路由、应用标识、签名、构建输出和 JVM 测试。 | [画廊构建与回归](component-acceptance.md) · [状态矩阵](state-matrix.md) · [动效语义](motion-semantics.md) |
| 6 同步 | 上游快照捕获、阶段差异分类、依赖波及分析、4.1.0 样例报告。 | [同步命令](upstream-sync.md) · [4.1.0 差异](../verification/upstream-4.0.2-to-4.1.0.md) |

## 构建命令与路径

~~~sh
./gradlew :app:assembleDebug
python3 tools/build_gallery.py --revision demo-r1 --test
python3 tools/verify_gallery.py --revision demo-r1
~~~

Gradle 输出位于 `app/build/outputs/apk/debug/app-debug.apk`。归档脚本输出 `verification/gallery/<revision>/animal-island-demo.apk`，一并保存构建日志、应用清单、签名与校验值。需要复查组件时，通过同一画廊打开对应路由。

## 已知差异与画廊检查要点

| 范围 | 适配差异与检查点 |
| --- | --- |
| 主题、布局与字体 | Web rem、CSS 阴影和浏览器文字度量由 Compose dp、sp、阴影和原生文本度量近似。用默认主题比对原版，随后开启深色主题、系统字体放大和窄屏布局。 |
| Hover、焦点和点按 | 用触屏、键盘和鼠标分别检查。Tooltip 的 hover 模式需要相应输入设备，触屏可用 click 模式。焦点和读屏走 Android 语义，浏览器 ARIA/DOM 属性由原生属性和插槽承担。 |
| Drawer、Modal 和 Image | 遮罩和内容由原生窗口提供。Drawer 景深通过背景插槽或 DrawerBackground 包装调用方内容。Modal 打字机消费明确的富文本输入，通用内容插槽即时渲染。弹层在窗口取得焦点后设置初始焦点，退出后归还焦点。混合弹层顺序和快速切换需在设备上复核。 |
| Chart | 19 种类型均有独立画法和画廊样例。提示框按内容实测后避开边缘，锁定后可滚动。同类提示按行列、时序时间戳或雷达轴聚合，点击空白可清除选中。自动刻度、零线、柱形与曲线几何、词云排布、图例及窄屏样式已对照 4.0.2 调整。Compose 原生字体基线和 SVG 栅格化仍有差异。圆形图、雷达图、漏斗、地图及特殊提示状态需逐个取证。 |
| Table 与 Calendar | Table 保留列固定声明对应的 API 参数。上游 4.0.2 渲染未消费固定参数。Calendar 跨周条目按两条容量折叠，设备上验证拖拽与父容器滚动的手势竞争。 |
| Avatar 与 Image | Android 位图装载、错误回调和原生资源 URI。网络图需要宿主 INTERNET 权限。图片预览主要验证遮罩、返回键和大字体下的按钮焦点。 |
| Upload | 系统文件选择器用于文件和文件夹，外部拖放需系统支持。演示提供模拟进度、真实设备内 multipart 请求及 HTTP 422，可选择 POST、PUT 和 PATCH。宿主配置自身服务端及凭证策略。 |
| 动效 | 在两个连续状态之间快速切换，并检查正常、慢放、关闭及系统动画缩放为 0 的状态。倒计时、表单回调和上传状态需持续正确更新。 |

[4.0.2 复刻验收标准与当前范围](parity-4.0.2.md)
