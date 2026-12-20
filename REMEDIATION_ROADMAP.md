# 梦探刺桐 · 阶段 0 审计基线与修复路线图

核对日期为 2026-12-12。对象为 Dreaming of visiting coral trees（`dreamingofvisitingcoraltrees`），Minecraft 1.21.1 / NeoForge 21.1.267。需求状态取自 2026-12-07 冻结候选包。此次仅读取工程报告、需求明细、包内数据、测试入口和留存日志，未构建、启动游戏或执行修复。

**133 项均有需求行。** 逐行检查编号、标题、实现定位、用例、结果、等级和状态，12 个编号族均从 01 连续至末号，无缺号、重号。六个设计项的用例栏明确记载缺少运行用例。覆盖结论限于两份报告收录的需求范围。[第二轮矩阵](REQUIREMENT_TRACEABILITY.md) · [工程审计](AUDIT_REPORT.md)

## 1. 逐行复算

| 编号族 | 行数 | PASS（D / E） | PARTIAL（D / E） | 仅设计（A） | 有实现待验（C） | FAIL（C） |
|---|---:|---:|---:|---:|---:|---:|
| ANCH | 8 | 7 / 0 | 1 / 0 | 0 | 0 | 0 |
| GEO | 11 | 8 / 0 | 2 / 0 | 0 | 1 | 0 |
| MIN | 18 | 12 / 0 | 0 / 0 | 5 | 0 | 1 |
| EXP | 11 | 6 / 0 | 4 / 0 | 1 | 0 | 0 |
| CULT | 10 | 6 / 2 | 1 / 0 | 0 | 1 | 0 |
| RING | 7 | 5 / 1 | 0 / 0 | 0 | 1 | 0 |
| RELIC | 11 | 8 / 1 | 1 / 1 | 0 | 0 | 0 |
| SECT | 8 | 7 / 0 | 1 / 0 | 0 | 0 | 0 |
| QUEST | 26 | 23 / 1 | 1 / 1 | 0 | 0 | 0 |
| ART | 7 | 4 / 2 | 1 / 0 | 0 | 0 | 0 |
| OPS | 10 | 3 / 3 | 1 / 1 | 0 | 2 | 0 |
| SPEC | 6 | 0 / 0 | 4 / 2 | 0 | 0 | 0 |
| **合计** | **133** | **89 / 10** | **17 / 5** | **6** | **5** | **1** |

矩阵的测试状态为 PASS 99、PARTIAL 22、UNVERIFIED 11、FAIL 1。发布统计进一步把 11 行按实现证据拆为 6＋5，因此五类合计仍为 133。D 表示 GameTest 或可重复的专服断言，E 表示真实 Minecraft 客户端的相关操作与回执，可由脚本驱动。表中等级保持原标，等级口径疑点见第 6 节。

## 2. 建议执行顺序

下表及后文的序号均为待确认的安排。每项开工位置链接到矩阵指向的文件，设计项链接到已检查的相邻入口。验收栏是后续应取得的证据。资源成长方案中新增概率及工时沿用草案首测目标，待发布范围确认。[六区资源成长与探索实施方案](docs/梦墟问道/六区资源成长与探索实施方案.md)

| 顺序 | 工作及完成条件 |
|---:|---|
| 0 | `BASE-001` 固定五份 JAR 的指纹，单独标识当前工作区的五处资源差异。新候选另存包、哈希和测试输入，保留原基线。同步核定第 6 节的两处证据口径。 |
| 1 | `MIN-13` 先对现有资源改动验收幽墟主产，再决定是否需调生成逻辑。具体计量见第 5 节。 |
| 2 | `RING-06`、`OPS-06` 优先验证异常写盘和立即停服，记录同一检查点和可重登结果。 |
| 3 | 按 MIN-14 → MIN-15 建立矿物纯度与加工传递，按 MIN-16 → MIN-18 建立灵脉生成、储量和持久化。 |
| 4 | 补齐依赖纯度、储量的设施和交易，以及区域任务、突破、法宝与交互链，再验证数据包扩展。 |
| 5 | 以固定种子对照主世界，以真实旧档验迁移、缺地标和角色续接。 |
| 6 | 按群系、设施、物件与路线验收表现和概率。资源工时采样使用已通过前序检查的版本。 |
| 7 | 默认生存全程、流派平衡、长时多客户端分别留存同版运行证据。 |

## 3. 22 项部分实现或部分覆盖

每行列出原始要求、已有覆盖、未决条件和建议验收方式。

