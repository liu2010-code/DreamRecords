# RING-06 · 戒库写盘中断与混批恢复

2026-12-12 · Windows · Zulu JDK 21 · Minecraft 1.21.1 · NeoForge 21.1.267

> **后续更新**　单人客户端、写入故障、满背包、64 人基准与备份恢复均已复测。最新状态为 **E / PASS**。修复包及剩余边界见[风险复测报告](RING_06_RISK_REPORT.md)。以下保留首次修复的版本和结果。

**专项结论为 D / PASS，范围为隔离专服进程中断和备份交叉还原。** [阶段 7 原始对账](tools/unverified-qa/evidence/accounting.txt)中，两组混批曾让玩家直接使用 16 枚或 30 枚绿宝石，保存中断后也能使用 30 枚。修复后，混批的戒指拒绝打开，原库文件保留。已知中断自动恢复为 7 枚在背包、16 枚在戒库。完整同批备份可正常还原。[本次原始日志摘录与文件摘要](tools/unverified-qa/evidence/ring06.log)

## 修改及故障处理

- [RingKey](src/main/java/com/example/examplemod/storage/RingKey.java)、[RingVaults](src/main/java/com/example/examplemod/storage/RingVaults.java)、[RingMenu](src/main/java/com/example/examplemod/storage/RingMenu.java) 和 [RingItem](src/main/java/com/example/examplemod/storage/RingItem.java) 保持戒库 UUID，另存每次变更的检查点。戒内变化和在线背包间交戒会记录参与者。客户端只接收显示标识。戒与库版本不符时拒绝访问，保留原键，使用中英文 `ring.inconsistent` 提示。旧版双方均无检查点时允许建立新基线。
- [RingSaveMixin](src/main/java/com/example/examplemod/mixin/RingSaveMixin.java) 接入玩家保存。[RingTransactions](src/main/java/com/example/examplemod/storage/RingTransactions.java) 先发布 `.pending`，记录前后批次、原文件 SHA-256、参与者 UUID、预期玩家 NBT 和完整戒库。执行原版玩家保存，回读核对 UUID、提交标记、背包和光标，再发布戒库并移除日志。戒库及日志使用同目录临时文件、强制刷写和原子替换。独立世界保存不会提前发布尚有参与者的戒库。
- 启动时先校验全部参与者，再补写尚未提交的文件。原文件改名期间可核对 `.dat_old`。若已发布戒库，须与日志内容一致。日志冲突或整库解码失败会暂停该世界的戒库访问并保留现场。单人服还会核对房主 UUID 与提交标记，处理 `level.dat` 内嵌副本滞后。该分支未做客户端实测。
- 追加测试发现原版 `Inventory` 不含菜单光标，第一次中断只剩 11 枚。新增 [RingCursorMixin](src/main/java/com/example/examplemod/mixin/RingCursorMixin.java) 在玩家序列化时保存戒指菜单上的物品，登录时取出并按原版规则归包。已断线玩家沿用菜单关闭处理，避免重复补发。两个混入都在 [mixins.json](src/main/resources/dreamingofvisitingcoraltrees.mixins.json) 注册。

## 复测结果

[主组](build/unverified-qa/fix4.log)使用戒 `5f31cf72-7cfe-4672-94f7-db957a325ed1`。检查点 A 为 VerifyA 持戒、库内 23 枚。检查点 B 为 VerifyA 取 7 枚后交戒给 VerifyB，库内 16 枚。组合首字母表示玩家文件，第二个字母表示戒库。每次检查两个背包合计一枚戒、持有人、原 UUID、物品类型与数量。

| 场景 | 实测 | 判定 |
|---|---|---|
| AA、BB | A 持戒，0 + 23。B 持戒，A 包 7 + 库 16 | PASS × 2 |
| AB、BA | 两次尝试都被拒绝，键未改，日志报告不匹配，库文件逐字节未变。`-1` 表示未读取，不计作守恒 | PASS × 2 |
| 取 7 枚，A 文件替换后强退 | 原戒库未提交，重启后 A 持戒，7 + 16，已提交的玩家文件无需重写 | PASS |
| 完整 A 还原 | A 持戒，0 + 23 | PASS |

[扩展组](build/unverified-qa/extra3.log)和[交戒边界组](build/unverified-qa/edges4.log)从 `fix2` 的独立快照启动，原戒为 `ac931571-4907-4970-97dc-7f83cc84cfcb`。强退由隔离测试 JVM 的 `PlayerEvent.SaveToFile` 触发，校验退出码 74、日志、旧库字节和恢复结果。表内明确标出用文件副本构造的情况。

