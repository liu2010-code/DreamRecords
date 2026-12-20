# 异世界系统最终需求追踪表

2026-12-13 · Dreaming of visiting coral trees 1.0.0 · 候选包 `6fcd97d0…15699` · [审计结论](FINAL_AUDIT_REPORT.md) · [遗留与复验](REMAINING_ISSUES.md)

逐行保留[第二轮矩阵](REQUIREMENT_TRACEABILITY.md)的 133 个编号、原名和顺序。五条已在旧表回填的记录均从“冻结时”恢复基线。工程问题 A-001 至 A-015、同一套件的不同配置和生存分段单独说明，不增加分母。

| 范围 | PASS | PARTIAL | FAIL | UNVERIFIED | 合计 |
|---|---:|---:|---:|---:|---:|
| 第二轮冻结 | 99 | 22 | 1 | 11 | 133 |
| 阶段 10 | 102 | 30 | 1 | 0 | 133 |

PASS 要求本行目标有运行断言或实机结果。PARTIAL 表示仅覆盖部分行为或缺实现环节。FAIL 有明确反例。UNVERIFIED 缺目标运行证据。单行可以有多个子项，未测子项不随其他子项升级。原 PASS 中 98 项延续，GEO-09 改为 FAIL。MIN-13、MIN-18、EXP-09、RING-06 转为 PASS。

“实现”指生产入口。历史行保留原用例和日志行号，专服包括模拟玩家，客户端包括通过脚本操作的真实游戏。没有标为成品或阶段 10 的历史证据，按原测试版本和场景使用。生存片段只支持所涉步骤，完整通关仍为 UNVERIFIED。原日志缩写与版本见[原表证据索引](REQUIREMENT_TRACEABILITY.md)。分区设计细目见[原表六域对照](REQUIREMENT_TRACEABILITY.md#L276)，空冥及任务改以本表 MIN-13、EXP-09 为准。


## ANCH · 主世界入口和古迹

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **ANCH-01** 关帝庙自然锚点、守祠武师问渡及独立线索 | PASS | PASS | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M01 辨尾缆，留下渡牌证词。<br>[GuandiStructure][f23] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/guandi_temple.json][f27] · [textures/entity/guides/guandi.png][f28] | 历史自动化或专服<br>[NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L54) | 日志有 GUARD 的补位与实际入梦记录。五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] |
| **ANCH-02** 开元寺自然锚点、知客僧问渡及独立线索 | PASS | PASS | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M04 叠同墨账页。<br>[KaiyuanStructure][f31] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/kaiyuan_temple.json][f32] · [textures/entity/guides/kaiyuan.png][f33] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L55) | 日志有 MONK 的补位与实际入梦记录。五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] |
| **ANCH-03** 清净寺自然锚点、古商旅后裔问渡及独立线索 | PASS | PASS | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M07 核对帆料货签。<br>[QingjingStructure][f34] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/qingjing_mosque.json][f35] · [textures/entity/guides/qingjing.png][f36] | 历史自动化或专服<br>[NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L56) | 日志有 MERCHANT 的补位与实际入梦记录。五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] |
| **ANCH-04** 草庵自然锚点、古迹守望者问渡及独立线索 | PASS | PASS | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M09 取得自述、唤名。<br>[CaoanStructure][f37] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/caoan.json][f38] · [textures/entity/guides/caoan.png][f39] | 历史自动化或专服<br>[NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L57) | 日志有 WATCHER 的补位与实际入梦记录。五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] |
| **ANCH-05** 古迹委托、三类宝箱、四件世界唯一遗珍及交易 | PARTIAL | PARTIAL | 按古迹配置普通、隐藏、宝库奖励，每件遗珍由全世界共享一次发放权，个人档保存领取收据。<br>[Landmark][f41] · [SiteCaches][f25] · [RelicClaims][f42] · [GuideMenu][f43] · [loot_table/chests/guandi/treasury.json][f44] | 历史自动化或专服<br>[GuideGameTests · guideTransactions · L18][f40]<br>[HeritageQA][f351] · [原行](REQUIREMENT_TRACEABILITY.md#L58) | 历史自然生成与重启用例覆盖四处开箱、争领、任务和去重。早期曾出现草庵缺 NPC，随后整轮通过。各箱的长期奖励概率和平衡仍待验证。<br>[G · L781][f45] · [四处初测及重启结果][f350] |
| **ANCH-06** 讲述者死亡、重载后继续同一份 M01 | PASS | PASS | 清理旧实体并以原标识补位，任务节点保存在玩家记录。<br>[SiteGuide][f24] · [SiteCaches][f25] · [StoryJournal][f46] · [structure/guandi/0_0.nbt][f47] | 历史自动化或专服<br>[NaturalAnchorAudit][f21] · [原行](REQUIREMENT_TRACEABILITY.md#L59) | 四处补位并成功交拓纹，关帝庙另有死亡后停服、原角色重登记录。<br>[N · L555][f29] · [NR · L547][f48] |
| **ANCH-07** 开天辟地斧左键老君岩开门，踏入取像，过期、满包及双向回程 | PASS | PASS | 未踏入约十秒关门，过门回收原像，按维度记下次落点。右键为金钟罩。<br>[DreamGate][f50] · [KaitianAxeItem][f51] · [GoldenGateRenderer][f52] · [dimension/citong_dream.json][f53] · [shaders/core/golden_gate.json][f54] | 历史自动化或专服<br>[DreamGateGameTests · axeOpensDreamGate · L37][f49] · [原行](REQUIREMENT_TRACEABILITY.md#L60) | 已验不踏入、到期、挤出满包一格、原像移除、再次放置及往返坐标。<br>[G · L781][f45] |
| **ANCH-08** 八方云界盘作为古迹导航、探访记录与付费跃迁入口 | PASS | PASS | 结构定位、各自探访记录、空间灵石消耗与已访召回由服务器判定。<br>[CompassSearch][f56] · [CompassTravel][f57] · [CompassExploration][f58] · [recipe/bafang_cloud_compass.json][f59] · [recipe/spatial_spirit_stone.json][f60] | 历史自动化或专服<br>[CompassGameTests · cloudCompassRecipeAndSites · L41][f55]<br>[CompassGameTests · cloudCompassLeap · L113][f55]<br>[CompassGameTests · cloudCompassVisitAndRecall · L203][f55]<br>[CompassGameTests · cloudCompassIndividualSave · L74][f55] · [原行](REQUIREMENT_TRACEABILITY.md#L61) | 对应配方、个人存档、跃迁及召回测试通过。<br>[G · L781][f45] |

## GEO · 地理与生成

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **GEO-01** 云海仙境生成云海仙山、灵雾花谷、青松古岭 | PASS | PASS | 由地理位置和高度选群系，生成山体、浮岛间隙及瀑柱。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/cloud_peaks.json][f65] · [worldgen/biome/mist_meadow.json][f66] · [worldgen/biome/pine_ridge.json][f67] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L70) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。cloud 有独立采样。<br>[W · L113][f68] |
| **GEO-02** 幽竹灵谷生成翠竹幽林、灵药溪谷、万木灵境 | PASS | PASS | 由地理位置和高度选群系，生成竹林、林地与溪谷。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/jade_bamboo.json][f69] · [worldgen/biome/herbal_creek.json][f70] · [worldgen/biome/spirit_forest.json][f71] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L71) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。grove 有独立采样。<br>[W · L113][f68] |
| **GEO-03** 寒霄雪域生成万年雪峰、玄冰洞天 | PASS | PASS | 由地理位置和高度选群系，生成雪峰和中层冰洞。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/ancient_snowpeaks.json][f72] · [worldgen/biome/glacial_grotto.json][f73] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L72) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。snow 有独立采样。<br>[W · L113][f68] |
| **GEO-04** 幽墟遗境生成古仙城遗址、寂灭荒林、沉渊古墓 | PASS | PASS | 由地理位置和高度选群系，生成地表废港、荒林及地下墓域。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/sunken_port.json][f74] · [worldgen/biome/withered_woods.json][f75] · [worldgen/biome/deep_necropolis.json][f76] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L73) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。ruins 有独立采样。<br>[W · L113][f68] |
| **GEO-05** 九霄天宫生成凌霄仙境、星河天池 | PASS | PASS | 由地理位置和高度选群系，生成高空山体、悬空底部及天池。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/celestial_terrace.json][f77] · [worldgen/biome/star_tarn.json][f78] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L74) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。sky 有独立采样。<br>[W · L113][f68] |
| **GEO-06** 归墟禁地生成无尽归墟、混沌裂界 | PASS | PASS | 由地理位置和高度选群系，生成深渊、裂隙及断裂岸地。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/last_tide.json][f79] · [worldgen/biome/chaos_rift.json][f80] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L75) | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较。abyss 有独立采样。<br>[W · L113][f68] |
| **GEO-07** 独立维度生成器，灵石、灵壤替代常规基底 | PASS | PASS | 维度配置选择自定义列生成器与群系源。列剖面写入梦境地层和表层。<br>[DreamChunkGenerator][f81] · [DreamColumn][f64] · [DreamBiomeSource][f63] · [dimension/citong_dream.json][f53] | 历史自动化或专服<br>[DreamGateGameTests · axeOpensDreamGate · L37][f49]<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L76) | 专服加载正确生成器与十五群系，新区块探针核查基底。<br>[G · L781][f45] · [W · L113][f68] |
| **GEO-08** 洞厅、地下河湖、矿道遗迹与封印空间可探索 | PARTIAL | PARTIAL | 六区洞厅按地形布置水域、装饰、箱表与一次性生物遭遇。<br>[UndergroundSite][f82] · [UndergroundFixtures][f83] · [DreamColumn][f64] · [worldgen/placed_feature/underground_fixtures.json][f84] · [loot_table/chests/underground/cloud.json][f85] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L77) | 六洞厅空腔及水量、六箱与重启指纹已测。逐处敌人、地下植被及全部重叠组合缺断言。<br>[W · L113][f68] |
| **GEO-09** 区块衔接、生成顺序与同种子重放 | PASS | FAIL | 统一世界坐标采样剖面，处理跨边界装饰与矿位。<br>[DreamColumn][f64] · [DreamChunkGenerator][f81] · [DreamAtlas][f62] · [dimension/citong_dream.json][f53] | 阶段 10 专服<br>[同序][f61] · [专服扫描](tools/spirit-vein-qa/java/VeinSurvey.java) · [原行](REQUIREMENT_TRACEABILITY.md#L78) | 旧测接缝及同序重放成功。阶段 10 正序复跑相同，逆序时 52,749 格中两格换矿，其中一格变档。[逐格比较](qa-results/stage10/comparison.json) |
| **GEO-10** 不改变主世界原版矿位及地形 | UNVERIFIED | PARTIAL | 梦境专属生成器与矿物群系标签限定作用域。工程另有既有主世界古迹及清源山生成。<br>[DreamChunkGenerator][f81] · [DreamDeposit][f86] · [dimension/citong_dream.json][f53] · [tags/worldgen/biome/minerals/cloud.json][f87] | 专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L79) | 16 世界对照中限制并发组逐格相同。默认并发同配置也有波动，开关只移除维度 JSON。阶段 10 未切换模组。[阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#geo-10) |
| **GEO-11** 群系专属植被、天气氛围和天空具有可辨识差异 | PARTIAL | PARTIAL | 按三维群系应用气候、植被、颜色，再用区域生态选择遭遇。<br>[DreamBiomeSource][f63] · [RegionalEcology][f88] · [worldgen/biome/jade_bamboo.json][f69] · [worldgen/biome/glacial_grotto.json][f73] · [six-regions-in-game.jpg][f89] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L80) | 群系集合和实景有证据。十五种群系的环境特效及各类天气下的视觉辨识未逐项验收。<br>[W · L113][f68] |

