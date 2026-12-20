# RING-06 剩余风险复测与恢复说明

2026-12-12 · Windows 11 · Zulu JDK 21 · Minecraft 1.21.1 · NeoForge 21.1.267

**RING-06 为 E / PASS。** 真实客户端的单人世界在写盘中断后连续两次打开同一枚戒，背包 12 枚、戒内 11 枚。专服覆盖交叉备份、交戒、文件替换失败、损坏拦截和满背包恢复。物理断电、硬盘空间耗尽和真实大服长时间运行仍未验证。性能方面已消除同轮重复写入，仍有超过一秒的慢样本。

[隔离构建 JAR](build/ring06/risk-build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) · [校验文件](build/ring06/risk-build/libs/dreamingofvisitingcoraltrees-1.0.0.jar.sha256) · [日志摘录与原始文件 SHA-256](tools/unverified-qa/evidence/ring06-risk.log) · [首次修复记录](RING_06_FIX_REPORT.md)

修复包 SHA-256 为 `17bb469f4e62822b50e01f99d53626b6ba737dd3f63a020e09d1d4eda6a70389`。

## 发生故障时的行为

- 若事务无法建立或文件提交失败，暂停本世界的戒库访问。只冻结本次事务参与者的玩家文件，阻止后续自动保存和登出覆盖恢复依据。受影响玩家收到提示并断开连接，重启前重连仍受限。关闭菜单时清除已由检查点管理的光标，避免再产生掉落物。单人服还保留原 `level.dat` 的房主副本。
- **立即停服，保留整个现场副本。** 检查剩余空间、写权限和文件占用。修复介质问题后，先在副本启动。日志尚未建立时回到上次完整保存，期间未提交的进度可能丢失。已有可核验日志时补写缺少的文件。出现 `Inconsistent pending ring checkpoint` 或备份混批时不要删除 `.pending` 或拼接玩家文件，改用同批完整备份。核对持有人和物品后再开放服务。
- 光标物品恢复时若背包放不下，剩余物品暂存到该玩家的持久化数据。每 20 刻和下次开戒时重试。未归还前暂停该玩家开戒。正常断线仍按原版菜单关闭逻辑处理，地面实体单独保存。
- 相关代码为 [RingTransactions](src/main/java/com/example/examplemod/storage/RingTransactions.java)、[RingItem](src/main/java/com/example/examplemod/storage/RingItem.java)、[RingBatchMixin](src/main/java/com/example/examplemod/mixin/RingBatchMixin.java) 和 [RingOwnerMixin](src/main/java/com/example/examplemod/mixin/RingOwnerMixin.java)。保留原版统计和进度保存。新增中英文提示与混入注册。没有改动五章、正式实例、原发行包或真实玩家存档。

## 真实客户端及专服验证

| 测试 | 操作与实测结果 |
|---|---|
| [单人客户端](build/ring06/ownerCheck.log) | `runClient` 六次启动，使用隔离世界，脚本通过实际 `RingScreen` 点击并向集成服发包。初始 23 枚。阻止创建日志后客户端收到中文断开原因，再次加载仍为 0 + 23。再拆为光标 12、戒内 11，在房主文件替换事件中断。玩家文件已变，戒库与写入前 `level.dat` 字节未变，日志存在。恢复时检测到房主内嵌副本滞后并使用已校验文件。再次启动没有重复重放。两次均为 12 + 11，戒 UUID `0f44dc3a-c17f-4a06-99d2-77ab7d0771db`。 |
| [写入失败及重开](build/ring06/faultFinal.log) | 在日志路径制造冲突，验证原玩家文件和原库未变，重启 0 + 23。用 Windows 文件共享限制分别阻止戒库、玩家文件替换，检查故障后再次保存没有覆盖现场。重启分别补写 0、1 份玩家文件，均为 7 + 16。 |
| [满背包及损坏](build/ring06/faultFinal.log) | 填满 35 个非持戒槽再拆分强退。第一次重开无法开戒、地面没有绿宝石。重启后腾出一格，开戒收回 12 枚，第三次重启仍为 12 + 11。分别截断日志、截断戒库、换入不同批次的玩家文件，均拒绝开戒，保留戒库与日志原字节。以上两行共 12 条通过记录，另有一个预期强退。 |
| [原有六项](build/ring06/riskCore.log)与[扩展十四项](build/ring06/riskMore.log) | 最终版 20/20 通过。交叉混批保持拒绝访问，交戒两端、文件改名间隙、重复重放、旧档升级和双戒重启均通过。 |
| [正常断线](build/ring06/riskLogout.log) | 重登和再次启动均为地面 12、戒内 11，两人背包均无绿宝石。 |
| [备份还原](build/ring06/backupCheck.log) | 使用真实中断副本，包含未完成日志共 30 份文件。备份、校验、还原后在专服开戒，原 UUID 不变，7 + 16。拒绝源锁已占用、覆盖已有目录、日志被截断的快照。原备份再次校验通过。 |
| [构建及 GameTest](build/ring06/risk-game.log) | 67 项必测全部通过。日志中的戒库不匹配来自故意构造的错误数据。检查隔离 JAR 包含四个戒库保存混入、事务类和双语提示，未包含强退、客户端或负载探针。实际运行采用 Gradle 开发环境。 |

