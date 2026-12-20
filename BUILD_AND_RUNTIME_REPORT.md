# 阶段 8 · 异世界构建与运行兼容性报告

2026 年 12 月 12 日 · Minecraft 1.21.1 · NeoForge 21.1.267 · Windows · Zulu JDK 21.0.13.1

**本次本地验收通过。** 四种依赖组合都实际完成了新世界专服启动、旧档副本加载、客户端进入刺桐梦境、退出后重启读档和正常关服。成品 JAR 共运行 20 次，含 8 次图形客户端、8 次普通专服和 4 次 GameTestServer。各组合均通过相同的 67 项必测用例。联网认证、局域网发现、零售启动器及长时间压力测试不在通过范围内。

## 1. 正式构建与交付物

[正式 JAR](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) · [SHA-256](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar.sha256) · [完整构建日志](qa-results/stage8/build.log) · [包内容核对](qa-results/stage8/package.log)

| 检查 | 状态 | 结果 |
|---|---|---|
| 正式配置 | PASS | 使用项目 Gradle Wrapper 9.2.1、ModDevGradle 2.0.148、Parchment 2024.11.17。复制 `src`、Wrapper 和构建配置到 `qa-results/stage8/formal`，逐文件比对 2,086 项输入。隔离清理保留了原工程 `build` 下的历史世界和日志。 |
| [数据生成](qa-results/stage8/data.log) | PASS（任务执行） | `clean runData` 退出码 0，`All providers took: 0 ms`，`written: 0`。本次没有生成新数据文件，未把这一结果当作生成内容覆盖证明。 |
| 完整构建 | PASS | `clean build` 退出码 0，7 个任务实际执行。`compileJava`、`generateModMetadata`、`processResources`、`jar`、`assemble` 均完成。`test` 为 `NO-SOURCE`，单独运行游戏测试。 |
| [编译诊断](qa-results/stage8/lint.log) | PASS，存在警告 | 正式编译无错误，有弃用提示。另用[独立输出配置](qa-results/stage8/lint.gradle)运行 `compileJava -Xlint:deprecation` 对应的编译器检查，定位 35 处，包括 `hasChunkAt`、`getLevel`、`blocksMotion` 和 `canFitInsideContainerItems`。诊断输出未用于打包。 |
| 资源与类 | PASS | 检查 ZIP 完整性和重复条目，316 个类文件及 1,874 个处理后资源与包内字节逐项一致。1,073 个 JSON / mcmeta 文件可解析。已核对元数据、特殊任务、灵脉、`RingTransactions` 和 4 个戒指 Mixin。正式包不含宿主探针。 |
| [正式工程 GameTest](qa-results/stage8/gametest.log) | PASS | 独立运行 `runGameTestServer`，67/67 必测通过。此轮使用工程源码，另见下表的成品包测试。 |

正式三次调用均使用 `gradlew.bat --offline --console=plain --no-configuration-cache --no-build-cache --warning-mode all`，依次追加 `clean runData`、`clean build`、`runGameTestServer`。使用本机已有依赖与 NeoForm 缓存。正式打包未注入测试脚本，未修改生产源码和主线。

本次产物仍为 `1.0.0`，大小 **6,674,977 字节**。已将隔离构建输出原样复制到 `build/libs` 并更新校验文件。[旧包备份](qa-results/stage8/previous/dreamingofvisitingcoraltrees-1.0.0.jar) 的哈希以 `f1ddf8d7` 开头。正式输出、交付目录和每次运行的实际加载文件均为以下 SHA-256。

```text
cc774849ae058a52c7ba27f8ec1056498f97725288325bcfb870ce6b1beb87ac
```

## 2. 成品 JAR 兼容性矩阵

每个单元格链接到该次运行的完整日志。Curios 使用 `9.6.1+1.21.1`，Jade 使用 `15.10.6+neoforge`。每次启动均通过 NeoForge `ModList` 核对两个模组是否真的加载，并读取目标模组的实际路径和哈希。安装位置为各实例的 `mods` 目录。

| 依赖组合 | 新档专服 | 旧档专服 | 客户端首次入梦 | 客户端重启 | 成品 GameTest | 重启截图 |
|---|---|---|---|---|---|---|
| 均不安装 | [PASS](qa-results/stage8/matrix/base-new.log) | [PASS](qa-results/stage8/matrix/base-legacy.log) | [PASS](qa-results/stage8/matrix/base-write.log) | [PASS](qa-results/stage8/matrix/base-read.log) | [67/67](qa-results/stage8/packed/base-test.log) | [梦境](qa-results/stage8/matrix/base-client/read-dream.png) · [戒库](qa-results/stage8/matrix/base-client/read-ring.png) |
| 仅 Curios | [PASS](qa-results/stage8/matrix/curios-new.log) | [PASS](qa-results/stage8/matrix/curios-legacy.log) | [PASS](qa-results/stage8/matrix/curios-write.log) | [PASS](qa-results/stage8/matrix/curios-read.log) | [67/67](qa-results/stage8/packed/curios-test.log) | [梦境](qa-results/stage8/matrix/curios-client/read-dream.png) · [戒库](qa-results/stage8/matrix/curios-client/read-ring.png) |
| 仅 Jade | [PASS](qa-results/stage8/matrix/jade-new.log) | [PASS](qa-results/stage8/matrix/jade-legacy.log) | [PASS](qa-results/stage8/matrix/jade-write.log) | [PASS](qa-results/stage8/matrix/jade-read.log) | [67/67](qa-results/stage8/packed/jade-test.log) | [梦境](qa-results/stage8/matrix/jade-client/read-dream.png) · [戒库](qa-results/stage8/matrix/jade-client/read-ring.png) |
| 两者同时安装 | [PASS](qa-results/stage8/matrix/both-new.log) | [PASS](qa-results/stage8/matrix/both-legacy.log) | [PASS](qa-results/stage8/matrix/both-write.log) | [PASS](qa-results/stage8/matrix/both-read.log) | [67/67](qa-results/stage8/packed/both-test.log) | [梦境](qa-results/stage8/matrix/both-client/read-dream.png) · [戒库](qa-results/stage8/matrix/both-client/read-ring.png) |