| 需求编号及原始要求 | 冻结版记录 | 顺序及验收标准 | 文件位置 |
|---|---|---|---|
| **ANCH-05** 古迹委托、三类宝箱、四件世界唯一遗珍及交易 · [矩阵 L58](REQUIREMENT_TRACEABILITY.md#L58) | D · 历史自然生成与重启用例覆盖四处开箱、争领、任务和去重；早期曾出现草庵缺 NPC，随后整轮通过。各箱的长期奖励概率和平衡仍待验证。 | **6** · 按四处古迹与三类箱分层统计奖励，列出配置概率、样本量及实际频率，并复核多人争领与重启后的唯一遗珍数。 | [Landmark.java](src/main/java/com/example/examplemod/heritage/Landmark.java)、[SiteCaches.java](src/main/java/com/example/examplemod/heritage/SiteCaches.java)、[RelicClaims.java](src/main/java/com/example/examplemod/heritage/RelicClaims.java)、[GuideMenu.java](src/main/java/com/example/examplemod/heritage/GuideMenu.java)、[treasury.json](src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/guandi/treasury.json) |
| **GEO-08** 洞厅、地下河湖、矿道遗迹与封印空间可探索 · [矩阵 L77](REQUIREMENT_TRACEABILITY.md#L77) | D · 六洞厅空腔及水量、六箱与重启指纹已测。逐处敌人、地下植被及全部重叠组合缺断言。 | **4** · 六处洞厅逐处核对水体、植被、敌人、箱子与矿道或封印空间的重叠样本，重访后一次性内容保持已领取状态。 | [UndergroundSite.java](src/main/java/com/example/examplemod/worldgen/dream/UndergroundSite.java)、[UndergroundFixtures.java](src/main/java/com/example/examplemod/worldgen/dream/UndergroundFixtures.java)、[DreamColumn.java](src/main/java/com/example/examplemod/worldgen/dream/DreamColumn.java)、[underground_fixtures.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/underground_fixtures.json)、[cloud.json](src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/underground/cloud.json) |
| **GEO-11** 群系专属植被、天气氛围和天空具有可辨识差异 · [矩阵 L80](REQUIREMENT_TRACEABILITY.md#L80) | D · 群系集合和实景有证据；十五种群系的环境特效及各类天气下的视觉辨识未逐项验收。 | **6** · 为十五个群系逐个留存对应天气下的实景，对照设计验收植被、天空与环境特效的辨识度。 | [DreamBiomeSource.java](src/main/java/com/example/examplemod/worldgen/dream/DreamBiomeSource.java)、[RegionalEcology.java](src/main/java/com/example/examplemod/exploration/RegionalEcology.java)、[jade_bamboo.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/jade_bamboo.json)、[glacial_grotto.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/glacial_grotto.json)、[six-regions-in-game.jpg](art/dream_atlas/six-regions-in-game.jpg) |
| **EXP-07** 六域所列稀有材料、区域工艺和主线线索按指定路线取得 · [矩阵 L121](REQUIREMENT_TRACEABILITY.md#L121) | D · 未覆盖草案中的云纹基础戒、显迹孢粉、玄冰晶簇、幽墟主产空冥、星铁改剑与归墟混沌隙髓等六条完整路线。 | **4** · 以同一张逐区清单走完六条指定材料、工艺与剧情线索路线，记录每站取得物、配方或解锁。幽墟矿床引用 MIN-13 的结果。 | [RegionalEcology.java](src/main/java/com/example/examplemod/exploration/RegionalEcology.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[ArtCommission.java](src/main/java/com/example/examplemod/quest/ArtCommission.java)、[holding_ring.json](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/holding_ring.json)、[sun_dial.json](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/sun_dial.json) |
| **EXP-08** 每区的专属灵兽、隐藏 NPC、个人谜题、成就和章节交叉线索 · [矩阵 L122](REQUIREMENT_TRACEABILITY.md#L122) | D · 六处现行挑战已跑通；未见“活水归根”“倒影成图”等六套指定个人谜题、成就与证词逐一结算。 | **4** · 逐区完成专属灵兽、隐藏人物、个人谜题、成就和章节证词，核对个人首次、重访和第二玩家的结算。使用原矩阵第 283–288 行六区明细。 | [RegionalEcology.java](src/main/java/com/example/examplemod/exploration/RegionalEcology.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[StoryActions.java](src/main/java/com/example/examplemod/quest/StoryActions.java)、[sky.json](src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/sky.json) |
| **EXP-10** 区域生产和交易读矿质、设施权限、配额与贡献 · [矩阵 L124](REQUIREMENT_TRACEABILITY.md#L124) | D · 灵药买卖与法宝铭纹通过；规划中的鉴定矿收购、设施配额和贡献换勘探图无运行证据。 | **4** · 实测鉴定矿分档定价、设施权限、配额和贡献换勘探图，记录越权及超额被拒、交易前后账目。 | [SectRecords.java](src/main/java/com/example/examplemod/sect/SectRecords.java)、[Alchemy.java](src/main/java/com/example/examplemod/arts/Alchemy.java)、[Relics.java](src/main/java/com/example/examplemod/relic/Relics.java)、[Formations.java](src/main/java/com/example/examplemod/arts/Formations.java)、[crane_crown.json](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/crane_crown.json) |
| **EXP-11** 跨区域资源平衡、额外八种子、概率模拟和生存收集时间 · [矩阵 L125](REQUIREMENT_TRACEABILITY.md#L125) | D · 双种子每种 830 个抽样区块，不足以核准规划的概率、多人开采和目标工时。 | **6** · 复测历史两种子并增加至少八个独立种子，各类概率模拟至少十万次，报告适宜区块、稀有档置信区间、双人共享开采与实际工时。按草案首测云海首戒 10–20 分钟、幽墟空冥采矿或解谜 15–30 分钟。 | [DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[voidstone_chamber.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/cloud/voidstone_chamber.json) |
| **CULT-06** 数据驱动扩展功法，无职业或灵根锁定 · [矩阵 L139](REQUIREMENT_TRACEABILITY.md#L139) | D · 既有跨宗门学艺、客户端收到注册表通过；未见额外第三方数据包热更与移除恢复测试。 | **4** · 第三方数据包增加功法、重载、移除、恢复后，核对客户端注册表、原玩家学艺与装备、跨宗门学习。 | [Technique.java](src/main/java/com/example/examplemod/technique/Technique.java)、[Techniques.java](src/main/java/com/example/examplemod/technique/Techniques.java)、[SectRecords.java](src/main/java/com/example/examplemod/sect/SectRecords.java)、[listening_blade.json](src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/listening_blade.json) |
| **RELIC-10** 化神额外法宝九霄浑天仪及区域获取 · [矩阵 L176](REQUIREMENT_TRACEABILITY.md#L176) | D · 六域脚本核对器胎奖励总数；七技能用例覆盖七件基础器，缺浑天仪独立施放断言。 | **4** · 在九霄首通取得浑天仪器胎，核对归属及化神门槛，实际装备并独立施放，断言技能效果与消耗。 | [Relics.java](src/main/java/com/example/examplemod/relic/Relics.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[ExpeditionItems.java](src/main/java/com/example/examplemod/exploration/ExpeditionItems.java)、[armillary_sphere.json](src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/armillary_sphere.json)、[armillary_sphere.json](src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/armillary_sphere.json) |
| **RELIC-11** 重要法宝专属图标、模型、特效、音效与数据扩展 · [矩阵 L177](REQUIREMENT_TRACEABILITY.md#L177) | E · 早期客户端确认七个模型、定义及装备同步；逐器音效、粒子观感及新增数据包兼容未完整实测。 | **6** · 客户端逐件核对七器图标、模型、音效和粒子，新增一件数据包法宝后实测加载、装备及表现。 | [RelicAssets.java](src/main/java/com/example/examplemod/relic/RelicAssets.java)、[RelicClient.java](src/main/java/com/example/examplemod/relic/RelicClient.java)、[Relic.java](src/main/java/com/example/examplemod/relic/Relic.java)、[tide_needle.ogg](src/main/resources/assets/dreamingofvisitingcoraltrees/sounds/relic/tide_needle.ogg)、[relic_tide_needle.json](src/main/resources/assets/dreamingofvisitingcoraltrees/particles/relic_tide_needle.json)、[tide_needle.json](src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/tide_needle.json) |
| **SECT-08** 藏书阁、藏宝阁、炼丹室、演武场、传功殿有对应服务 · [矩阵 L193](REQUIREMENT_TRACEABILITY.md#L193) | D · 五宗设施标牌、驻地及部分服务已测；每宗每一设施的完整玩家操作和独立建筑风格未逐项走查。 | **4** · 以玩家遍历五宗五类设施，对每处记录场景和服务，核对服务开放条件及实际交易、传功或演武回执。 | [SectSites.java](src/main/java/com/example/examplemod/sect/SectSites.java)、[SectMenu.java](src/main/java/com/example/examplemod/sect/SectMenu.java)、[SectRecords.java](src/main/java/com/example/examplemod/sect/SectRecords.java)、[taixu.nbt](src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/taixu.nbt) |
| **QUEST-23** 三种结局、回听旧页及通关后继续探索 · [矩阵 L224](REQUIREMENT_TRACEABILITY.md#L224) | D · 四线三结局、拒绝重复署名及归来再入梦已通过；每件尾声布景和全部回放画面未逐一核实。 | **6** · 逐个结局签名、回听和再入梦，保存对应尾声布景与回放截图，重登核对个人结局与去重。 | [StoryJournal.java](src/main/java/com/example/examplemod/quest/StoryJournal.java)、[StoryTravel.java](src/main/java/com/example/examplemod/quest/StoryTravel.java)、[Ledger.java](src/main/java/com/example/examplemod/quest/Ledger.java)、[FerryActor.java](src/main/java/com/example/examplemod/quest/FerryActor.java) |
| **QUEST-26** 关键人物、证物与视觉交接，静音、灰度及可读性 · [矩阵 L227](REQUIREMENT_TRACEABILITY.md#L227) | E · 能进场并操作；未找到逐件概念定稿→专属模型的完整对应、静音灰度全程或大字号验收。 | **6** · 将关键人物及证物逐件对到交接稿和游戏场景，在静音、灰度、大字号下完成关键交互并记录可读性。 | [FerryRenderer.java](src/main/java/com/example/examplemod/quest/FerryRenderer.java)、[Story.java](src/main/java/com/example/examplemod/quest/Story.java)、[TrialScreen.java](src/main/java/com/example/examplemod/quest/TrialScreen.java)、[keeper.png](src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/danxia/keeper.png)、[six_exploration_sanctuaries.png](art/generated/six_exploration_sanctuaries.png) |
| **ART-06** 辅助工艺与境界、功法、法宝、任务联动 · [矩阵 L241](REQUIREMENT_TRACEABILITY.md#L241) | D · 组合加成、耗尽停用及炼丹任务去重有证；每项辅助玩法与全部其他系统的组合未逐项验证。 | **4** · 按设计列出炼丹、灵兽、阵法、洞府与境界、功法、法宝、任务的适用组合，逐格验证增益、耗尽停用及委托去重。 | [Arts.java](src/main/java/com/example/examplemod/arts/Arts.java)、[ArtCommission.java](src/main/java/com/example/examplemod/quest/ArtCommission.java)、[Relics.java](src/main/java/com/example/examplemod/relic/Relics.java)、[Alchemy.java](src/main/java/com/example/examplemod/arts/Alchemy.java)、[SpiritBeasts.java](src/main/java/com/example/examplemod/arts/SpiritBeasts.java) |
| **OPS-05** 更早历史服联合迁移、旧地块缺地标时可续剧情 · [矩阵 L255](REQUIREMENT_TRACEABILITY.md#L255) | D · 存在单戒旧样本取回 82 枚；更早整服全部系统、未知阶段、旧地块补救缺联合运行记录。 | **5** · 用更早整服存档覆盖旧声望、未知阶段和已生成缺地标地块，升级并再重启，核对联合账目、剧情续接和奖励。 | [Ledger.java](src/main/java/com/example/examplemod/quest/Ledger.java)、[VoyageSites.java](src/main/java/com/example/examplemod/quest/VoyageSites.java)、[RingVaults.java](src/main/java/com/example/examplemod/storage/RingVaults.java)、[StoryTravel.java](src/main/java/com/example/examplemod/quest/StoryTravel.java) |
| **OPS-06** 生成、传送后安全关服 · [矩阵 L256](REQUIREMENT_TRACEABILITY.md#L256) | E · 基线曾卡在区块卸载，后续模拟玩家与真实双端同刻停服样本均保存；原触发条件仍未定位。 | **2** · 重现四锚末次传送，改变玩家移除、加载票释放和停服的相对时刻。模拟及双端分别重复，保存结束可重登；超时保留线程栈及触发条件。关联 A-014。 | [StoryTravel.java](src/main/java/com/example/examplemod/quest/StoryTravel.java)、[DreamChunkGenerator.java](src/main/java/com/example/examplemod/worldgen/dream/DreamChunkGenerator.java)、[SiteCaches.java](src/main/java/com/example/examplemod/heritage/SiteCaches.java) |
| **SPEC-01** 生成参数、成长数值支持配置及数据包调整 · [矩阵 L269](REQUIREMENT_TRACEABILITY.md#L269) | D · 默认参数通过。原要求的所有数值可配置、修改数据包后旧世界与新产出行为未完整达到。 | **4** · 列出设计要求可调的数值，更改配置或数据包，在新世界、旧世界新区块和已生成地块分别核对预期值与存档。 | [DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[CultivationConfig.java](src/main/java/com/example/examplemod/cultivation/CultivationConfig.java)、[StorageRings.java](src/main/java/com/example/examplemod/storage/StorageRings.java)、[SwordFlight.java](src/main/java/com/example/examplemod/cultivation/SwordFlight.java)、[cloudstone_vein.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/cloud/cloudstone_vein.json) |
| **SPEC-02** 稀有储物戒可由战利品或敌人掉落 · [矩阵 L270](REQUIREMENT_TRACEABILITY.md#L270) | D · 首通戒实际取得且重启留存；概率掉戒没有直接采样统计。 | **6** · 分别采样指定敌人掉戒、宝箱和首通路径，对概率来源记录击杀数、实际掉落数与配置概率，对保底来源核对一次性发放。 | [StorageRings.java](src/main/java/com/example/examplemod/storage/StorageRings.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[abyss.json](src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/abyss.json)、[holding_ring.json](src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/holding_ring.json) |
| **SPEC-03** 剧情六站 R1–R6、潮相影响通路与场景反馈 · [矩阵 L271](REQUIREMENT_TRACEABILITY.md#L271) | E · 可抵达并交互；地理十五群系另计。高低水位改变所有通路、退潮重访和每个物理布景的现场差异未全部核实。 | **6** · 逐站记录 R1–R6 高低潮的通路与物理反馈，退潮重返并核对角色步骤与场景。 | [Place.java](src/main/java/com/example/examplemod/quest/Place.java)、[StoryTravel.java](src/main/java/com/example/examplemod/quest/StoryTravel.java)、[VoyageSites.java](src/main/java/com/example/examplemod/quest/VoyageSites.java)、[SceneTrial.java](src/main/java/com/example/examplemod/quest/SceneTrial.java)、[citong_dream.json](src/main/resources/data/dreamingofvisitingcoraltrees/dimension/citong_dream.json) |
| **SPEC-04** 逐件视觉参考、模型和手持效果先经交接再制作 · [矩阵 L272](REQUIREMENT_TRACEABILITY.md#L272) | E · 客户端见六域与七基础器；所有重要物件逐件定稿、制作先后、飞剑与斧门的动态视觉标准缺完整验收链。 | **6** · 逐件建立定稿、制作时间、游戏模型与手持表现的对应，实拍飞剑和斧门动态并按参考稿验收。 | [FerryRenderer.java](src/main/java/com/example/examplemod/quest/FerryRenderer.java)、[RelicAssets.java](src/main/java/com/example/examplemod/relic/RelicAssets.java)、[TechniqueVisuals.java](src/main/java/com/example/examplemod/technique/TechniqueVisuals.java)、[SwordRenderer.java](src/main/java/com/example/examplemod/cultivation/SwordRenderer.java)、[realm_combat.png](art/generated/realm_combat.png)、[dream_mineral_reference_v1.png](art/generated/dream_mineral_reference_v1.png)、[storage_rings.png](art/generated/storage_rings.png)、[seals.png](src/main/resources/assets/dreamingofvisitingcoraltrees/textures/gui/dao/seals.png) |
| **SPEC-05** 单人旧档已探古迹、已办委托或遗珍未领仍能进入主线 · [矩阵 L273](REQUIREMENT_TRACEABILITY.md#L273) | D · 脚本预置已探索、已领奖角色并通关；天然旧玩家档各组合、古迹外围引导和讲述者原址被阻待验。 | **5** · 以天然旧角色覆盖已探、已办委托、遗珍未领组合及原址被阻，验证外围引导、可交互站位、M01 续接与奖励去重。 | [SiteCaches.java](src/main/java/com/example/examplemod/heritage/SiteCaches.java)、[Journal.java](src/main/java/com/example/examplemod/heritage/Journal.java)、[Ledger.java](src/main/java/com/example/examplemod/quest/Ledger.java)、[StoryJournal.java](src/main/java/com/example/examplemod/quest/StoryJournal.java) |
| **SPEC-06** 六区怪物难度、生态与退路按群系区分 · [矩阵 L274](REQUIREMENT_TRACEABILITY.md#L274) | D · 六区守关与终局一种配装有记录，地理图册 B01–B15 的专属行为、常规遭遇密度和安全退路缺逐项对照实测。 | **6** · 对 B01–B15 逐群系核对专属敌人行为、遭遇密度、安全退路，记录难度、装备与重复观察结果。 | [RegionalEcology.java](src/main/java/com/example/examplemod/exploration/RegionalEcology.java)、[SanctuaryBattle.java](src/main/java/com/example/examplemod/exploration/SanctuaryBattle.java)、[UndergroundFixtures.java](src/main/java/com/example/examplemod/worldgen/dream/UndergroundFixtures.java)、[chaos_rift.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/chaos_rift.json) |

## 4. 11 项 UNVERIFIED 的原始编号与缺口

### 只有设计、尚无运行路径的 6 项（A）

| 需求编号及原始要求 | 冻结版记录 | 顺序及验收标准 | 文件位置 |
|---|---|---|---|
| **MIN-14** 普通、精纯、上品、极品四档，掉落、分堆、已鉴定状态与独立纹理 · [矩阵 L102](REQUIREMENT_TRACEABILITY.md#L102) | A · 现实现按矿种注册。未找到保存矿格或物品纯度的状态、组件、鉴定台或四档模型。 | **3** · 十二矿逐种验证普通、精纯、上品、极品四档的生成、分堆、鉴定和独立纹理。精准采集、放回、重启保档，旧矿格和旧栈按普通档读取。 | [DreamMinerals.java](src/main/java/com/example/examplemod/mineral/DreamMinerals.java)、[DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[cloudstone_ore.json](src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/cloudstone_ore.json)、[cloudstone_ore.json](src/main/resources/assets/dreamingofvisitingcoraltrees/blockstates/cloudstone_ore.json) |
| **MIN-15** 保级加工、配方及纯度效果传递 · [矩阵 L103](REQUIREMENT_TRACEABILITY.md#L103) | A · 普通熔炼给固定产物；炼丹自行保存 ElixirGrade。未找到鉴矿精炼、漏斗保级、多主材取档、稀有权重与效果传递。 | **3** · 同一批四档矿经过鉴矿精炼、熔炉、高炉和漏斗后核对纯度；多主材配方按方案取档，验证稀有权重及产物的实际效果。 | [DreamMinerals.java](src/main/java/com/example/examplemod/mineral/DreamMinerals.java)、[Alchemy.java](src/main/java/com/example/examplemod/arts/Alchemy.java)、[Relics.java](src/main/java/com/example/examplemod/relic/Relics.java)、[Formations.java](src/main/java/com/example/examplemod/arts/Formations.java)、[cloudstone_smelting.json](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/cloudstone_smelting.json) |
| **MIN-16** 四级七属性天然灵脉、范围、浓度、储量、发现与开采 · [矩阵 L104](REQUIREMENT_TRACEABILITY.md#L104) | A · 已存在的是矿床与洞厅。未定位普通至极品四级脉心、七属性、勘测工具、浓度衰减或储量对象。 | **3** · 用固定候选和真实种子发现四级七属性脉心，实测边缘、三维浓度、勘测、开采与储量；关闭粒子仍可定位。 | [DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[UndergroundFixtures.java](src/main/java/com/example/examplemod/worldgen/dream/UndergroundFixtures.java)、[voidstone_chamber.json](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/cloud/voidstone_chamber.json) |
| **MIN-17** 灵脉影响打坐、植物、洞府、聚灵阵与宗门设施 · [矩阵 L105](REQUIREMENT_TRACEABILITY.md#L105) | A · 打坐和设施有各自收益；未找到读取天然脉心、范围或属性，亦无按脉计费的设施。 | **4** · 同角色同配置对照脉内、脉外及不同属性，核验打坐、植物、洞府、聚灵阵、宗门设施的收益或扣量。 | [Cultivation.java](src/main/java/com/example/examplemod/cultivation/Cultivation.java)、[MedicinePatch.java](src/main/java/com/example/examplemod/exploration/MedicinePatch.java)、[Abodes.java](src/main/java/com/example/examplemod/arts/Abodes.java)、[Formations.java](src/main/java/com/example/examplemod/arts/Formations.java)、[SectSites.java](src/main/java/com/example/examplemod/sect/SectSites.java) |
| **MIN-18** 灵脉多人扣量、耗竭和重载幂等 · [矩阵 L106](REQUIREMENT_TRACEABILITY.md#L106) | A · 未找到按维度记录脉心、剩余储量、耗尽标记或并发领取的持久账本。 | **3** · 两人同脉并采，核对初始量减实际发放量等于剩余量；耗竭、跨区块重载及服务端重启后不重复结算。 | [DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[Cultivation.java](src/main/java/com/example/examplemod/cultivation/Cultivation.java)、[Formations.java](src/main/java/com/example/examplemod/arts/Formations.java) |
| **EXP-09** 跨境任务、献核、守阵见证及轮值保底晶核 · [矩阵 L123](REQUIREMENT_TRACEABILITY.md#L123) | A · 现有祭材仪式、六印和旧羽化宝印分别结算。未找到献核、守阵见证作为羽化门槛，也未找到三轮值换核。 | **4** · 新角色经献核及守阵见证进入突破，失败可重试，旧羽化角色可补做。补阵、引渡、守潮各完成一次合领一核，重复提交不多发，重登恢复个人轮值。 | [BreakthroughRitual.java](src/main/java/com/example/examplemod/cultivation/BreakthroughRitual.java)、[ExpeditionItems.java](src/main/java/com/example/examplemod/exploration/ExpeditionItems.java)、[MineralTalisman.java](src/main/java/com/example/examplemod/mineral/MineralTalisman.java)、[ascension_seal.json](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ascension_seal.json) |

### 已有实现、指定目标缺少通过记录的 5 项（C）

| 需求编号及原始要求 | 冻结版记录 | 顺序及验收标准 | 文件位置 |
|---|---|---|---|
| **GEO-10** 不改变主世界原版矿位及地形 · [矩阵 L79](REQUIREMENT_TRACEABILITY.md#L79) | C · 记录含主世界加载耗时，未见同种子开关梦境改动前后逐格对照原版矿位、地形的断言。 | **5** · 同版本同种子仅切换梦境相关改动，固定主世界样区逐坐标比对地形、原版矿位，控制已有古迹和清源山生成变量。 | [DreamChunkGenerator.java](src/main/java/com/example/examplemod/worldgen/dream/DreamChunkGenerator.java)、[DreamDeposit.java](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[citong_dream.json](src/main/resources/data/dreamingofvisitingcoraltrees/dimension/citong_dream.json)、[cloud.json](src/main/resources/data/dreamingofvisitingcoraltrees/tags/worldgen/biome/minerals/cloud.json) |
| **CULT-10** 长期成长曲线和不同功法法宝流派的战斗平衡 · [矩阵 L143](REQUIREMENT_TRACEABILITY.md#L143) | C · 模拟角色零挥击战败，客户端预置配装一战胜利。缺普通生存耗时、各流派胜率与高阶强度上界。 | **7** · 至少两份默认资源计时流程，记录各阶段成本，按流派和配装重复普通难度对战，报告胜负样本、耗时和高阶上界。 | [CultivationConfig.java](src/main/java/com/example/examplemod/cultivation/CultivationConfig.java)、[Relics.java](src/main/java/com/example/examplemod/relic/Relics.java)、[Techniques.java](src/main/java/com/example/examplemod/technique/Techniques.java)、[SanctuaryBattle.java](src/main/java/com/example/examplemod/exploration/SanctuaryBattle.java) |
| **RING-06** 写盘过程中异常退出、不同时间点库存与戒库混用 · [矩阵 L157](REQUIREMENT_TRACEABILITY.md#L157) | C · 已有案例只在下次保存前退出；未取得写盘中途断电或不一致备份组合的验收记录。 | **2** · 在隔离存档中断写盘，交叉还原不同检查点的背包与戒库，覆盖转交。恢复后核对 UUID、所有权与物品总量，异常组合可检测并有可复验的恢复结果。 | [RingVaults.java](src/main/java/com/example/examplemod/storage/RingVaults.java)、[RingKey.java](src/main/java/com/example/examplemod/storage/RingKey.java) |
| **OPS-07** 单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局 · [矩阵 L257](REQUIREMENT_TRACEABILITY.md#L257) | C · 剧情脚本直接定位，祭材专项加速修炼，普通难度客户端胜局预置境界及装备。缺单一新角色无辅助的完整通关记录。 | **7** · 同一新角色以默认生存自筹资源，自然发现古迹、走完五章、修至羽化并完成终局，保留各里程碑时间、消耗和同档终局回执。 | [StoryActions.java](src/main/java/com/example/examplemod/quest/StoryActions.java)、[Cultivation.java](src/main/java/com/example/examplemod/cultivation/Cultivation.java)、[BreakthroughRitual.java](src/main/java/com/example/examplemod/cultivation/BreakthroughRitual.java)、[Expeditions.java](src/main/java/com/example/examplemod/exploration/Expeditions.java)、[SanctuaryBattle.java](src/main/java/com/example/examplemod/exploration/SanctuaryBattle.java) |
| **OPS-10** 多小时真实多人探索、内存趋势、高延迟及事务中途掉线 · [矩阵 L260](REQUIREMENT_TRACEABILITY.md#L260) | C · 四路模拟 144000 逻辑刻，尾部排空后 524/524；双端仅 2400 刻。无多小时真实多人、丢包重连整链证据。 | **7** · 真实多客户端持续数小时，记录并发探索、堆占用和刻耗时，在高延迟、丢包、御剑与戒库事务中途断线后重连，对账并重启读取存档。 | [DreamChunkGenerator.java](src/main/java/com/example/examplemod/worldgen/dream/DreamChunkGenerator.java)、[RingVaults.java](src/main/java/com/example/examplemod/storage/RingVaults.java)、[SwordFlight.java](src/main/java/com/example/examplemod/cultivation/SwordFlight.java) |

## 5. MIN-13 空冥石产区失败（C / FAIL）

冻结包的 `sunken_port`、`withered_woods`、`deep_necropolis` 三个幽墟群系均已展开检查。从第 6 阶段的 placed feature 追到 configured feature 输出，三个群系各自的区域矿床均产玄铁、玄阴石、赤炎晶，空冥来源为 **0/3**。后续资源方案要求幽墟主产、云海稀有副产。[需求原行](REQUIREMENT_TRACEABILITY.md#L101) · [原始失败记录](REQUIREMENT_TRACEABILITY.md#L337)

| 种子 | 幽墟样区 | 云海样区 | 重放核对 |
|---|---|---|---|
| 61027 | 121 区块，0 格空冥，见 [L10](build/final-acceptance/terrain.log#L10) | 121 区块，21 格空冥，见 [L4](build/final-acceptance/terrain.log#L4) | 同样读数见 L43、L49，25,582 个矿格逐坐标匹配。[L57](build/final-acceptance/terrain.log#L57) |
| 9001 | 121 区块，0 格空冥，见 [L66](build/final-acceptance/terrain.log#L66) | 121 区块，24 格空冥，见 [L60](build/final-acceptance/terrain.log#L60) | 同样读数见 L99、L105，25,652 个矿格逐坐标匹配。[L113](build/final-acceptance/terrain.log#L113) |

幽墟两份矿种计数中均无 `voidstone_ore` 键，重放沿用同一对种子。`WorldAudit` 对云海空冥有产量断言，幽墟当时只输出分区计数。因此生成脚本可以通过，同时 MIN-13 在只读配置与产区核对中失败。MIN-10 核验空冥石存在、可采收及冶炼，另有十二矿掉落与熔炼断言。[采样逻辑](tools/dream-world-qa/java/WorldAudit.java#L144) · [加工通过记录](build/final-acceptance/base.log#L706)

**BASE-001 的包与工作区实测。** `build/libs/dreamingofvisitingcoraltrees-1.0.0.jar` 及 `build/final-acceptance/{base,curios,jade,both}/mods/` 中的同名包均为 SHA-256 `FBFAA99EB5E077D198329B6D5CE3C85CFEA59BB06D18F83E72E55D0697D887AB`。在当前 `src/main/resources/` 的 1,641 个文件中逐一与包内同路径对照，1,636 个相同，上述三个群系 JSON 内容不同，另有两个包外新增文件。三个源群系现均引用幽墟空冥矿室。此差异限定了历史日志可支持的版本。[群系目录](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/) · [新增 placed feature](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/ruins/voidstone_chamber.json) · [新增 configured feature](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/voidstone_chamber.json)

**顺序 1 的验收条件。** 以相同适宜区块口径分区计数。按成长方案首测提案，幽墟每百适宜区块实得空冥矿格至少为云海两倍，云海仍有稀有副产。保留分母、矿格坐标、保护区域核对、重启与独立重放结果。 每种子同时归档云海、幽墟的配置链与样区结果。在历史种子上复测，并将扩展的概率与收集工时归入 EXP-11。候选包中的云海矿室和新工作区中的幽墟矿室均需核对。[首测提案](docs/梦墟问道/六区资源成长与探索实施方案.md#L32)

## 6. 99 项 PASS 的证据等级与分类复核

**按原矩阵状态栏计，89 行 D、10 行 E，A/B/C 级 PASS 均为零。** 逐个编号回查结果栏所引文件和行号，并比对运行证据索引全部 34 条原始标记。下表将引用同一组日志的行合并展示；编号按需求计一次。代号链接直接打开日志行。[矩阵分级规则](REQUIREMENT_TRACEABILITY.md#L21) · [测试入口及证据索引](REQUIREMENT_TRACEABILITY.md#L291)

| 原标 | 需求编号 | 引用的运行记录 |
|---|---|---|
| D | ANCH-01 至 ANCH-04 | [N L555](build/guide-retest/four-b.log#L555) · [S L592](build/final-acceptance/story-world/story.log#L592) |
| D | ANCH-06 | [N L555](build/guide-retest/four-b.log#L555) · [NR L547](build/guide-retest/final-death-restart/rejoin.log#L547) |
| D | ANCH-07 至 ANCH-08、CULT-01、CULT-05、CULT-07、CULT-09、RING-01、RING-03 至 RING-04、RELIC-01 至 RELIC-07、RELIC-09、ART-01 至 ART-04、OPS-01 | [G L781](build/final-acceptance/base.log#L781) |
| D | GEO-01 至 GEO-06、GEO-09 | [W L113](build/final-acceptance/terrain.log#L113) |
| D | GEO-07 | [G L781](build/final-acceptance/base.log#L781) · [W L113](build/final-acceptance/terrain.log#L113) |
| D | MIN-01 至 MIN-12 | [W L113](build/final-acceptance/terrain.log#L113) · [G L781](build/final-acceptance/base.log#L781) |
| D | EXP-01 至 EXP-06 | [X L588](build/final-acceptance/story-world/expeditions.log#L588) · [XR L522](build/final-acceptance/story-world/expeditions-restart.log#L522) |
| D | CULT-02 | [G L781](build/final-acceptance/base.log#L781) · [L L525](build/final-acceptance/legacy-world/upgrade.log#L525) · [LR L522](build/final-acceptance/legacy-world/restart.log#L522) |
| D | CULT-03 | [G L781](build/final-acceptance/base.log#L781) · [M L526](build/final-acceptance/mined-final/test.log#L526) |
| D | RING-05 | [G L781](build/final-acceptance/base.log#L781) · [CR L521](build/final-acceptance/crash-world/recovery.log#L521) |
| D | RING-07 | [G L781](build/final-acceptance/base.log#L781) · [S L592](build/final-acceptance/story-world/story.log#L592) · [SR L530](build/final-acceptance/story-world/story-restart.log#L530) |
| D | SECT-01 至 SECT-05 | [SE L581](build/engineering-audit-224513/sects/sects.log#L581) |
| D | SECT-06 | [G L781](build/final-acceptance/base.log#L781) · [ART L1](build/support-client/run/result.txt#L1) |
| D | SECT-07 | [G L781](build/final-acceptance/base.log#L781) · [SE L581](build/engineering-audit-224513/sects/sects.log#L581) |
| D | QUEST-01 至 QUEST-14、QUEST-16 至 QUEST-21 | [S L592](build/final-acceptance/story-world/story.log#L592) |
| D | QUEST-15、QUEST-22、QUEST-25 | [S L592](build/final-acceptance/story-world/story.log#L592) · [SR L530](build/final-acceptance/story-world/story-restart.log#L530) |
| D | OPS-02 | [C L850](build/final-acceptance/curios.log#L850) · [CJ L938](build/final-acceptance/both.log#L938) |
| D | OPS-04 | [L L525](build/final-acceptance/legacy-world/upgrade.log#L525) · [LR L522](build/final-acceptance/legacy-world/restart.log#L522) |
| E | CULT-04 | [G L781](build/final-acceptance/base.log#L781) · [TC L1](build/technique-qa/client-final/result.txt#L1) |
| E | CULT-08 | [G L781](build/final-acceptance/base.log#L781) · [FP L1](build/realm-client-qa/observer/result.txt#L1) · [F L639](build/final-acceptance/network/server/flight.log#L639) · [FO L1](build/final-acceptance/network/LanB/game/flight-result.txt#L1) |
| E | RING-02 | [G L781](build/final-acceptance/base.log#L781) · [R L697](build/final-acceptance/network/server/launch.log#L697) · [RC L1](build/final-acceptance/network/LanA/game/result.txt#L1) · [F L639](build/final-acceptance/network/server/flight.log#L639) |
| E | RELIC-08 | [G L781](build/final-acceptance/base.log#L781) · [UI L1](build/dao-qa/run/result.txt#L1) |
| E | QUEST-24 | [SC L1](build/engineering-audit-224513/client/game/result.txt#L1) |
| E | ART-05 | [G L781](build/final-acceptance/base.log#L781) · [ART L1](build/support-client/run/result.txt#L1) |
| E | ART-07 | [UI L1](build/dao-qa/run/result.txt#L1) · [TC L1](build/technique-qa/client-final/result.txt#L1) |
| E | OPS-03 | [J L902](build/final-acceptance/jade.log#L902) · [CJ L938](build/final-acceptance/both.log#L938) · [R L697](build/final-acceptance/network/server/launch.log#L697) · [RC L1](build/final-acceptance/network/LanA/game/result.txt#L1) |
| E | OPS-08 | [X L588](build/final-acceptance/story-world/expeditions.log#L588) · [BOSS L643](build/final-acceptance/network/server/combat.log#L643) · [LOSS L578](build/final-acceptance/combat-world/combat.log#L578) |
| E | OPS-09 | [R L697](build/final-acceptance/network/server/launch.log#L697) · [RC L1](build/final-acceptance/network/LanA/game/result.txt#L1) · [FO L1](build/final-acceptance/network/LanB/game/flight-result.txt#L1) |

四个配置在 [base L781](build/final-acceptance/base.log#L781)、[Curios L850](build/final-acceptance/curios.log#L850)、[Jade L902](build/final-acceptance/jade.log#L902)、[并装 L938](build/final-acceptance/both.log#L938) 各自留下 `All 59 required tests passed :)`。59 是同套用例在一个配置的数量。只有这四组做过逐包指纹核对。专服专项使用带探针的隔离环境，部分 E 级证据来自早期开发客户端。E 覆盖实际执行的子操作，不能据此推定真人盲玩、整行全程或长时联机均已通过。

| 待核问题 | 文件与观察 | 建议处置及验收 |
|---|---|---|
| **SECT-06 最高等级标注** | 原标 D / PASS；同一行明确引用客户端实际买卖。客户端探针定位丹霞宗炼丹师，按宗门界面按钮完成买卖，结果文件有 PASS。[矩阵 L191](REQUIREMENT_TRACEABILITY.md#L191) · [客户端探针 L50](build/support-client/java/ArtsClientAudit.java#L50) · [客户端结果 L1](build/support-client/run/result.txt#L1) | 以原文“本行已有证据的最高范围”计，交易子项已有 E，拜师、声望等仍按 D。若仅更正这一行等级，99 个 PASS 将为 D 88、E 11。保留原表统计供对照，后续可逐子项标明覆盖。 |
| **GEO-09 生成顺序覆盖** | 两个种子均测过接缝及同种子新存档重放。generate 和 replay 使用同一 `minerals(level)`、同一组中心和固定 dx/dz 遍历，所引日志未记录有意改变区块请求顺序的对照。[矩阵 L78](REQUIREMENT_TRACEABILITY.md#L78) · [探针入口 L41](tools/dream-world-qa/java/WorldAudit.java#L41) · [遍历 L125](tools/dream-world-qa/java/WorldAudit.java#L125) | 若标题中的“生成顺序”要求打乱请求顺序后仍一致，则该子项待验。对相同种子、坐标分别正序和逆序请求，按坐标规范化后比对矿格及边界。确认口径前保留冻结版 D / PASS。 |
| **CULT-06、SECT-08 的局部客户端旁证** | 两项均标 D / PARTIAL。客户端分别记录功法注册表同步、五宗模型与会见界面。[功法结果](build/technique-qa/client-final/result.txt) · [宗门结果](build/sect-qa/client/result.txt) | 明确标出客户端已验子项。第三方功法包热更、五宗逐设施服务按第 3 节补验，维持 PARTIAL。 |

### 重复与历史失败

- 12 个编号族的合计与 133 个唯一编号相符。EXP-07 至 EXP-10 的逐区对照是原需求的验收细目；MIN-13 的区域偏差也会阻碍 EXP-07，但两个编号分别核验生成分布与完整取得路线。[逐区对照](REQUIREMENT_TRACEABILITY.md#L277)
- 工程问题 A-001 对应四档纯度及其加工，A-002 对应天然灵脉，MIN-13 则单列产区偏差。早期工程问题严重度或 FAIL 状态不计入第二轮需求总数。[工程问题表](AUDIT_REPORT.md#L82)
- A-014 留下区块卸载线程栈。模拟玩家同刻停服与真实双端复测均有所有维度已保存的记录，原触发条件仍未定位，OPS-06 保留 PARTIAL。[线程栈 L381](build/engineering-audit-224513/natural-shutdown-threads.txt#L381) · [模拟复查 L566](build/guide-retest/final-immediate/stop.log#L566) · [双端复查 L655](build/final-acceptance/network/server/flight.log#L655)
- 天然祭材先行记录为 `0/0`、`63/0`，随后实采 63 枚、完成 18 次仪式、余量零，CULT-03 引用末次结果。模拟区块负载先报 `45/49`，等待收尾后 `524/524`，OPS-10 仍缺长时真实多人。各次运行按时间保留。[祭材首次](build/final-acceptance/mined-progression/test.log#L527) · [第二次](build/final-acceptance/mined-dream/test.log#L526) · [复测](build/final-acceptance/mined-final/test.log#L526) · [负载首次](build/final-acceptance/soak-project/extended.log#L815) · [排空复测](build/final-acceptance/soak-project/drain.log#L762)
- 讲述者死亡后的四锚补位及 M01 续接已有复测，ANCH-06 保留 PASS。预置配装客户端的终局胜利支持 OPS-08；零挥击模拟角色战败与该胜局合计仍不足以估计 CULT-10 的流派胜率。保存前强退恢复到上一检查点支持已测场景，RING-06 的写盘中断目标仍待验。[四锚重登](build/guide-retest/final-death-restart/rejoin.log#L547) · [客户端终局](build/final-acceptance/network/server/combat.log#L643) · [模拟战败](build/final-acceptance/combat-world/combat.log#L578) · [检查点恢复](build/final-acceptance/crash-world/recovery.log#L521)

## 7. 工程审计问题的对应位置

下表保留第一轮问题的处置线索，便于按第二轮需求定位。编号和历史状态以 [AUDIT_REPORT.md 第 82–100 行](AUDIT_REPORT.md#L82) 为准。

| 工程问题 | 位置与后续处置 |
|---|---|
| A-001、A-002 | 矿物纯度、加工与天然灵脉，见第 4 节 MIN-14 至 MIN-18 的文件、依赖顺序与验收。 |
| A-003、A-007 | 戒库、菜单与飞行，见 RING-06 和 OPS-10；在恢复、交接及断线后核对双方持有量。 |
| A-004、A-013 | 已关闭事项。讲述者补位复测及矿物文档修订已记录。封堵原址的扩展场景归 SPEC-05，旧宝印与真正羽化突破分别记录。 |
| A-005、A-006 | 区块加载、世界版图、固定设施与旧区块回退，见 GEO-10、OPS-05、OPS-10，保留生成与传送时延、坐标和复现输入。 |
| A-008、A-009、A-010 | 可选兼容、模板遗留及 CI。Jade 共存按 OPS-03 验收；专用面板另按发布范围决定。模板资产迁移先核对旧档，远程 CI 以具体运行记录核验。[依赖声明](src/main/templates/META-INF/neoforge.mods.toml) · [主类](src/main/java/com/example/examplemod/Dreamingofvisitingcoraltrees.java) · [构建工作流](.github/workflows/build.yml) |
| A-011、A-012、A-014 | 历史存档迁移、全程生存平衡、立即停服，分别对照 OPS-05、CULT-10 / OPS-07 和 OPS-06 的验收条件。 |
| A-015 | M08 现场取证与通用功法习得顺序，以未学返照录角色走查台词、取证及后续习得节点。[现场操作](src/main/java/com/example/examplemod/quest/StoryActions.java) |

**阶段状态**　冻结候选包的编号和分类总数已核实。当前资源改动仅完成静态对照，下一阶段的构建、修改与复测等待确认。
