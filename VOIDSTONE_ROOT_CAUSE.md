# 空冥石矿物生成故障定位 · MIN-13

2026-12-12，Dreaming of visiting coral trees，Minecraft 1.21.1 / NeoForge 21.1.267。对照对象为 12 月 7 日冻结候选包、当时运行探针的资源，以及当前工作区资源。原工程仅写入本报告。运行复采在独立临时副本中完成，使用既有测试代码与原概率。

**根因已定位到冻结版的幽墟矿床配置。** 三个幽墟群系的地下矿物列表都缺少 `minerals/ruins/voidstone_chamber`，包中也缺少同名 placed feature 和 configured feature。已有的空冥矿室只接受云海群系；幽墟生成到地下矿物阶段时，没有能在当地放置空冥石的入口。当前工作区已有所需的五处资源差异。用它们复采，两个种子的幽墟样区从 **0、0 格**变为 **49、33 格**。[冻结版需求记录](REQUIREMENT_TRACEABILITY.md#L101) · [历史采样](build/final-acceptance/terrain.log#L4) · [本次 61027](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/61027/generate.log#L582) · [本次 9001](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/9001/generate.log#L524)

## 四类判断

| 类别 | 判断及依据 |
|---|---|
| 矿物注册 | 方块、方块物品、矿料和精材均有注册。旧版已在云海实采空冥矿格，十二矿采掘、精准采集和两类冶炼的 GameTest 有通过记录。 |
| 矿物配置 | **直接根因。** 旧版幽墟挂接数为 0/3，缺失两份幽墟矿室定义。当前工作区为 3/3，定义和标签可以解析；新世界样区实测有矿。 |
| 世界生成 | 自定义生成器正常调用群系装饰，幽墟的其他三种区域矿在新旧两组中均有产出。矿室的高度、母岩、三维群系和保护区会筛掉部分候选；本次保留全部筛选条件仍成功生成。 |
| 测试方法 | 历史首次生成及独立重放都创建了新世界，可以排除旧区块复用导致这次双零。原探针记录幽墟分区产量，但没有要求幽墟空冥非零，因而整组生成测试可以通过。 |

## 十项检查

| 检查 | 实际路径与判定 |
|---|---|
| 1. 方块和物品注册 | `DreamMinerals.register()` 遍历包含 `voidstone` 的矿种表，注册 `voidstone_ore` 方块及其同名 BlockItem、`raw_voidstone` 矿料和 `voidstone` 精材。主类先调用该入口，再将 BLOCKS、ITEMS 接到模组事件总线。测试逐矿断言普通掉落、精准采集、熔炉和高炉。[注册循环](src/main/java/com/example/examplemod/mineral/DreamMinerals.java#L35) · [主类入口](src/main/java/com/example/examplemod/Dreamingofvisitingcoraltrees.java#L251) · [测试断言](src/main/java/com/example/examplemod/gametest/DreamMineralGameTests.java#L42) · [冻结包测试日志](build/final-acceptance/base.log#L706) |
| 2. 矿物生成器注册 | `ModFeatures.FEATURES` 使用 FEATURE 注册表，`dream_deposit` 绑定 `DreamDeposit::new`，随后注册到 modEventBus。云海与幽墟可以共享此 Feature 类型，各自的 configured feature 提供参数。[注册表](src/main/java/com/example/examplemod/worldgen/ModFeatures.java#L15) · [类型注册](src/main/java/com/example/examplemod/mineral/DreamMinerals.java#L45) · [事件总线](src/main/java/com/example/examplemod/Dreamingofvisitingcoraltrees.java#L285) · [配置编解码](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L31) |
| 3. 三个幽墟群系 | 逐个解包检查 `sunken_port`、`withered_woods`、`deep_necropolis`。冻结版在 `features[6]` 的幽墟区域矿均为玄铁、玄阴石、赤炎晶。当前源文件分别在以下位置追加了幽墟空冥矿室。[sunken_port L35](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/sunken_port.json#L35) · [withered_woods L41](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/withered_woods.json#L41) · [deep_necropolis L41](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/deep_necropolis.json#L41) |
| 4. 群系与母岩匹配 | 仅在 `citong_dream` 放置。中心和球体各格均按实际高度取得群系。幽墟标签包含上述三种群系，云海标签只含云海三群系；直接复用云海配置会被幽墟的群系检查拒绝。幽墟母岩为灵石岩层 `ling_stone`、深板岩及凝灰岩；已有煤、铁、铜矿占位时回查原始岩柱。球体任一格不可写、不合母岩或碰到预留区域都会整体退出。[群系判定](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L48) · [母岩判定](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L68) · [预留区](src/main/java/com/example/examplemod/worldgen/dream/UndergroundFixtures.java#L25) · [幽墟群系标签](src/main/resources/data/dreamingofvisitingcoraltrees/tags/worldgen/biome/minerals/ruins.json) · [云海标签](src/main/resources/data/dreamingofvisitingcoraltrees/tags/worldgen/biome/minerals/cloud.json) · [幽墟母岩](src/main/resources/data/dreamingofvisitingcoraltrees/tags/block/minerals/ruins/rock.json) |
| 5. 高度 | 矿室在 Java 中从闭区间均匀抽取中心 Y。旧云海为 −40～8，当前幽墟为 −36～0，均逐格复查高度。半径为 3，所以能容下完整球体的幽墟中心为 −33～−3；矿格可落在中心上下。placed feature 无需再指定高度。[抽高与边界](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L54) · [云海配置](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/cloud/voidstone_chamber.json) · [幽墟配置](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/voidstone_chamber.json) |
| 6. 大小与频率 | 两者均用 `chamber`，半径 3、`size=3`。矿格取自接触内腔的外壳面，每座最多 3 格。两份 placed feature 均依次执行 `count=1`、`rarity_filter`、`in_square`。云海保留 `chance=12`，当前幽墟为 `chance=8`，分别为每次放置机会的 1/12、1/8 通过概率，最终成矿还取决于整球校验。冻结版幽墟缺少该候选入口。[矿室实现](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L100) · [云海频率](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/cloud/voidstone_chamber.json) · [幽墟频率](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/ruins/voidstone_chamber.json) |
| 7. 生成阶段 | 群系数组的零基索引 6 对应 `GenerationStep.Decoration.UNDERGROUND_ORES`。区块进入 FEATURES 时，`DreamChunkGenerator.applyBiomeDecoration` 先调用父类装饰，再放宗门、剧情和探索据点。自定义地表和洞穴的处理没有跳过矿物装饰。[生成器 L75–83](src/main/java/com/example/examplemod/worldgen/dream/DreamChunkGenerator.java#L75) · [本地 21.1.267 引擎源码包](build/dream-world-qa/gradle/moddev/artifacts/neoforge-21.1.267-sources.jar) 内的 `GenerationStep.java:38`、`ChunkStatusTasks.java:154` |
| 8. NeoForge 配置 | 梦境维度 JSON 使用 `dream_basin` 并列出三种幽墟群系。其编解码器已注册；实际群系随 X、Y、Z 解析，地下可进入沉渊古墓。矿床由自有群系的 `features` 直接挂接，placed feature 引用同名 configured feature，后者使用已注册的 `dream_deposit`。冻结包内也没有为该矿另行注入的空冥 biome modifier。[维度配置](src/main/resources/data/dreamingofvisitingcoraltrees/dimension/citong_dream.json) · [生成器注册与群系解析](src/main/java/com/example/examplemod/worldgen/dream/DreamBiomeSource.java#L34) · [三维分区](src/main/java/com/example/examplemod/worldgen/dream/DreamAtlas.java#L25) |
| 9. 配置是否加载 | 历史探针日志明确列出开发环境的 classes 和 resources 路径。该 resources 目录中的三个群系和两份云海配置与冻结 JAR 对应条目逐字节一致，两份幽墟矿室定义在两处均缺失。本次临时副本的处理后资源则含完整五处改动，且实际产出幽墟空冥。没有证据指向旧包内存在正确配置却被 NeoForge 忽略。[历史加载路径](build/dream-world-qa/run-s4_sj_if/61027/generate.log#L34) · [历史运行资源](build/dream-world-qa/gradle/resources/main/data/dreamingofvisitingcoraltrees/worldgen/) · [冻结 JAR](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) |
| 10. 旧区块复用 | 脚本每批新建临时目录，每种子首次生成与 replay 各用独立世界；restart、ticks 才复用首次世界。两个种子的首次和重放四次均记录 `No existing world data, creating new world`。已有完成装饰的区块在普通重启时不会重跑本矿床，矿床代码没有加载旧区块时的补矿入口。[脚本 L31–43](tools/dream-world-qa/run.py#L31) · [61027 首次](build/dream-world-qa/run-s4_sj_if/61027/generate.log#L476) · [61027 重放](build/dream-world-qa/run-s4_sj_if/61027-replay/replay.log#L465) · [9001 首次](build/dream-world-qa/run-s4_sj_if/9001/generate.log#L465) · [9001 重放](build/dream-world-qa/run-s4_sj_if/9001-replay/replay.log#L465) |

## 两组证据的对应关系

冻结 JAR 的 SHA-256 为 `FBFAA99EB5E077D198329B6D5CE3C85CFEA59BB06D18F83E72E55D0697D887AB`。历史地形测试运行在带探针的开发环境。本次复制当前工程的源码、资源、Gradle 配置及原探针到临时目录，沿用原种子和服务器配置，分别运行 `generate`。对照两份探针构建输出，**281 个类文件全部逐字节一致**；运行资源由 1,640 个变为 1,642 个，仅三个群系内容改变、两份幽墟矿室文件新增。云海矿室及概率文件逐字节一致。[探针构建配置](tools/dream-world-qa/init.gradle) · [原执行入口](tools/dream-world-qa/run.py#L42)

| 种子 | 历史幽墟 / 云海（矿格） | 当前幽墟 / 云海（矿格） | 当前幽墟落盘抽查（X, Y, Z） |
|---|---:|---:|---|
| 61027 | 0 / 21 | **49 / 30** | `(1335, −19, 159)`。[历史云海与幽墟 L4、L10](build/final-acceptance/terrain.log#L4) · [当前 L576、L582](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/61027/generate.log#L576) |
| 9001 | 0 / 24 | **33 / 10** | `(1334, −13, 90)`。[历史云海与幽墟 L60、L66](build/final-acceptance/terrain.log#L60) · [当前 L518、L524](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/9001/generate.log#L518) |

每个数的分母都是对应地区的 121 个采样区块。幽墟以方块坐标 (1420, 160) 的 X/Z 所在区块为中心，取 11×11，即区块 X=83～93、Z=5～15；云海以 (0, 0) 为中心。探针遍历区块全部 section，逐格检查找到的矿物所属群系和高度。历史两份首次生成的 CSV 与各自独立重放的 CSV 逐字节一致。本次另读取两个新存档的 `r.2.0.mca`，上表抽查坐标所在区块状态均为 `minecraft:full`，调色板解码后的实际方块均为 `dreamingofvisitingcoraltrees:voidstone_ore`。[扫描代码](tools/dream-world-qa/java/WorldAudit.java#L117) · [历史重放 61027](build/final-acceptance/terrain.log#L57) · [历史重放 9001](build/final-acceptance/terrain.log#L113)

本次两个专服均记录 `DREAM_QA PASS generate`。原探针只对云海空冥和归墟晶核设了分区稀有矿断言，`seen.size()==12` 检查六区合计。因此 MIN-13 的判断应读取幽墟计数或坐标。本次证据证明两个幽墟样区可生成空冥石；样区没有按三个群系分别统计，也没有计算“适宜区块”分母。成长方案的“每百适宜区块幽墟至少为云海两倍”仍需单独验收。[探针断言 L143–148](tools/dream-world-qa/java/WorldAudit.java#L143) · [成长方案 L32](docs/梦墟问道/六区资源成长与探索实施方案.md#L32)

本次原始日志与坐标位于临时目录；上表保留了样本值与落盘坐标。两份 `deposits.csv` 的 SHA-256 分别为 `1B17258BB3067DF07996B28F39522B8269EE59B7C42EFF605B6709B7877A2DBE`、`E9A80BF9A6D32884A6EA3B3498AB8F6AED0209F130070396ADA00EBC0CC7B7FF`。[61027 坐标](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/61027/deposits.csv) · [9001 坐标](../../AppData/Local/Temp/voidstone-phase1-ox8qb4l4/samples/9001/deposits.csv)

## 最小修复与验收

1. **针对冻结版，修复范围为五个 JSON 文件。** 提供幽墟专属的 configured feature、placed feature，并在三个幽墟群系的 `features[6]` 各挂接一次。当前工作区已具备这五处内容，使用原有方块、Feature、幽墟母岩和群系标签即可。此次未调整任何生成概率。
2. **针对待发布包，下一步是带入现有五处资源。** 另产出有独立哈希的候选 JAR，逐个确认三个群系引用能在包内解析至幽墟矿室，并核对其输出为 `voidstone_ore`。本次实测使用带探针的开发资源，成品候选 JAR 的运行验收仍待执行。
3. **回归条件直接针对原故障。** 同种子全新存档或确定未生成的梦境区块，记录三区挂接、幽墟及云海矿格、坐标和适宜区块数。幽墟零产出时，分区断言应能报错。对相同包及种子再做独立重放；旧区块单独用于验证重启保存。只有需要评价主副产区的分布时，再按设计分母核对产量比。
