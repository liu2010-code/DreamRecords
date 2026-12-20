# 异世界连续整改与验收记录

2026-12-13 · Minecraft 1.21.1 · NeoForge 21.1.267 · JDK 21

**V1.0 发布验收为 FAIL。** [阶段 10 冻结清单](REMAINING_ISSUES.md)中的 31 项，扣除[上一轮](ORDERED_REMEDIATION_REPORT.md)已验收的 4 项和本轮 MIN-15、SPEC-02、RELIC-10、ANCH-05、SECT-08，仍有 22 项未通过。按冻结表逐项累计，111 项 PASS，22 项 PARTIAL。此为分版本证据合计，其余 102 项沿用历史结果或本轮局部回归。本轮新增的回归用例不另计为需求。未调整五章顺序、角色境界、试炼要求或任务奖励。

|范围|状态|证据边界|
|---|---|---|
|正式构建、依赖可选性|PASS|同一份新包，4 组 GameTest、4 次专服建档、8 次客户端启动及读写。仅装 Curios 的首次退出日志检查 FAIL，独立复测 PASS。|
|M09 扩查、取消与连接隔离|PASS|同档客户端命中真实结构。专服模拟两名玩家测取消、重连和上限。未到访。|
|M08 骑缝印首帧|PASS|独立客户端复现路径通过，拍到正确首帧并完成交互。人工注入分帧延迟为 UNVERIFIED。|
|OPS-07 同角色生存|PARTIAL|同档继续至 M09 第一步。草庵现场、羽化、两项特殊任务和终局同档验收均为 UNVERIFIED。|
|OPS-10 多人稳定性|PARTIAL|断线光标保管子项 PASS。公网长时弱网、堆增长、正常步行回弹对照仍为 UNVERIFIED。|
|OPS-05 旧服联合迁移|PARTIAL|补充旧矿区重载和同角色生存档升级。缺更早真实整服、未知阶段及缺地标旧地块。|
|OPS-06 生成及传送后关服|PARTIAL|讲述者重复 UUID 修复子项 PASS。旧挂起未定位，另有 Curios 组一次退出时连接关闭异常。|
|MIN-15 保级加工、配方及纯度效果传递|PASS|结合[既有加工测试](ORE_QUALITY_REPORT.md)、本轮四组 GameTest、真实矿床来源复算和中断重载。|
|SPEC-02 稀有储物戒可由战利品或敌人掉落|PASS|`67c50ce7` 版实测两类敌人和六区宝箱表。源码专服复核首通、重复结算及重启。|
|RELIC-10 九霄浑天仪|PASS|用首通获得的器胎验证装备、消耗、冷却与重启。化神门槛由独立角色验证。|
|ANCH-05 古迹奖励与遗珍|PASS|12 张箱表共 60,000 次抽取。四处委托、交易、两人交替争领、重启和存档对账通过。|
|SECT-08 五宗设施服务|PASS|实际客户端 25 个天然岗位、69 次操作，修正扣款显示后逐次核对开窗、关窗和重启存档。|
|CULT-06 功法数据扩展|PARTIAL|第三方条目增删、冷启动及恢复通过。在线资源重载后新数值未生效。|
|GEO-10 主世界对照|PARTIAL|限制并发时两个种子的梦境开关对照完全一致。整模组卸载出现高度差，默认并发仍有波动。|

## 正式产物与测试环境

[最终 JAR](qa-results/stage12/acceptance/dreamingofvisitingcoraltrees-1.0.0.jar) 与 `build/libs` 的 SHA-256 同为 `1fad16750bbea2fdf507dd874fffd2d26c7e379a4e661b5c6023026d7c089588`。使用 `gradlew.bat --offline --no-configuration-cache --console=plain build`，见[完整构建日志](qa-results/stage12/build6.log)。本次编译命中缓存，资源处理为 `UP-TO-DATE`，重新执行 JAR 打包和校验。与[隔离项目构建](qa-results/stage12/sectCandidate/build.log)逐字节一致。[前一版构建](qa-results/stage12/build5.log)有弃用提示。Gradle 普通 `test` 为 `NO-SOURCE`。本轮没有单独执行数据生成。[中间构建失败](qa-results/stage12/build3.log)源于 `HashMap::new` 匹配两个重载，改用明确的零参数工厂后[恢复](qa-results/stage12/build4.log)。

|可选依赖|必测 GameTest|专服建档|客户端写入|重登读取|
|---|---|---|---|---|
|无|[70/70](qa-results/stage12/acceptance/none-test.log)|[PASS](qa-results/stage12/acceptance/none-new.log)|[PASS](qa-results/stage12/acceptance/none-write.log)|[PASS](qa-results/stage12/acceptance/none-read.log)|
|Curios 9.6.1|[70/70](qa-results/stage12/acceptance/curios-test.log)|[PASS](qa-results/stage12/acceptance/curios-new.log)|[PARTIAL](qa-results/stage12/acceptance/curios-write.log)|[PASS](qa-results/stage12/acceptance/curios-read.log)|
|Jade 15.10.6|[70/70](qa-results/stage12/acceptance/jade-test.log)|[PASS](qa-results/stage12/acceptance/jade-new.log)|[PASS](qa-results/stage12/acceptance/jade-write.log)|[PASS](qa-results/stage12/acceptance/jade-read.log)|
|双装|[70/70](qa-results/stage12/acceptance/both-test.log)|[PASS](qa-results/stage12/acceptance/both-new.log)|[PASS](qa-results/stage12/acceptance/both-write.log)|[PASS](qa-results/stage12/acceptance/both-read.log)|