[客户端与专服退出码及耗时](qa-results/stage8/matrix/exits.txt) · [GameTest 退出码及耗时](qa-results/stage8/packed/exits.txt) · [日志、截图和 JAR 校验清单](qa-results/stage8/evidence.sha256)

## 3. 数据和稳定性

| 项目 | 状态 | 实际检查 |
|---|---|---|
| 新世界与区块 | PASS 4/4 | 专服在空目录用种子 `61027` 建档。在 `dreamingofvisitingcoraltrees:citong_dream` 区块 `[-4,-6]` 读取 `(-55,48,-83)` 的天然普通中性灵脉，半径 16。客户端收到了对应核心方块。 |
| 旧世界 | PASS 4/4 | 每组单独复制阶段 7 的 [ring-A 旧档](build/unverified-qa/retry/ring-A/ring-init.log)，排除 `session.lock`。专服用模拟连接载入原玩家 `VerifyA`，打开背包槽 9 的旧戒指，UUID 为 `c3e62dd0-3874-4c20-b47a-3599824162c7`，戒内槽 3 有 23 颗绿宝石，背包为 0。未写入原档。 |
| 图形客户端与关键系统 | PASS 8/8 | 每组新建游戏目录，通过 Quick Play 打开该组新世界的副本。首次由服务端传送到梦境。检测客户端维度、区块、灵脉核心、`RingScreen` 及槽位同步。实际执行 `specialquest status`、`lingmai`、`lingmai collect`。安装 Jade 时可见配置同步日志。 |
| 玩家存档 | PASS 4/4 | 完全退出后再启动。传送前核对房主仍在梦境、日志标记属于该组、背包已有 1 份云纹灵石矿料和 1 枚戒指。房主 UUID `8aa27bc2-e6c3-3d27-adeb-c70fd78d35ff` 前后一致。 |
| 灵脉存档 | PASS 4/4 | 探针清出核心上方两格，玩家潜行持紫水晶碎片瞄准天然核心。首次真实采集后储量 120 → 108，重启先读到 108，第二次采集成功后为 96，背包矿料 1 → 2。通过游戏命令再次消费验证记录可读。 |
| 储物戒指 | PASS 4/4 | 首次通过服务端戒库菜单写入 23 颗绿宝石，关菜单重开，重启后核对原戒 UUID、服务端槽 3、客户端槽 3 和背包余额。四个世界戒指 UUID 各不相同，均为戒内 23、背包 0。 |
| 服务器启停 | PASS | 8 次普通专服和 8 次客户端内置服均记录关服后的梦境区块保存和 `All dimensions are saved`，进程退出码均为 0。4 次成品 GameTestServer 也完成关服保存。 |

## 4. 异常与验证边界

- **在线服务未验证。** 无依赖客户端重启时 Yggdrasil 公钥请求连接超时，仅 Curios 首启时资料查询超时。专服仅绑定回环地址，使用离线模式，局域网广播出现 `No route to host`。这些情况未阻断本地读档与保存。未验证在线认证、局域网发现或远程多人连接。
- **GameTest 的戒库报错来自损坏数据测试。** [测试代码](src/main/java/com/example/examplemod/storage/StorageRingGameTests.java#L342) 主动清空数量字节，验证损坏戒库在两次加载时均被拒绝且健康戒库仍可保存。每组成品 GameTest 对应两次 `checkpoint mismatch or missing vault`。普通专服和客户端未见这一错误。正式工程 GameTest 首次启动还记录了缺少 `server.properties`，随后完成了 67 项测试。
- **其他警告。** 首次启动补齐 FML 配置，另有原版传送命令歧义、资源 `union:` 路径、山羊角音效和着色器 `Sampler2` 警告。未发现阻断本次运行的模组加载或资源错误。部分原始控制台 `SOURCE` 行的中文目录显示乱码，探针在进程内直接核对实际路径和文件哈希。
- **范围。** 使用 NeoForge ModDev 的 `forgeclientdev` 和 `forgeserverdev`，另加载独立的 `stage8qa` 测试宿主。预设 `earlyWindowControl=false`、`disableConfigWatcher=true`。测试覆盖指定版本的本地兼容性，未复验零售启动器默认配置、玩家手动使用梦门、五章全流程、全部可选模组交互或长时间运行。旧档覆盖一个历史样本。特殊任务仅验证状态查询和展示。

## 5. 复核入口

[运行脚本](tools/stage8-qa/run.py) · [宿主配置](tools/stage8-qa/build.gradle) · [专服探针](tools/stage8-qa/src/main/java/stage8qa/Probe.java) · [客户端探针](tools/stage8-qa/src/main/java/stage8qa/ClientProbe.java) · [打包检查与交付脚本](tools/stage8-qa/verify.py) · [运行证据检查](tools/stage8-qa/check.py)

在项目根目录执行 `python tools/stage8-qa/check.py` 可复核本轮 20 份运行日志、截图完整性、退出码及产物一致性，并重新生成校验清单。复跑时使用新的批次目录，例如在 JDK 21 环境运行 `python tools/stage8-qa/run.py repeat base-new base-write base-read base-legacy base-test`。将 `base` 换为 `curios`、`jade`、`both` 可复测其余组合。脚本会在测试专服目录写入 `eula=true`，仅供已接受 Minecraft EULA 的本地测试环境使用。
