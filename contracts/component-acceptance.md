# 画廊构建与回归


当前验收以 [项目协作约定](../AGENTS.md) 为准。逻辑测试、构建与签名核验由工具执行。设备体验在统一画廊中确认。
全部组件演示与状态切换集中在同一个中英双语 Demo APK。首页列出组件，进入任意页面后可通过“全部组件”返回，也可使用系统返回操作。

## 构建和存档

| 项目 | 约定 |
| --- | --- |
| Gradle 入口 | `./gradlew :app:assembleDebug`。Windows 可用 `gradlew.bat :app:assembleDebug`。 |
| APK 输出 | `app/build/outputs/apk/debug/app-debug.apk` |
| 应用标识 | `io.github.animalisland.compose.gallery` |
| 构建记录 | `verification/gallery/<revision>/`，包含一个 APK、Gradle 日志、Android 清单摘要、签名和 SHA-256。 |

用以下命令构建并核验同一份 APK。将修订号换成尚未使用的名称即可归档下一次构建。

```sh
python3 tools/build_gallery.py --revision demo-r1 --test
python3 tools/verify_gallery.py --revision demo-r1
```

构建会核对组件任务表的全部画廊路由、启动入口、应用标识和签名。可选的 `--test` 在同一次 Gradle 调用中运行动效与组件的 JVM 测试。需要上机确认布局、动效或交互时，直接在同一个画廊中查看对应页面。任务卡提供相关覆盖点。

[组件清单](component-inventory.md) · [机器可读任务表](component-tasks.json) · [最新构建记录](../verification/gallery-regression.md)