[逐项校验](qa-results/stage12/inventoryAccepted.py)核对[16 份日志和安装包](qa-results/stage12/acceptance-matrix.json)及[退出码](qa-results/stage12/acceptance/exits.txt)。独立 QA 启动器加载正式 JAR，各组实际进入梦境。重登前后同一持有人和戒库，界面 23 颗绿宝石，灵脉由 120 降至 108，重登再取为 96，矿料由 1 到 2。均保存所有维度。每组 GameTest 各有两条戒库检查点不匹配的 ERROR。[按 UUID 和堆栈核对](qa-results/stage12/acceptedVersions.json)均来自 `unreadablePocketSurvivesHealthyVaultWrites` 故意破坏数量字节后的两次拒绝。70 项是重复在四个环境运行的同一批测试。

仅装 Curios 的[首次写入](qa-results/stage12/acceptance/curios-write.log#L125)功能断言和所有维度保存完成，退出码为 0。`Stopping!` 后两条 `LocalChannel.doWrite` 抛出 `ClosedChannelException`，因此[原日志检查](qa-results/stage12/auditAccepted.py)为 FAIL。聚合检查仍对该次日志返回失败。未见存档损失，后续读取正常。未确定关闭时仍在写入的消息来源，不能据此断定为 Curios 故障。用相同包和新实例独立[建档](qa-results/stage12/retryCurios/curios-new.log)、[写入](qa-results/stage12/retryCurios/curios-write.log)、[读取](qa-results/stage12/retryCurios/curios-read.log)，[三次复核](qa-results/stage12/retryCurios.json)均 PASS，未复现。可选性结论只覆盖启动与读写。退出稳定性仍计入 OPS-06。

本轮中间包按哈希前缀区分。`9c403b0b` 含寻址与界面修正，`b91c2540` 加入光标保管，`358366a2` 加入矿质修正。`67c50ce7` 版与 `358366a2` 的归档内容逐项比较，仅 `SiteGuide.class` 不同。[前版矩阵](qa-results/stage12/verified-matrix.json)单独保存。最新包 `1fad1675` 相对 `67c50ce7` 仅 `SectRecords.class` 内容变化。下文保留各项实测版本。

## 主线交互和多人隔离

- [任务簿](src/main/java/com/example/examplemod/quest/StoryJournal.java)仅在 M09 的 `name` 步开放[远距扩查](src/main/java/com/example/examplemod/cloudcompass/CompassSearch.java)。默认 12 圈查空后可从原中心再向外查 12 圈，略过旧内圈，默认止于 48 圈，可配至 64。这个上限是本轮实现选择。沿用最多 3 个候选检查、2 个起点加载，命中须核实结构。允许本人取消，重登后从普通查询开始。
- [原角色查询](qa-results/stage12/roadSearch.log)在北行存点普通查约 11 秒未命中，扩至 24 圈约 24 秒，得到[草庵方位](qa-results/stage12/piloting/roadSearch-signal.png) `(7352,-17720)`。提前扩查及并发重复请求被拒，取消、再次取消、重查符合预期。[远程提交被拒](qa-results/stage12/roadTemple1.log)。未证明该处最近。
- [`67c50ce7` 版专服](qa-results/stage12/clue1/clue.log)用[两名模拟玩家](qa-results/stage12/SearchCheck.java)直接调用寻址接口，仅该隔离服配置首圈 1、上限 2，复核取消互不干扰、未查询者无扩查资格、同 UUID 重连、取消后重试和上限。没有把接口测试当作两台真实客户端。
- [TrialMenu](src/main/java/com/example/examplemod/quest/TrialMenu.java)和[TrialScreen](src/main/java/com/example/examplemod/quest/TrialScreen.java)等待四项初始同步完成再呈现按钮，按同帧状态刷新。`b91c2540` 使用 B-merchant 隔离副本重走至 M08。[首帧](qa-results/stage12/trial/recoverTrial-frame1.png)左移禁用、右移和合印可用。[实际点击](qa-results/stage12/recoverTrial.log)后读交班令，取得原簿副本、未发交班令和返照录，进入 M09。副本进度未合并。
- `67c50ce7` 对应源码[主线回归](qa-results/stage12/fixed-story/story.log)覆盖四师门、三结局、双人协作、旧任务簿、继续旅行和[重启](qa-results/stage12/fixed-story/reopen.log)，使用隔离专服及模拟角色。

## 储物戒断线与重启

[RingTransactions](src/main/java/com/example/examplemod/storage/RingTransactions.java)在登出事件保存存活玩家戒指菜单光标至该角色的 `PlayerPersisted` 后清空光标，避免断线后原版菜单关闭把光标物品扔到地面。保留死亡掉落和异常冻结逻辑。[测试](tools/unverified-qa/relogin/RelogCheck.java)覆盖自动存盘、满包拒开、再断线、分批返还和重复返还。[首次](qa-results/stage12/rejoin/relog.log)及[重启](qa-results/stage12/rejoin/relog-restart.log)均为戒内 11、背包 12、旁人 0，地面 0。

[双客户端隔离开发服](qa-results/stage12/delay/server/launch.log)通过本机延迟代理，[411 批数据](qa-results/stage12/delay/delay.json)单向最低 160.01 ms，中位 166.87 ms。乙拆分后由服务器断开。甲乙背包均 0，乙待还 19，戒内 18，地面 0。复制停服世界并使用 `b91c2540` 和模拟角色[重启一次](qa-results/stage12/restart/once.log)及[两次](qa-results/stage12/restart/twice.log)，甲 0，乙 19，戒内 18，待还和地面均 0。[逐档读盘](qa-results/stage12/reconciled.json)确认总量 37，持有人、戒库和检查点匹配。未覆盖进程突然终止与延迟断线同时发生。

## 四锚讲述者和关服

[上一轮](qa-results/stage11/immediate/anchors.log)已有草庵重复 UUID 告警。本轮改前[立即停服](qa-results/stage12/instant/anchors.log)出现 1 次，[延后](qa-results/stage12/delayed/anchors.log)出现 4 次。[隔离打点](qa-results/stage12/guide-probe/anchors.log)证实第 176 刻区块实体尚未加载，添加返回成功但按 UUID 仍不可见，第 196 刻重复创建被拒绝。未观察到两个守望者同时落盘。

[初案 FAIL](qa-results/stage12/guide-ready/anchors.log)。强制要求区块可执行实体刻，会让关帝庙守卫超过 200 刻仍未出现。改为[仅等待实体数据载入](src/main/java/com/example/examplemod/heritage/SiteGuide.java#L104)，沿用现有每 20 刻巡检、固定 UUID 和死亡补位。隔离验证后合入。

|`67c50ce7` 对应源码，种子 61027|交互、补位、M01 和入梦|关服后直接核对实体文件|
|---|---|---|
|最后一次传送同刻停服|[PASS](qa-results/stage12/fixed-now/anchors.log)|[4 个唯一 UUID](qa-results/stage12/fixed-now/guide-entities.json)|
|延后 100 刻|[PASS](qa-results/stage12/fixed-later/anchors.log)|[4 个唯一 UUID](qa-results/stage12/fixed-later/guide-entities.json)|
|[关帝庙守卫死亡时保存](qa-results/stage12/fixed-persist/pending.log)，重启续办|[PASS](qa-results/stage12/fixed-persist/anchors.log)|[4 个唯一 UUID](qa-results/stage12/fixed-persist/guide-entities.json)|

[测试程序](qa-results/stage12/verifyGuides.py)核对三个世界各 4 类讲述者、存活、落盘、无重复 UUID 告警。仍有 75–140 刻落后，测试期间并行运行依赖矩阵，未做单独性能归因。不能用该结果消除旧 A-014 风险。

## 矿质和旧档

[矿床](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)按实际配置对象反查已注册的矿床 ID。在未完成的区块中持久化矿床、矿种和矿室标志，生成末期按最终地质条件取档一次，再清理临时记录。没有注册名的内联配置用群系、形状和矿种备用键。沿用上轮地质半径 16 格及大型、极品内带 11、15 格。存量已完成区块不重抽。

- [61027](qa-results/stage12/halo/order61027.json)和[9001](qa-results/stage12/halo/order9001.json)各正序、逆序、打乱及受限并发，梦境区域矿、基础矿及脉心脉纹差异 0。主世界对照分别差 166/83/13 和 859/244/136 格，不能归因于本模组或排除影响。[上版旧区块](qa-results/stage12/halo/reload-9001.json)和[本版区块](qa-results/stage12/halo/reload-61027.json)重载一致。
- 最初按样区名推断矿床会漏算重叠地层。改用隔离服记录实际来源，[独立重算](qa-results/stage12/trace.py)核对[52,626](qa-results/stage12/halo/trace-61027.json)及[52,749](qa-results/stage12/halo/trace-9001.json)格矿，重复、遗漏、来源与档位差异均为 0。177 格受灵脉影响，其中内带 28、外带 149、跨区块 116。相较上一版同种子新生成矿位不变，28,964 格品位有变化。
- [中断重载](qa-results/stage12/partial.json)在区块 `(8,0)` 的 `initialize_light` 阶段保留 34 条，续生成至 `full` 后清空，与直接生成的 34 格逐一一致。[七种子](qa-results/stage12/disk.json)合计 228,789 格天然区域矿，每矿每档各抽一例读取区域文件，48/48 相符。覆盖性抽样没有验证所有概率分布。

## GEO-10 主世界开关对照

在之前发现差异的主世界区块 `(48,-32)` 起取 8×8 区块。每个世界读取 16,384 列、6,291,456 格和地表高度。固定 2 个逻辑处理器、1 个后台线程。使用[全量正式包 67c50ce7](qa-results/stage12/terrain/9001-on/run.log)、[仅移除梦境维度 JSON 的副本](qa-results/stage12/terrain/9001-off/run.log)、[不安装本模组](qa-results/stage12/terrain/9001-plain/run.log)。三组都有 NeoForge 和同一 Java 采样探针，后两者均验证维度不存在。无模组基线[首次启动 FAIL](qa-results/stage12/terrain/61027-base/run.log)，测试探针元数据错误要求安装目标模组，虽 Gradle 返回成功却未启动服务器。只在隔离探针中改为可选依赖后[复测](qa-results/stage12/terrain/61027-plain/run.log)。[运行程序](qa-results/stage12/terrain.py)和[逐格比较](qa-results/stage12/compareTerrain.py)。

|种子|完整包原版矿格|关闭梦境后高度 / 方块状态 / 矿位差|卸载整个模组后高度 / 方块状态 / 矿位差|
|---|---:|---:|---:|
|[61027](qa-results/stage12/terrain/61027.json)|19,536|0 / 0 / 0|0 / 16,837 / 0|
|[9001](qa-results/stage12/terrain/9001.json)|22,226|0 / 0 / 0|4,595 / 25,902 / 0|

所有组合矿种及矿位一致。整模组卸载时，[方块变化](qa-results/stage12/terrain/blockChanges.json)集中在海草、海带、冰雪和空气，关闭单一梦境维度时未复现。整模组相对不安装时的地表完全一致性在 9001 样区为 FAIL。GEO-10 针对梦境增量，默认并发复测见下表。未擅改原版地表或移除古迹。

### 清源山与古迹分组

[诊断脚本](qa-results/stage12/terrainExtra.py)在独立 JAR 副本中同时移除两处清源山注入，以无模组为基线，[61027](qa-results/stage12/terrain/extra-61027.json)和[9001](qa-results/stage12/terrain/extra-9001.json)高度、矿位、全部方块差异均归零。单独关闭 `QingyuanMountainMixin` 的地表抬升后，两样区仍与正式包一致。两组之差指向 `MultiNoiseBiomeSourceMixin` 的群系注册或替换路径。没有修改正式包的清源山生成。

[进一步分离两个注入点](qa-results/stage12/biomes.py)，只替换隔离包的 `MultiNoiseBiomeSourceMixin.class`。[61027](qa-results/stage12/terrain/biomes-61027.json)和[9001](qa-results/stage12/terrain/biomes-9001.json)中，仅保留 `collectPossibleBiomes` 添加候选群系时，两组均与正式包逐格一致。仅保留 `getNoiseBiome` 位置替换时，相对无模组分别差 0 和 22 个方块状态，高度和矿位均无差异。候选集合变化足以复现主要差异。装饰索引复验见下文。

首次移除四处古迹结构集时缺少 `qingjing_avoids` 的引用目标，[错误日志](qa-results/stage12/terrain/9001-no-sites/run.log)保留，该组作废。[修正测试副本](qa-results/stage12/terrainClean.py)同时清除该标签中对已排除古迹的引用后，两个种子均与正式包逐格相同。[比较程序](qa-results/stage12/compareClean.py)。这些诊断 JAR 只能用于独立样本。

### 清源山装饰索引实测

种子 9001，受限并发。[探针](qa-results/stage12/orderProbe.py)读取主世界生成器实际使用的 `featuresPerStep`，逐项断言列表位置与 `indexMapping` 相符。[最新包](qa-results/stage12/terrain/9001-order-on/order.txt)与[仅保留候选集合的诊断包](qa-results/stage12/terrain/9001-order-list-only/order.txt)一致，[无模组](qa-results/stage12/terrain/9001-order-plain/order.txt)与[只保留位置替换的诊断包](qa-results/stage12/terrain/9001-order-position-only/order.txt)一致。[实测差异](qa-results/stage12/terrain/order-audit.json)为候选群系 53→54，特征 151→154。新增老君岩、清源山地表替换和灵树，29 项原版索引变化，包括冰刺 0→1、冷海带 92→93。第 6 步矿物索引无变化。第 7 步 `ore_infested` 为 4→5。未逐格追踪最终写入来源。仅位置替换组重复生成与上次差 22 格，本次与无模组逐格相同，上次 22 格差异不能归因于位置替换。建议先在诊断副本验证保持原版索引的方案，回归实际清源山内外、旧世界接缝及其他群系模组后再考虑改动。

### 默认并发复测

[开关各两次](qa-results/stage12/defaults.py)并[补做无模组重复基线](qa-results/stage12/plainDefault.py)。两个种子各 6 个独立新世界，未限制后台线程。[12 次记录及校验值](qa-results/stage12/terrain/default-runs.json)均正常保存退出。探针 `threads=20` 表示 JVM 可用处理器数，未实测同时执行的生成线程数。开启时额外加载一个梦境区块，关闭时仅移除维度 JSON。无模组指只保留 NeoForge 和测试探针。部分无模组复测与隔离客户端并行。

下表依次为地表高度差列数 / 方块状态差格数 / 涉矿状态差格数 / 矿位差格数。最后一列计一侧为矿另一侧非矿的格子，详见[开关比较](qa-results/stage12/compareDefault.py)和[基线比较](qa-results/stage12/comparePlainDefault.py)。

|种子|关与开|第二次关与开|两次关|两次开|两次无模组|
|---|---|---|---|---|---|
|[61027](qa-results/stage12/terrain/default-61027.json)|0 / 436 / 6 / 5|0 / 719 / 8 / 4|0 / 259 / 2 / 1|0 / 380 / 4 / 0|[0 / 383 / 8 / 4](qa-results/stage12/terrain/plain-default-61027.json)|
|[9001](qa-results/stage12/terrain/default-9001.json)|4 / 77 / 34 / 34|6 / 230 / 3 / 2|6 / 570 / 118 / 115|4 / 727 / 137 / 133|[6 / 427 / 111 / 108](qa-results/stage12/terrain/plain-default-9001.json)|

默认并发下的逐格一致性为 FAIL。同配置重建甚至无模组重复也有差异，现有样本无法量化梦境开关的独立影响，GEO-10 仍为 PARTIAL。建议记录相邻区块写入的时序并增加独立重复次数。未将受限并发的结果替代默认配置。

## ANCH-05 古迹委托、交易及唯一遗珍

沿用[天然古迹开箱证据](REQUIREMENT_TRACEABILITY.md#L58)，按[原复验条件](REMEDIATION_ROADMAP.md#L48)补测。[独立编译`67c50ce7` 对应源码](qa-results/stage12/claims.py)的[专服探针](qa-results/stage12/SiteCheck.java)使用两名模拟玩家和测试创建的讲述者。通过真实菜单接取委托，缺证拒交，隔离预置探索和隐藏标志后交付，检查重复交付、无支付拒绝和足额交易。关帝庙、开元寺、清净寺和草庵各扣除 8 铁锭、12 紫水晶碎片、6 绿宝石和 24 纸，产物增量符合配置。

[首次运行](qa-results/stage12/claims1/test.log)按普通、隐藏、宝库分层，每表调用战利品生成接口 5,000 次，共 60,000 次，未逐个创建实体箱。以单箱至少命中一次计，[88 组配置与实测](qa-results/stage12/claims1/probabilities.md)合并同物品跨奖池命中，保底全中，无唯一遗珍混入。按标准差计偏离最大的是开元寺普通箱空间灵石，配置 25%，实测 1,333/5,000 即 26.66%。抽样无法证明精确概率或经济平衡。

两名玩家轮换优先顺序，同服调用 `RelicClaims.claim`，双方重复领取及[重启后再领](qa-results/stage12/claims1/reopen.log)均保持首领者 1、另一人 0。[读盘程序](qa-results/stage12/siteRates.py)将 4 份世界 `issued`、两个玩家文件名和内部 UUID、个人收据、背包数量与两次日志逐项比对，[每人各持两件不同遗珍](qa-results/stage12/claims1/receipts.json)。未覆盖争领中突然断电。

## SPEC-02 稀有储物戒

[`67c50ce7` 版专服实测](qa-results/stage12/drop1/drop.log)使用[独立测试模组](qa-results/stage12/DropCheck.java)生成敌人，以模拟玩家造成致命伤，在掉落事件末端记录物品类型和数量后清理测试掉落。非玩家伤害作为阴性对照。六区分别读取天然生成的隐藏桶绑定的战利品表，使用不同随机种子和宝箱上下文各抽取 5000 次。样本量指战利品表调用次数。

|来源|预期物品|设定概率|命中 / 样本|观察比例|
|---|---|---:|---:|---:|
|末影人|holding_ring|1%|34 / 3000|1.13%|
|镇坛剑使|cosmos_ring|8%|90 / 1000|9.00%|
|非玩家伤害，两类敌人分别统计|无|0%|0 / 200 和 0 / 200|0%|
|云海|holding_ring|6%|303 / 5000|6.06%|
|幽竹|jade_storage_ring|6%|293 / 5000|5.86%|
|寒霄|cosmos_ring|6%|308 / 5000|6.16%|
|幽墟|void_storage_ring|6%|289 / 5000|5.78%|
|九霄|void_storage_ring|6%|291 / 5000|5.82%|
|归墟|six_seal_ring|2.5%|113 / 5000|2.26%|

[各项 95% Wilson 区间](qa-results/stage12/drop1/summary.json)均包含相应配置值。单次抽样只证实这些路径可用、物品类型符合设定，不能证明长期精确概率。

另以本轮五章回归世界副本复验[六区和首通](qa-results/stage12/full-expedition/expedition.log)。[测试代码](tools/expedition-qa/java/ExpeditionAudit.java)使用模拟角色、预置工具及供品、传送、加速模拟打坐与仪式刻和测试伤害。采掘 63 份原石完成 18 次仪式。六区守关、归墟首通和重复结算后首通戒仍为 1 枚，[重启仍为 1](qa-results/stage12/full-expedition/final.log)。守阵时序、个人见证、满包、献核、中断仪式、角色死亡和第二轮续接也通过。以上为隔离集成证据。

## RELIC-10 与 CULT-06

[浑天仪实测](qa-results/stage12/sphere1/test.log)从上述九霄首通角色的专服存档副本中读到第 11 号槽的 `armillary_sphere` 器胎。另一角色不能隔空绑定，测试副本给该角色一份同器胎以独立测门槛。元婴后期拒绝且不消耗，化神初期成功。原获奖者炼化实际器胎后，未装备不能施放。装备后韧性增加 2，独立施放消耗 26 灵气和 1 耐久，力量和急迫各 168 刻，冷却 300 刻，立即再试不扣费。[重启](qa-results/stage12/sphere1/reopen.log)仍装备、损耗 1、无残留器胎。[隔离探针](qa-results/stage12/SphereCheck.java)没有并入正式模组。RELIC-11 的视觉和音效仍单独验收。

[第三方功法探针](qa-results/stage12/PackCheck.java)使用`67c50ce7` 版、独立客户端和单独新档。测试用户名与生存档相同，存档路径不同。[新增](qa-results/stage12/pack1/add.log) `qa_school:willow` 后，太虚测试角色同时学得丹霞功法 `warming_breath`，装备外部心法，消耗 6 灵气，治疗 3，熟练度 5。将数据包 `power` 改为 5 并执行服务器资源重载后，服务端和客户端仍为 3，在线更新子项 FAIL。日志 `PACK PASS add` 只指新增及两端同步。

[重启](qa-results/stage12/pack1/restart.log)后两端读到 5。[移除条目](qa-results/stage12/pack1/remove.log)并再启动，两端查不到定义，施放返回 UNKNOWN，不扣灵气，已学、熟练度和装备 ID 保留。[恢复条目](qa-results/stage12/pack1/restore.log)后同一玩家恢复正常，治疗 5，熟练度增至 10。实现使用 [NeoForge 数据包注册表](src/main/java/com/example/examplemod/technique/Techniques.java)，这组实测只能保证重开世界后刷新。若要求在线更新，建议独立设计可重载的功法定义、版本校验和客户端同步，验收多人在场时的删改、换类和回退，暂未重构注册表。

## SECT-08 五宗设施与扣款显示

[首次客户端检查 FAIL](qa-results/stage12/visits1/run.log)，太虚演武场交差已发放 2 颗绿宝石，开窗时材料未减。测试程序改为分别检查开窗及关窗，期间[编译失败](qa-results/stage12/visits2/run.log)源于探针局部变量作用域，修正后[完整复现](qa-results/stage12/visits3/index.md)。69 次操作中有 20 次开窗时客户端委托材料或绿宝石数量滞后，关窗后与存档一致。未观察到复制。

[宗门扣款逻辑](src/main/java/com/example/examplemod/sect/SectRecords.java)之前仅扣减并标记背包变化，[会见菜单](src/main/java/com/example/examplemod/sect/SectMenu.java)本身没有玩家物品槽。现在支付成功后按变动槽向本人发送原版背包同步包，保留先检查总数、再扣款的逻辑。未改变声望、定价、产出或剧情。先在隔离副本验证再同步到项目。正式构建与测试包哈希相同。

[最新包客户端](qa-results/stage12/visits4/run.log)在独立世界用[测试程序](qa-results/stage12/StrictVisits.java)传送至驻地，预置交易材料，使用原生生成的 NPC、客户端交互及实际按钮。测试按[原条件](REMEDIATION_ROADMAP.md#L58)逐宗留存[25 处场景](qa-results/stage12/visits4/place.jpg)、[服务截图](qa-results/stage12/visits4/receipt.jpg)和[69 条原图、坐标及收据](qa-results/stage12/visits4/index.md)。演武场按现有弟子委托服务验收，未另设战斗玩法。此档与生存角色同名同 UUID，路径独立，未向生存档转移任何进度。

- 五宗分别验证零声望求学被拒、演武场接取、未读旧录交差被拒、藏书阁查阅和两轮交付。每次消耗 4 份材料，获得 10 声望及 2 颗绿宝石。
- 传功殿拜入太虚，丹霞、玄武、天衍拒绝改宗，幽墟古宗无拜师按钮。五门传承均实际学得。藏宝阁及炼丹室买药草按会员 3、非会员 4 颗绿宝石扣款。3 份甜浆果换治疗药水，卖出 4 株药草得 1 颗绿宝石。
- 开窗和关窗的 69 次断言全部通过。[重启](qa-results/stage12/visits4/restart.log)及[存档复核](qa-results/stage12/checkVisits.py)确认各宗声望 20，委托归零，主宗太虚，五门功法、五件商品、五瓶治疗药水和 7 颗绿宝石保留。[对照结果](qa-results/stage12/visits.json)中两列数量滞后由 20 次降至 0。未覆盖双端延迟下的支付同步。EXP-10 的矿质交易和设施配额仍需单独验收。

## 原角色生存与续玩

种子 `65108896479701`，角色 `cbb742cf-f623-3abf-becf-74c4b0ee719d`。从[北行档](qa-results/stage11/B-north.zip)延续，使用真实客户端按键与游戏内普通玩家命令。未用创造、发物、改境界、跳任务或死亡回滚。

1. [北行御剑](qa-results/stage12/roadTemple1.log)受地势阻挡，落在洞口附近。[重登后](qa-results/stage12/roadTemple2.log)遭苦力怕爆炸，伤害 31.82953，第三次死亡。[重生查询](qa-results/stage12/rebirth1.log)记录原掉落点 `(1769,65,-5802)`，距出生区约 6068 格。[死亡截图](qa-results/stage12/piloting/rebirth1-death.png)。
2. [徒步返程](qa-results/stage12/walkBack1.log)遇河岸，改走后[夜间再次死亡](qa-results/stage12/walkBack2.log)，位置 `(85,64,-1531)`。[再次重生](qa-results/stage12/rebirth2.log)后死亡提示指向第四次死亡点。[第三次死亡点读盘](qa-results/stage12/drops.json)确认当时仍有 22 个掉落实体，年龄 14 刻，包括飞剑、钻石镐、两枚戒和 198 份原石。均未拾回，加载后仍可能消失。地面物品与断线时戒指光标分开计算。
3. `67c50ce7` 版使用[正常渡牌](qa-results/stage12/ferryAfter.log)回到梦境渡口。太虚剑宗和 M09 1/3 保留，提示缺守阵见证、羽化印记和献核记录。未补领戒体。[再次进档潜行修炼](qa-results/stage12/quayPractice.log) 1300 刻，修为从 1063 达到 1518。[截图](qa-results/stage12/piloting/quayPractice-raised.png)。
4. [补领前存档](qa-results/stage12/B-practice.zip)在梦境 `(17.5,94,1.5)`，金丹初期、灵气 80、生命约 25.5、饱食 17、背包空、累计死亡 4。[归档核对](qa-results/stage12/B-practice.json)共 176 个文件，游戏模式 0，作弊关闭。实际工作档为 `qa-results/stage12/piloting/saves/survival`。已正常退出。
5. 换入 `1fad1675` 前对上述 176 个文件逐一比对。原角色在渡口使用任务簿开放的普通玩家交互[两次补领](qa-results/stage12/quayHold.log)，背包由空变为一枚留舱戒，第二次无新增。[重登](qa-results/stage12/quayReopen.log)及[小步移动](qa-results/stage12/quayStep.log)后仍只有一枚。几次右键命中实体，均未打开舱格。[向西侧移](qa-results/stage12/quaySide.log)后成功打开[留舱戒九格](qa-results/stage12/piloting/quaySide-opened.png)，均为空。此测试仅覆盖持有时的重复补领，未验证原地面戒体回收后的数量。第 126 刻记录 `explosion.player` 伤害 1，来源实体未确认。
6. [最新续玩存档](qa-results/stage12/B-quaySide.zip)及[校验记录](qa-results/stage12/B-quaySide.json)共 176 个文件。角色仍在梦境渡口 `(14.76,94,1.70)`，金丹初期、修为 1518、灵气 80、生命约 24.5、饱食 17、累计死亡 4，背包只有留舱戒。M09 1/3。已正常退出。

## 后续验收顺序

先从当前渡口正常筹备食物和原石。下一次突破需在錾制石砖上手持足量原石完成仪式。回收旧物应以第三次死亡点为准。抵达草庵后与石台守望者互动，按任务簿继续，记录现场、选择和重登状态。两项特殊任务、羽化、终局试炼和奖励沿用[原生存验收要求](SURVIVAL_PLAYTHROUGH_REPORT.md)。继续保留真实历史整服、双端关服、长时多人网络、默认并发差异归因及[冻结清单](REMAINING_ISSUES.md)其余未关闭项。

## 剩余 22 项与复验条件

原编号及名称沿用冻结表，未覆盖的条件继续保留。

|编号|需求|状态|尚需验收|
|---|---|---|---|
|GEO-10|不改变主世界原版矿位及地形|PARTIAL|已分离候选集合效应，无模组重复生成也有波动。验证已记录的 29 项索引变化与邻区块写入顺序，扩大对照，核对默认并发下原版矿位和地表差异。|
|CULT-10|长期成长曲线和不同功法法宝流派的战斗平衡|PARTIAL|至少两份默认资源计时流程，记录各阶段成本，按流派和配装重复普通难度对战，报告胜负样本、耗时和高阶上界。|
|OPS-07|单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局|PARTIAL|同一角色 M09 现场至五章终局、羽化和两项特殊任务，保留生存证据。|
|OPS-10|多小时真实多人探索、内存趋势、高延迟及事务中途掉线|PARTIAL|持续运行双端真实探索和弱网组合，静置后复测堆，排查正常移动回弹。|
|GEO-08|洞厅、地下河湖、矿道遗迹与封印空间可探索|PARTIAL|六处洞厅逐处核对水体、植被、敌人、箱子与矿道或封印空间的重叠样本，重访后一次性内容保持已领取状态。|
|GEO-11|群系专属植被、天气氛围和天空具有可辨识差异|PARTIAL|为十五个群系逐个留存对应天气下的实景，对照设计验收植被、天空与环境特效的辨识度。|
|EXP-07|六域所列稀有材料、区域工艺和主线线索按指定路线取得|PARTIAL|以同一张逐区清单走完六条指定材料、工艺与剧情线索路线，记录每站取得物、配方或解锁。幽墟矿床引用 MIN-13 的结果。|
|EXP-08|每区的专属灵兽、隐藏 NPC、个人谜题、成就和章节交叉线索|PARTIAL|逐区完成专属灵兽、隐藏人物、个人谜题、成就和章节证词，核对个人首次、重访和第二玩家的结算。使用原矩阵第 283–288 行六区明细。|
|EXP-10|区域生产和交易读矿质、设施权限、配额与贡献|PARTIAL|实测鉴定矿分档定价、设施权限、配额和贡献换勘探图，记录越权及超额被拒、交易前后账目。|
|EXP-11|跨区域资源平衡、额外八种子、概率模拟和生存收集时间|PARTIAL|复测历史两种子并增加至少八个独立种子，各类概率模拟至少十万次，报告适宜区块、稀有档置信区间、双人共享开采与实际工时。按草案首测云海首戒 10–20 分钟、幽墟空冥采矿或解谜 15–30 分钟。|
|CULT-06|数据驱动扩展功法，无职业或灵根锁定|PARTIAL|复核在线功法重载的预期及多人同步。当前重开世界后生效。|
|RELIC-11|重要法宝专属图标、模型、特效、音效与数据扩展|PARTIAL|客户端逐件核对七器图标、模型、音效和粒子，新增一件数据包法宝后实测加载、装备及表现。|
|QUEST-23|三种结局、回听旧页及通关后继续探索|PARTIAL|逐个结局签名、回听和再入梦，保存对应尾声布景与回放截图，重登核对个人结局与去重。|
|QUEST-26|关键人物、证物与视觉交接，静音、灰度及可读性|PARTIAL|将关键人物及证物逐件对到交接稿和游戏场景，在静音、灰度、大字号下完成关键交互并记录可读性。|
|ART-06|辅助工艺与境界、功法、法宝、任务联动|PARTIAL|按设计列出炼丹、灵兽、阵法、洞府与境界、功法、法宝、任务的适用组合，逐格验证增益、耗尽停用及委托去重。|
|OPS-05|更早历史服联合迁移、旧地块缺地标时可续剧情|PARTIAL|用更早整服存档覆盖旧声望、未知阶段和已生成缺地标地块，升级并再重启，核对联合账目、剧情续接和奖励。|
|OPS-06|生成、传送后安全关服|PARTIAL|跟踪 Curios 组退出时的本地连接关闭异常。在两台真实客户端复测四锚后退出、释放加载票与关服时序，超时保留线程栈，确认再次登录。|
|SPEC-01|生成参数、成长数值支持配置及数据包调整|PARTIAL|列出设计要求可调的数值，更改配置或数据包，在新世界、旧世界新区块和已生成地块分别核对预期值与存档。|
|SPEC-03|剧情六站 R1–R6、潮相影响通路与场景反馈|PARTIAL|逐站记录 R1–R6 高低潮的通路与物理反馈，退潮重返并核对角色步骤与场景。|
|SPEC-04|逐件视觉参考、模型和手持效果先经交接再制作|PARTIAL|逐件建立定稿、制作时间、游戏模型与手持表现的对应，实拍飞剑和斧门动态并按参考稿验收。|
|SPEC-05|单人旧档已探古迹、已办委托或遗珍未领仍能进入主线|PARTIAL|以天然旧角色覆盖已探、已办委托、遗珍未领组合及原址被阻，验证外围引导、可交互站位、M01 续接与奖励去重。|
|SPEC-06|六区怪物难度、生态与退路按群系区分|PARTIAL|对 B01–B15 逐群系核对专属敌人行为、遭遇密度、安全退路，记录难度、装备与重复观察结果。|
