# 项目规则

## 通用规则

- 将改动限制在请求的行为范围内，不在功能或测试修改中混入无关重构。
- 优先遵循仓库已有 Kotlin、Gradle、Compose 和 shell 脚本模式。
- 修改代码后，运行能覆盖受影响行为的最小检查。共享 Android、IPC、workflow 或端到端行为变化时，扩大到下文完整检查。

## 测试

交付 Android/Kotlin 修改前，运行[开发指南中的验证基线](DEVELOPMENT.md#验证)。

Android 测试架构、前提、命令、报告和恢复流程遵循 [DEVELOPMENT.md](DEVELOPMENT.md#android-端到端测试)。

- 同一设备上的安装、测试和恢复操作需要串行执行。完成清理后再交给其他任务使用。
- 保留真实跨应用 LLMD IPC 覆盖。不得用模拟翻译替代 `OverlayLlmdIntegrationTest`；不需要模型的回归测试是独立套件。
- 宿主运行器管理设备和应用的原始快照；Kotlin 用例只管理其临时基线。保留该边界，前提失败时停止回滚。
- 修改宿主 E2E 后，运行[无需模型的宿主单元测试](DEVELOPMENT.md#无需模型的检查)。这些有状态边界与进程测试不访问设备。
- 修改宿主运行器或平台适配器时，保留跨进程崩溃恢复和脱离父进程的后代进程测试。
- `needs-recovery` 表示尚未解决的工作。保留私有日志和备份。恢复并验证设备状态后再复用设备。
- 修改 Android 测试或构建后，在所需设备和模型可用时运行受影响设备用例。
- 需要从源码构建 LLMD APK 时，遵循[真实 LLMD 套件的 Tauri CLI 步骤](DEVELOPMENT.md#真实-llmd-套件)。