**测试异常记录**　第一轮客户端断点的 `Runtime.halt(74)` 在 Windows 图形进程上由 Gradle 报告 `-1073740791`，原因未确认。第二轮将客户端启动前的 `level.dat` 用作基准，文件比较未通过。此后在拆分完成、调用保存前复制该文件。最终判据同时检查触发标记、非零退出、文件变化、日志、重启恢复及两端余额。一次客户端初始化在 NeoForge `DisplayWindow` 因 FML 配置空值退出。仅在隔离配置关闭早期窗口控制和配置监视后完成全程。这些失败未计入成功次数。

## 64 人保存基准

[优化前](build/ring06/riskBase.log)与[最终版](build/ring06/riskFinal.log)均在本机隔离专服使用 64 个模拟连接、1,024 个戒库。每组预热 4 次，记录 20 次 `PlayerList.saveAll` 墙钟时间，按排序第 10 和第 19 个样本取 P50 和 P95。下表单位为毫秒，包含原版玩家保存、统计及进度，不含区块写盘。每次变更轮流取出或存回 7 枚。重启后检查 64 个不同戒库 UUID，64 人合计 1,472 枚绿宝石。

| 本轮修改人数 | 每轮玩家文件保存事件，前 → 后 | P50，前 → 后 | P95，前 → 后 | 最大值，前 → 后 |
|---:|---:|---:|---:|---:|
| 0 | 64 → 64 | 270.7 → 281.6 | 305.3 → 811.2 | 1,049.0 → 958.8 |
| 1 | 64 → 64 | 311.6 → 315.2 | 341.5 → 330.7 | 1,473.1 → 1,336.8 |
| 64 | 127 → 64 | 537.4 → 297.8 | 912.7 → 1,185.8 | 1,414.2 → 1,520.1 |

原先第一名参与者触发整组提交后，原版循环又保存其余 63 人。现在每轮只收集一次参与者，已成功提交的玩家跳过本轮重复的 NBT 写入。最终版每轮都断言恰好 64 次玩家保存事件。全部修改时 P50 降低约 44.6%。P95 在部分组反而升高，单轮样本有限，无法断定波动原因。同步提交仍需写完整戒库和回读玩家数据，不能承诺大服无卡顿。未以异步延迟提交换取更低时延。

## 停服备份工具

[ring_snapshot.py](tools/ring_snapshot.py) 使用 Python 3.12 或以上，已在 Windows Python 3.15.2 运行。先正常停服，以下路径是示例，目标父目录须存在，备份和还原目标须为新目录。

```powershell
python -B tools/ring_snapshot.py backup 'D:\Minecraft\world' 'E:\Backups\world-01'
python -B tools/ring_snapshot.py verify 'E:\Backups\world-01'
python -B tools/ring_snapshot.py restore 'E:\Backups\world-01' 'D:\Minecraft\world-restored'
```

工具要求已开过的世界有 `session.lock`，尝试独占锁并排除该临时文件。其余文件含 `.pending`、`.dat_old` 和所有维度均按 SHA-256 校验。拒绝链接、目录联接和覆盖已有目标。快照记录文件完整性，无法判定源世界原有的逻辑错配。保留一份独立介质上的已知正常备份，妥善保管其中的玩家数据。此工具没有安装计划任务。

## 覆盖边界和复跑

没有给宿主机断电或填满系统盘。使用进程中断、文件拒绝替换和损坏副本覆盖可重复的故障点。Java 在本机 Windows 上无法按 Unix 方式同步目录，文件强制刷写和原子替换不能保证硬件掉电下的元数据持久性。Unix 目录同步路径未实测。外部容器、地面物品和第三方模组独立文件不在同一事务。旧版本无检查点时无法推断已经发生的丢失或复制。

[测试启动器](tools/unverified-qa/risk.py) 使用 [单人探针](tools/unverified-qa/owner/RingOwnerCheck.java)、[负载探针](tools/unverified-qa/risk/RingLoadCheck.java) 和 [故障探针](tools/unverified-qa/risk/RingFaultCheck.java)。测试只用 `build/unverified-qa` 内的独立副本。保留 `fix4`、`riskCore` 套件作为输入，缺失时先按首次报告运行 `run.py ring fix4`、`run.py ring riskCore`。旧档两例另需 `retry/ring-A`。每次用新的输出名，依次运行。

```powershell
$env:JAVA_HOME='C:\Program Files\Zulu\zulu-21'
python -B tools/unverified-qa/risk.py load02 load
python -B tools/unverified-qa/risk.py fault02 fault
python -B tools/unverified-qa/risk.py owner02 owner
python -B tools/unverified-qa/risk.py backup02 snapshot
python -B tools/unverified-qa/run.py ring core02
python -B tools/unverified-qa/ring_extra.py fix4 more02
python -B tools/unverified-qa/run.py relogin logout02
.\gradlew.bat --offline --no-configuration-cache --project-cache-dir build/ring06/risk-cache -I tools/unverified-qa/ring-game.gradle -PringBuild=risk-build build runGameTestServer
```
