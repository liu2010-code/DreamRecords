# MIN-13 空冥石生成修复与成品包验收

2026-12-12 · Minecraft 1.21.1 / NeoForge 21.1.267 / Java 21

**本次验收通过。** 四个固定种子各建新世界，直接加载候选 JAR。旧港、寂灭荒林、沉渊古墓在每个种子均找到完整空冥矿室。872 个幽墟适宜区块合计 101 座、303 格。按实得矿格计算，幽墟每百适宜区块 34.75 格，云海 12.57 格，前者为后者的 **2.76 倍**。设计稿的首测目标为至少两倍。[设计依据](docs/梦墟问道/六区资源成长与探索实施方案.md#L32) · [机器核验结果](build/voidstone-phase2/final/verification.json)

| 成品 | SHA-256 |
|---|---|
| [已验收候选 JAR](build/voidstone-phase2/candidate-build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) | `6EE2C55F52ABB69552E1C1D47015BCF6EDC1E4CEB1C796809EDCFC7F4CFE1BAC` |
| [12 月 7 日冻结对照 JAR](build/final-acceptance/base/mods/dreamingofvisitingcoraltrees-1.0.0.jar) | `FBFAA99EB5E077D198329B6D5CE3C85CFEA59BB06D18F83E72E55D0697D887AB` |

两包版本号相同，以哈希区分。新包独立输出，原冻结包仍可复测。加载包的专服日志可查模组文件、版本和建档记录。[构建日志](build/voidstone-phase2/build.log) · [成品加载实例](build/voidstone-phase2/runs/candidate-61027/launch.log#L72)

## 修改文件与生成行为

| 文件 | 本次处理 |
|---|---|
| [sunken_port.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/sunken_port.json)、[withered_woods.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/withered_woods.json)、[deep_necropolis.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/deep_necropolis.json) | 每个群系挂接一次幽墟矿室。阶段 1 工作区曾把新引用追加在地下矿物步骤，导致其他区域同种子矿位出现变化。本次将它放到后续地下装饰步骤 `features[7]` 中已有 `underground_fixtures` 之后。原矿物步骤及其中的特征索引保持冻结版顺序。 |
| [幽墟 placed feature](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/ruins/voidstone_chamber.json) | 每区块一次候选，稀有筛选 1/8。中心 X/Z 在本区块偏移 4～11 内均匀抽取，半径 3 的矿室完整落在本区块，距边界至少一格。 |
| [幽墟 configured feature](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/voidstone_chamber.json) | 复用幽墟群系和母岩标签及原矿石 ID。范围 Y −36～0，半径 3，每室最多 3 格。整球逐格检查母岩、群系、可写性及地下设施预留区，拒绝占用已有矿物的候选。 |
| [云海 configured feature](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/cloud/voidstone_chamber.json) | 沿用原云海矿室候选的 1/12 和原有选址，再对通过地质校验的矿室做 1/2 含矿判定；两项合计名义含矿机会为 1/24。无晶体的矿室仍保留原空腔与岩壳，以免因取消整座矿室而改变既有矿格。 |
| [DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java) | 新增可选字段 `replace_base_ores` 与 `chamber_ore_chance`。缺省值分别为 true 和 1；旧配置沿用既有分支和随机数消费。幽墟通过前者保护已有煤、铁、铜及其他矿种，云海只在原本会放晶体的位置启用后者。 |

逐条比对成品 JAR，业务差异仅为上表六个 JSON 及 `DreamDeposit` 和其 `Settings` 的两个 class 条目。方块、物品和 Feature 注册入口沿用冻结包。QA 单独编译为测试模组，游戏成品中没有探针。[注册入口](src/main/java/com/example/examplemod/mineral/DreamMinerals.java#L35) · [实测探针](tools/voidstone-qa/VoidstoneSurvey.java) · [执行脚本](tools/voidstone-qa/run.py) · [断言脚本](tools/voidstone-qa/verify.py)

## 样本规模及计数方法

固定种子为 `61027`、`9001`、`43117`、`-71237`。每个种子、每个版本均扫描 **512 个计数区块**，其中幽墟 218、云海 169、另外四个梦境区域各 25、主世界 25。候选包合计 2,048 块，对照包另有同位置的 2,048 块。外围装饰缓冲区不计入分母。下表为各批共用的区块坐标，均为 X/Z。

| 区域 | 起点及宽×深 | 四种子区块 |
|---|---|---:|
| 古仙城遗址 / 旧港 `sunken_port` | (71, −6)，9×9 | 324 |
| 寂灭荒林 `withered_woods` | (84, 29)，9×9 | 324 |
| 沉渊古墓 `deep_necropolis` | (87, 8)、(787, 8)，各 7×4 | 224 |
| 云海对照 | (−6, −6)，13×13 | 676 |
| 幽竹、寒霄、九霄、归墟 | (9, 58)、(−59, −71)、(86, −49)、(149, 63)，各 5×5 | 400 |
| 主世界 | (45, 46)，5×5 | 100 |

按漏检概率 1% 规划，各群系需要的候选数为 `ceil(log(0.01)/log(1−p))`。仅用名义概率会忽略高度、球体母岩和保护区拒绝，因此采样规划取地质接受率 25% 作为假设。幽墟用 `p=1/8×0.25`，得 **146**；云海用 `p=1/24×0.25`，得 **440**。四种子中三个幽墟群系分别达到 324、324、224，云海达到 676。该计算依赖独立机会与接受率假设，只用于确定样本量；实际通过条件是找到自然生成的矿格和矿室。

适宜区块的口径为已含目标矿室，或经扫描至少有一处允许抽取的中心可容纳合规的半径 3 母岩球。矿室以中心去重，探针核对整个球的内腔、岩壳、矿格及中心实际三维群系。矿格按其自身坐标落入样区计数。云海沿用可跨区块的旧矿室，因而边界可出现室中心在外、单格在内的情况。[扫描与去重](tools/voidstone-qa/VoidstoneSurvey.java) · [最终复跑原始清单](build/voidstone-phase2/final/)

## 实际生成结果

各单元为 **含矿矿室数 / 样区内矿格数**，每个种子独立建档。冻结包同位置的三个幽墟群系均为 0 / 0。

| 种子 | 旧港 | 寂灭荒林 | 沉渊古墓 | 云海 |
|---:|---:|---:|---:|---:|
| 61027 | 6 / 18 | 13 / 39 | 5 / 15 | 6 / 18 |
| 9001 | 6 / 18 | 9 / 27 | 7 / 21 | 10 / 31 |
| 43117 | 11 / 33 | 9 / 27 | 5 / 15 | 4 / 12 |
| −71237 | 11 / 33 | 12 / 36 | 7 / 21 | 8 / 24 |
| **合计** | **34 / 102** | **43 / 129** | **24 / 72** | **28 / 85** |

幽墟实测矿格分布在 Y −35～−1，每座 3 格。旧港、荒林、古墓分别为每百适宜区块 31.48、39.81、32.14 格。种子 9001 的云海样区内含 31 格，中心落在样区内的 10 座矿室共 30 格；矿格与矿室分别计数。[逐矿格、坐标和群系](build/voidstone-phase2/final/candidate-9001/ores.csv) · [实际矿室中心](build/voidstone-phase2/final/candidate-9001/chambers.csv) · [区块分母](build/voidstone-phase2/final/candidate-9001/chunks.csv)

## 其他矿物、旧档与重放

- **其他矿物。** 固定生成线程和区块请求顺序，成对比较冻结包与候选包中的区域、X/Y/Z、矿物 ID、实际群系。四种子合计 **474,847 个梦境非空冥矿格**全部匹配，含梦境中的原版矿。主世界 **100 个区块、35,420 个原版矿格**全部匹配，空冥石为零。该对照测量本次修复相对冻结版的影响。[四种子逐项断言](build/voidstone-phase2/final/verification.json)
- **并行生成边界。** 首次多线程对照时，种子 43117 在寒霄 (−944, 163, −1077) 出现一格煤/铁差异。只运行冻结包，从东、西两侧先请求相邻区块，同一点也分别得到煤和铁。固定生成线程及请求顺序后，各种子的两版对照均为零差异。保留这条历史生成顺序敏感记录。[冻结版东侧预加载](build/voidstone-phase2/runs/baseline-east-43117/ores.csv) · [冻结版西侧预加载](build/voidstone-phase2/runs/baseline-west-43117/ores.csv)
- **旧区块与新区块。** 复制 61027 的冻结版存档，以候选包打开。旧样区 512 块的矿格、类型、群系及矿室清单保持一致，旧幽墟没有补刷空冥。通过 region 文件位置表确认另外 190 块此前没有保存记录；在同一存档生成这批新区块后，旧港 81 块出 6 室、荒林 81 块出 4 室、古墓 28 块出 1 室。[升级后矿室清单](build/voidstone-phase2/final/upgrade-61027/chambers.csv) · [升级后逐块记录](build/voidstone-phase2/final/upgrade-61027/chunks.csv)
- **独立重放及套件。** 候选包以 61027 再建全新世界，矿格坐标、矿室中心及适宜区块清单与首次逐项一致。成品包另外通过基础配置全部 **59 项 GameTest**。[重放原始记录](build/voidstone-phase2/final/replay-61027/) · [GameTest 日志 L819](build/voidstone-phase2/gametest.log#L819)

复查可从工程根目录运行下列命令。需要 Java 21 及项目已有的 Gradle 离线依赖，输出目录须为新目录。运行器会分别启动两版成品包、核对服务器实际种子、检查旧档边界并生成 `verification.json`。调试期间有一批启动参数换行错误的试跑，实际种子与预设不符；已重跑，表中仅收录种子校验通过的批次。

```powershell
python -B tools/voidstone-qa/run.py build/final-acceptance/base/mods/dreamingofvisitingcoraltrees-1.0.0.jar build/voidstone-phase2/candidate-build/libs/dreamingofvisitingcoraltrees-1.0.0.jar build/voidstone-phase2/recheck
```
