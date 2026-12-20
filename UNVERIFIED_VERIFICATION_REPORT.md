# 阶段 7 · 五项未验证功能专项测试

2026-12-12 · Minecraft 1.21.1 · NeoForge 21.1.267 · Zulu JDK 21 · Windows 本地隔离专服

> **后续更新（2026-12-12）**　RING-06 经授权修复，隔离专服专项复测为 **PASS**。详见[修复报告](RING_06_FIX_REPORT.md)和[单人客户端及故障复测 E / PASS](RING_06_RISK_REPORT.md)。以下统计、失败样本和建议保留阶段 7 原始结果。

**4 项 PARTIAL，1 项 FAIL，0 项 PASS，0 项 UNVERIFIED。** 最高风险是戒库跨文件保存。23 枚绿宝石在保存中断后变为 30 枚，交叉恢复还出现了 16 枚的结果。建议暂缓放行这一项，停服后整套备份和恢复世界。下文仅提交修复方案，未修改玩法、主线、正式资源或存档格式。

| 编号 | 第二轮需求原名 | 阶段 7 | 本轮判定依据 |
|---|---|---|---|
| [GEO-10](#geo-10) | 不改变主世界原版矿位及地形 | PARTIAL | 限制并发的两轮对照逐格一致。默认并发的同配置复测也出现矿位差异，无法单独归因于梦境。 |
| [CULT-10](#cult-10) | 长期成长曲线和不同功法法宝流派的战斗平衡 | PARTIAL | 20 次加速突破、18 次固定靶施法。缺两份默认资源计时和分流派对战样本。 |
| [RING-06](#ring-06) | 写盘过程中异常退出、不同时间点库存与戒库混用 | **FAIL** | 混用两种检查点和保存中断共 3 例不守恒，仍能正常开戒。 |
| [OPS-07](#ops-07) | 单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局 | PARTIAL | 脚本贯通五章、六域、羽化及重启。自然发现、自筹和战斗仍有辅助。 |
| [OPS-10](#ops-10) | 多小时真实多人探索、内存趋势、高延迟及事务中途掉线 | PARTIAL | 四路区块票、两名模拟玩家断线回调及重启对账已执行。缺多小时实机联机和弱网。 |

## 口径与证据

核对了[工程审计](AUDIT_REPORT.md)、[第二轮核查及追踪矩阵](REQUIREMENT_TRACEABILITY.md)和[路线图原验收条件](REMEDIATION_ROADMAP.md#L84)。第二轮 11 项 UNVERIFIED 中，6 项当时只有设计，本次取另外 5 项已有实现的需求，原矩阵行号依次为 79、143、157、257、260。保留 2026-12-07 冻结统计和各行旧判定。阶段 7 测试对象为阶段 6 后的工作区源码，结论不追溯到冻结 JAR。

使用 [Gradle 隔离配置](tools/unverified-qa/init.gradle) 和 [运行器](tools/unverified-qa/run.py)。专服仅监听回环地址，普通难度、生存模式、视距与模拟距离均为 3，默认种子 61027。所有世界均为专用新档或其副本。模拟玩家使用 `GameTestPlayers` 的嵌入连接。本轮最高为 D 级服务端证据，真人和真实客户端场次均为 0。脚本中的 PASS 只代表对应断言。所有“人工复测”均未执行。

[38 份运行日志的关键行与原文件 SHA-256](tools/unverified-qa/evidence/selected.log)包含失败尝试。原始日志相对目录为 `build/unverified-qa/`，清理构建目录前请保留需要的世界副本和逐格导出。下文 Java 路径以 [src/main/java/com/example/examplemod/](src/main/java/com/example/examplemod/) 为根，数据以 [src/main/resources/data/dreamingofvisitingcoraltrees/](src/main/resources/data/dreamingofvisitingcoraltrees/) 为根，客户端资源以 [src/main/resources/assets/dreamingofvisitingcoraltrees/](src/main/resources/assets/dreamingofvisitingcoraltrees/) 为根。

## GEO-10

**实现与资源**　`dimension/citong_dream.json` 将梦境绑定到 `dream_basin`。`worldgen/dream/DreamChunkGenerator.java` 负责梦境填充和装饰。`mineral/DreamDeposit.java`、`worldgen/dream/NaturalSpiritVeins.java` 在生成前核对梦境维度，前者还检查矿种群系标签，如 `tags/worldgen/biome/minerals/cloud.json`。`mixin/QingyuanMountainMixin.java`、`worldgen/biome/qingyuan_shan.json` 与古迹属于既有主世界改动，两个对照组均保留。

**G1 开关对照，G2 同配置复测**　[TerrainCheck.java](tools/unverified-qa/java/TerrainCheck.java) 在关闭组仅从测试资源排除 `dimension/citong_dream.json`，开启组确认维度存在并加载梦境区块 `(145,64)`。两组都校验开关，再采集主世界。每个种子取区块起点 `(233,-180)`、`(-220,310)`、`(170,195)`、`(-74,-129)`，每处 2×2 区块。每世界共 4,096 列、1,572,864 格，Y 为 −64 至 319。比较同坐标 `WORLD_SURFACE`、完整方块状态及原版 `*_ore`。矿位差计矿与非矿的互换，矿态差另含矿种或方块状态变化。预期各项均为 0。

表内依次为**高度差列数 / 状态差格数 / 矿态差格数 / 矿位差格数**。每行四个新世界，两种线程配置合计 16 个世界。[默认并发明细](tools/unverified-qa/evidence/parallel.jsonl) · [受控明细](tools/unverified-qa/evidence/controlled.jsonl)

| 配置与种子 | 第一次关/开 | 第二次关/开 | 两次关/关 | 两次开/开 |
|---|---|---|---|---|
| 默认 61027 | 3/7/0/0 | 0/27/1/0 | 3/7/0/0 | 0/27/1/0 |
| 默认 9001 | 0/25/0/0 | 62/228/5/5 | 0/33/5/5 | 62/226/0/0 |
| 限制并发 61027 | 0/0/0/0 | 0/0/0/0 | 0/0/0/0 | 0/0/0/0 |
| 限制并发 9001 | 0/0/0/0 | 0/0/0/0 | 0/0/0/0 | 0/0/0/0 |

限制并发参数为 `-XX:ActiveProcessorCount=2 -Dmax.bg.threads=1`，两种子每世界分别有 6,135 和 7,013 格原版矿。默认并发下，61027 的 `(-3516,-1,4975)` 在铜矿与深层铜矿之间变化，开/开也发生。9001 的 5 格位于 X=2733–2735、Y=9–10、Z=3151，砂砾与铜矿互换，关/关也出现在相同坐标。可确认默认配置重复生成存在变动，具体生成步骤及其与调度的因果关系尚未定位。此次开关仅隔离维度注册和使用，未卸载全部梦境代码。**判 PARTIAL**。

**人工复测**　同版本和种子新建关、开两组，维持古迹和清源山配置。各自按同一路线加载样区及周边，等待邻块生成稳定后停服复读。复查上述坐标并加测不同群系和区块交界。保留同开关重复组、种子、配置和方块导出。若同组稳定而跨组持续偏差，先定位到具体生成步骤再提修复。

## CULT-10

**实现与资源**　`cultivation/CultivationConfig.java`、`cultivation/Cultivation.java`、`cultivation/BreakthroughRitual.java` 定义修为、灵气和仪式成本。每 20 刻落地潜行可修炼，洞府、灵脉可加成。`technique/Techniques.java` 计算基础威力、熟练度整数除以 25 的增量及联动。`relic/Relics.java` 以基础威力加等级减一、每进阶 5、每铭纹 2 和联动加成计威力，灵气最低 1。数据在 `dreamingofvisitingcoraltrees/relic/tide_needle.json`、`dreamingofvisitingcoraltrees/relic/storm_fan.json` 和 `dreamingofvisitingcoraltrees/technique/thunder_finger.json`。`exploration/SanctuaryBattle.java` 的归墟战每 100 刻有脉冲周期，半血后切换范围，固定靶无法测走位和生存。

**C1 成长与封顶**　[BalanceCheck.java](tools/unverified-qa/balance/BalanceCheck.java) 创建默认数值角色，预置三条羽化资格。每次推进 20 玩家刻并调用修炼处理器，修为和灵气达标后直接调用突破，检查每次只晋一阶及封顶拒绝。20 次晋阶均符合预期。下表为累计模拟修炼秒及按每阶公式求和的祭材需求，未在此用例实际扣材。没有计入移动、采集、任务、每次 80 刻的仪式或失败成本。

| 到达 | 筑基初 | 金丹初 | 元婴初 | 化神初 | 婴变初 | 羽化初 | 羽化中 | 羽化后 |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| 修炼秒 | 180 | 630 | 1,350 | 2,340 | 3,600 | 5,130 | 5,700 | 6,300 |
| 祭材 | 3 | 9 | 18 | 30 | 45 | 63 | 70 | 77 |

**C2 流派与联动**　羽化后期读取八件法宝三组数值。选两件攻击法宝，各以初始、五级满进阶全铭纹、再装备紫霆指三种配装，向前方 3 格、200 生命的无 AI 僵尸各施法 3 次。每次重置目标血量、无敌时间、灵气和法宝状态，验证扣气、有效掉血与立即再按的冷却。18 次均命中，18 次复按均被拒绝。每组 3 次相同，表内为**面板威力 / 实扣灵气 / 实际掉血**，掉血取三位小数。[原始数值与每阶耗时](build/unverified-qa/balance/balance.log)

| 法宝 | 初始 | 满进阶全铭纹 | 再装备紫霆指 |
|---|---|---|---|
| 分潮针 | 5 / 4 / 4.920 | 51 / 4 / 50.184 | 53 / 3 / 52.152 |
| 引霆扇 | 12 / 22 / 11.808 | 30 / 22 / 29.520 | 34 / 17 / 33.456 |

高阶分潮针在这组单目标测试中伤害更高且耗气更低。两件法宝分别有 6 和 2 次进阶空间。范围收益、完整冷却周期、获取成本和普通难度胜率未经验证，暂不调数值。**判 PARTIAL**。

**人工复测**　至少两名新角色分别用默认资源完整计时，逐阶记墙钟、修炼加成、祭材、装备及失败损失。普通难度下固定境界、护甲、消耗品预算和同一守关目标，分别测试分潮针、引霆扇及防御回复配装，切换有无联动。建议每组 10 战并轮换顺序，保留胜负、耗时、伤害、耗气和死亡原因。另测满级单体及群体上界。原需求没有胜率阈值，需用实测分布评审平衡。

## RING-06

**实现与资源**　`storage/StorageRings.java` 注册 `six_seal_ring`。`storage/RingKey.java` 存 UUID 和 `bound` 标志，表示服务端认可的戒库键，不绑定固定玩家。`storage/RingItem.java`、`storage/RingMenu.java` 核对持戒槽、独占访问和当前菜单。`storage/RingVaults.java` 通过主世界 `SavedData` 管理戒库。客户端资源为 `models/item/six_seal_ring.json`、`textures/item/expeditions/six_seal_ring.png`。交付来自 `exploration/Expeditions.java`。持久化对应 `world/playerdata/<玩家 UUID>.dat` 和 `world/data/dreamingofvisitingcoraltrees_storage_rings.dat`，没有单独的事务配置资源。

**R1 同批与交叉恢复**　[VaultCheck.java](tools/unverified-qa/java/VaultCheck.java) 建立检查点 A，VerifyA 背包槽 9 持戒，库槽 3 有 23 枚绿宝石。复制完整 A，取 7 枚到 VerifyA 背包并把戒转交 VerifyB，正常保存为 B。每个组合用独立副本启动，首字母代表两人的玩家数据，次字母代表戒库。预期同批保持 23，混批能拒绝或恢复到一致状态。

**R2 写盘中断与恢复**　从 A 副本取 7 枚，不交戒。调用 `saveEverything`，在 VerifyA 的 `PlayerEvent.SaveToFile` 回调中仅终止有专用标记的测试服 JVM，观察到[预期退出码 74](build/unverified-qa/retry/ring-interrupted/ring-crash.log)。运行器核对中断后戒库文件与原 A 逐字节相同。再以中断档副本重启，另从完整 A 副本重启对照。覆盖跨文件写盘窗口，未做物理断电或单个 NBT 文件撕裂实验。

| 重启输入 | 持戒人 | A 背包 | B 背包 | 戒库 | 合计 | 对账 |
|---|---|---:|---:|---:|---:|---|
| AA | VerifyA | 0 | 0 | 23 | 23 | PASS |
| BB | VerifyB | 7 | 0 | 16 | 23 | PASS |
| AB | VerifyA | 0 | 0 | 16 | 16 | FAIL，少 7 |
| BA | VerifyB | 7 | 0 | 23 | 30 | FAIL，多 7 |
| 写盘中断 | VerifyA | 7 | 0 | 23 | 30 | FAIL，多 7 |
| 完整 A 还原 | VerifyA | 0 | 0 | 23 | 23 | PASS，人工选择一致备份 |

所有副本在两个指定持戒槽共发现一枚戒，UUID 均为 `c3e62dd0-3874-4c20-b47a-3599824162c7`，`bound=true` 且 `opened=true`。[对账结果](tools/unverified-qa/evidence/accounting.txt) · [检查器](tools/unverified-qa/check.py) 返回非零并列出 AB、BA、recover。**判 FAIL**。

**根因**　核对本地 NeoForge 源码包中 `MinecraftServer.saveEverything` 和 `PlayerDataStorage.save`，玩家文件先替换并触发保存事件，世界数据随后保存。取出物品同时改变背包和戒库，两者不能原子提交。`RingVaults.resolve` 能拒绝缺失的戒库，但有效 UUID 即可匹配旧内容，缺少双方共同的事务记录。菜单互斥无法区分两个合法检查点。

**建议方案，待确认后实施**

1. 近期停服后整套备份与还原。遇异常先保全副本并隔离涉事戒库，禁止拼接不同批次或自动补发。完整 A 恢复会回退该检查点之后的进度。
2. 对物品转移和交戒建立持久化事务记录。写入操作编号、戒 UUID、涉及的玩家 UUID、前后版本和明细，再提交对应玩家及戒库变更。让双方文件都能核对版本，记录完成后才清理日志。
3. 启动或访问时检查版本。已知中断可幂等重放或回退，无法确认的混批拒绝访问、提示恢复一致快照。旧档先备份并建立一致基线，不根据存量猜测缺失物品。
4. 复跑本表，增加反向存入、交戒双方各自保存前后、连续重启两次和多人同时操作。要求物品不增不减，持有人唯一且无重复补偿。

**人工复测**　只在独立测试服中用两名玩家按 R1 建 A、B，逐份停服复制，以客户端核对持戒人、背包、戒内和掉落。用 R2 的定点探针建立中断副本，登录后检查异常提示、读写权限及再次重启后的总量。不要中断正式服。

**早期运行失败**　首次 B 在加载 `CreativeRingMixin` 时出现 [ClassNotFoundException](build/unverified-qa/ring-B/ring-transfer.log)，未进入用例。并行构建共享项目缓存时出现类输出缺失，按套件隔离项目缓存后全部使用 `retry/` 重跑。该启动错误不计作物品对账失败。

## OPS-07

**实现与资源**　`quest/Story.java` 注册五章，`quest/StoryActions.java` 和 `quest/Ledger.java` 核对当前步骤、目标位置、选项、署名和个人进度。`cultivation/Cultivation.java`、`cultivation/BreakthroughRitual.java` 管理修炼及开坛。`exploration/Sanctuary.java`、`exploration/Expeditions.java`、`exploration/SanctuaryBattle.java` 管理六域资格、守关和印记。`quest/SpecialQuests.java` 在婴变后期晋羽化初期检查见证、催印、献核。资源为 `worldgen/structure/guandi_temple.json`、`worldgen/structure/kaiyuan_temple.json`、`worldgen/structure/caoan.json`、`worldgen/structure/qingjing_mosque.json`、`structure/expeditions/abyss.nbt`、`recipe/minerals/ascension_seal.json`。

| 用例与预期 | 本轮观察 | 证据 |
|---|---|---|
| S1 四处自然古迹均可经讲述者接续 M01 并入梦 | 4 处均成功，讲述者死亡后补位并可提交。独立世界、不同模拟角色，脚本定位并加载区块。 | [NaturalAnchorAudit](tools/quest-qa/java/NaturalAnchorAudit.java) · [日志](build/unverified-qa/anchors/anchors.log) |
| S2 主线完成并重启保留结局署名 | 四师承、三结局、双人自愿协作、重登及重启断言通过。 | [VoyageAudit](tools/quest-qa/java/VoyageAudit.java) · [首轮](build/unverified-qa/story/story.log) · [重启](build/unverified-qa/story/reopen.log) |
| S3 同档角色续做六域和羽化，重启验证印记与轮值 | 延用 `VoyageC`，六域均有回执，实际采得 63 份祭材，完成 18 次成功仪式后余 0。守阵、献核、仪式中断重试、重复奖励检查及第二轮重启续做通过。 | [ExpeditionAudit](tools/expedition-qa/java/ExpeditionAudit.java) · [SpecialQuestAudit](tools/expedition-qa/java/SpecialQuestAudit.java) · [过程](build/unverified-qa/story/expedition.log) · [重启](build/unverified-qa/story/final.log) |

脚本提供钻石镐、工作位置、部分供物和失败仪式额外材料，加速修炼与轮值，直接定位场景，调用 2,000 点伤害解决守关战。63 份只计成功仪式链。S1 与 S2 用不同世界，无法合并为一份新角色无辅助通关记录。**判 PARTIAL**。

**人工复测**

1. 普通难度新建默认生存世界，单人、单 UUID、默认配置。记录种子、初始背包和开局时间。禁用定位、传送、赠物、改档、额外角色协作和加速。
2. 自然寻找古迹并入梦。沿五章“梦入仙域、仙门寻道、幽墟往事、九霄问道、归墟渡劫”完成 M01–M15，记录各章时间、师承、选择与署名。中途退出后验证能从原节点继续。
3. 自采并制作装备、祭材和供物。取得前五印并达到婴变后期，在归墟六印镇潮坛用潮灯草完成真实守关。按[阶段 6 流程](SPECIAL_QUEST_REPORT.md)完成守阵见证、制印催印、献核和羽化突破。记录战败、死亡、补给和重试成本。
4. 在同一档重登并重启复查署名、六印、境界及首通奖励。保留逐段时间、材料收支和终局画面。全流程无需外部补给或管理员介入才满足该项。

## OPS-10

**实现与资源**　`worldgen/dream/DreamChunkGenerator.java` 承接探索生成。`storage/RingClick.java`、`storage/RingMenu.java` 校验当前玩家、菜单会话和输入顺序，`storage/RingVaults.java` 保存库内容。`cultivation/RealmCombat.java` 将飞行实体注册为不存盘，`cultivation/SwordFlight.java` 检查骑乘者、所有者和灵气，失去有效乘客时移除。资源为 `dimension/citong_dream.json`、`recipe/jade_flying_sword.json`、`recipe/holding_ring.json` 和客户端 `models/item/six_seal_ring.json`。本轮对账用六印戒。

**N1 短时负载**　[SoakProbe.java](tools/network-qa/SoakProbe.java) 每 20 刻调度四路梦境区块票，连续 2,400 刻，未启用冲刺，约两分钟，0 真人。预期请求全部加载并排空。末窗口记录 476/480，随后同刻尾检达到 480/480，额外等待 0 刻。[专服记录](build/unverified-qa/soak/soak.log)

| 截止刻 | 窗口 p95 毫秒 | 峰值毫秒 | 大于 50 毫秒的样本 | 堆使用 / 已提交 MiB |
|---:|---:|---:|---:|---:|
| 600 | 20.4497 | 61.6676 | 1 | 532 / 674 |
| 1,200 | 14.9109 | 35.9251 | 0 | 566 / 716 |
| 1,800 | 19.1517 | 45.4158 | 0 | 502 / 748 |
| 2,400 | 15.2578 | 32.7140 | 0 | 496 / 760 |

同机其他测试有重叠，数据只描述本次运行。短时堆使用回落不足以排除泄漏，已提交堆增长也不足以认定泄漏。

**N2 操作中断、重连、重启**　[RelogCheck.java](tools/unverified-qa/relogin/RelogCheck.java) 用两个不同 UUID。甲在戒库右键平分 23 枚绿宝石，光标 12、库内 11，尚未放下。乙预置筑基及飞剑，成功起飞并推进 5 次飞行更新。服务端调用两人的 `onDisconnect`，随后原身份重连。预期旧菜单失效、飞行实体移除、物品总量守恒、角色间无转移。

- [首次检查](build/unverified-qa/relogin/relog.log)只调用玩家列表移除，以背包应有 12 枚作断言，实测为 0。该断言漏计地面掉落。改用实际断线回调后，光标清空，地面 12 枚。`AbstractContainerMenu.removed` 在玩家已断开时会丢下光标物品。
- [第二次重启](build/unverified-qa/callback/relogin/relog-restart.log)在启动事件立刻扫描已加载实体，得 0 枚掉落。只读解压该副本 `world/entities/r.0.0.mca` 第 34 号区块记录，确认 `minecraft:emerald` 数量 12 已写入。启动时过早采样造成误判。
- [最终重连](build/unverified-qa/delayed/relogin/relog.log)及[重启第 40 刻](build/unverified-qa/delayed/relogin/relog-restart.log)均为库 11、甲包 0、地面 12、乙包 0，合计 23。旧菜单不可用，飞行实体移除，乙有一把飞剑且未骑乘。地面掉落仍有被拾取或自然消失的风险。此次只触发服务端回调，未模拟真实链路延迟或丢包。

**人工复测**　建议至少 2 个真实客户端连续 3 小时，先用正常网络建立基线，再在隔离测试网络按实测往返时延 150/300 毫秒、丢包 1%/3% 分组，记录实际网络条件。分头探索未生成区块并交叉换维，每分钟采集在线数、区块积压、刻耗时分位数、堆用量、GC 后存活量及停顿。分别在起飞、空中、落地、戒库取放未完成和交戒时断开一端，另一端继续。重登与停服重启后核对两人背包、光标、地面、戒库 UUID、飞行实体、灵气和任务进度。保留断线前后连续记录，检查无串号、重复结算、永久锁定、残留实体和持续积压。时长及弱网档位是复测建议。多小时实机与网络实验未执行，**判 PARTIAL**。

## 复跑与判读

在项目根目录用 PowerShell、Python 3.10+、JDK 21 和已缓存的 Gradle 依赖运行。下列输出名须为空闲的新目录名，同一套件按顺序执行。`ring` 仅在带标记的新建隔离世界中触发一次 JVM 退出。运行器校验过程标记，戒库守恒由最后一条独立判定。

```powershell
$env:JAVA_HOME = 'C:\Program Files\Zulu\zulu-21'
$env:SERIAL_GEO = $null
python tools/unverified-qa/run.py geo defaultA
python tools/unverified-qa/run.py geo defaultB
python tools/unverified-qa/check.py geo defaultA defaultB
$env:SERIAL_GEO = '1'
python tools/unverified-qa/run.py geo limitedA
python tools/unverified-qa/run.py geo limitedB
python tools/unverified-qa/check.py geo limitedA limitedB
$env:SERIAL_GEO = $null
python tools/unverified-qa/run.py balance newBalance
python tools/unverified-qa/run.py ops newStory
python tools/unverified-qa/run.py soak newLoad
python tools/unverified-qa/run.py relogin newRelog
python tools/unverified-qa/run.py ring newRing
python tools/unverified-qa/check.py ring newRing
```

本次默认并发目录为 `.` 和 `parallel2`，限制并发为 `serial` 和 `repeat`，戒库为 `retry`，断线最终轮为 `delayed`。`check.py geo` 输出差异数，须连同同组对照判读。`check.py ring retry` 实测返回 1，失败组合为 AB、BA、recover。未实施修复或把失败用例改为预期通过。
