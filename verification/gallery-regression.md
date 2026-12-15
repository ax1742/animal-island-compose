# 统一 Demo APK 构建记录

- APK `verification/gallery/beta-26121301/animal-island-demo.apk`
- 命令 `./gradlew :app:assembleBeta -PislandRepository=build/island-maven --console=plain`
- SHA-256 `007fe0cfc5dd3a7883eb32d424e92ee4d5708877650276811731ac6cc0eb8ac3`
- 已注册 49 个中英双语演示入口。

## 首次测试分发

0.1.1（26121301）采用 4.0.2 基线，直接消费本地 Maven 仓库中发布的三个 Release AAR。Beta 变体已关闭调试，签名证书 SHA-256 与内部 r11 一致。Gradle 构建用时 1 分 42 秒，包含 lintVital。50 项 JVM 测试和 11 项同步脚本测试通过。未执行本版本的设备或视觉验证。

发布包根目录包含 APK 和 `checks/` 下的日志、测试记录、签名信息与依赖树。源码包保留版本对比报告和脚本，不打包历史 APK、私钥或旧设备记录。[4.1.0 演练报告](upstream-4.0.2-to-4.1.0.md) 的重验清单用于后续更新，未切换 Compose 基线。

| 组件 | 画廊路由 |
| --- | --- |
| Button | `components/button` |
| Cursor | `components/cursor` |
| Background | `components/background` |
| Card | `components/card` |
| Divider | `components/divider` |
| Scrollbar | `components/scrollbar` |
| Title | `components/title` |
| Footer | `components/footer` |
| Typewriter | `components/typewriter` |
| Input | `components/input` |
| Switch | `components/switch` |
| Checkbox | `components/checkbox` |
| Radio | `components/radio` |
| Rate | `components/rate` |
| Select | `components/select` |
| DatePicker | `components/date-picker` |
| TimePicker | `components/time-picker` |
| Form | `components/form` |
| Form.Provider | `components/form-provider` |
| FormItem | `components/form-item` |
| Collapse | `components/collapse` |
| Badge | `components/badge` |
| NoData | `components/no-data` |
| Loading | `components/loading` |
| Skeleton | `components/skeleton` |
| SkeletonButton | `components/skeleton-button` |
| SkeletonInput | `components/skeleton-input` |
| SkeletonAvatar | `components/skeleton-avatar` |
| Progress | `components/progress` |
| Tooltip | `components/tooltip` |
| Notification | `components/notification` |
| Tabs | `components/tabs` |
| Pagination | `components/pagination` |
| BackTop | `components/back-top` |
| Avatar | `components/avatar` |
| AvatarGroup | `components/avatar-group` |
| Tag | `components/tag` |
| CodeBlock | `components/code-block` |
| Time | `components/time` |
| Countdown | `components/countdown` |
| CountUp | `components/count-up` |
| Image | `components/image` |
| Calendar | `components/calendar` |
| Table | `components/table` |
| Chart | `components/chart` |
| Drawer | `components/drawer` |
| Modal | `components/modal` |
| Carousel | `components/carousel` |
| Upload | `components/upload` |