| 场景 | 实测 | 判定 |
|---|---|---|
| 12 枚在光标时强退、恢复后重启 | 两次均 A 包 12 + 库 11，B 包 0 | PASS × 2 |
| 交戒后只写完 A、恢复后重启 | 补写 B 一份，B 持唯一戒，A 包 7 + 库 16。再启动无重放 | PASS × 2 |
| 存回 7 枚后强退 | A 包 0 + 库 23 | PASS |
| 已完成日志再放回、错配日志放入其他批次 | 前者补写 0 份，7 + 16。后者锁定，原库和日志逐字节保留 | PASS × 2 |
| 阶段 7 旧档升级、再次重启 | 保留旧 UUID `c3e62dd0-3874-4c20-b47a-3599824162c7`，两次均为 0 + 23 | PASS × 2 |
| 交戒后写完 B、尚未提交戒库时强退 | 重启补写 0 份玩家文件，B 持戒，7 + 16 | PASS |
| 用真实日志分别配保存前双方文件、B 只剩 `.dat_old` 的副本 | 各补写 2 份，B 持戒，7 + 16 | PASS × 2 |
| 两名玩家同时开启各自戒库，修改后强退、恢复后重启 | A 绿宝石 7 + 16，B 钻石 4 + 15，两个 UUID 各自保持不变，双方背包没有对方物品 | PASS × 2 |

以上 6 + 9 + 5 共 **20 项专项检查通过**。另做[正常断线回归](build/unverified-qa/ringRelog.log)，调用断线回调后重登和重启各一次，戒内 11、地面 12、双方背包 0，合计 23。独立构建及 [GameTest](build/ring06/game-final.log) 成功，67 项必测全部通过。没有改动五章主线和其他四个审计项的状态。

**失败记录**　[光标修复前](build/unverified-qa/beforeCursor.log)强退后背包 0、库 11，修复后重跑已通过。新增断点时 [fix3](build/unverified-qa/fix3.log) 因探针静态字段前向引用编译失败，调整声明顺序后以 `fix4` 重跑。[edges3](build/unverified-qa/edges3/ring-handoff-both/ring-handoff-both.log) 因另一个 Gradle 实例占用相同构建目录的资源包而未启动，待其结束后以 `edges4` 重跑。两次未完成的运行均未计入通过数。旧版阶段 7 的三项失败记录保留。

## 存档升级和恢复

1. 升级前停服并整套备份世界，包括 `level.dat`、`playerdata/`、`data/dreamingofvisitingcoraltrees_storage_rings.dat` 和存在时的同名 `.pending` 文件。先在副本升级。旧版两个文件都没有版本信息时，无法追认历史混批或找回此前丢失的物品。
2. 中断后保留现场副本。使用修复版启动，匹配的 `Recovered ring checkpoint` 日志会给出补写的玩家文件数。核对背包、持戒人、库内数量，重启再查。遇 `Storage ring checkpoint mismatch`、`Inconsistent pending ring checkpoint` 或 `Ring checkpoint failed` 时停服保全现场，恢复同一时刻整套已知正常的世界。不要单删 `.pending`、拼接旧文件或手动补发。回退会丢失备份之后的进度。
3. 本次覆盖模拟玩家、专服 JVM 定点退出及文件副本还原。未实测物理断电、真实客户端和集成服、满背包恢复、硬盘写满或大服延迟。跨箱子、地面实体和其他模组的存储不在本次事务内。参与者识别会扫描在线背包和戒库，提交时同步写完整戒库和相关玩家档并回读，较大世界建议在副本测保存耗时。`.pending` 包含玩家存档，应按世界备份的权限保管。

## 复跑与构建

在项目根目录使用 PowerShell，按顺序执行。每次选用新的测试目录名。`ring_extra.py` 默认跑两组扩展，可另传 `basic` 或 `edges` 仅跑一组。两个旧档用例需要保留 `build/unverified-qa/retry/ring-A`，缺失时跳过。强退仅在隔离探针加标记的副本中触发。测试源码见 [VaultCheck](tools/unverified-qa/java/VaultCheck.java)、[run.py](tools/unverified-qa/run.py)、[check.py](tools/unverified-qa/check.py)、[ring_extra.py](tools/unverified-qa/ring_extra.py)。

```powershell
$env:JAVA_HOME='C:\Program Files\Zulu\zulu-21'
python -B tools/unverified-qa/run.py ring retest01
python -B tools/unverified-qa/ring_extra.py retest01 extra01
python -B tools/unverified-qa/run.py relogin relog01
.\gradlew.bat --offline --no-configuration-cache --project-cache-dir build/ring06/game-cache -I tools/unverified-qa/ring-game.gradle build runGameTestServer
```

[隔离构建的修复包](build/ring06/game-build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) SHA-256 为 `af03f14459bbf5cffd86a51d8ac1296250b1b10ab685db8ebbe3dab176e2860a`。已检查包内包含两个新混入和事务类，未包含专项强退探针。没有替换 `build/libs` 或正式实例。自动测试通过 Gradle 开发运行环境执行，未在正式整合包中加载该 JAR。