## MIN · 矿物、纯度与灵脉

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **MIN-01** 核心矿 · 云纹灵石的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/cloud/cloudstone_vein.json][f92] · [worldgen/placed_feature/minerals/cloud/cloudstone_vein.json][f93] · [loot_table/blocks/cloudstone_ore.json][f94] · [textures/block/cloudstone_ore.png][f95] · [recipe/minerals/cloudstone_smelting.json][f96] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L89) | 两种子实际找到 cloudstone_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-02** 核心矿 · 青木灵晶的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/grove/wood_jade_vein.json][f97] · [worldgen/placed_feature/minerals/grove/wood_jade_vein.json][f98] · [loot_table/blocks/wood_jade_ore.json][f99] · [textures/block/wood_jade_ore.png][f100] · [recipe/minerals/wood_jade_smelting.json][f101] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L90) | 两种子实际找到 wood_jade_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-03** 核心矿 · 寒髓晶的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/snow/frost_marrow_chamber.json][f102] · [worldgen/placed_feature/minerals/snow/frost_marrow_chamber.json][f103] · [loot_table/blocks/frost_marrow_ore.json][f104] · [textures/block/frost_marrow_ore.png][f105] · [recipe/minerals/frost_marrow_smelting.json][f106] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L91) | 两种子实际找到 frost_marrow_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-04** 核心矿 · 幽墟玄铁的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/ruins/ruin_iron_vein.json][f107] · [worldgen/placed_feature/minerals/ruins/ruin_iron_vein.json][f108] · [loot_table/blocks/ruin_iron_ore.json][f109] · [textures/block/ruin_iron_ore.png][f110] · [recipe/minerals/ruin_iron_smelting.json][f111] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L92) | 两种子实际找到 ruin_iron_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-05** 核心矿 · 天星砂的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/sky/star_sand_vein.json][f112] · [worldgen/placed_feature/minerals/sky/star_sand_vein.json][f113] · [loot_table/blocks/star_sand_ore.json][f114] · [textures/block/star_sand_ore.png][f115] · [recipe/minerals/star_sand_smelting.json][f116] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L93) | 两种子实际找到 star_sand_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-06** 核心矿 · 归墟晶核的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/abyss/abyss_core_chamber.json][f117] · [worldgen/placed_feature/minerals/abyss/abyss_core_chamber.json][f118] · [loot_table/blocks/abyss_core_ore.json][f119] · [textures/block/abyss_core_ore.png][f120] · [recipe/minerals/abyss_core_smelting.json][f121] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L94) | 两种子实际找到 abyss_core_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-07** 辅助矿 · 赤炎晶的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/ruins/ember_crystal_vein.json][f122] · [worldgen/placed_feature/minerals/ruins/ember_crystal_vein.json][f123] · [loot_table/blocks/ember_crystal_ore.json][f124] · [textures/block/ember_crystal_ore.png][f125] · [recipe/minerals/ember_crystal_smelting.json][f126] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L95) | 两种子实际找到 ember_crystal_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-08** 辅助矿 · 紫雷石的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/snow/thunderstone_vein.json][f127] · [worldgen/placed_feature/minerals/snow/thunderstone_vein.json][f128] · [loot_table/blocks/thunderstone_ore.json][f129] · [textures/block/thunderstone_ore.png][f130] · [recipe/minerals/thunderstone_smelting.json][f131] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L96) | 两种子实际找到 thunderstone_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-09** 辅助矿 · 月华玉的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/grove/moon_jade_vein.json][f132] · [worldgen/placed_feature/minerals/grove/moon_jade_vein.json][f133] · [loot_table/blocks/moon_jade_ore.json][f134] · [textures/block/moon_jade_ore.png][f135] · [recipe/minerals/moon_jade_smelting.json][f136] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L97) | 两种子实际找到 moon_jade_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-10** 辅助矿 · 空冥石的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/cloud/voidstone_chamber.json][f137] · [worldgen/placed_feature/minerals/cloud/voidstone_chamber.json][f138] · [loot_table/blocks/voidstone_ore.json][f139] · [textures/block/voidstone_ore.png][f140] · [recipe/minerals/voidstone_smelting.json][f141] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L98) | 两种子实际找到 voidstone_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-11** 辅助矿 · 星辰铁的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/sky/stellar_iron_vein.json][f142] · [worldgen/placed_feature/minerals/sky/stellar_iron_vein.json][f143] · [loot_table/blocks/stellar_iron_ore.json][f144] · [textures/block/stellar_iron_ore.png][f145] · [recipe/minerals/stellar_iron_smelting.json][f146] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L99) | 两种子实际找到 stellar_iron_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-12** 辅助矿 · 玄阴石的生成、采收与冶炼 | PASS | PASS | 由群系、母岩、高度、频率和矿床形状决定矿位。挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/abyss/yin_stone_vein.json][f147] · [worldgen/placed_feature/minerals/abyss/yin_stone_vein.json][f148] · [loot_table/blocks/yin_stone_ore.json][f149] · [textures/block/yin_stone_ore.png][f150] · [recipe/minerals/yin_stone_smelting.json][f151] | 历史自动化或专服<br>[WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L100) | 两种子实际找到 yin_stone_ore，探针检查生成格的群系和高度。采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] |
| **MIN-13** 空冥石的产区按资源方案调整为幽墟主产、云海稀有副产 | FAIL | PASS | 云海保留稀有矿室，三个幽墟群系接入独立矿室。<br>[DreamDeposit](src/main/java/com/example/examplemod/mineral/DreamDeposit.java) · [幽墟矿室](src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/voidstone_chamber.json) · [旧港][f74] · [寂灭荒林][f75] · [沉渊古墓][f76] | 阶段 2 专服，阶段 10 抽查<br>[扫描](tools/voidstone-qa/VoidstoneSurvey.java) · [阶段 2](VOIDSTONE_FIX_REPORT.md) · [原行](REQUIREMENT_TRACEABILITY.md#L101) | 四种子每百适宜区块幽墟 34.75、云海 12.57，达标。512 旧块无补刷，190 新块出 11 室。当前包七项配置相同。[阶段 2 原始结果](build/voidstone-phase2/final/verification.json) |
| **MIN-14** 普通、精纯、上品、极品四档，掉落、分堆、已鉴定状态与独立纹理 | UNVERIFIED | PARTIAL | 矿格状态与物品组件保存纯度和鉴定，旧物缺省普通。<br>[OreQuality](src/main/java/com/example/examplemod/mineral/OreQuality.java) · [DreamMinerals](src/main/java/com/example/examplemod/mineral/DreamMinerals.java) · [MineralWorkstations](src/main/java/com/example/examplemod/mineral/MineralWorkstations.java) · [方块状态][f152] | 自动化及客户端模型<br>[OreQualityGameTests](src/main/java/com/example/examplemod/mineral/OreQualityGameTests.java) · [测试日志](build/ore-quality/acceptance.log) · [模型](build/ore-quality/client/quality-models.txt) · [原行](REQUIREMENT_TRACEABILITY.md#L102) | 设档 48 组合与客户端 144+48 模型选择有实测。天然档位跨阶段仅 46/48，缺极品归墟晶核、极品紫雷石。未采到不能推断概率为零。[样本](qa-results/stage10/comparison.json) |
| **MIN-15** 保级加工、配方及纯度效果传递 | UNVERIFIED | PARTIAL | 传递纯度和配方效果，富矿数据尚缺消费入口。<br>[OreQuality](src/main/java/com/example/examplemod/mineral/OreQuality.java) · [DreamDeposit](src/main/java/com/example/examplemod/mineral/DreamDeposit.java) · [OreSample](src/main/java/com/example/examplemod/mineral/OreSample.java) · [富矿表](src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/ore_source/rich_core.json) | 自动化及专服<br>[OreQualityGameTests](src/main/java/com/example/examplemod/mineral/OreQualityGameTests.java) · [测试日志](build/ore-quality/acceptance.log) · [原行](REQUIREMENT_TRACEABILITY.md#L103) | 四档熔炼、高炉、漏斗、精炼、最低主材档及成品效果有断言。三种来源各覆盖 1,000 个取值。未见富矿权重接入与匹配灵脉的实测。[加工结果](ORE_QUALITY_REPORT.md) |
| **MIN-16** 四级七属性天然灵脉、范围、浓度、储量、发现与开采 | UNVERIFIED | PARTIAL | 候选网格生成脉心、连通脉纹，按三维距离勘测采收。<br>[NaturalSpiritVeins](src/main/java/com/example/examplemod/worldgen/dream/NaturalSpiritVeins.java) · [SpiritVeinSettings](src/main/java/com/example/examplemod/worldgen/dream/SpiritVeinSettings.java) · [VeinFields](src/main/java/com/example/examplemod/arts/VeinFields.java) · [VeinPractice](src/main/java/com/example/examplemod/arts/VeinPractice.java) | 专服及阶段 8 客户端采集<br>[专服扫描](tools/spirit-vein-qa/java/VeinSurvey.java) · [阶段 5](SPIRIT_VEIN_GAMEPLAY_REPORT.md) · [原行](REQUIREMENT_TRACEABILITY.md#L104) | 三种子 72 核 839 脉纹，四级七属、三维边界和采集有证。实际客户端在预定位核心采集，关粒子自主寻脉未证。[生成](SPIRIT_VEIN_GENERATION_REPORT.md) · [实采](BUILD_AND_RUNTIME_REPORT.md) |
| **MIN-17** 灵脉影响打坐、植物、洞府、聚灵阵与宗门设施 | UNVERIFIED | PARTIAL | 结算有效脉源及修炼、聚灵阵收益。<br>[VeinPractice](src/main/java/com/example/examplemod/arts/VeinPractice.java) · [VeinFields](src/main/java/com/example/examplemod/arts/VeinFields.java) · [Abodes](src/main/java/com/example/examplemod/arts/Abodes.java) · [Formations](src/main/java/com/example/examplemod/arts/Formations.java) | 专服<br>[阶段 5](SPIRIT_VEIN_GAMEPLAY_REPORT.md) · [原行](REQUIREMENT_TRACEABILITY.md#L105) | 脉内外打坐、洞府及阵法有收益对照，未查到植物生长和宗门设施读取场域的结算路径。[场域实测](SPIRIT_VEIN_GAMEPLAY_REPORT.md) |
| **MIN-18** 灵脉多人扣量、耗竭和重载幂等 | UNVERIFIED | PASS | 主线程扣量，替换储量文件后发奖，按玩家与刻去重。<br>[VeinReserves](src/main/java/com/example/examplemod/arts/VeinReserves.java) · [VeinPractice](src/main/java/com/example/examplemod/arts/VeinPractice.java) | 专服模拟双人，客户端仅重启采集<br>[阶段 5](SPIRIT_VEIN_GAMEPLAY_REPORT.md) · [原行](REQUIREMENT_TRACEABILITY.md#L106) | 两 UUID 同刻争最后 12 点仅一人取得，争最后 1 点仅一阵强化。区块卸载及重启读回正确。仅限正常保存和已测异常。[并发](build/vein-play/run-lo9wv27n/61027/play.log) · [重启](build/vein-play/run-lo9wv27n/61027/restart.log) |

## EXP · 六域探索与任务

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **EXP-01** 云海仙境药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 雾铃花、盘松蛛母、青元调息诀。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/cloud.nbt][f164] · [loot_table/chests/expeditions/cloud.json][f165] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L115) | 专服 verified CLOUD，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-02** 幽竹灵谷药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 七叶药苗、噬根毒螯、回春阵。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/grove.nbt][f168] · [loot_table/chests/expeditions/grove.json][f169] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L116) | 专服 verified GROVE，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-03** 寒霄雪域药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 霜衣苔、寒霄弦卫、玄冰护体诀。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/snow.nbt][f170] · [loot_table/chests/expeditions/snow.json][f171] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L117) | 专服 verified SNOW，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-04** 幽墟遗境药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 凝露石耳、旧港执戈俑、返照录。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/ruins.nbt][f172] · [loot_table/chests/expeditions/ruins.json][f173] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L118) | 专服 verified RUINS，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-05** 九霄天宫药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 星纹莎草、巡星执律使、贯星指与浑天仪。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/sky.nbt][f174] · [loot_table/chests/expeditions/sky.json][f175] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L119) | 专服 verified SKY，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-06** 归墟禁地药圃、隐藏药藏、祭坛挑战及个人首通 | PASS | PASS | 潮灯草、归墟潮王、回潮阵、冠胎与六印戒。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/abyss.nbt][f176] · [loot_table/chests/expeditions/abyss.json][f177] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L120) | 专服 verified ABYSS，检查区块中的祭坛、箱与药株，授印和重复奖励过滤。六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] |
| **EXP-07** 六域所列稀有材料、区域工艺和主线线索按指定路线取得 | PARTIAL | PARTIAL | 已有区域矿药、秘境和首通。基础戒用铜与灵石原石，回阳晷使用天星砂和星辰铁。<br>[RegionalEcology][f88] · [Expeditions][f161] · [ArtCommission][f178] · [recipe/holding_ring.json][f179] · [recipe/relic/sun_dial.json][f180] | 历史自动化或专服<br>[ExpeditionAudit][f160]<br>[DreamMineralGameTests · dreamRingAndAscension · L63][f90] · [原行](REQUIREMENT_TRACEABILITY.md#L121) | 幽墟空冥主产已达标。云纹基础戒、显迹孢粉、玄冰晶簇、星铁改剑、混沌隙髓等指定路线仍缺完整回执。<br>[X · L588][f166] · [G · L781][f45] |
| **EXP-08** 每区的专属灵兽、隐藏 NPC、个人谜题、成就和章节交叉线索 | PARTIAL | PARTIAL | 现有具名生物、药藏、宗门长老和首通传承。原方案列六组具名人物、谜题和成就。<br>[RegionalEcology][f88] · [Expeditions][f161] · [StoryActions][f26] · [loot_table/chests/expeditions/sky.json][f175] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L122) | 六处现行挑战已跑通。未见“活水归根”“倒影成图”等六套指定个人谜题、成就与证词逐一结算。<br>[X · L588][f166] |
| **EXP-09** 跨境任务、献核、守阵见证及轮值保底晶核 | UNVERIFIED | PASS | 归墟坛按角色记见证、催印、献核与分轮目标，晋升时复核。<br>[SpecialQuests](src/main/java/com/example/examplemod/quest/SpecialQuests.java) · [BreakthroughRitual](src/main/java/com/example/examplemod/cultivation/BreakthroughRitual.java) · [宝印配方](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ascension_seal.json) | 专服，客户端仅查状态<br>[阶段 6](SPECIAL_QUEST_REPORT.md) · [旧档起测](build/special-quests/legacy-final/quest.log) · [原行](REQUIREMENT_TRACEABILITY.md#L123) | 确认方案的三项轮值合领一核、催印与一次献核、突破中断重试、旧羽化补做、满包待领和双人隔离有专服实测。未作生存通关。[任务](build/special-quests/final/quest.log) · [续做](build/special-quests/final/restart.log) · [旧档](build/special-quests/legacy-final/restart.log) |
| **EXP-10** 区域生产和交易读矿质、设施权限、配额与贡献 | PARTIAL | PARTIAL | 已有宗门交易、丹药、戒指、法宝和阵材消耗。尚缺按纯度交易、灵脉设施加工及多系统区域供需链。<br>[SectRecords][f187] · [Alchemy][f153] · [Relics][f154] · [Formations][f155] · [recipe/relic/crane_crown.json][f188] | 历史自动化或专服<br>[SectGameTests · medicinalPlantTrade · L88][f185]<br>[RelicGameTests · refineAndInscribe · L56][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L124) | 已验证矿质加工、灵药交易和法宝铭纹。鉴矿收购、设施权限与配额、贡献换勘探图未形成全链证据。<br>[G · L781][f45] |
| **EXP-11** 跨区域资源平衡、额外八种子、概率模拟和生存收集时间 | PARTIAL | PARTIAL | 现有双种子产量可复查。规划要求独立种子、十万次概率采样及首戒和空冥石取得时长。<br>[DreamDeposit][f86] · [Expeditions][f161] · [worldgen/placed_feature/minerals/cloud/voidstone_chamber.json][f138] | 历史自动化或专服<br>[WorldAudit][f61] · [原行](REQUIREMENT_TRACEABILITY.md#L125) | 空冥专项扩至四种子，灵脉另有三种子，不能合计为独立全资源试验。缺额外八种子、概率及生存工时。<br>[W · L113][f68] |

## CULT · 修炼、功法与御剑

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **CULT-01** 七境各分初中后期，修为、灵气上限、恢复、属性与能力 | PASS | PASS | 凝气→筑基→金丹→元婴→化神→婴变→羽化，共 21 阶。服务端按配置结算落地修炼、回气、晋升和能力门槛。<br>[Rank][f190] · [CultivationData][f191] · [Cultivation][f156] · [CultivationConfig][f192] | 历史自动化或专服<br>[CultivationGameTests · progression · L20][f189] · [原行](REQUIREMENT_TRACEABILITY.md#L134) | 逐阶段校验所需修为、灵气与属性，验证缺修为、缺灵气和末阶越界。<br>[G · L781][f45] |
| **CULT-02** 玩家修炼数据独立，死亡、维度切换与重连 | PASS | PASS | 附件随本人同步，重生复制数据并重算属性。<br>[Cultivation][f156] · [CultivationData][f191] · [Rank][f190] | 历史自动化或专服<br>[CultivationGameTests · playerLifecycle · L59][f189]<br>[MigrationAudit][f193] · [原行](REQUIREMENT_TRACEABILITY.md#L135) | 独立玩家、跨维、死亡、重登断言通过，真实存档升级后再重启保留羽化角色。<br>[G · L781][f45] · [L · L525][f194] · [LR · L522][f195] |
| **CULT-03** 突破需修为、祭材、姿态与可中断仪式，成功才晋级 | PASS | PASS | 坛上受理条件、耗材与持续仪式分别结算，中断可重新尝试。<br>[BreakthroughRitual][f181] · [Cultivation][f156] · [CultivationCommands][f197] · [particles/ritual_rune.json][f198] | 历史专项及[生存片段](SURVIVAL_CONTINUATION_REPORT.md)<br>[RealmGameTests · ritual · L30][f196]<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L136) | 缺材、重复开坛、中断与成功已测。专项实际采 63 枚祭材，走完 18 次仪式至羽化初期。<br>[G · L781][f45] · [M · L526][f199] |
| **CULT-04** 五类功法、品质、境界、学习、收藏、永久保存与装备 | PASS | PASS | 13 份定义，心法、术法、炼体、秘术、阵法各有装备槽。检查境界，学习记录按功法 ID 随人保存。<br>[Technique][f202] · [TechniqueManual][f203] · [TechniqueData][f204] · [Techniques][f205] · [dreamingofvisitingcoraltrees/technique/thunder_finger.json][f206] | 历史客户端有记录<br>[TechniqueGameTests · manualsCastingAndPersistence · L66][f200]<br>[TechniqueClientCheck][f201] · [原行](REQUIREMENT_TRACEABILITY.md#L137) | 服务端检查学习与保存，早期实际客户端图鉴操作确认装备回传。<br>[G · L781][f45] · [TC · L1][f207] |
| **CULT-05** 功法释放、熟练度、耗气、冷却、组合效果与失效返还 | PASS | PASS | 服务端校验已学、装备、目标与冷却，施法提高熟练度，联动读装备槽。<br>[Techniques][f205] · [TechniqueVisuals][f208] · [dreamingofvisitingcoraltrees/technique/jade_breath.json][f209] · [dreamingofvisitingcoraltrees/technique/restoring_circle.json][f210] | 历史自动化或专服<br>[TechniqueGameTests · starterEffects · L24][f200]<br>[TechniqueGameTests · manualsCastingAndPersistence · L66][f200] · [原行](REQUIREMENT_TRACEABILITY.md#L138) | 基础功法实际效果、学习门槛、组合和持久化有断言。覆盖基础行为，未逐个证明所有扩展数据组合。<br>[G · L781][f45] |
| **CULT-06** 数据驱动扩展功法，无职业或灵根锁定 | PARTIAL | PARTIAL | 世界定义经 Codec 加载，角色有效性由境界及学习记录决定，多门派功法可兼习。<br>[Technique][f202] · [Techniques][f205] · [SectRecords][f187] · [dreamingofvisitingcoraltrees/technique/listening_blade.json][f211] | 历史客户端注册表同步<br>[SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[TechniqueClientCheck][f201] · [原行](REQUIREMENT_TRACEABILITY.md#L139) | 客户端收到既有注册表，支持跨宗学艺。第三方功法包增删、热重载与旧装备恢复未测。<br>[G · L781][f45] · [TC · L1][f207] |
| **CULT-07** 御剑七境门槛、基础起降、灵气、碰撞和高阶剑遁 | PASS | PASS | 凝气禁飞，筑基起飞，金丹提升，元婴突进，化神增强，婴变和羽化剑遁。服务端控制移动、扣气及冷却。<br>[SwordFlight][f212] · [CultivationConfig][f192] · [SwordRenderer][f213] · [recipe/jade_flying_sword.json][f214] | 历史专项及[生存片段](SURVIVAL_CONTINUATION_REPORT.md)<br>[RealmGameTests · flight · L54][f196]<br>[RealmGameTests · swordEscape · L90][f196] · [原行](REQUIREMENT_TRACEABILITY.md#L140) | 断言凝气拒绝、筑基起降、障碍停止、各级突进耗气及外人不能操控。<br>[G · L781][f45] |
| **CULT-08** 飞剑默认站立、再次互动坐下，同步骑手、观察者及落地 | PASS | PASS | 同步骑乘姿势，持剑或互动切换。骑乘位移与落地由服务端广播。<br>[SwordFlight][f212] · [SwordRenderer][f213] · [recipe/jade_flying_sword.json][f214] | 历史客户端有记录<br>[RealmGameTests · flight · L54][f196]<br>[FlightClientAudit][f215]<br>[FlightServerAudit][f216] · [原行](REQUIREMENT_TRACEABILITY.md#L141) | 站坐由早期客户端专项核实。后续双客户端在 Z=13032 同见跨区块骑乘，专服在 Z=13037 记录降落。<br>[G · L781][f45] · [FP · L1][f217] · [F · L639][f218] · [FO · L1][f219] |
| **CULT-09** 境界战斗、招架和阶段 Boss | PASS | PASS | 境界提供基础强度，招架要求时机和方向，镇坛剑使按生命阶段切换范围攻击。<br>[RealmCombat][f220] · [RealmGuardian][f221] · [CultivationAbility][f222] · [particles/ward_pulse.json][f223] | 历史自动化或专服<br>[RealmGameTests · counter · L125][f196]<br>[RealmGameTests · guardian · L154][f196] · [原行](REQUIREMENT_TRACEABILITY.md#L142) | 正面格挡与耗气、第二击穿过、内外环与第三阶段双环均有断言。<br>[G · L781][f45] |
| **CULT-10** 长期成长曲线和不同功法法宝流派的战斗平衡 | UNVERIFIED | PARTIAL | 境界、基础威力、铭纹和功法联动共同影响收益。<br>[CultivationConfig][f192] · [Relics][f154] · [Techniques][f205] · [SanctuaryBattle][f162] | 专项，客户端预置单战<br>[FinalFightAudit][f224]<br>[FightServerAudit][f225] · [原行](REQUIREMENT_TRACEABILITY.md#L143) | 20 次加速突破、18 次固定靶施法和一份未完生存档。缺两份自筹计时及分流派对战。[专项](UNVERIFIED_VERIFICATION_REPORT.md#cult-10) |

## RING · 储物戒指

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **RING-01** 五级戒指、默认容量、配方升级与独立身份 | PASS | PASS | 纳物、青玉、乾坤、虚空、须弥分别 18、27、36、45、54 格。实体戒指按凭据查世界戒库，升级沿用原库。<br>[StorageRings][f229] · [RingItem][f230] · [RingKey][f231] · [RingVaults][f232] · [recipe/holding_ring.json][f179] · [recipe/sumeru_ring.json][f233] | 历史自动化或专服<br>[StorageRingGameTests · identityAndUpgrades · L141][f228]<br>[StorageRingGameTests · savedVaultPreservesSlotsAndComponents · L371][f228] · [原行](REQUIREMENT_TRACEABILITY.md#L152) | 五级升级、格数、凭据及内容保留有用例。<br>[G · L781][f45] |
| **RING-02** 戒库 GUI 实物存取、快捷移动、转交后原持有人失去访问 | PASS | PASS | 开菜单和每次移动核对持有位置、凭据和服务端库存。<br>[RingMenu][f236] · [RingClick][f237] · [RingVaults][f232] · [RingScreen][f238] · [models/item/holding_ring.json][f239] | 历史客户端有记录<br>[StorageRingGameTests · transfersAndReplay · L65][f228]<br>[RingNetworkAudit][f234]<br>[RingClientAudit][f235] · [原行](REQUIREMENT_TRACEABILITY.md#L153) | 双客户端交接同一枚戒指和 37 枚绿宝石，重登核对归属、余额。非持有访问另由自动化断言。<br>[G · L781][f45] · [R · L697][f240] · [RC · L1][f241] · [F · L639][f218] |
| **RING-03** 普通格超量堆叠，含满耐久工具、武器、装备及组件差异 | PASS | PASS | 以物品和组件区分种类，用 BigInteger 另存数量，取出时还原合法物品堆。<br>[RingPocket][f242] · [RingMenu][f236] · [PocketView][f243] | 历史自动化或专服<br>[StorageRingGameTests · mixedSlotsAndEquipment · L223][f228]<br>[StorageRingGameTests · transfersAndReplay · L65][f228] · [原行](REQUIREMENT_TRACEABILITY.md#L154) | 测试超原版上限、同种装备、磨损差异、满背包快捷移动及存档还原。<br>[G · L781][f45] |
| **RING-04** 玩家指定任意混装格，随阶增加配额，每格最多 64 种 | PASS | PASS | 默认各级可指定 1 至 5 格。单格不同种类封顶 64，同种继续累加，旧超额格可取回。<br>[StorageRings][f229] · [RingPocket][f242] · [RingMenu][f236] | 历史自动化或专服<br>[StorageRingGameTests · pocketTypeAndLegacyLimits · L284][f228]<br>[StorageRingGameTests · identityAndUpgrades · L141][f228] · [原行](REQUIREMENT_TRACEABILITY.md#L155) | 第 65 种被拒且不扣物，已有种类超过 64 件仍可入，升级及旧超限存档通过。<br>[G · L781][f45] |
| **RING-05** 移动、死亡、丢弃、创造复制、重放与损坏戒库隔离 | PASS | PASS | 凭据与持有检查保护写入。解码失败的单库单独封存。<br>[RingVaults][f232] · [CreativeRingMoves][f244] · [RingMenu][f236] · [RingKey][f231] | 历史自动化或专服<br>[StorageRingGameTests · custodyAndDeath · L104][f228]<br>[StorageRingGameTests · creativeTransfers · L189][f228]<br>[StorageRingGameTests · unreadablePocketSurvivesHealthyVaultWrites · L343][f228] · [原行](REQUIREMENT_TRACEABILITY.md#L156) | 死亡掉落、创造路径及健康戒库读写通过。另证实正常保存前强退可回到上一保存点。<br>[G · L781][f45] · [CR · L521][f245] |
| **RING-06** 写盘过程中异常退出、不同时间点库存与戒库混用 | UNVERIFIED | PASS | 戒与库核对检查点，玩家与戒库通过预写日志恢复。<br>[RingVaults][f232] · [RingKey][f231] · [RingTransactions](src/main/java/com/example/examplemod/storage/RingTransactions.java) | 专服与集成服客户端<br>[MigrationAudit][f193] · [VaultCheck](tools/unverified-qa/java/VaultCheck.java) · [原行](REQUIREMENT_TRACEABILITY.md#L157) | 阶段 7 混档曾出现 23 变 16 或 30。修复后错批拒开，故障恢复 7+16，客户端两次 12+11，64 模拟连接重启总量 1,472。[初修](RING_06_FIX_REPORT.md) · [恢复](build/ring06/ownerCheck.log) · [负测](build/ring06/faultFinal.log) |
| **RING-07** 剧情留舱戒的九格个人空间、死亡后补领 | PASS | PASS | 留舱内容存在玩家档，重新领取戒体可取回原舱。五级戒另走按戒身份的世界存储。<br>[HoldfastRing][f246] · [StoryActions][f26] · [Journal][f247] · [recipe/minerals/holdfast_ring.json][f248] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[DreamMineralGameTests · dreamRingAndAscension · L63][f90]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L158) | 九格、禁嵌套、重开取物和补戒后个人舱格通过。<br>[G · L781][f45] · [S · L592][f30] · [SR · L530][f249] |

## RELIC · 法宝

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **RELIC-01** 凝气 · 初阶法器 · 分潮针 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放单体攻击并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tide_needle.json][f252] · [recipe/relic/tide_needle.json][f253] · [models/item/relic/tide_needle.json][f254] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L167) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-02** 筑基 · 中阶法器 · 玄甲镜 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放护体并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tortoise_mirror.json][f255] · [recipe/relic/tortoise_mirror.json][f256] · [models/item/relic/tortoise_mirror.json][f257] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L168) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-03** 金丹 · 高阶法器 · 照心莲灯 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放治疗并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/lotus_lamp.json][f258] · [recipe/relic/lotus_lamp.json][f259] · [models/item/relic/lotus_lamp.json][f260] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L169) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-04** 元婴 · 灵器 · 镇潮钟 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放范围减速并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tide_bell.json][f261] · [recipe/relic/tide_bell.json][f262] · [models/item/relic/tide_bell.json][f263] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L170) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-05** 化神 · 高阶灵器 · 引霆扇 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放扇形攻击并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/storm_fan.json][f264] · [recipe/relic/storm_fan.json][f265] · [models/item/relic/storm_fan.json][f266] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L171) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-06** 婴变 · 古宝 · 回阳晷 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放队伍增益并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/sun_dial.json][f267] · [recipe/relic/sun_dial.json][f180] · [models/item/relic/sun_dial.json][f268] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L172) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-07** 羽化 · 仙宝 · 云鹤仙冠 | PASS | PASS | 数据指定最低境界、品质和类别。服务器施放浮空缓降并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/crane_crown.json][f269] · [recipe/relic/crane_crown.json][f188] · [models/item/relic/crane_crown.json][f270] | 历史自动化或专服<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L173) | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] |
| **RELIC-08** 法宝获取、收藏、图鉴、炼化、装备卸下和被动 | PASS | PASS | 检查真实器胎、境界和已有收藏，服务端同步单一本命槽及附加属性。<br>[RelicVessel][f272] · [RelicState][f273] · [RelicScreen][f274] · [Relics][f154] · [textures/gui/dao/seals.png][f275] | 历史客户端有记录<br>[RelicGameTests · bindCarriedVessel · L29][f186]<br>[RelicGameTests · craftTrainAdvanceAndPersist · L112][f186]<br>[DaoClientCheck][f271] · [原行](REQUIREMENT_TRACEABILITY.md#L174) | 他人物品及重复炼化被拒，实际客户端炼化、装备、卸下及七页界面联动通过。<br>[G · L781][f45] · [UI · L1][f276] |
| **RELIC-09** 培养、升级、进阶、铭纹、耐久、修复和功法搭配 | PASS | PASS | 材料与施放积累成长，进阶有境界条件。耗尽停用被动，修复保留冷却，铭纹改变威力。<br>[Relics][f154] · [RelicState][f273] · [RelicSkills][f251] · [recipe/relic/tide_needle.json][f253] | 历史专项及[生存片段](SURVIVAL_CONTINUATION_REPORT.md)<br>[RelicGameTests · refineAndInscribe · L56][f186]<br>[RelicGameTests · craftTrainAdvanceAndPersist · L112][f186]<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L175) | 代表低阶法宝满级进阶、门槛、修复、功法减耗增效与保存通过。<br>[G · L781][f45] |
| **RELIC-10** 化神额外法宝九霄浑天仪及区域获取 | PARTIAL | PARTIAL | 九霄首通发器胎并提供对应技能定义。<br>[Relics][f154] · [Expeditions][f161] · [ExpeditionItems][f182] · [dreamingofvisitingcoraltrees/relic/armillary_sphere.json][f277] · [models/item/armillary_sphere.json][f278] | 历史自动化或专服<br>[ExpeditionAudit][f160]<br>[RelicGameTests · allSevenSkills · L159][f186] · [原行](REQUIREMENT_TRACEABILITY.md#L176) | 六域脚本核对器胎奖励总数。七技能用例覆盖七件基础器，缺浑天仪独立施放断言。<br>[X · L588][f166] · [G · L781][f45] |
| **RELIC-11** 重要法宝专属图标、模型、特效、音效与数据扩展 | PARTIAL | PARTIAL | 注册表加载数据，客户端关联渲染与声音。仓库保存七基础器的模型与音频文件。<br>[RelicAssets][f280] · [RelicClient][f281] · [Relic][f250] · [sounds/relic/tide_needle.ogg][f282] · [particles/relic_tide_needle.json][f283] · [models/item/relic/tide_needle.json][f254] | 历史客户端有记录<br>[RelicClientCheck][f279] · [原行](REQUIREMENT_TRACEABILITY.md#L177) | 早期客户端确认七个模型、定义及装备同步。逐器音效、粒子观感及新增数据包兼容未完整实测。<br>[RELUI · L1][f284] |

## SECT · 宗门

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **SECT-01** 太虚剑宗驻地、建筑及五种常驻职位 | PASS | PASS | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/taixu.nbt][f288] · [textures/entity/sects/taixu/master.png][f289] | 历史自动化或专服<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L186) | 专服 TAIXU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] |
| **SECT-02** 丹霞仙宗驻地、建筑及五种常驻职位 | PASS | PASS | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/danxia.nbt][f291] · [textures/entity/sects/danxia/master.png][f292] | 历史自动化或专服<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L187) | 专服 DANXIA 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] |
| **SECT-03** 玄武山宗驻地、建筑及五种常驻职位 | PASS | PASS | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/xuanwu.nbt][f293] · [textures/entity/sects/xuanwu/master.png][f294] | 历史自动化或专服<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L188) | 专服 XUANWU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] |
| **SECT-04** 天衍宗驻地、建筑及五种常驻职位 | PASS | PASS | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/tianyan.nbt][f295] · [textures/entity/sects/tianyan/master.png][f296] | 历史自动化或专服<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L189) | 专服 TIANYAN 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] |
| **SECT-05** 幽墟古宗驻地、建筑及五种常驻职位 | PASS | PASS | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/youxu.nbt][f297] · [textures/entity/sects/youxu/master.png][f298] | 历史自动化或专服<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L190) | 专服 YOUXU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] |
| **SECT-06** 委托、声望、交易、传承、可拜主要宗门和跨门访学 | PASS | PASS | 弟子接委托、查阁交料、个人声望达标后求学。四个现世宗门允许拜师，古宗遗影授艺。<br>[SectRecords][f187] · [SectMenu][f299] · [SectResident][f287] · [structure/sects/taixu.nbt][f288] | 历史客户端买卖，其余按专服<br>[SectGameTests · swordSchoolApprenticeship · L111][f185]<br>[SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[SectGameTests · medicinalPlantTrade · L88][f185] · [原行](REQUIREMENT_TRACEABILITY.md#L191) | 未达标入门、缺料交付、重复领取受拒，跨宗学艺与保留师承通过。另有客户端实际买卖灵药。<br>[G · L781][f45] · [ART · L1][f300] |
| **SECT-07** NPC 默认中立、遭攻击反击、停战与补员 | PASS | PASS | 敌对按玩家和宗门记录。守卫协防，和解后撤销目标，职位空缺可补位。<br>[SectResident][f287] · [SectRecords][f187] · [SectVacancies][f301] · [textures/entity/sects/taixu/disciple.png][f302] | 历史自动化或专服<br>[SectGameTests · defendersStandDown · L66][f185]<br>[SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[SectAudit][f285] · [原行](REQUIREMENT_TRACEABILITY.md#L192) | 起始中立、独立仇恨、协防及停战断言通过，太虚宗主另有补员观察。<br>[G · L781][f45] · [SE · L581][f290] |
| **SECT-08** 藏书阁、藏宝阁、炼丹室、演武场、传功殿有对应服务 | PARTIAL | PARTIAL | 五职位提供可执行服务，藏书查阅、货物交付、交易和拜师按进度开放。<br>[SectSites][f159] · [SectMenu][f299] · [SectRecords][f187] · [structure/sects/taixu.nbt][f288] | 历史客户端会见界面<br>[SectAudit][f285]<br>[SectGameTests · swordSchoolApprenticeship · L111][f185] · [原行](REQUIREMENT_TRACEABILITY.md#L193) | 五宗驻地、设施标牌、模型和会见界面有记录，缺五宗逐设施服务、门槛与场景实证。<br>[SE · L581][f290] · [G · L781][f45] · [SX · L1][f303] |

## QUEST · 五章主线、支线与隐藏任务

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **QUEST-01** 梦入仙域 · M01 背面的刻痕 | PASS | PASS | 问渡翻牌、辨尾缆，取得入梦凭据。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L202) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-02** 梦入仙域 · M02 空位有人 | PASS | PASS | 系三根缆，开启渡亭回梦点。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L203) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-03** 梦入仙域 · M03 借你一格 | PASS | PASS | 借留舱戒、取线缝袖、听完十八声。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L204) | 四名测试角色沿各自师承执行该节点，专服整链通过。另验补戒、错针和旧菜单按钮。<br>[S · L592][f30] |
| **QUEST-04** 仙门寻道 · M04 两份平安账 | PASS | PASS | 在开元寺叠页，交同墨证据换取渡工试资格。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L205) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-05** 仙门寻道 · M05 四门一课 | PASS | PASS | 四宗试学后选定师承，完成救援并学本门功法。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | 历史专项及[生存片段](SURVIVAL_PLAYTHROUGH_REPORT.md)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L206) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-06** 仙门寻道 · M06 第二声铃 | PASS | PASS | 两岸答铃，复原一令两解并取得任务簿中的交班铃记录。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 专服及[成品生存结算](qa-results/stage9-next/listen.log)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L207) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-07** 幽墟往事 · M07 一包帆料 | PASS | PASS | 从清净寺货签找出沉城口粮记录。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史专服完成，[生存仅到 1/2](qa-results/stage9-next/bellCheck.log)<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L208) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-08** 幽墟往事 · M08 夹页未焚 | PASS | PASS | 重放水痕、拼印抄簿后习得返照录。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L209) | 四名测试角色沿各自师承执行该节点，专服整链通过。此处是剧情重放，未调用通用施法。<br>[S · L592][f30] |
| **QUEST-09** 幽墟往事 · M09 照汐的汐 | PASS | PASS | 在草庵听自述，请灯娘认回姓名并决定出庭。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L210) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-10** 九霄问道 · M10 谁算在船上 | PASS | PASS | 三席质证，用账页、货签及自述更正回执。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L211) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-11** 九霄问道 · M11 十七分之十七 | PASS | PASS | 核验原簿，把名签从阵眼移回乘客栏，停旧封。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L212) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-12** 九霄问道 · M12 空席留给谁 | PASS | PASS | 轮值实演后取得待签簿并开放潮眼。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L213) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-13** 归墟渡劫 · M13 牵渡 | PASS | PASS | 救援两位渡客，以本门操作或绞盘架桥。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L214) | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] |
| **QUEST-14** 归墟渡劫 · M14 报标 | PASS | PASS | 三浪核对尾缆、领用人、许照汐，开放签席。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L215) | 四名测试角色沿各自师承执行该节点，专服整链通过。错报不会跳过当前浪。<br>[S · L592][f30] |
| **QUEST-15** 归墟渡劫 · M15 签下这一班 | PASS | PASS | 读代价、草签、暂离或确认，以个人署名开启尾声。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L216) | 四名测试角色沿各自师承执行该节点，专服整链通过。另验撤签、拒绝重复签名及重启。<br>[S · L592][f30] · [SR · L530][f249] |
| **QUEST-16** 支线与隐藏 · S01 剑柄里的钉 | PASS | PASS | 查断索与剑柄，取得桥端承诺。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L217) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-17** 支线与隐藏 · S02 空碗留床 | PASS | PASS | 归位药碗，取得病舍接应。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L218) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-18** 支线与隐藏 · S03 石背听潮 | PASS | PASS | 核对水线及回声，取得换岗时窗。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L219) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-19** 支线与隐藏 · S04 算外一息 | PASS | PASS | 站入未计数格，取得复核承诺。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L220) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-20** 支线与隐藏 · H01 两岸同令 | PASS | PASS | M06、S01、S03后合听两岸铃序。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L221) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-21** 支线与隐藏 · H02 袖底回针 | PASS | PASS | M09后找到半截帆线，取得回程结。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L222) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] |
| **QUEST-22** 支线与隐藏 · H03 第一张班表 | PASS | PASS | M12、四支线与前两隐藏任务齐备后完成轮值实演。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L223) | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] · [SR · L530][f249] |
| **QUEST-23** 三种结局、回听旧页及通关后继续探索 | PARTIAL | PARTIAL | M14 后开放送她上岸、为你守一潮，H03 再开放众人有归期，最终确认保存在个人档。<br>[StoryJournal][f46] · [StoryTravel][f308] · [Ledger][f305] · [FerryActor][f309] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L224) | 四线三结局、拒绝重复署名及归来再入梦已通过。每件尾声布景和全部回放画面未逐一核实。<br>[S · L592][f30] · [SR · L530][f249] |
| **QUEST-24** 五章各一项客户端交互及服务端确认 | PASS | PASS | 按钮通过当前菜单和步骤编号提交，服务器更新进度。<br>[TrialScreen][f311] · [TrialMenu][f307] · [SceneTrial][f306] · [textures/gui/dao/mountains.png][f312] | 历史客户端有记录<br>[FerryClientCheck][f310] · [原行](REQUIREMENT_TRACEABILITY.md#L225) | 客户端实跑缝袖、星尺、拼印、移签、第三浪五个界面。通过范围限这五个场景。<br>[SC · L1][f313] |
| **QUEST-25** 多人剧情明确个人与协作，错误、过时及他人操作拒绝 | PASS | PASS | 同队、同地、同步骤且双方同意才共享指定动作。师承、借戒、署名各自保存。<br>[Ledger][f305] · [StoryActions][f26] · [TrialMenu][f307] | 历史自动化或专服<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L226) | 同队双人同意／第三人未同意、外人点针、重复操作与重启后 H03 状态隔离通过。<br>[S · L592][f30] · [SR · L530][f249] |
| **QUEST-26** 关键人物、证物与视觉交接，静音、灰度及可读性 | PARTIAL | PARTIAL | 故事脚本包含许照汐、岑墨、晏衡及四宗关系。灯娘和渡客复用已有贴图。视觉稿列 P、A、I、V、U、F 系列。<br>[FerryRenderer][f314] · [Story][f304] · [TrialScreen][f311] · [textures/entity/sects/danxia/keeper.png][f315] · [six_exploration_sanctuaries.png][f316] | 历史客户端有记录<br>[FerryClientCheck][f310] · [原行](REQUIREMENT_TRACEABILITY.md#L227) | 能进场并操作。未找到逐件概念定稿→专属模型的完整对应、静音灰度全程或大字号验收。<br>[SC · L1][f313] · [XC · L1][f317] |

## ART · 辅助工艺和界面

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **ART-01** 炼丹的材料、炉鼎、丹方、三档品质及服用效果 | PASS | PASS | 用营火加热炼药锅，按原料、境界和亲和定丹药品质，服下按品质回气或再生。<br>[Alchemy][f153] · [Arts][f319] · [ArtCommission][f178] · [recipe/minerals/elixir_binder.json][f320] | 历史自动化或专服<br>[ArtsGameTests · brewAndConsume · L18][f318] · [原行](REQUIREMENT_TRACEABILITY.md#L236) | 无热源、境界不足、扣料、精材丹再生时长及普通凝气丹恢复 8 点均有断言。<br>[G · L781][f45] |
| **ART-02** 灵兽捕捉、驯服、培养、归属及协战 | PASS | PASS | 对野狼拴绳，限时以青木灵晶缔约，喂食成长并增强攻击。区域指路生物另行生成。<br>[SpiritBeasts][f321] · [Arts][f319] · [ArtCommission][f178] | 历史自动化或专服<br>[ArtsGameTests · wolfContractAndCombat · L54][f318] · [原行](REQUIREMENT_TRACEABILITY.md#L237) | 捕获、竞争者不能夺契、驯服、成长后实际伤害通过。此项只覆盖已实现的灵狼契约。<br>[G · L781][f45] |
| **ART-03** 攻击、防御、聚灵、传送四种阵法 | PASS | PASS | 按阵盘、境界和磁石节点部署。攻击造成伤害，守阵加抗性，聚灵增长修为，双锚间传送。<br>[Formations][f155] · [Arts][f319] · [ArtCommission][f178] · [recipe/minerals/ward_array.json][f322] | 历史自动化或专服<br>[ArtsGameTests · fourFormations · L81][f318] · [原行](REQUIREMENT_TRACEABILITY.md#L238) | 伤害、抗性、修炼增益、双锚、落点受阻不扣气及成功传送均执行。<br>[G · L781][f45] |
| **ART-04** 个人洞府、私库、修炼和装饰 | PASS | PASS | 以磁石府碑圈定私域，玩家档保存私库。装饰叠加修炼增益，拆碑后可迁址。<br>[Abodes][f158] · [Arts][f319] · [ArtCommission][f178] | 历史自动化或专服<br>[ArtsGameTests · privateAbode · L126][f318] · [原行](REQUIREMENT_TRACEABILITY.md#L239) | 重叠占领和外人访问被拒、装饰增益生效，迁址后库内仍有 7 件物品。<br>[G · L781][f45] |
| **ART-05** 灵药采集、种植、合成、购买与出售 | PASS | PASS | 药株可种植和再生，七叶药苗参与丹砂及丹师交易。<br>[MedicinePatch][f157] · [ExpeditionItems][f182] · [Alchemy][f153] · [SectMenu][f299] · [blockstates/frost_lichen.json][f324] | 历史客户端有记录<br>[ArtsGameTests · plantHarvestAndCraft · L156][f318]<br>[SectGameTests · medicinalPlantTrade · L88][f185]<br>[ArtsClientAudit][f323] · [原行](REQUIREMENT_TRACEABILITY.md#L240) | 生长与收获、配方和收购数量通过。客户端实际点按钮完成买卖。<br>[G · L781][f45] · [ART · L1][f300] |
| **ART-06** 辅助工艺与境界、功法、法宝、任务联动 | PARTIAL | PARTIAL | 按亲和计算辅助收益，工艺委托记录实际操作，已装备且未耗尽的法宝提供加成。<br>[Arts][f319] · [ArtCommission][f178] · [Relics][f154] · [Alchemy][f153] · [SpiritBeasts][f321] | 历史自动化或专服<br>[RelicGameTests · equippedArtsBonuses · L83][f186]<br>[ArtsGameTests · brewAndConsume · L18][f318] · [原行](REQUIREMENT_TRACEABILITY.md#L241) | 新增纯度对成品及灵脉对聚灵阵、洞府的影响。灵兽等辅助工艺与境界、任务、功法、法宝的适用组合未完整覆盖。<br>[G · L781][f45] |
| **ART-07** 统一修仙 UI 的七页信息、实际服务器操作与同步 | PASS | PASS | 同一入口查看境界、灵气、功法、突破、储物、法宝和任务宗门，通过具体菜单或服务器指令改状态。<br>[DaoScreen][f325] · [DaoStyle][f326] · [TechniqueScreen][f327] · [RingScreen][f238] · [RelicScreen][f274] · [textures/gui/dao/mountains.png][f312] · [textures/gui/dao/seals.png][f275] | 历史客户端有记录<br>[DaoClientCheck][f271]<br>[TechniqueClientCheck][f201] · [原行](REQUIREMENT_TRACEABILITY.md#L242) | 实际客户端七页检查、任务宗门同步、法宝炼化装备卸下、戒指存回取回与功法按钮已执行。<br>[UI · L1][f276] · [TC · L1][f207] |

## OPS · 运行、兼容和存档

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **OPS-01** 未装 Curios、Jade 时运行，基础法宝和戒库独立 | PASS | PASS | 可选 API 分支受加载检查保护。基础法宝和戒库用自身数据与菜单。<br>[Relics][f154] · [StorageRings][f229] · [HijabAura][f328] · [neoforge.mods.toml][f329] · [build · gradle][f330] | 自动化及成品客户端<br>[RelicGameTests · allSevenSkills · L159][f186]<br>[StorageRingGameTests · transfersAndReplay · L65][f228] · [原行](REQUIREMENT_TRACEABILITY.md#L251) | 空环境候选包 59/59。含法宝施放、戒库存取。<br>[G · L781][f45] |
| **OPS-02** Curios 头饰槽可以佩戴，启用与取下效果正确 | PASS | PASS | 安装 Curios 时接入 head 槽。插入头巾启用光环，取下恢复受影响敌人的 AI。<br>[HijabCurios][f332] · [HijabAura][f328] · [head.json][f333] | 自动化，成品客户端仅证共存<br>[HijabGameTests · curiosHeadSlot · L53][f331] · [原行](REQUIREMENT_TRACEABILITY.md#L252) | 仅 Curios 与并装分别 59/59，两次均满足有库条件。无库时同一用例跳过 API 断言。<br>[C · L850][f334] · [CJ · L938][f335] |
| **OPS-03** Jade 单装与两库并装的加载、共存与联机 | PASS | PASS | 项目无专用 Jade provider，现行兼容范围为共存。<br>[Dreamingofvisitingcoraltrees][f336] · [neoforge.mods.toml][f329] · [build · gradle][f330] | 自动化及成品客户端<br>候选包四配置<br>[RingNetworkAudit][f234] · [原行](REQUIREMENT_TRACEABILITY.md#L253) | 仅 Jade 和并装各 59/59。并装另有双客户端实物交接。未发现专用提示面板的独立原始规格，未计成必需成品。<br>[J · L902][f337] · [CJ · L938][f335] · [R · L697][f240] · [RC · L1][f241] |
| **OPS-04** 上一候选联合迁移及再次重启 | PASS | PASS | 按角色、戒库与物品身份读取境界、功法、师承、装备、签名、六印及维度位置。<br>[CultivationData][f191] · [TechniqueData][f204] · [RelicState][f273] · [SectRecords][f187] · [Ledger][f305] · [RingVaults][f232] | 历史自动化或专服<br>[MigrationAudit][f193] · [原行](REQUIREMENT_TRACEABILITY.md#L254) | VoyageC 升级、再次重启通过，戒内保持 23 枚绿宝石。<br>[L · L525][f194] · [LR · L522][f195] |
| **OPS-05** 更早历史服联合迁移、旧地块缺地标时可续剧情 | PARTIAL | PARTIAL | 旧任务、戒库有兼容读取。生成时建筑依赖相应地块。<br>[Ledger][f305] · [VoyageSites][f338] · [RingVaults][f232] · [StoryTravel][f308] | 历史自动化或专服<br>[MigrationAudit][f193]<br>[VoyageAudit][f22] · [原行](REQUIREMENT_TRACEABILITY.md#L255) | 上一候选联合迁移、单戒旧样本及旧羽化补做各有记录。缺更早真实整服联合迁移、未知阶段和缺地标地块。<br>[L · L525][f194] · [SR · L530][f249] · [OLDVAULT · L1][f339] |
| **OPS-06** 生成、传送后安全关服 | PARTIAL | PARTIAL | 跨维传送、移除玩家及加载票后进入保存卸载流程。<br>[StoryTravel][f308] · [DreamChunkGenerator][f81] · [SiteCaches][f25] | 历史客户端有记录<br>[NaturalAnchorAudit][f21]<br>[FlightServerAudit][f216] · [原行](REQUIREMENT_TRACEABILITY.md#L256) | 四锚转移后曾卡卸载超过六分钟。后续模拟、双端及本次三组常规关服保存成功，原竞态条件未定位。<br>[OLD · L381][f340] · [STOP · L566][f341] · [F · L639][f218] |
| **OPS-07** 单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局 | UNVERIFIED | PARTIAL | 角色进度连接五章、羽化与六印，多套专项覆盖不同片段。<br>[StoryActions][f26] · [Cultivation][f156] · [BreakthroughRitual][f181] · [Expeditions][f161] · [SanctuaryBattle][f162] | 生存分段<br>[VoyageAudit][f22]<br>[ExpeditionAudit][f160]<br>[FightServerAudit][f225] · [原行](REQUIREMENT_TRACEABILITY.md#L257) | 同档正常推进到筑基中期，M06 完结、M07 第 1/2 步。四锚顺序、后期和终局未完成。[原档](SURVIVAL_PLAYTHROUGH_REPORT.md) · [续验](SURVIVAL_CONTINUATION_REPORT.md) |
| **OPS-08** 归墟最终试炼有独特战斗机制及实际可完成样本 | PASS | PASS | 检查前五印与最低境界，生成守关者，半血后切换阵势，实际参战者获得印记。<br>[SanctuaryBattle][f162] · [Expeditions][f161] · [structure/expeditions/abyss.nbt][f176] | 预置客户端单战<br>[ExpeditionAudit][f160]<br>[FightClientAudit][f342]<br>[FightServerAudit][f225] · [原行](REQUIREMENT_TRACEABILITY.md#L258) | 普通难度客户端专项一次获胜，160 刻，余 30.51/38 生命并获终印。模拟角色另有一次零挥击战败。<br>[X · L588][f166] · [BOSS · L643][f227] · [LOSS · L578][f226] |
| **OPS-09** 双客户端同时探索、独立状态与短时区块负载 | PASS | PASS | 专服结算区块加载和玩家状态，客户端收取位置校正、骑乘及界面数据。<br>[DreamChunkGenerator][f81] · [RingMenu][f236] · [SwordFlight][f212] | 历史双客户端短测<br>[RingNetworkAudit][f234]<br>[RingClientAudit][f235]<br>[FlightClientAudit][f215] · [原行](REQUIREMENT_TRACEABILITY.md#L259) | 两端本机连专服，2400 刻、48 次定位。记录到最大单刻 820.05 ms。此次采用定点传送。<br>[R · L697][f240] · [RC · L1][f241] · [FO · L1][f219] |
| **OPS-10** 多小时真实多人探索、内存趋势、高延迟及事务中途掉线 | UNVERIFIED | PARTIAL | 四路区块票和本机双客户端构成不同负载。<br>[DreamChunkGenerator][f81] · [RingVaults][f232] · [SwordFlight][f212] | 模拟及历史双端短测<br>[SoakProbe][f343]<br>[RingNetworkAudit][f234]<br>[FlightServerAudit][f216] · [原行](REQUIREMENT_TRACEABILITY.md#L260) | 阶段 7 短测 480/480，模拟掉线与重启对账。旧双端 2,400 刻，缺多小时真实弱网和堆趋势。[专项](UNVERIFIED_VERIFICATION_REPORT.md#ops-10) |

## SPEC · 设计细项

| 编号与原名 | 冻结 | 最终 | 实现和文件 | 用例与证据范围 | 运行结果和边界 |
|---|---|---|---|---|---|
| **SPEC-01** 生成参数、成长数值支持配置及数据包调整 | PARTIAL | PARTIAL | 矿用 JSON 设高度、形状、频率，修炼与戒容量用服务端配置。飞行速度数组及部分收益、稀有掉率写在 Java 内。<br>[DreamDeposit][f86] · [CultivationConfig][f192] · [StorageRings][f229] · [SwordFlight][f212] · [worldgen/placed_feature/minerals/cloud/cloudstone_vein.json][f93] | 历史自动化或专服<br>[WorldAudit][f61]<br>[CultivationGameTests · progression · L20][f189] · [原行](REQUIREMENT_TRACEABILITY.md#L269) | 灵脉开关、矿源权重和部分成长值已配置化。仍有硬编码，缺修改前后新旧地块和产物的联合对照。<br>[W · L113][f68] · [G · L781][f45] |
| **SPEC-02** 稀有储物戒可由战利品或敌人掉落 | PARTIAL | PARTIAL | 击败末影人或镇坛剑使按概率落戒，区域箱表及归墟首通另有获得路径。<br>[StorageRings][f229] · [Expeditions][f161] · [loot_table/chests/expeditions/abyss.json][f177] · [models/item/holding_ring.json][f239] | 历史自动化或专服<br>[ExpeditionAudit][f160] · [原行](REQUIREMENT_TRACEABILITY.md#L270) | 首通戒实际取得且重启留存。概率掉戒没有直接采样统计。<br>[X · L588][f166] · [XR · L522][f167] |
| **SPEC-03** 剧情六站 R1–R6、潮相影响通路与场景反馈 | PARTIAL | PARTIAL | 人间四锚、栖潮渡、四宗云壑、幽墟沉城、九霄问台、归墟潮眼以站点和个人步骤串联。<br>[Place][f345] · [StoryTravel][f308] · [VoyageSites][f338] · [SceneTrial][f306] · [dimension/citong_dream.json][f53] | 历史客户端有记录<br>[VoyageAudit][f22]<br>[FerryClientCheck][f310] · [原行](REQUIREMENT_TRACEABILITY.md#L271) | 可抵达并交互。地理十五群系另计。高低水位改变所有通路、退潮重访和每个物理布景的现场差异未全部核实。<br>[S · L592][f30] · [SC · L1][f313] |
| **SPEC-04** 逐件视觉参考、模型和手持效果先经交接再制作 | PARTIAL | PARTIAL | 地形、洞景、戒指、飞剑、功法及宗门留有参考图。制作使用贴图、模型、粒子或复用底模。<br>[FerryRenderer][f314] · [RelicAssets][f280] · [TechniqueVisuals][f208] · [SwordRenderer][f213] · [realm_combat.png][f347] · [dream_mineral_reference_v1.png][f348] · [storage_rings.png][f349] · [textures/gui/dao/seals.png][f275] | 历史客户端有记录<br>[ExpeditionView][f346]<br>[RelicClientCheck][f279] · [原行](REQUIREMENT_TRACEABILITY.md#L272) | 客户端见六域与七基础器。所有重要物件逐件定稿、制作先后、飞剑与斧门的动态视觉标准缺完整验收链。<br>[XC · L1][f317] · [RELUI · L1][f284] |
| **SPEC-05** 单人旧档已探古迹、已办委托或遗珍未领仍能进入主线 | PARTIAL | PARTIAL | 个人证物进度与古迹访问、遗珍领取分别读取。<br>[SiteCaches][f25] · [Journal][f247] · [Ledger][f305] · [StoryJournal][f46] | 历史自动化或专服<br>[VoyageAudit][f22]<br>[NaturalAnchorAudit][f21] · [原行](REQUIREMENT_TRACEABILITY.md#L273) | 已探索预置角色、旧羽化补做和重连查询分别有证。缺天然旧档各组合与原址受阻入口。<br>[S · L592][f30] · [NR · L547][f48] |
| **SPEC-06** 六区怪物难度、生态与退路按群系区分 | PARTIAL | PARTIAL | 依据区域生成相应生物和守关者，地下遭遇使用荧光鱿鱼、美西螈、流浪者等原版实体。<br>[RegionalEcology][f88] · [SanctuaryBattle][f162] · [UndergroundFixtures][f83] · [worldgen/biome/chaos_rift.json][f80] | 历史自动化或专服<br>[ExpeditionAudit][f160]<br>[FightServerAudit][f225] · [原行](REQUIREMENT_TRACEABILITY.md#L274) | 六区守关与终局一种配装有记录，地理图册 B01–B15 的专属行为、常规遭遇密度和安全退路缺逐项对照实测。<br>[X · L588][f166] · [BOSS · L643][f227] |

[f21]: <tools/quest-qa/java/NaturalAnchorAudit.java>
[f22]: <tools/quest-qa/java/VoyageAudit.java>
[f23]: <src/main/java/com/example/examplemod/worldgen/GuandiStructure.java>
[f24]: <src/main/java/com/example/examplemod/heritage/SiteGuide.java>
[f25]: <src/main/java/com/example/examplemod/heritage/SiteCaches.java>
[f26]: <src/main/java/com/example/examplemod/quest/StoryActions.java>
[f27]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/structure/guandi_temple.json>
[f28]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/guides/guandi.png>
[f29]: <build/guide-retest/four-b.log>
[f30]: <build/final-acceptance/story-world/story.log>
[f31]: <src/main/java/com/example/examplemod/worldgen/KaiyuanStructure.java>
[f32]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/structure/kaiyuan_temple.json>
[f33]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/guides/kaiyuan.png>
[f34]: <src/main/java/com/example/examplemod/worldgen/QingjingStructure.java>
[f35]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/structure/qingjing_mosque.json>
[f36]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/guides/qingjing.png>
[f37]: <src/main/java/com/example/examplemod/worldgen/CaoanStructure.java>
[f38]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/structure/caoan.json>
[f39]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/guides/caoan.png>
[f40]: <src/main/java/com/example/examplemod/heritage/GuideGameTests.java>
[f41]: <src/main/java/com/example/examplemod/heritage/Landmark.java>
[f42]: <src/main/java/com/example/examplemod/heritage/RelicClaims.java>
[f43]: <src/main/java/com/example/examplemod/heritage/GuideMenu.java>
[f44]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/guandi/treasury.json>
[f45]: <build/final-acceptance/base.log>
[f46]: <src/main/java/com/example/examplemod/quest/StoryJournal.java>
[f47]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/guandi/0_0.nbt>
[f48]: <build/guide-retest/final-death-restart/rejoin.log>
[f49]: <src/main/java/com/example/examplemod/gametest/DreamGateGameTests.java>
[f50]: <src/main/java/com/example/examplemod/DreamGate.java>
[f51]: <src/main/java/com/example/examplemod/KaitianAxeItem.java>
[f52]: <src/main/java/com/example/examplemod/GoldenGateRenderer.java>
[f53]: <src/main/resources/data/dreamingofvisitingcoraltrees/dimension/citong_dream.json>
[f54]: <src/main/resources/assets/dreamingofvisitingcoraltrees/shaders/core/golden_gate.json>
[f55]: <src/main/java/com/example/examplemod/cloudcompass/CompassGameTests.java>
[f56]: <src/main/java/com/example/examplemod/cloudcompass/CompassSearch.java>
[f57]: <src/main/java/com/example/examplemod/cloudcompass/CompassTravel.java>
[f58]: <src/main/java/com/example/examplemod/cloudcompass/CompassExploration.java>
[f59]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/bafang_cloud_compass.json>
[f60]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/spatial_spirit_stone.json>
[f61]: <tools/dream-world-qa/java/WorldAudit.java>
[f62]: <src/main/java/com/example/examplemod/worldgen/dream/DreamAtlas.java>
[f63]: <src/main/java/com/example/examplemod/worldgen/dream/DreamBiomeSource.java>
[f64]: <src/main/java/com/example/examplemod/worldgen/dream/DreamColumn.java>
[f65]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/cloud_peaks.json>
[f66]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/mist_meadow.json>
[f67]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/pine_ridge.json>
[f68]: <build/final-acceptance/terrain.log>
[f69]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/jade_bamboo.json>
[f70]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/herbal_creek.json>
[f71]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/spirit_forest.json>
[f72]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/ancient_snowpeaks.json>
[f73]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/glacial_grotto.json>
[f74]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/sunken_port.json>
[f75]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/withered_woods.json>
[f76]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/deep_necropolis.json>
[f77]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/celestial_terrace.json>
[f78]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/star_tarn.json>
[f79]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/last_tide.json>
[f80]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/biome/chaos_rift.json>
[f81]: <src/main/java/com/example/examplemod/worldgen/dream/DreamChunkGenerator.java>
[f82]: <src/main/java/com/example/examplemod/worldgen/dream/UndergroundSite.java>
[f83]: <src/main/java/com/example/examplemod/worldgen/dream/UndergroundFixtures.java>
[f84]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/underground_fixtures.json>
[f85]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/underground/cloud.json>
[f86]: <src/main/java/com/example/examplemod/mineral/DreamDeposit.java>
[f87]: <src/main/resources/data/dreamingofvisitingcoraltrees/tags/worldgen/biome/minerals/cloud.json>
[f88]: <src/main/java/com/example/examplemod/exploration/RegionalEcology.java>
[f89]: <art/dream_atlas/six-regions-in-game.jpg>
[f90]: <src/main/java/com/example/examplemod/gametest/DreamMineralGameTests.java>
[f91]: <src/main/java/com/example/examplemod/mineral/DreamMinerals.java>
[f92]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/cloud/cloudstone_vein.json>
[f93]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/cloud/cloudstone_vein.json>
[f94]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/cloudstone_ore.json>
[f95]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/cloudstone_ore.png>
[f96]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/cloudstone_smelting.json>
[f97]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/grove/wood_jade_vein.json>
[f98]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/grove/wood_jade_vein.json>
[f99]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/wood_jade_ore.json>
[f100]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/wood_jade_ore.png>
[f101]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/wood_jade_smelting.json>
[f102]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/snow/frost_marrow_chamber.json>
[f103]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/snow/frost_marrow_chamber.json>
[f104]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/frost_marrow_ore.json>
[f105]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/frost_marrow_ore.png>
[f106]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/frost_marrow_smelting.json>
[f107]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/ruin_iron_vein.json>
[f108]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/ruins/ruin_iron_vein.json>
[f109]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/ruin_iron_ore.json>
[f110]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/ruin_iron_ore.png>
[f111]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ruin_iron_smelting.json>
[f112]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/sky/star_sand_vein.json>
[f113]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/sky/star_sand_vein.json>
[f114]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/star_sand_ore.json>
[f115]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/star_sand_ore.png>
[f116]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/star_sand_smelting.json>
[f117]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/abyss/abyss_core_chamber.json>
[f118]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/abyss/abyss_core_chamber.json>
[f119]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/abyss_core_ore.json>
[f120]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/abyss_core_ore.png>
[f121]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/abyss_core_smelting.json>
[f122]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/ruins/ember_crystal_vein.json>
[f123]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/ruins/ember_crystal_vein.json>
[f124]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/ember_crystal_ore.json>
[f125]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/ember_crystal_ore.png>
[f126]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ember_crystal_smelting.json>
[f127]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/snow/thunderstone_vein.json>
[f128]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/snow/thunderstone_vein.json>
[f129]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/thunderstone_ore.json>
[f130]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/thunderstone_ore.png>
[f131]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/thunderstone_smelting.json>
[f132]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/grove/moon_jade_vein.json>
[f133]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/grove/moon_jade_vein.json>
[f134]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/moon_jade_ore.json>
[f135]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/moon_jade_ore.png>
[f136]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/moon_jade_smelting.json>
[f137]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/cloud/voidstone_chamber.json>
[f138]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/cloud/voidstone_chamber.json>
[f139]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/voidstone_ore.json>
[f140]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/voidstone_ore.png>
[f141]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/voidstone_smelting.json>
[f142]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/sky/stellar_iron_vein.json>
[f143]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/sky/stellar_iron_vein.json>
[f144]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/stellar_iron_ore.json>
[f145]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/stellar_iron_ore.png>
[f146]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/stellar_iron_smelting.json>
[f147]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/configured_feature/minerals/abyss/yin_stone_vein.json>
[f148]: <src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/placed_feature/minerals/abyss/yin_stone_vein.json>
[f149]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/blocks/yin_stone_ore.json>
[f150]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/block/yin_stone_ore.png>
[f151]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/yin_stone_smelting.json>
[f152]: <src/main/resources/assets/dreamingofvisitingcoraltrees/blockstates/cloudstone_ore.json>
[f153]: <src/main/java/com/example/examplemod/arts/Alchemy.java>
[f154]: <src/main/java/com/example/examplemod/relic/Relics.java>
[f155]: <src/main/java/com/example/examplemod/arts/Formations.java>
[f156]: <src/main/java/com/example/examplemod/cultivation/Cultivation.java>
[f157]: <src/main/java/com/example/examplemod/exploration/MedicinePatch.java>
[f158]: <src/main/java/com/example/examplemod/arts/Abodes.java>
[f159]: <src/main/java/com/example/examplemod/sect/SectSites.java>
[f160]: <tools/expedition-qa/java/ExpeditionAudit.java>
[f161]: <src/main/java/com/example/examplemod/exploration/Expeditions.java>
[f162]: <src/main/java/com/example/examplemod/exploration/SanctuaryBattle.java>
[f163]: <src/main/java/com/example/examplemod/exploration/ExpeditionSites.java>
[f164]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/cloud.nbt>
[f165]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/cloud.json>
[f166]: <build/final-acceptance/story-world/expeditions.log>
[f167]: <build/final-acceptance/story-world/expeditions-restart.log>
[f168]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/grove.nbt>
[f169]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/grove.json>
[f170]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/snow.nbt>
[f171]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/snow.json>
[f172]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/ruins.nbt>
[f173]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/ruins.json>
[f174]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/sky.nbt>
[f175]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/sky.json>
[f176]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/abyss.nbt>
[f177]: <src/main/resources/data/dreamingofvisitingcoraltrees/loot_table/chests/expeditions/abyss.json>
[f178]: <src/main/java/com/example/examplemod/quest/ArtCommission.java>
[f179]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/holding_ring.json>
[f180]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/sun_dial.json>
[f181]: <src/main/java/com/example/examplemod/cultivation/BreakthroughRitual.java>
[f182]: <src/main/java/com/example/examplemod/exploration/ExpeditionItems.java>
[f185]: <src/main/java/com/example/examplemod/sect/SectGameTests.java>
[f186]: <src/main/java/com/example/examplemod/relic/RelicGameTests.java>
[f187]: <src/main/java/com/example/examplemod/sect/SectRecords.java>
[f188]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/crane_crown.json>
[f189]: <src/main/java/com/example/examplemod/cultivation/CultivationGameTests.java>
[f190]: <src/main/java/com/example/examplemod/cultivation/Rank.java>
[f191]: <src/main/java/com/example/examplemod/cultivation/CultivationData.java>
[f192]: <src/main/java/com/example/examplemod/cultivation/CultivationConfig.java>
[f193]: <tools/migration-qa/MigrationAudit.java>
[f194]: <build/final-acceptance/legacy-world/upgrade.log>
[f195]: <build/final-acceptance/legacy-world/restart.log>
[f196]: <src/main/java/com/example/examplemod/cultivation/RealmGameTests.java>
[f197]: <src/main/java/com/example/examplemod/cultivation/CultivationCommands.java>
[f198]: <src/main/resources/assets/dreamingofvisitingcoraltrees/particles/ritual_rune.json>
[f199]: <build/final-acceptance/mined-final/test.log>
[f200]: <src/main/java/com/example/examplemod/technique/TechniqueGameTests.java>
[f201]: <build/technique-qa/client-java/TechniqueClientCheck.java>
[f202]: <src/main/java/com/example/examplemod/technique/Technique.java>
[f203]: <src/main/java/com/example/examplemod/technique/TechniqueManual.java>
[f204]: <src/main/java/com/example/examplemod/technique/TechniqueData.java>
[f205]: <src/main/java/com/example/examplemod/technique/Techniques.java>
[f206]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/thunder_finger.json>
[f207]: <build/technique-qa/client-final/result.txt>
[f208]: <src/main/java/com/example/examplemod/technique/TechniqueVisuals.java>
[f209]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/jade_breath.json>
[f210]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/restoring_circle.json>
[f211]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/listening_blade.json>
[f212]: <src/main/java/com/example/examplemod/cultivation/SwordFlight.java>
[f213]: <src/main/java/com/example/examplemod/cultivation/SwordRenderer.java>
[f214]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/jade_flying_sword.json>
[f215]: <tools/network-qa/flight/FlightClientAudit.java>
[f216]: <tools/network-qa/flight/FlightServerAudit.java>
[f217]: <build/realm-client-qa/observer/result.txt>
[f218]: <build/final-acceptance/network/server/flight.log>
[f219]: <build/final-acceptance/network/LanB/game/flight-result.txt>
[f220]: <src/main/java/com/example/examplemod/cultivation/RealmCombat.java>
[f221]: <src/main/java/com/example/examplemod/cultivation/RealmGuardian.java>
[f222]: <src/main/java/com/example/examplemod/cultivation/CultivationAbility.java>
[f223]: <src/main/resources/assets/dreamingofvisitingcoraltrees/particles/ward_pulse.json>
[f224]: <tools/combat-qa/FinalFightAudit.java>
[f225]: <tools/combat-qa/FightServerAudit.java>
[f226]: <build/final-acceptance/combat-world/combat.log>
[f227]: <build/final-acceptance/network/server/combat.log>
[f228]: <src/main/java/com/example/examplemod/storage/StorageRingGameTests.java>
[f229]: <src/main/java/com/example/examplemod/storage/StorageRings.java>
[f230]: <src/main/java/com/example/examplemod/storage/RingItem.java>
[f231]: <src/main/java/com/example/examplemod/storage/RingKey.java>
[f232]: <src/main/java/com/example/examplemod/storage/RingVaults.java>
[f233]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/sumeru_ring.json>
[f234]: <tools/network-qa/ring/RingNetworkAudit.java>
[f235]: <tools/network-qa/ring/RingClientAudit.java>
[f236]: <src/main/java/com/example/examplemod/storage/RingMenu.java>
[f237]: <src/main/java/com/example/examplemod/storage/RingClick.java>
[f238]: <src/main/java/com/example/examplemod/storage/RingScreen.java>
[f239]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/holding_ring.json>
[f240]: <build/final-acceptance/network/server/launch.log>
[f241]: <build/final-acceptance/network/LanA/game/result.txt>
[f242]: <src/main/java/com/example/examplemod/storage/RingPocket.java>
[f243]: <src/main/java/com/example/examplemod/storage/PocketView.java>
[f244]: <src/main/java/com/example/examplemod/storage/CreativeRingMoves.java>
[f245]: <build/final-acceptance/crash-world/recovery.log>
[f246]: <src/main/java/com/example/examplemod/mineral/HoldfastRing.java>
[f247]: <src/main/java/com/example/examplemod/heritage/Journal.java>
[f248]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/holdfast_ring.json>
[f249]: <build/final-acceptance/story-world/story-restart.log>
[f250]: <src/main/java/com/example/examplemod/relic/Relic.java>
[f251]: <src/main/java/com/example/examplemod/relic/RelicSkills.java>
[f252]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/tide_needle.json>
[f253]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/tide_needle.json>
[f254]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/tide_needle.json>
[f255]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/tortoise_mirror.json>
[f256]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/tortoise_mirror.json>
[f257]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/tortoise_mirror.json>
[f258]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/lotus_lamp.json>
[f259]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/lotus_lamp.json>
[f260]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/lotus_lamp.json>
[f261]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/tide_bell.json>
[f262]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/tide_bell.json>
[f263]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/tide_bell.json>
[f264]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/storm_fan.json>
[f265]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/storm_fan.json>
[f266]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/storm_fan.json>
[f267]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/sun_dial.json>
[f268]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/sun_dial.json>
[f269]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/crane_crown.json>
[f270]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/relic/crane_crown.json>
[f271]: <build/dao-qa/java/com/example/examplemod/relic/DaoClientCheck.java>
[f272]: <src/main/java/com/example/examplemod/relic/RelicVessel.java>
[f273]: <src/main/java/com/example/examplemod/relic/RelicState.java>
[f274]: <src/main/java/com/example/examplemod/relic/RelicScreen.java>
[f275]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/gui/dao/seals.png>
[f276]: <build/dao-qa/run/result.txt>
[f277]: <src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/relic/armillary_sphere.json>
[f278]: <src/main/resources/assets/dreamingofvisitingcoraltrees/models/item/armillary_sphere.json>
[f279]: <build/relic-client-check/java/RelicClientCheck.java>
[f280]: <src/main/java/com/example/examplemod/relic/RelicAssets.java>
[f281]: <src/main/java/com/example/examplemod/relic/RelicClient.java>
[f282]: <src/main/resources/assets/dreamingofvisitingcoraltrees/sounds/relic/tide_needle.ogg>
[f283]: <src/main/resources/assets/dreamingofvisitingcoraltrees/particles/relic_tide_needle.json>
[f284]: <build/relic-client-check/run/result.txt>
[f285]: <build/engineering-audit-224513/sects/src/main/java/com/example/examplemod/sect/SectAudit.java>
[f286]: <src/main/java/com/example/examplemod/sect/Sect.java>
[f287]: <src/main/java/com/example/examplemod/sect/SectResident.java>
[f288]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/taixu.nbt>
[f289]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/taixu/master.png>
[f290]: <build/engineering-audit-224513/sects/sects.log>
[f291]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/danxia.nbt>
[f292]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/danxia/master.png>
[f293]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/xuanwu.nbt>
[f294]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/xuanwu/master.png>
[f295]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/tianyan.nbt>
[f296]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/tianyan/master.png>
[f297]: <src/main/resources/data/dreamingofvisitingcoraltrees/structure/sects/youxu.nbt>
[f298]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/youxu/master.png>
[f299]: <src/main/java/com/example/examplemod/sect/SectMenu.java>
[f300]: <build/support-client/run/result.txt>
[f301]: <src/main/java/com/example/examplemod/sect/SectVacancies.java>
[f302]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/taixu/disciple.png>
[f303]: <build/sect-qa/client/result.txt>
[f304]: <src/main/java/com/example/examplemod/quest/Story.java>
[f305]: <src/main/java/com/example/examplemod/quest/Ledger.java>
[f306]: <src/main/java/com/example/examplemod/quest/SceneTrial.java>
[f307]: <src/main/java/com/example/examplemod/quest/TrialMenu.java>
[f308]: <src/main/java/com/example/examplemod/quest/StoryTravel.java>
[f309]: <src/main/java/com/example/examplemod/quest/FerryActor.java>
[f310]: <tools/quest-qa/client/FerryClientCheck.java>
[f311]: <src/main/java/com/example/examplemod/quest/TrialScreen.java>
[f312]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/gui/dao/mountains.png>
[f313]: <build/engineering-audit-224513/client/game/result.txt>
[f314]: <src/main/java/com/example/examplemod/quest/FerryRenderer.java>
[f315]: <src/main/resources/assets/dreamingofvisitingcoraltrees/textures/entity/sects/danxia/keeper.png>
[f316]: <art/generated/six_exploration_sanctuaries.png>
[f317]: <build/expedition-qa/client/result.txt>
[f318]: <src/main/java/com/example/examplemod/arts/ArtsGameTests.java>
[f319]: <src/main/java/com/example/examplemod/arts/Arts.java>
[f320]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/elixir_binder.json>
[f321]: <src/main/java/com/example/examplemod/arts/SpiritBeasts.java>
[f322]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ward_array.json>
[f323]: <build/support-client/java/ArtsClientAudit.java>
[f324]: <src/main/resources/assets/dreamingofvisitingcoraltrees/blockstates/frost_lichen.json>
[f325]: <src/main/java/com/example/examplemod/ui/DaoScreen.java>
[f326]: <src/main/java/com/example/examplemod/ui/DaoStyle.java>
[f327]: <src/main/java/com/example/examplemod/technique/TechniqueScreen.java>
[f328]: <src/main/java/com/example/examplemod/HijabAura.java>
[f329]: <src/main/templates/META-INF/neoforge.mods.toml>
[f330]: <build.gradle>
[f331]: <src/main/java/com/example/examplemod/gametest/HijabGameTests.java>
[f332]: <src/main/java/com/example/examplemod/HijabCurios.java>
[f333]: <src/main/resources/data/curios/tags/item/head.json>
[f334]: <build/final-acceptance/curios.log>
[f335]: <build/final-acceptance/both.log>
[f336]: <src/main/java/com/example/examplemod/Dreamingofvisitingcoraltrees.java>
[f337]: <build/final-acceptance/jade.log>
[f338]: <src/main/java/com/example/examplemod/quest/VoyageSites.java>
[f339]: <build/release-validation/legacy-ring/game/withdrawn.txt>
[f340]: <build/engineering-audit-224513/natural-shutdown-threads.txt>
[f341]: <build/guide-retest/final-immediate/stop.log>
[f342]: <tools/combat-qa/FightClientAudit.java>
[f343]: <tools/network-qa/SoakProbe.java>
[f345]: <src/main/java/com/example/examplemod/quest/Place.java>
[f346]: <build/expedition-qa/client-src/ExpeditionView.java>
[f347]: <art/generated/realm_combat.png>
[f348]: <art/generated/dream_mineral_reference_v1.png>
[f349]: <art/generated/storage_rings.png>
[f350]: <build/heritage-qa/run/results.txt>
[f351]: <build/heritage-qa/java/com/example/examplemod/heritage/HeritageQA.java>
