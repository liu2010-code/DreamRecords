# 《梦墟问道》第二轮需求追踪与实现证据核查

**2026-12-07 · 梦探刺桐 1.0.0 发行候选 · Minecraft 1.21.1 / NeoForge 21.1.267 / Java 21**

冻结包 SHA-256 为 `FBFAA99EB5E077D198329B6D5CE3C85CFEA59BB06D18F83E72E55D0697D887AB`。本轮读取冻结包、四个测试实例的模组 JAR 和现有测试日志。五份 JAR 哈希一致；构建目录中 279 个已编译文件、源码资源目录中 1,639 个文件均与包内对应条目逐字节一致。工程根目录无 Git 提交标识。[测试包指纹][f1] · [版本配置][f2]


## 需求统计（2026-12-07 冻结口径，五项后续状态见[阶段 7 专项报告](UNVERIFIED_VERIFICATION_REPORT.md)）

| 总需求 | 已通过测试 | 部分实现或部分覆盖 | 未实现 | 已有实现、目标未验证 | 失败 |
|---:|---:|---:|---:|---:|---:|
| 133 | 99 | 22 | 6 | 5 | 1 |

每个编号计一次。同一行为在多个聊天中反复提出只计一次。独立采样的矿种、独立效果的七件基础法宝、M/S/H 任务分别列项；同一地区共同取样的群系按地区归并。上表五种结果互斥。按**测试状态**汇总为 PASS 99、PARTIAL 22、FAIL 1、UNVERIFIED 11，其中 6 项只见设计，另 5 项已有相关实现。99 项通过中，89 项最高为 D，10 项有 E 级记录。四配置各 59 项是套件用例数，与需求数分别统计。

- **已确认偏差**　后续资源方案要求幽墟主产空冥石。现有三个幽墟群系均只引用玄铁、玄阴石和赤炎晶，两个种子的实测产出也符合旧分布。详见 MIN-13。
- **只有设计**　四档矿物纯度及加工传递、天然灵脉及设施联动和耗竭存档、献核与守阵轮值任务均缺少对应运行路径。详见 MIN-14 至 MIN-18、EXP-09。
- **仍缺发布证据**　默认生存角色从发现古迹到羽化终局的全程、真实长时多人负载、异常写盘和更早历史服的联合迁移仍有缺口。单次预置配装的终局胜利和模拟跑满逻辑刻数各自只支持其测试场景。


## 判定方法

| 层级 | 本报告中可依赖的证据 |
|---|---|
| A | 只有原始设计。文件栏列出已检查的相邻生产入口，供复核缺口。 |
| B | 可找到注册、资源或数据定义，缺少可触发的核心行为。本表没有仅达到 B 的独立计数行。 |
| C | 能定位核心逻辑；缺少目标行为的通过记录，或该目标实测与设计不符。 |
| D | 有 GameTest 或可重复的游戏专服探针断言及通过记录。脚本驱动服务端测试玩家归 D。 |
| E | 真实 Minecraft 客户端进入世界，执行本行相关操作并留下状态、场景或服务端回执。已知的客户端探针由脚本驱动。真人盲玩、默认资源全程或长时联机需要各自记录。 |

层级写本行已有证据的最高范围。PARTIAL 行仅对结果栏所列子项达到该层级。A/B/C 都不计入已通过数。PASS 须有对应的 D 或 E 证据；PARTIAL 表示部分能力或验收条件存在缺口；FAIL 记录明确不满足的目标；UNVERIFIED 表示没有支撑该目标的执行结果。某次脚本失败后有复测时，两次观察分别说明。此轮为只读核查，执行了文件、包内容和产区配置比对，游戏执行结果取自留存日志。早期开发客户端记录均在证据索引标出，只有四配置套件逐包核对了本次冻结 JAR。


## 设计来源

主要依据是本项目历史聊天里的用户原文，以及以下工程设计稿。聊天中的“先设计”“待确认”按规划需求保留，矩阵同时报告其在冻结版中的实际状态。原始资料、发行说明和历史审计分别用于确认预期、定位旧结论；通过判定回查测试方法与执行记录。

| 原始要求 | 可复查来源 |
|---|---|
| 四处古迹、三级箱、特色 NPC；八方云界盘、个人锚点与传送 | [HERITAGE.md][f3]、[CLOUD_COMPASS.md][f4]、[GUANDI.md][f5]。聊天 `01a24692-2a64-7b90-9430-47bb0f069aca`、`01a24659-794e-74f3-8457-31166f72e090` 及所附提示词。斧门后续明确改为左键，见 `01a241ff-a915-7f31-828c-b2d4bff31486`。 |
| 总设、五章、四处证词、六域十五群系、地下与十二矿、视觉交接 | 聊天 `01a246ab-00cf-7ce1-aefb-277cb927231d` 的连续需求；[游戏设计文档.md][f6]、[五章任务与结局.md][f7]、[异世界地理图册.md][f8]、[矿物与地下资源.md][f9]、[视觉设计与制作交接.md][f10]、[任务系统游玩说明.md][f11]、[世界生成联测.md][f12]。 |
| 六区成长、四档纯度、四级七属性灵脉、奖励与实施顺序 | 聊天 `01a249ce-4070-7210-8363-08e76be9ce11`；[六区资源成长与探索实施方案.md][f13] 明标待确认。后来六域探索要求见 `01a24a0d-07e9-7b20-bfe6-b75a1d13d80d` 和 [六域行录.md][f14]。 |
| 玩家修炼、五类功法、突破、御剑与战斗 | 聊天 `01a2491c-2b98-77d0-9bc4-8fb37f53a6fe`、`01a2496a-9ff3-7a41-87ce-51199e75e62f`（含后续战斗与飞行需求）；[techniques.md][f15]、[realm-combat.md][f16]。 |
| 五级戒及混装上限、七阶法宝 | 功法聊天后续储物戒原始规格，戒格澄清 `01a249b8-0915-7112-8905-e19671dc99f3`，64 种上限 `01a24a11-f2da-77d2-8007-f11fb096bd3f`。法宝聊天 `01a249c0-6866-7121-9a13-1d4492119bbe` 与 [relics.md][f17]。 |
| 五大宗门、五章任务、辅助工艺和 UI | 宗门 `01a249da-f18a-7bb3-bfb0-52d0da7d2e7d` 与 [五大宗门.md][f18]；任务 `01a249ed-15ee-7d52-bc9a-c8eac6890dbc`；工艺 `01a24a0d-d530-7d82-90d7-bb14779d5165`；UI `01a249d1-0987-7610-b6df-e140d9e2b881`。 |
| 正式版整合、可选兼容、多人及迁移 | 聊天 `01a24bb5-05e4-7ab0-9852-9844e273bc7c`；[1.0.0-发行说明.md][f19]、[AUDIT_REPORT.md][f20]。首轮审计中的 58 项基线与冻结候选包 59 项分别追踪。 |

## 人间锚点与维度入口

来源包括[HERITAGE.md][f3]、[游戏设计文档.md][f6]、[五章任务与结局.md][f7]、[任务系统游玩说明.md][f11]、[CLOUD_COMPASS.md][f4]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **ANCH-01** 关帝庙自然锚点、守祠武师问渡及独立线索 | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M01 辨尾缆，留下渡牌证词。<br>[GuandiStructure][f23] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/guandi_temple.json][f27] · [textures/entity/guides/guandi.png][f28] | [NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] | 日志有 GUARD 的补位与实际入梦记录；五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] | D / PASS |
| **ANCH-02** 开元寺自然锚点、知客僧问渡及独立线索 | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M04 叠同墨账页。<br>[KaiyuanStructure][f31] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/kaiyuan_temple.json][f32] · [textures/entity/guides/kaiyuan.png][f33] | [NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] | 日志有 MONK 的补位与实际入梦记录；五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] | D / PASS |
| **ANCH-03** 清净寺自然锚点、古商旅后裔问渡及独立线索 | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M07 核对帆料货签。<br>[QingjingStructure][f34] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/qingjing_mosque.json][f35] · [textures/entity/guides/qingjing.png][f36] | [NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] | 日志有 MERCHANT 的补位与实际入梦记录；五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] | D / PASS |
| **ANCH-04** 草庵自然锚点、古迹守望者问渡及独立线索 | 自然结构中查找讲述者，从该处完成拓纹并入梦。后续线索为M09 取得自述、唤名。<br>[CaoanStructure][f37] · [SiteGuide][f24] · [SiteCaches][f25] · [StoryActions][f26] · [worldgen/structure/caoan.json][f38] · [textures/entity/guides/caoan.png][f39] | [NaturalAnchorAudit][f21]<br>[VoyageAudit][f22] | 日志有 WATCHER 的补位与实际入梦记录；五章脚本另验后续证词。测试传送至古迹附近。<br>[N · L555][f29] · [S · L592][f30] | D / PASS |
| **ANCH-05** 古迹委托、三类宝箱、四件世界唯一遗珍及交易 | 按古迹配置普通、隐藏、宝库奖励，每件遗珍由全世界共享一次发放权，个人档保存领取收据。<br>[Landmark][f41] · [SiteCaches][f25] · [RelicClaims][f42] · [GuideMenu][f43] · [loot_table/chests/guandi/treasury.json][f44] | [GuideGameTests · guideTransactions · L18][f40]<br>[HeritageQA][f351] | 历史自然生成与重启用例覆盖四处开箱、争领、任务和去重；早期曾出现草庵缺 NPC，随后整轮通过。各箱的长期奖励概率和平衡仍待验证。<br>[G · L781][f45] · [四处初测及重启结果][f350] | D / PARTIAL |
| **ANCH-06** 讲述者死亡、重载后继续同一份 M01 | 清理旧实体并以原标识补位，任务节点保存在玩家记录。<br>[SiteGuide][f24] · [SiteCaches][f25] · [StoryJournal][f46] · [structure/guandi/0_0.nbt][f47] | [NaturalAnchorAudit][f21] | 四处补位并成功交拓纹，关帝庙另有死亡后停服、原角色重登记录。<br>[N · L555][f29] · [NR · L547][f48] | D / PASS |
| **ANCH-07** 开天辟地斧左键老君岩开门，踏入取像，过期、满包及双向回程 | 未踏入约十秒关门，过门回收原像，按维度记下次落点。右键为金钟罩。<br>[DreamGate][f50] · [KaitianAxeItem][f51] · [GoldenGateRenderer][f52] · [dimension/citong_dream.json][f53] · [shaders/core/golden_gate.json][f54] | [DreamGateGameTests · axeOpensDreamGate · L37][f49] | 已验不踏入、到期、挤出满包一格、原像移除、再次放置及往返坐标。<br>[G · L781][f45] | D / PASS |
| **ANCH-08** 八方云界盘作为古迹导航、探访记录与付费跃迁入口 | 结构定位、各自探访记录、空间灵石消耗与已访召回由服务器判定。<br>[CompassSearch][f56] · [CompassTravel][f57] · [CompassExploration][f58] · [recipe/bafang_cloud_compass.json][f59] · [recipe/spatial_spirit_stone.json][f60] | [CompassGameTests · cloudCompassRecipeAndSites · L41][f55]<br>[CompassGameTests · cloudCompassLeap · L113][f55]<br>[CompassGameTests · cloudCompassVisitAndRecall · L203][f55]<br>[CompassGameTests · cloudCompassIndividualSave · L74][f55] | 对应配方、个人存档、跃迁及召回测试通过。<br>[G · L781][f45] | D / PASS |


## 独立维度、六区与十五群系

来源包括[异世界地理图册.md][f8]、[世界生成联测.md][f12]、[六域行录.md][f14]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **GEO-01** 云海仙境生成云海仙山、灵雾花谷、青松古岭 | 由地理位置和高度选群系，生成山体、浮岛间隙及瀑柱。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/cloud_peaks.json][f65] · [worldgen/biome/mist_meadow.json][f66] · [worldgen/biome/pine_ridge.json][f67] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；cloud 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-02** 幽竹灵谷生成翠竹幽林、灵药溪谷、万木灵境 | 由地理位置和高度选群系，生成竹林、林地与溪谷。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/jade_bamboo.json][f69] · [worldgen/biome/herbal_creek.json][f70] · [worldgen/biome/spirit_forest.json][f71] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；grove 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-03** 寒霄雪域生成万年雪峰、玄冰洞天 | 由地理位置和高度选群系，生成雪峰和中层冰洞。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/ancient_snowpeaks.json][f72] · [worldgen/biome/glacial_grotto.json][f73] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；snow 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-04** 幽墟遗境生成古仙城遗址、寂灭荒林、沉渊古墓 | 由地理位置和高度选群系，生成地表废港、荒林及地下墓域。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/sunken_port.json][f74] · [worldgen/biome/withered_woods.json][f75] · [worldgen/biome/deep_necropolis.json][f76] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；ruins 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-05** 九霄天宫生成凌霄仙境、星河天池 | 由地理位置和高度选群系，生成高空山体、悬空底部及天池。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/celestial_terrace.json][f77] · [worldgen/biome/star_tarn.json][f78] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；sky 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-06** 归墟禁地生成无尽归墟、混沌裂界 | 由地理位置和高度选群系，生成深渊、裂隙及断裂岸地。群系 JSON 定义气候、颜色和装饰。<br>[DreamAtlas][f62] · [DreamBiomeSource][f63] · [DreamColumn][f64] · [worldgen/biome/last_tide.json][f79] · [worldgen/biome/chaos_rift.json][f80] | [WorldAudit][f61] | 两个种子分别读取实际区块的三维群系并与全部 15 个预期键比较；abyss 有独立采样。<br>[W · L113][f68] | D / PASS |
| **GEO-07** 独立维度生成器，灵石、灵壤替代常规基底 | 维度配置选择自定义列生成器与群系源；列剖面写入梦境地层和表层。<br>[DreamChunkGenerator][f81] · [DreamColumn][f64] · [DreamBiomeSource][f63] · [dimension/citong_dream.json][f53] | [DreamGateGameTests · axeOpensDreamGate · L37][f49]<br>[WorldAudit][f61] | 专服加载正确生成器与十五群系，新区块探针核查基底。<br>[G · L781][f45] · [W · L113][f68] | D / PASS |
| **GEO-08** 洞厅、地下河湖、矿道遗迹与封印空间可探索 | 六区洞厅按地形布置水域、装饰、箱表与一次性生物遭遇。<br>[UndergroundSite][f82] · [UndergroundFixtures][f83] · [DreamColumn][f64] · [worldgen/placed_feature/underground_fixtures.json][f84] · [loot_table/chests/underground/cloud.json][f85] | [WorldAudit][f61] | 六洞厅空腔及水量、六箱与重启指纹已测。逐处敌人、地下植被及全部重叠组合缺断言。<br>[W · L113][f68] | D / PARTIAL |
| **GEO-09** 区块衔接、生成顺序与同种子重放 | 统一世界坐标采样剖面，处理跨边界装饰与矿位。<br>[DreamColumn][f64] · [DreamChunkGenerator][f81] · [DreamAtlas][f62] · [dimension/citong_dream.json][f53] | [WorldAudit][f61] | 每种子 71578 对相邻柱，所测接缝最大高差 3 格。独立重放分别匹配 25582、25652 个矿格。<br>[W · L113][f68] | D / PASS |
| **GEO-10** 不改变主世界原版矿位及地形 | 梦境专属生成器与矿物群系标签限定作用域；工程另有既有主世界古迹及清源山生成。<br>[DreamChunkGenerator][f81] · [DreamDeposit][f86] · [dimension/citong_dream.json][f53] · [tags/worldgen/biome/minerals/cloud.json][f87] | [WorldAudit][f61] | 记录含主世界加载耗时，未见同种子开关梦境改动前后逐格对照原版矿位、地形的断言。<br>[W · L113][f68] | D / PARTIAL · [阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#geo-10)<br>冻结时 C / UNVERIFIED |
| **GEO-11** 群系专属植被、天气氛围和天空具有可辨识差异 | 按三维群系应用气候、植被、颜色，再用区域生态选择遭遇。<br>[DreamBiomeSource][f63] · [RegionalEcology][f88] · [worldgen/biome/jade_bamboo.json][f69] · [worldgen/biome/glacial_grotto.json][f73] · [six-regions-in-game.jpg][f89] | [WorldAudit][f61] | 群系集合和实景有证据；十五种群系的环境特效及各类天气下的视觉辨识未逐项验收。<br>[W · L113][f68] | D / PARTIAL |


## 矿物、矿物纯度与天然灵脉

来源包括[矿物与地下资源.md][f9]、[异世界地理图册.md][f8]、[六区资源成长与探索实施方案.md][f13]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **MIN-01** 核心矿 · 云纹灵石的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/cloud/cloudstone_vein.json][f92] · [worldgen/placed_feature/minerals/cloud/cloudstone_vein.json][f93] · [loot_table/blocks/cloudstone_ore.json][f94] · [textures/block/cloudstone_ore.png][f95] · [recipe/minerals/cloudstone_smelting.json][f96] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 cloudstone_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-02** 核心矿 · 青木灵晶的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/grove/wood_jade_vein.json][f97] · [worldgen/placed_feature/minerals/grove/wood_jade_vein.json][f98] · [loot_table/blocks/wood_jade_ore.json][f99] · [textures/block/wood_jade_ore.png][f100] · [recipe/minerals/wood_jade_smelting.json][f101] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 wood_jade_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-03** 核心矿 · 寒髓晶的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/snow/frost_marrow_chamber.json][f102] · [worldgen/placed_feature/minerals/snow/frost_marrow_chamber.json][f103] · [loot_table/blocks/frost_marrow_ore.json][f104] · [textures/block/frost_marrow_ore.png][f105] · [recipe/minerals/frost_marrow_smelting.json][f106] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 frost_marrow_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-04** 核心矿 · 幽墟玄铁的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/ruins/ruin_iron_vein.json][f107] · [worldgen/placed_feature/minerals/ruins/ruin_iron_vein.json][f108] · [loot_table/blocks/ruin_iron_ore.json][f109] · [textures/block/ruin_iron_ore.png][f110] · [recipe/minerals/ruin_iron_smelting.json][f111] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 ruin_iron_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-05** 核心矿 · 天星砂的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/sky/star_sand_vein.json][f112] · [worldgen/placed_feature/minerals/sky/star_sand_vein.json][f113] · [loot_table/blocks/star_sand_ore.json][f114] · [textures/block/star_sand_ore.png][f115] · [recipe/minerals/star_sand_smelting.json][f116] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 star_sand_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-06** 核心矿 · 归墟晶核的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/abyss/abyss_core_chamber.json][f117] · [worldgen/placed_feature/minerals/abyss/abyss_core_chamber.json][f118] · [loot_table/blocks/abyss_core_ore.json][f119] · [textures/block/abyss_core_ore.png][f120] · [recipe/minerals/abyss_core_smelting.json][f121] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 abyss_core_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-07** 辅助矿 · 赤炎晶的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/ruins/ember_crystal_vein.json][f122] · [worldgen/placed_feature/minerals/ruins/ember_crystal_vein.json][f123] · [loot_table/blocks/ember_crystal_ore.json][f124] · [textures/block/ember_crystal_ore.png][f125] · [recipe/minerals/ember_crystal_smelting.json][f126] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 ember_crystal_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-08** 辅助矿 · 紫雷石的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/snow/thunderstone_vein.json][f127] · [worldgen/placed_feature/minerals/snow/thunderstone_vein.json][f128] · [loot_table/blocks/thunderstone_ore.json][f129] · [textures/block/thunderstone_ore.png][f130] · [recipe/minerals/thunderstone_smelting.json][f131] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 thunderstone_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-09** 辅助矿 · 月华玉的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/grove/moon_jade_vein.json][f132] · [worldgen/placed_feature/minerals/grove/moon_jade_vein.json][f133] · [loot_table/blocks/moon_jade_ore.json][f134] · [textures/block/moon_jade_ore.png][f135] · [recipe/minerals/moon_jade_smelting.json][f136] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 moon_jade_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-10** 辅助矿 · 空冥石的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/cloud/voidstone_chamber.json][f137] · [worldgen/placed_feature/minerals/cloud/voidstone_chamber.json][f138] · [loot_table/blocks/voidstone_ore.json][f139] · [textures/block/voidstone_ore.png][f140] · [recipe/minerals/voidstone_smelting.json][f141] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 voidstone_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-11** 辅助矿 · 星辰铁的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/sky/stellar_iron_vein.json][f142] · [worldgen/placed_feature/minerals/sky/stellar_iron_vein.json][f143] · [loot_table/blocks/stellar_iron_ore.json][f144] · [textures/block/stellar_iron_ore.png][f145] · [recipe/minerals/stellar_iron_smelting.json][f146] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 stellar_iron_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-12** 辅助矿 · 玄阴石的生成、采收与冶炼 | 由群系、母岩、高度、频率和矿床形状决定矿位；挖矿得矿料，熔炉和高炉得精材。<br>[DreamDeposit][f86] · [DreamMinerals][f91] · [worldgen/configured_feature/minerals/abyss/yin_stone_vein.json][f147] · [worldgen/placed_feature/minerals/abyss/yin_stone_vein.json][f148] · [loot_table/blocks/yin_stone_ore.json][f149] · [textures/block/yin_stone_ore.png][f150] · [recipe/minerals/yin_stone_smelting.json][f151] | [WorldAudit][f61]<br>[DreamMineralGameTests · dreamOreHarvestAndProcessing · L42][f90] | 两种子实际找到 yin_stone_ore，探针检查生成格的群系和高度；采掘、精准采集和两种冶炼有断言。<br>[W · L113][f68] · [G · L781][f45] | D / PASS |
| **MIN-13** 空冥石的产区按资源方案调整为幽墟主产、云海稀有副产 | 现行规则把空冥矿室挂到云海群系；天宫下层的云海也可产出。原矿物方案与后续成长方案的产区目标不同。<br>[DreamDeposit][f86] · [worldgen/biome/sunken_port.json][f74] · [worldgen/biome/withered_woods.json][f75] · [worldgen/biome/deep_necropolis.json][f76] · [worldgen/configured_feature/minerals/cloud/voidstone_chamber.json][f137] | 本轮产区配置核对<br>[WorldAudit][f61] | 本轮逐项读取三个幽墟群系的矿床引用及输出，空冥来源 0/3。既有两个种子各 121 个幽墟采样区块均未检出空冥石，云海样区分别检出 21、24 格。<br>[W · L113][f68] | C / FAIL |
| **MIN-14** 普通、精纯、上品、极品四档，掉落、分堆、已鉴定状态与独立纹理 | 现实现按矿种注册。未找到保存矿格或物品纯度的状态、组件、鉴定台或四档模型。<br>[DreamMinerals][f91] · [DreamDeposit][f86] · [loot_table/blocks/cloudstone_ore.json][f94] · [blockstates/cloudstone_ore.json][f152] | 未找到对应运行用例 | 静态核对注册、矿物生成、掉落和资源后确认缺项。矿料与精材区分加工阶段。 | A / UNVERIFIED |
| **MIN-15** 保级加工、配方及纯度效果传递 | 普通熔炼给固定产物；炼丹自行保存 ElixirGrade。未找到鉴矿精炼、漏斗保级、多主材取档、稀有权重与效果传递。<br>[DreamMinerals][f91] · [Alchemy][f153] · [Relics][f154] · [Formations][f155] · [recipe/minerals/cloudstone_smelting.json][f96] | 未找到对应运行用例 | 未找到矿石品质读取链、旧栈补档或相应测试；丹药品质另计。 | A / UNVERIFIED |
| **MIN-16** 四级七属性天然灵脉、范围、浓度、储量、发现与开采 | 已存在的是矿床与洞厅。未定位普通至极品四级脉心、七属性、勘测工具、浓度衰减或储量对象。<br>[DreamDeposit][f86] · [UndergroundFixtures][f83] · [worldgen/configured_feature/minerals/cloud/voidstone_chamber.json][f137] | 未找到对应运行用例 | 对照方案第五节及生成注册确认缺项，无运行用例。 | A / UNVERIFIED |
| **MIN-17** 灵脉影响打坐、植物、洞府、聚灵阵与宗门设施 | 打坐和设施有各自收益；未找到读取天然脉心、范围或属性，亦无按脉计费的设施。<br>[Cultivation][f156] · [MedicinePatch][f157] · [Abodes][f158] · [Formations][f155] · [SectSites][f159] | 未找到对应运行用例 | 静态核对实际收益结算入口，天然灵脉加成缺失。 | A / UNVERIFIED |
| **MIN-18** 灵脉多人扣量、耗竭和重载幂等 | 未找到按维度记录脉心、剩余储量、耗尽标记或并发领取的持久账本。<br>[DreamDeposit][f86] · [Cultivation][f156] · [Formations][f155] | 未找到对应运行用例 | 缺少可执行生产路径与同点并采、重启不增殖测试。 | A / UNVERIFIED |


## 六域探索奖励与待确认的资源成长方案

来源包括[六域行录.md][f14]、[六区资源成长与探索实施方案.md][f13]、[矿物与地下资源.md][f9]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **EXP-01** 云海仙境药圃、隐藏药藏、祭坛挑战及个人首通 | 雾铃花、盘松蛛母、青元调息诀。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/cloud.nbt][f164] · [loot_table/chests/expeditions/cloud.json][f165] | [ExpeditionAudit][f160] | 专服 verified CLOUD，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-02** 幽竹灵谷药圃、隐藏药藏、祭坛挑战及个人首通 | 七叶药苗、噬根毒螯、回春阵。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/grove.nbt][f168] · [loot_table/chests/expeditions/grove.json][f169] | [ExpeditionAudit][f160] | 专服 verified GROVE，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-03** 寒霄雪域药圃、隐藏药藏、祭坛挑战及个人首通 | 霜衣苔、寒霄弦卫、玄冰护体诀。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/snow.nbt][f170] · [loot_table/chests/expeditions/snow.json][f171] | [ExpeditionAudit][f160] | 专服 verified SNOW，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-04** 幽墟遗境药圃、隐藏药藏、祭坛挑战及个人首通 | 凝露石耳、旧港执戈俑、返照录。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/ruins.nbt][f172] · [loot_table/chests/expeditions/ruins.json][f173] | [ExpeditionAudit][f160] | 专服 verified RUINS，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-05** 九霄天宫药圃、隐藏药藏、祭坛挑战及个人首通 | 星纹莎草、巡星执律使、贯星指与浑天仪。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/sky.nbt][f174] · [loot_table/chests/expeditions/sky.json][f175] | [ExpeditionAudit][f160] | 专服 verified SKY，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-06** 归墟禁地药圃、隐藏药藏、祭坛挑战及个人首通 | 潮灯草、归墟潮王、回潮阵、冠胎与六印戒。入场按境界和祭物判定，首通按玩家留印。<br>[Expeditions][f161] · [SanctuaryBattle][f162] · [ExpeditionSites][f163] · [structure/expeditions/abyss.nbt][f176] · [loot_table/chests/expeditions/abyss.json][f177] | [ExpeditionAudit][f160] | 专服 verified ABYSS，检查区块中的祭坛、箱与药株，授印和重复奖励过滤；六印重启保留。<br>[X · L588][f166] · [XR · L522][f167] | D / PASS |
| **EXP-07** 六域所列稀有材料、区域工艺和主线线索按指定路线取得 | 已有区域矿药、秘境和首通；基础戒用铜与灵石原石，回阳晷使用天星砂和星辰铁。<br>[RegionalEcology][f88] · [Expeditions][f161] · [ArtCommission][f178] · [recipe/holding_ring.json][f179] · [recipe/relic/sun_dial.json][f180] | [ExpeditionAudit][f160]<br>[DreamMineralGameTests · dreamRingAndAscension · L63][f90] | 未覆盖草案中的云纹基础戒、显迹孢粉、玄冰晶簇、幽墟主产空冥、星铁改剑与归墟混沌隙髓等六条完整路线。<br>[X · L588][f166] · [G · L781][f45] | D / PARTIAL |
| **EXP-08** 每区的专属灵兽、隐藏 NPC、个人谜题、成就和章节交叉线索 | 现有具名生物、药藏、宗门长老和首通传承；原方案列六组具名人物、谜题和成就。<br>[RegionalEcology][f88] · [Expeditions][f161] · [StoryActions][f26] · [loot_table/chests/expeditions/sky.json][f175] | [ExpeditionAudit][f160] | 六处现行挑战已跑通；未见“活水归根”“倒影成图”等六套指定个人谜题、成就与证词逐一结算。<br>[X · L588][f166] | D / PARTIAL |
| **EXP-09** 跨境任务、献核、守阵见证及轮值保底晶核 | 现有祭材仪式、六印和旧羽化宝印分别结算。未找到献核、守阵见证作为羽化门槛，也未找到三轮值换核。<br>[BreakthroughRitual][f181] · [ExpeditionItems][f182] · [MineralTalisman][f183] · [recipe/minerals/ascension_seal.json][f184] | 未找到对应运行用例 | 确认设计中的新任务链未接入突破入口。现有 18 次仪式结果仅见修炼节。 | A / UNVERIFIED |
| **EXP-10** 区域生产和交易读矿质、设施权限、配额与贡献 | 已有宗门交易、丹药、戒指、法宝和阵材消耗；尚缺按纯度交易、灵脉设施加工及多系统区域供需链。<br>[SectRecords][f187] · [Alchemy][f153] · [Relics][f154] · [Formations][f155] · [recipe/relic/crane_crown.json][f188] | [SectGameTests · medicinalPlantTrade · L88][f185]<br>[RelicGameTests · refineAndInscribe · L56][f186] | 灵药买卖与法宝铭纹通过；规划中的鉴定矿收购、设施配额和贡献换勘探图无运行证据。<br>[G · L781][f45] | D / PARTIAL |
| **EXP-11** 跨区域资源平衡、额外八种子、概率模拟和生存收集时间 | 现有双种子产量可复查；规划要求独立种子、十万次概率采样及首戒和空冥石取得时长。<br>[DreamDeposit][f86] · [Expeditions][f161] · [worldgen/placed_feature/minerals/cloud/voidstone_chamber.json][f138] | [WorldAudit][f61] | 双种子每种 830 个抽样区块，不足以核准规划的概率、多人开采和目标工时。<br>[W · L113][f68] | D / PARTIAL |


## 七境、功法、突破、御剑与战斗

来源包括修炼原始聊天 `01a2491c-2b98-77d0-9bc4-8fb37f53a6fe`、[techniques.md][f15]、[realm-combat.md][f16]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **CULT-01** 七境各分初中后期，修为、灵气上限、恢复、属性与能力 | 凝气→筑基→金丹→元婴→化神→婴变→羽化，共 21 阶。服务端按配置结算落地修炼、回气、晋升和能力门槛。<br>[Rank][f190] · [CultivationData][f191] · [Cultivation][f156] · [CultivationConfig][f192] | [CultivationGameTests · progression · L20][f189] | 逐阶段校验所需修为、灵气与属性，验证缺修为、缺灵气和末阶越界。<br>[G · L781][f45] | D / PASS |
| **CULT-02** 玩家修炼数据独立，死亡、维度切换与重连 | 附件随本人同步，重生复制数据并重算属性。<br>[Cultivation][f156] · [CultivationData][f191] · [Rank][f190] | [CultivationGameTests · playerLifecycle · L59][f189]<br>[MigrationAudit][f193] | 独立玩家、跨维、死亡、重登断言通过，真实存档升级后再重启保留羽化角色。<br>[G · L781][f45] · [L · L525][f194] · [LR · L522][f195] | D / PASS |
| **CULT-03** 突破需修为、祭材、姿态与可中断仪式，成功才晋级 | 坛上受理条件、耗材与持续仪式分别结算，中断可重新尝试。<br>[BreakthroughRitual][f181] · [Cultivation][f156] · [CultivationCommands][f197] · [particles/ritual_rune.json][f198] | [RealmGameTests · ritual · L30][f196]<br>[ExpeditionAudit][f160] | 缺材、重复开坛、中断与成功已测；专项实际采 63 枚祭材，走完 18 次仪式至羽化初期。<br>[G · L781][f45] · [M · L526][f199] | D / PASS |
| **CULT-04** 五类功法、品质、境界、学习、收藏、永久保存与装备 | 13 份定义，心法、术法、炼体、秘术、阵法各有装备槽。检查境界，学习记录按功法 ID 随人保存。<br>[Technique][f202] · [TechniqueManual][f203] · [TechniqueData][f204] · [Techniques][f205] · [dreamingofvisitingcoraltrees/technique/thunder_finger.json][f206] | [TechniqueGameTests · manualsCastingAndPersistence · L66][f200]<br>[TechniqueClientCheck][f201] | 服务端检查学习与保存，早期实际客户端图鉴操作确认装备回传。<br>[G · L781][f45] · [TC · L1][f207] | E / PASS |
| **CULT-05** 功法释放、熟练度、耗气、冷却、组合效果与失效返还 | 服务端校验已学、装备、目标与冷却，施法提高熟练度，联动读装备槽。<br>[Techniques][f205] · [TechniqueVisuals][f208] · [dreamingofvisitingcoraltrees/technique/jade_breath.json][f209] · [dreamingofvisitingcoraltrees/technique/restoring_circle.json][f210] | [TechniqueGameTests · starterEffects · L24][f200]<br>[TechniqueGameTests · manualsCastingAndPersistence · L66][f200] | 基础功法实际效果、学习门槛、组合和持久化有断言。覆盖基础行为，未逐个证明所有扩展数据组合。<br>[G · L781][f45] | D / PASS |
| **CULT-06** 数据驱动扩展功法，无职业或灵根锁定 | 世界定义经 Codec 加载，角色有效性由境界及学习记录决定，多门派功法可兼习。<br>[Technique][f202] · [Techniques][f205] · [SectRecords][f187] · [dreamingofvisitingcoraltrees/technique/listening_blade.json][f211] | [SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[TechniqueClientCheck][f201] | 既有跨宗门学艺、客户端收到注册表通过；未见额外第三方数据包热更与移除恢复测试。<br>[G · L781][f45] · [TC · L1][f207] | D / PARTIAL |
| **CULT-07** 御剑七境门槛、基础起降、灵气、碰撞和高阶剑遁 | 凝气禁飞，筑基起飞，金丹提升，元婴突进，化神增强，婴变和羽化剑遁；服务端控制移动、扣气及冷却。<br>[SwordFlight][f212] · [CultivationConfig][f192] · [SwordRenderer][f213] · [recipe/jade_flying_sword.json][f214] | [RealmGameTests · flight · L54][f196]<br>[RealmGameTests · swordEscape · L90][f196] | 断言凝气拒绝、筑基起降、障碍停止、各级突进耗气及外人不能操控。<br>[G · L781][f45] | D / PASS |
| **CULT-08** 飞剑默认站立、再次互动坐下，同步骑手、观察者及落地 | 同步骑乘姿势，持剑或互动切换；骑乘位移与落地由服务端广播。<br>[SwordFlight][f212] · [SwordRenderer][f213] · [recipe/jade_flying_sword.json][f214] | [RealmGameTests · flight · L54][f196]<br>[FlightClientAudit][f215]<br>[FlightServerAudit][f216] | 站坐由早期客户端专项核实；后续双客户端在 Z=13032 同见跨区块骑乘，专服在 Z=13037 记录降落。<br>[G · L781][f45] · [FP · L1][f217] · [F · L639][f218] · [FO · L1][f219] | E / PASS |
| **CULT-09** 境界战斗、招架和阶段 Boss | 境界提供基础强度，招架要求时机和方向，镇坛剑使按生命阶段切换范围攻击。<br>[RealmCombat][f220] · [RealmGuardian][f221] · [CultivationAbility][f222] · [particles/ward_pulse.json][f223] | [RealmGameTests · counter · L125][f196]<br>[RealmGameTests · guardian · L154][f196] | 正面格挡与耗气、第二击穿过、内外环与第三阶段双环均有断言。<br>[G · L781][f45] | D / PASS |
| **CULT-10** 长期成长曲线和不同功法法宝流派的战斗平衡 | 境界、基础威力、铭纹和功法联动共同影响收益。<br>[CultivationConfig][f192] · [Relics][f154] · [Techniques][f205] · [SanctuaryBattle][f162] | [FinalFightAudit][f224]<br>[FightServerAudit][f225] | 模拟角色零挥击战败，客户端预置配装一战胜利。缺普通生存耗时、各流派胜率与高阶强度上界。<br>[LOSS · L578][f226] · [BOSS · L643][f227] | D / PARTIAL · [阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#cult-10)<br>冻结时 C / UNVERIFIED |


## 五级储物戒、混装袋格与九格留舱戒

来源包括戒指原始聊天 `01a249b8-0915-7112-8905-e19671dc99f3`、[六区资源成长与探索实施方案.md][f13]、[任务系统游玩说明.md][f11]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **RING-01** 五级戒指、默认容量、配方升级与独立身份 | 纳物、青玉、乾坤、虚空、须弥分别 18、27、36、45、54 格。实体戒指按凭据查世界戒库，升级沿用原库。<br>[StorageRings][f229] · [RingItem][f230] · [RingKey][f231] · [RingVaults][f232] · [recipe/holding_ring.json][f179] · [recipe/sumeru_ring.json][f233] | [StorageRingGameTests · identityAndUpgrades · L141][f228]<br>[StorageRingGameTests · savedVaultPreservesSlotsAndComponents · L371][f228] | 五级升级、格数、凭据及内容保留有用例。<br>[G · L781][f45] | D / PASS |
| **RING-02** 戒库 GUI 实物存取、快捷移动、转交后原持有人失去访问 | 开菜单和每次移动核对持有位置、凭据和服务端库存。<br>[RingMenu][f236] · [RingClick][f237] · [RingVaults][f232] · [RingScreen][f238] · [models/item/holding_ring.json][f239] | [StorageRingGameTests · transfersAndReplay · L65][f228]<br>[RingNetworkAudit][f234]<br>[RingClientAudit][f235] | 双客户端交接同一枚戒指和 37 枚绿宝石，重登核对归属、余额；非持有访问另由自动化断言。<br>[G · L781][f45] · [R · L697][f240] · [RC · L1][f241] · [F · L639][f218] | E / PASS |
| **RING-03** 普通格超量堆叠，含满耐久工具、武器、装备及组件差异 | 以物品和组件区分种类，用 BigInteger 另存数量，取出时还原合法物品堆。<br>[RingPocket][f242] · [RingMenu][f236] · [PocketView][f243] | [StorageRingGameTests · mixedSlotsAndEquipment · L223][f228]<br>[StorageRingGameTests · transfersAndReplay · L65][f228] | 测试超原版上限、同种装备、磨损差异、满背包快捷移动及存档还原。<br>[G · L781][f45] | D / PASS |
| **RING-04** 玩家指定任意混装格，随阶增加配额，每格最多 64 种 | 默认各级可指定 1 至 5 格；单格不同种类封顶 64，同种继续累加，旧超额格可取回。<br>[StorageRings][f229] · [RingPocket][f242] · [RingMenu][f236] | [StorageRingGameTests · pocketTypeAndLegacyLimits · L284][f228]<br>[StorageRingGameTests · identityAndUpgrades · L141][f228] | 第 65 种被拒且不扣物，已有种类超过 64 件仍可入，升级及旧超限存档通过。<br>[G · L781][f45] | D / PASS |
| **RING-05** 移动、死亡、丢弃、创造复制、重放与损坏戒库隔离 | 凭据与持有检查保护写入；解码失败的单库单独封存。<br>[RingVaults][f232] · [CreativeRingMoves][f244] · [RingMenu][f236] · [RingKey][f231] | [StorageRingGameTests · custodyAndDeath · L104][f228]<br>[StorageRingGameTests · creativeTransfers · L189][f228]<br>[StorageRingGameTests · unreadablePocketSurvivesHealthyVaultWrites · L343][f228] | 死亡掉落、创造路径及健康戒库读写通过。另证实正常保存前强退可回到上一保存点。<br>[G · L781][f45] · [CR · L521][f245] | D / PASS |
| **RING-06** 写盘过程中异常退出、不同时间点库存与戒库混用 | 戒与库核对检查点，玩家与戒库通过预写日志恢复。<br>[RingVaults][f232] · [RingKey][f231] · [RingTransactions](src/main/java/com/example/examplemod/storage/RingTransactions.java) | [MigrationAudit][f193] · [VaultCheck](tools/unverified-qa/java/VaultCheck.java) | 真实单人客户端验证写入失败回退及强退恢复，隔离专服 20 项回归、12 项故障与恢复检查通过。64 人保存仍有慢样本。<br>[证据](tools/unverified-qa/evidence/ring06-risk.log) | E / PASS · [风险复测](RING_06_RISK_REPORT.md)<br>[首次修复 D / PASS](RING_06_FIX_REPORT.md)<br>[阶段 7 D / FAIL](UNVERIFIED_VERIFICATION_REPORT.md#ring-06) · 冻结时 C / UNVERIFIED |
| **RING-07** 剧情留舱戒的九格个人空间、死亡后补领 | 留舱内容存在玩家档，重新领取戒体可取回原舱；五级戒另走按戒身份的世界存储。<br>[HoldfastRing][f246] · [StoryActions][f26] · [Journal][f247] · [recipe/minerals/holdfast_ring.json][f248] | [DreamMineralGameTests · dreamRingAndAscension · L63][f90]<br>[VoyageAudit][f22] | 九格、禁嵌套、重开取物和补戒后个人舱格通过。<br>[G · L781][f45] · [S · L592][f30] · [SR · L530][f249] | D / PASS |


## 七阶本命法宝

来源包括[relics.md][f17]、工艺聊天原始聊天 `01a24a0d-d530-7d82-90d7-bb14779d5165`。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **RELIC-01** 凝气 · 初阶法器 · 分潮针 | 数据指定最低境界、品质和类别；服务器施放单体攻击并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tide_needle.json][f252] · [recipe/relic/tide_needle.json][f253] · [models/item/relic/tide_needle.json][f254] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-02** 筑基 · 中阶法器 · 玄甲镜 | 数据指定最低境界、品质和类别；服务器施放护体并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tortoise_mirror.json][f255] · [recipe/relic/tortoise_mirror.json][f256] · [models/item/relic/tortoise_mirror.json][f257] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-03** 金丹 · 高阶法器 · 照心莲灯 | 数据指定最低境界、品质和类别；服务器施放治疗并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/lotus_lamp.json][f258] · [recipe/relic/lotus_lamp.json][f259] · [models/item/relic/lotus_lamp.json][f260] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-04** 元婴 · 灵器 · 镇潮钟 | 数据指定最低境界、品质和类别；服务器施放范围减速并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/tide_bell.json][f261] · [recipe/relic/tide_bell.json][f262] · [models/item/relic/tide_bell.json][f263] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-05** 化神 · 高阶灵器 · 引霆扇 | 数据指定最低境界、品质和类别；服务器施放扇形攻击并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/storm_fan.json][f264] · [recipe/relic/storm_fan.json][f265] · [models/item/relic/storm_fan.json][f266] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-06** 婴变 · 古宝 · 回阳晷 | 数据指定最低境界、品质和类别；服务器施放队伍增益并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/sun_dial.json][f267] · [recipe/relic/sun_dial.json][f180] · [models/item/relic/sun_dial.json][f268] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-07** 羽化 · 仙宝 · 云鹤仙冠 | 数据指定最低境界、品质和类别；服务器施放浮空缓降并扣灵气、耐久，设置冷却。<br>[Relic][f250] · [Relics][f154] · [RelicSkills][f251] · [dreamingofvisitingcoraltrees/relic/crane_crown.json][f269] · [recipe/relic/crane_crown.json][f188] · [models/item/relic/crane_crown.json][f270] | [RelicGameTests · allSevenSkills · L159][f186] | 七器循环分别炼化、装备、催动，并对本器效果、耗气与冷却断言。<br>[G · L781][f45] | D / PASS |
| **RELIC-08** 法宝获取、收藏、图鉴、炼化、装备卸下和被动 | 检查真实器胎、境界和已有收藏，服务端同步单一本命槽及附加属性。<br>[RelicVessel][f272] · [RelicState][f273] · [RelicScreen][f274] · [Relics][f154] · [textures/gui/dao/seals.png][f275] | [RelicGameTests · bindCarriedVessel · L29][f186]<br>[RelicGameTests · craftTrainAdvanceAndPersist · L112][f186]<br>[DaoClientCheck][f271] | 他人物品及重复炼化被拒，实际客户端炼化、装备、卸下及七页界面联动通过。<br>[G · L781][f45] · [UI · L1][f276] | E / PASS |
| **RELIC-09** 培养、升级、进阶、铭纹、耐久、修复和功法搭配 | 材料与施放积累成长，进阶有境界条件；耗尽停用被动，修复保留冷却，铭纹改变威力。<br>[Relics][f154] · [RelicState][f273] · [RelicSkills][f251] · [recipe/relic/tide_needle.json][f253] | [RelicGameTests · refineAndInscribe · L56][f186]<br>[RelicGameTests · craftTrainAdvanceAndPersist · L112][f186]<br>[RelicGameTests · allSevenSkills · L159][f186] | 代表低阶法宝满级进阶、门槛、修复、功法减耗增效与保存通过。<br>[G · L781][f45] | D / PASS |
| **RELIC-10** 化神额外法宝九霄浑天仪及区域获取 | 九霄首通发器胎并提供对应技能定义。<br>[Relics][f154] · [Expeditions][f161] · [ExpeditionItems][f182] · [dreamingofvisitingcoraltrees/relic/armillary_sphere.json][f277] · [models/item/armillary_sphere.json][f278] | [ExpeditionAudit][f160]<br>[RelicGameTests · allSevenSkills · L159][f186] | 六域脚本核对器胎奖励总数；七技能用例覆盖七件基础器，缺浑天仪独立施放断言。<br>[X · L588][f166] · [G · L781][f45] | D / PARTIAL |
| **RELIC-11** 重要法宝专属图标、模型、特效、音效与数据扩展 | 注册表加载数据，客户端关联渲染与声音；仓库保存七基础器的模型与音频文件。<br>[RelicAssets][f280] · [RelicClient][f281] · [Relic][f250] · [sounds/relic/tide_needle.ogg][f282] · [particles/relic_tide_needle.json][f283] · [models/item/relic/tide_needle.json][f254] | [RelicClientCheck][f279] | 早期客户端确认七个模型、定义及装备同步；逐器音效、粒子观感及新增数据包兼容未完整实测。<br>[RELUI · L1][f284] | E / PARTIAL |


## 五大宗门、设施、NPC 与交易

来源包括[五大宗门.md][f18]、[游戏设计文档.md][f6]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **SECT-01** 太虚剑宗驻地、建筑及五种常驻职位 | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/taixu.nbt][f288] · [textures/entity/sects/taixu/master.png][f289] | [SectAudit][f285] | 专服 TAIXU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] | D / PASS |
| **SECT-02** 丹霞仙宗驻地、建筑及五种常驻职位 | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/danxia.nbt][f291] · [textures/entity/sects/danxia/master.png][f292] | [SectAudit][f285] | 专服 DANXIA 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] | D / PASS |
| **SECT-03** 玄武山宗驻地、建筑及五种常驻职位 | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/xuanwu.nbt][f293] · [textures/entity/sects/xuanwu/master.png][f294] | [SectAudit][f285] | 专服 XUANWU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] | D / PASS |
| **SECT-04** 天衍宗驻地、建筑及五种常驻职位 | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/tianyan.nbt][f295] · [textures/entity/sects/tianyan/master.png][f296] | [SectAudit][f285] | 专服 TIANYAN 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] | D / PASS |
| **SECT-05** 幽墟古宗驻地、建筑及五种常驻职位 | 在宗门驻地放置专属模板，依职位设置居民、设施及落脚点。<br>[Sect][f286] · [SectSites][f159] · [SectResident][f287] · [structure/sects/youxu.nbt][f297] · [textures/entity/sects/youxu/master.png][f298] | [SectAudit][f285] | 专服 YOUXU 五名居民、五块标牌、酿造台及安全地板通过。该脚本只启动一次。<br>[SE · L581][f290] | D / PASS |
| **SECT-06** 委托、声望、交易、传承、可拜主要宗门和跨门访学 | 弟子接委托、查阁交料、个人声望达标后求学。四个现世宗门允许拜师，古宗遗影授艺。<br>[SectRecords][f187] · [SectMenu][f299] · [SectResident][f287] · [structure/sects/taixu.nbt][f288] | [SectGameTests · swordSchoolApprenticeship · L111][f185]<br>[SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[SectGameTests · medicinalPlantTrade · L88][f185] | 未达标入门、缺料交付、重复领取受拒，跨宗学艺与保留师承通过。另有客户端实际买卖灵药。<br>[G · L781][f45] · [ART · L1][f300] | D / PASS |
| **SECT-07** NPC 默认中立、遭攻击反击、停战与补员 | 敌对按玩家和宗门记录；守卫协防，和解后撤销目标，职位空缺可补位。<br>[SectResident][f287] · [SectRecords][f187] · [SectVacancies][f301] · [textures/entity/sects/taixu/disciple.png][f302] | [SectGameTests · defendersStandDown · L66][f185]<br>[SectGameTests · independentSchoolsAndPlayers · L27][f185]<br>[SectAudit][f285] | 起始中立、独立仇恨、协防及停战断言通过，太虚宗主另有补员观察。<br>[G · L781][f45] · [SE · L581][f290] | D / PASS |
| **SECT-08** 藏书阁、藏宝阁、炼丹室、演武场、传功殿有对应服务 | 五职位提供可执行服务，藏书查阅、货物交付、交易和拜师按进度开放。<br>[SectSites][f159] · [SectMenu][f299] · [SectRecords][f187] · [structure/sects/taixu.nbt][f288] | [SectAudit][f285]<br>[SectGameTests · swordSchoolApprenticeship · L111][f185] | 五宗设施标牌、驻地及部分服务已测；每宗每一设施的完整玩家操作和独立建筑风格未逐项走查。<br>[SE · L581][f290] · [G · L781][f45] · [SX · L1][f303] | D / PARTIAL |


## 五章《梦墟问道》、支线、隐藏任务与个人结局

来源包括[游戏设计文档.md][f6]、[五章任务与结局.md][f7]、[任务系统游玩说明.md][f11]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **QUEST-01** 梦入仙域 · M01 背面的刻痕 | 问渡翻牌、辨尾缆，取得入梦凭据。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-02** 梦入仙域 · M02 空位有人 | 系三根缆，开启渡亭回梦点。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-03** 梦入仙域 · M03 借你一格 | 借留舱戒、取线缝袖、听完十八声。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。另验补戒、错针和旧菜单按钮。<br>[S · L592][f30] | D / PASS |
| **QUEST-04** 仙门寻道 · M04 两份平安账 | 在开元寺叠页，交同墨证据换取渡工试资格。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-05** 仙门寻道 · M05 四门一课 | 四宗试学后选定师承，完成救援并学本门功法。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-06** 仙门寻道 · M06 第二声铃 | 两岸答铃，复原一令两解并取得交班铃。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-07** 幽墟往事 · M07 一包帆料 | 从清净寺货签找出沉城口粮记录。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-08** 幽墟往事 · M08 夹页未焚 | 重放水痕、拼印抄簿后习得返照录。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。此处是剧情重放，未调用通用施法。<br>[S · L592][f30] | D / PASS |
| **QUEST-09** 幽墟往事 · M09 照汐的汐 | 在草庵听自述，请灯娘认回姓名并决定出庭。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-10** 九霄问道 · M10 谁算在船上 | 三席质证，用账页、货签及自述更正回执。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-11** 九霄问道 · M11 十七分之十七 | 核验原簿，把名签从阵眼移回乘客栏，停旧封。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-12** 九霄问道 · M12 空席留给谁 | 轮值实演后取得待签簿并开放潮眼。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-13** 归墟渡劫 · M13 牵渡 | 救援两位渡客，以本门操作或绞盘架桥。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。<br>[S · L592][f30] | D / PASS |
| **QUEST-14** 归墟渡劫 · M14 报标 | 三浪核对尾缆、领用人、许照汐，开放签席。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [SceneTrial][f306] · [TrialMenu][f307] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。错报不会跳过当前浪。<br>[S · L592][f30] | D / PASS |
| **QUEST-15** 归墟渡劫 · M15 签下这一班 | 读代价、草签、暂离或确认，以个人署名开启尾声。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | 四名测试角色沿各自师承执行该节点，专服整链通过。另验撤签、拒绝重复签名及重启。<br>[S · L592][f30] · [SR · L530][f249] | D / PASS |
| **QUEST-16** 支线与隐藏 · S01 剑柄里的钉 | 查断索与剑柄，取得桥端承诺。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-17** 支线与隐藏 · S02 空碗留床 | 归位药碗，取得病舍接应。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-18** 支线与隐藏 · S03 石背听潮 | 核对水线及回声，取得换岗时窗。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-19** 支线与隐藏 · S04 算外一息 | 站入未计数格，取得复核承诺。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-20** 支线与隐藏 · H01 两岸同令 | M06、S01、S03后合听两岸铃序。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-21** 支线与隐藏 · H02 袖底回针 | M09后找到半截帆线，取得回程结。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] | D / PASS |
| **QUEST-22** 支线与隐藏 · H03 第一张班表 | M12、四支线与前两隐藏任务齐备后完成轮值实演。节点按地点、前置、当前步骤和个人选择校验，任务文本与条件内嵌 Java。<br>[Story][f304] · [Ledger][f305] · [StoryActions][f26] · [StoryJournal][f46] | [VoyageAudit][f22] | VoyageC 按注册顺序执行全部非主线任务并开放第三结局。<br>[S · L592][f30] · [SR · L530][f249] | D / PASS |
| **QUEST-23** 三种结局、回听旧页及通关后继续探索 | M14 后开放送她上岸、为你守一潮，H03 再开放众人有归期，最终确认保存在个人档。<br>[StoryJournal][f46] · [StoryTravel][f308] · [Ledger][f305] · [FerryActor][f309] | [VoyageAudit][f22] | 四线三结局、拒绝重复署名及归来再入梦已通过；每件尾声布景和全部回放画面未逐一核实。<br>[S · L592][f30] · [SR · L530][f249] | D / PARTIAL |
| **QUEST-24** 五章各一项客户端交互及服务端确认 | 按钮通过当前菜单和步骤编号提交，服务器更新进度。<br>[TrialScreen][f311] · [TrialMenu][f307] · [SceneTrial][f306] · [textures/gui/dao/mountains.png][f312] | [FerryClientCheck][f310] | 客户端实跑缝袖、星尺、拼印、移签、第三浪五个界面。通过范围限这五个场景。<br>[SC · L1][f313] | E / PASS |
| **QUEST-25** 多人剧情明确个人与协作，错误、过时及他人操作拒绝 | 同队、同地、同步骤且双方同意才共享指定动作。师承、借戒、署名各自保存。<br>[Ledger][f305] · [StoryActions][f26] · [TrialMenu][f307] | [VoyageAudit][f22] | 同队双人同意／第三人未同意、外人点针、重复操作与重启后 H03 状态隔离通过。<br>[S · L592][f30] · [SR · L530][f249] | D / PASS |
| **QUEST-26** 关键人物、证物与视觉交接，静音、灰度及可读性 | 故事脚本包含许照汐、岑墨、晏衡及四宗关系；灯娘和渡客复用已有贴图。视觉稿列 P、A、I、V、U、F 系列。<br>[FerryRenderer][f314] · [Story][f304] · [TrialScreen][f311] · [textures/entity/sects/danxia/keeper.png][f315] · [six_exploration_sanctuaries.png][f316] | [FerryClientCheck][f310] | 能进场并操作；未找到逐件概念定稿→专属模型的完整对应、静音灰度全程或大字号验收。<br>[SC · L1][f313] · [XC · L1][f317] | E / PARTIAL |


## 炼丹、灵兽、阵法、洞府与修仙界面

来源包括工艺聊天原始聊天 `01a24a0d-d530-7d82-90d7-bb14779d5165`、界面原始聊天 `01a249d1-0987-7610-b6df-e140d9e2b881`、[六域行录.md][f14]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **ART-01** 炼丹的材料、炉鼎、丹方、三档品质及服用效果 | 用营火加热炼药锅，按原料、境界和亲和定丹药品质，服下按品质回气或再生。<br>[Alchemy][f153] · [Arts][f319] · [ArtCommission][f178] · [recipe/minerals/elixir_binder.json][f320] | [ArtsGameTests · brewAndConsume · L18][f318] | 无热源、境界不足、扣料、精材丹再生时长及普通凝气丹恢复 8 点均有断言。<br>[G · L781][f45] | D / PASS |
| **ART-02** 灵兽捕捉、驯服、培养、归属及协战 | 对野狼拴绳，限时以青木灵晶缔约，喂食成长并增强攻击。区域指路生物另行生成。<br>[SpiritBeasts][f321] · [Arts][f319] · [ArtCommission][f178] | [ArtsGameTests · wolfContractAndCombat · L54][f318] | 捕获、竞争者不能夺契、驯服、成长后实际伤害通过。此项只覆盖已实现的灵狼契约。<br>[G · L781][f45] | D / PASS |
| **ART-03** 攻击、防御、聚灵、传送四种阵法 | 按阵盘、境界和磁石节点部署；攻击造成伤害，守阵加抗性，聚灵增长修为，双锚间传送。<br>[Formations][f155] · [Arts][f319] · [ArtCommission][f178] · [recipe/minerals/ward_array.json][f322] | [ArtsGameTests · fourFormations · L81][f318] | 伤害、抗性、修炼增益、双锚、落点受阻不扣气及成功传送均执行。<br>[G · L781][f45] | D / PASS |
| **ART-04** 个人洞府、私库、修炼和装饰 | 以磁石府碑圈定私域，玩家档保存私库；装饰叠加修炼增益，拆碑后可迁址。<br>[Abodes][f158] · [Arts][f319] · [ArtCommission][f178] | [ArtsGameTests · privateAbode · L126][f318] | 重叠占领和外人访问被拒、装饰增益生效，迁址后库内仍有 7 件物品。<br>[G · L781][f45] | D / PASS |
| **ART-05** 灵药采集、种植、合成、购买与出售 | 药株可种植和再生，七叶药苗参与丹砂及丹师交易。<br>[MedicinePatch][f157] · [ExpeditionItems][f182] · [Alchemy][f153] · [SectMenu][f299] · [blockstates/frost_lichen.json][f324] | [ArtsGameTests · plantHarvestAndCraft · L156][f318]<br>[SectGameTests · medicinalPlantTrade · L88][f185]<br>[ArtsClientAudit][f323] | 生长与收获、配方和收购数量通过；客户端实际点按钮完成买卖。<br>[G · L781][f45] · [ART · L1][f300] | E / PASS |
| **ART-06** 辅助工艺与境界、功法、法宝、任务联动 | 按亲和计算辅助收益，工艺委托记录实际操作，已装备且未耗尽的法宝提供加成。<br>[Arts][f319] · [ArtCommission][f178] · [Relics][f154] · [Alchemy][f153] · [SpiritBeasts][f321] | [RelicGameTests · equippedArtsBonuses · L83][f186]<br>[ArtsGameTests · brewAndConsume · L18][f318] | 组合加成、耗尽停用及炼丹任务去重有证；每项辅助玩法与全部其他系统的组合未逐项验证。<br>[G · L781][f45] | D / PARTIAL |
| **ART-07** 统一修仙 UI 的七页信息、实际服务器操作与同步 | 同一入口查看境界、灵气、功法、突破、储物、法宝和任务宗门，通过具体菜单或服务器指令改状态。<br>[DaoScreen][f325] · [DaoStyle][f326] · [TechniqueScreen][f327] · [RingScreen][f238] · [RelicScreen][f274] · [textures/gui/dao/mountains.png][f312] · [textures/gui/dao/seals.png][f275] | [DaoClientCheck][f271]<br>[TechniqueClientCheck][f201] | 实际客户端七页检查、任务宗门同步、法宝炼化装备卸下、戒指存回取回与功法按钮已执行。<br>[UI · L1][f276] · [TC · L1][f207] | E / PASS |


## 兼容、多人、持久化与发布验收

来源包括发布聊天原始聊天 `01a24bb5-05e4-7ab0-9852-9844e273bc7c`、[1.0.0-发行说明.md][f19]、[世界生成联测.md][f12]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **OPS-01** 未装 Curios、Jade 时运行，基础法宝和戒库独立 | 可选 API 分支受加载检查保护；基础法宝和戒库用自身数据与菜单。<br>[Relics][f154] · [StorageRings][f229] · [HijabAura][f328] · [neoforge.mods.toml][f329] · [build · gradle][f330] | [RelicGameTests · allSevenSkills · L159][f186]<br>[StorageRingGameTests · transfersAndReplay · L65][f228] | 空环境候选包 59/59；含法宝施放、戒库存取。<br>[G · L781][f45] | D / PASS |
| **OPS-02** Curios 头饰槽可以佩戴，启用与取下效果正确 | 安装 Curios 时接入 head 槽；插入头巾启用光环，取下恢复受影响敌人的 AI。<br>[HijabCurios][f332] · [HijabAura][f328] · [head.json][f333] | [HijabGameTests · curiosHeadSlot · L53][f331] | 仅 Curios 与并装分别 59/59，两次均满足有库条件。无库时同一用例跳过 API 断言。<br>[C · L850][f334] · [CJ · L938][f335] | D / PASS |
| **OPS-03** Jade 单装与两库并装的加载、共存与联机 | 项目无专用 Jade provider，现行兼容范围为共存。<br>[Dreamingofvisitingcoraltrees][f336] · [neoforge.mods.toml][f329] · [build · gradle][f330] | 候选包四配置<br>[RingNetworkAudit][f234] | 仅 Jade 和并装各 59/59；并装另有双客户端实物交接。未发现专用提示面板的独立原始规格，未计成必需成品。<br>[J · L902][f337] · [CJ · L938][f335] · [R · L697][f240] · [RC · L1][f241] | E / PASS |
| **OPS-04** 上一候选联合迁移及再次重启 | 按角色、戒库与物品身份读取境界、功法、师承、装备、签名、六印及维度位置。<br>[CultivationData][f191] · [TechniqueData][f204] · [RelicState][f273] · [SectRecords][f187] · [Ledger][f305] · [RingVaults][f232] | [MigrationAudit][f193] | VoyageC 升级、再次重启通过，戒内保持 23 枚绿宝石。<br>[L · L525][f194] · [LR · L522][f195] | D / PASS |
| **OPS-05** 更早历史服联合迁移、旧地块缺地标时可续剧情 | 旧任务、戒库有兼容读取；生成时建筑依赖相应地块。<br>[Ledger][f305] · [VoyageSites][f338] · [RingVaults][f232] · [StoryTravel][f308] | [MigrationAudit][f193]<br>[VoyageAudit][f22] | 存在单戒旧样本取回 82 枚；更早整服全部系统、未知阶段、旧地块补救缺联合运行记录。<br>[L · L525][f194] · [SR · L530][f249] · [OLDVAULT · L1][f339] | D / PARTIAL |
| **OPS-06** 生成、传送后安全关服 | 跨维传送、移除玩家及加载票后进入保存卸载流程。<br>[StoryTravel][f308] · [DreamChunkGenerator][f81] · [SiteCaches][f25] | [NaturalAnchorAudit][f21]<br>[FlightServerAudit][f216] | 基线曾卡在区块卸载，后续模拟玩家与真实双端同刻停服样本均保存；原触发条件仍未定位。<br>[OLD · L381][f340] · [STOP · L566][f341] · [F · L639][f218] | E / PARTIAL |
| **OPS-07** 单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局 | 角色进度连接五章、羽化与六印，多套专项覆盖不同片段。<br>[StoryActions][f26] · [Cultivation][f156] · [BreakthroughRitual][f181] · [Expeditions][f161] · [SanctuaryBattle][f162] | [VoyageAudit][f22]<br>[ExpeditionAudit][f160]<br>[FightServerAudit][f225] | 剧情脚本直接定位，祭材专项加速修炼，普通难度客户端胜局预置境界及装备。缺单一新角色无辅助的完整通关记录。<br>[S · L592][f30] · [M · L526][f199] · [BOSS · L643][f227] | D / PARTIAL · [阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#ops-07)<br>冻结时 C / UNVERIFIED |
| **OPS-08** 归墟最终试炼有独特战斗机制及实际可完成样本 | 检查前五印与最低境界，生成守关者，半血后切换阵势，实际参战者获得印记。<br>[SanctuaryBattle][f162] · [Expeditions][f161] · [structure/expeditions/abyss.nbt][f176] | [ExpeditionAudit][f160]<br>[FightClientAudit][f342]<br>[FightServerAudit][f225] | 普通难度客户端专项一次获胜，160 刻，余 30.51/38 生命并获终印。模拟角色另有一次零挥击战败。<br>[X · L588][f166] · [BOSS · L643][f227] · [LOSS · L578][f226] | E / PASS |
| **OPS-09** 双客户端同时探索、独立状态与短时区块负载 | 专服结算区块加载和玩家状态，客户端收取位置校正、骑乘及界面数据。<br>[DreamChunkGenerator][f81] · [RingMenu][f236] · [SwordFlight][f212] | [RingNetworkAudit][f234]<br>[RingClientAudit][f235]<br>[FlightClientAudit][f215] | 两端本机连专服，2400 刻、48 次定位；记录到最大单刻 820.05 ms。此次采用定点传送。<br>[R · L697][f240] · [RC · L1][f241] · [FO · L1][f219] | E / PASS |
| **OPS-10** 多小时真实多人探索、内存趋势、高延迟及事务中途掉线 | 四路区块票和本机双客户端构成不同负载。<br>[DreamChunkGenerator][f81] · [RingVaults][f232] · [SwordFlight][f212] | [SoakProbe][f343]<br>[RingNetworkAudit][f234]<br>[FlightServerAudit][f216] | 四路模拟 144000 逻辑刻，尾部排空后 524/524；双端仅 2400 刻。无多小时真实多人、丢包重连整链证据。<br>[LONG · L762][f344] · [R · L697][f240] · [F · L639][f218] | D / PARTIAL · [阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#ops-10)<br>冻结时 C / UNVERIFIED |


## 补充设计条款与现场证据边界

来源包括[游戏设计文档.md][f6]、[异世界地理图册.md][f8]、[六区资源成长与探索实施方案.md][f13]、[视觉设计与制作交接.md][f10]、[1.0.0-发行说明.md][f19]。

| 编号与原始要求 | 实现文件与核心逻辑 | 对应用例 | 执行结果与证据 | 层级 / 状态 |
|---|---|---|---|---|
| **SPEC-01** 生成参数、成长数值支持配置及数据包调整 | 矿用 JSON 设高度、形状、频率，修炼与戒容量用服务端配置；飞行速度数组及部分收益、稀有掉率写在 Java 内。<br>[DreamDeposit][f86] · [CultivationConfig][f192] · [StorageRings][f229] · [SwordFlight][f212] · [worldgen/placed_feature/minerals/cloud/cloudstone_vein.json][f93] | [WorldAudit][f61]<br>[CultivationGameTests · progression · L20][f189] | 默认参数通过。原要求的所有数值可配置、修改数据包后旧世界与新产出行为未完整达到。<br>[W · L113][f68] · [G · L781][f45] | D / PARTIAL |
| **SPEC-02** 稀有储物戒可由战利品或敌人掉落 | 击败末影人或镇坛剑使按概率落戒，区域箱表及归墟首通另有获得路径。<br>[StorageRings][f229] · [Expeditions][f161] · [loot_table/chests/expeditions/abyss.json][f177] · [models/item/holding_ring.json][f239] | [ExpeditionAudit][f160] | 首通戒实际取得且重启留存；概率掉戒没有直接采样统计。<br>[X · L588][f166] · [XR · L522][f167] | D / PARTIAL |
| **SPEC-03** 剧情六站 R1–R6、潮相影响通路与场景反馈 | 人间四锚、栖潮渡、四宗云壑、幽墟沉城、九霄问台、归墟潮眼以站点和个人步骤串联。<br>[Place][f345] · [StoryTravel][f308] · [VoyageSites][f338] · [SceneTrial][f306] · [dimension/citong_dream.json][f53] | [VoyageAudit][f22]<br>[FerryClientCheck][f310] | 可抵达并交互；地理十五群系另计。高低水位改变所有通路、退潮重访和每个物理布景的现场差异未全部核实。<br>[S · L592][f30] · [SC · L1][f313] | E / PARTIAL |
| **SPEC-04** 逐件视觉参考、模型和手持效果先经交接再制作 | 地形、洞景、戒指、飞剑、功法及宗门留有参考图。制作使用贴图、模型、粒子或复用底模。<br>[FerryRenderer][f314] · [RelicAssets][f280] · [TechniqueVisuals][f208] · [SwordRenderer][f213] · [realm_combat.png][f347] · [dream_mineral_reference_v1.png][f348] · [storage_rings.png][f349] · [textures/gui/dao/seals.png][f275] | [ExpeditionView][f346]<br>[RelicClientCheck][f279] | 客户端见六域与七基础器；所有重要物件逐件定稿、制作先后、飞剑与斧门的动态视觉标准缺完整验收链。<br>[XC · L1][f317] · [RELUI · L1][f284] | E / PARTIAL |
| **SPEC-05** 单人旧档已探古迹、已办委托或遗珍未领仍能进入主线 | 个人证物进度与古迹访问、遗珍领取分别读取。<br>[SiteCaches][f25] · [Journal][f247] · [Ledger][f305] · [StoryJournal][f46] | [VoyageAudit][f22]<br>[NaturalAnchorAudit][f21] | 脚本预置已探索、已领奖角色并通关；天然旧玩家档各组合、古迹外围引导和讲述者原址被阻待验。<br>[S · L592][f30] · [NR · L547][f48] | D / PARTIAL |
| **SPEC-06** 六区怪物难度、生态与退路按群系区分 | 依据区域生成相应生物和守关者，地下遭遇使用荧光鱿鱼、美西螈、流浪者等原版实体。<br>[RegionalEcology][f88] · [SanctuaryBattle][f162] · [UndergroundFixtures][f83] · [worldgen/biome/chaos_rift.json][f80] | [ExpeditionAudit][f160]<br>[FightServerAudit][f225] | 六区守关与终局一种配装有记录，地理图册 B01–B15 的专属行为、常规遭遇密度和安全退路缺逐项对照实测。<br>[X · L588][f166] · [BOSS · L643][f227] | D / PARTIAL |


## 六区设计稿与现行奖励的逐区对照

以下是 EXP-07 至 EXP-10 的验收细目，已计入对应需求。各区当前首通的测试见 EXP-01 至 EXP-06。表中“待证”涵盖指定物料、指定操作或指定奖励尚无完整运行证据的部分。

| 区域 | 设计中的确定性探索路线与成长用途 | 现版差异或待证环节 |
|---|---|---|
| 云海 | 废轨找船工、三根样缆、取得寻脉灯与基础戒图谱，线索引向 M02–M03 | 有药圃、首通秘籍、铜和灵石原石制戒。松脂寻脉灯、云纹地区制戒和对应探索成就待证。 |
| 幽竹 | 活水药圃循孢粉寻灵螈，回报为饲料、木丹方与结契，药签引向 S02 | 有七叶药苗、药师交易、青木炼丹和契狼。指定灵螈培养与寻药、孢粉疏水任务待证。 |
| 寒霄 | 测水匠、三处冰层回声、依次泄水，取得护体传承与炼体丹方，连接 M06/S03 | 有冰洞、寒髓矿室和玄冰护体诀。天窗晶簇器胎、泄水谜题和指定丹方整链待证。 |
| 幽墟 | 旧港拼货签、侧龛找留影、个人首通授空冥石与阵图，引向 M07–M08 | 有原簿剧情、旧港药藏及返照录。幽墟空冥矿床核对失败，空间阵图与解谜保底发矿待证。 |
| 九霄 | 测星使、三铜台倒影或刻痕解谜，授星铁飞剑改锻图与校星传承，引向 M10–M12 | 回阳晷配方用天星砂和星辰铁。首通有九霄浑天仪；飞剑改锻、白天替代解法及星露校星墨待证。 |
| 归墟 | 前班守潮者、三轮报标与守阵，授晶核、终阵图及羽化见证，回扣 M13–M14 | 有终局试炼、六印戒和仙冠器胎；故事报标有独立测试。混沌隙髓、守阵见证、轮值换核及以此突破羽化待证。 |


## 运行证据索引

链接指向原文件，L 为行号。表中用例链接指向实际测试源码。GameTest 的核心证据是已核对的包、对应注册用例、批次与整组通过行；同组最终成功不表示每项负载或视觉要求都执行过。专服聚合日志也需与脚本中的断言一起阅读。

| 代号 | 原文件与行号 | 原始标记或读数 | 覆盖边界 |
|---|---|---|---|
| G | [build/final-acceptance/base.log · L781][f45] | `All 59 required tests passed :)` | 候选 JAR，无可选库；GameTest 全组结论。用例列列出具体源码方法。 |
| C | [build/final-acceptance/curios.log · L850][f334] | `All 59 required tests passed :)` | 仅 Curios，含有库时的头饰断言。 |
| J | [build/final-acceptance/jade.log · L902][f337] | `All 59 required tests passed :)` | 仅 Jade，加载与运行共存。 |
| CJ | [build/final-acceptance/both.log · L938][f335] | `All 59 required tests passed :)` | Curios 与 Jade 并装。 |
| W | [build/final-acceptance/terrain.log · L113][f68] | `REPLAY_MATCH seed=9001 ore_blocks=25652` | 61027、9001 的首次生成、重启、行进和独立重放；区块、箱子、矿格与刻耗时均有原始数值。 |
| N | [build/guide-retest/four-b.log · L555][f29] | `GUIDE_DEATH_QA PASS all four replacements and M01 submissions` | 自然古迹死亡、补员、再次交互与入梦。四处各有 restored 和 entered from。 |
| NR | [build/guide-retest/final-death-restart/rejoin.log · L547][f48] | `GUIDE_DEATH_QA PASS all four replacements and M01 submissions` | 同一角色重登后的四锚脚本。 |
| SE | [build/engineering-audit-224513/sects/sects.log · L581][f290] | `SECT_QA verified YOUXU five residents, five signs, brewing stand and safe floors` | 早期开发专服；五处居民、标牌、地板及太虚补员。同次启动的延迟复查。 |
| S | [build/final-acceptance/story-world/story.log · L592][f30] | `VOYAGE_QA PASS four masters, three endings, two-player opt-in, old journal, re-login, continued travel` | 主线专服脚本，含前置与负向断言；按脚本定位、已知解法推进。 |
| SR | [build/final-acceptance/story-world/story-restart.log · L530][f249] | `VOYAGE_QA PASS restart` | 同档重启核对角色署名、戒指和个人隐藏任务。 |
| SC | [build/engineering-audit-224513/client/game/result.txt · L1][f313] | `PASS five chapter screens completed through client buttons and server checkpoints` | 早期开发客户端自动点击五章各一个场景，服务端确认检查点。 |
| X | [build/final-acceptance/story-world/expeditions.log · L588][f166] | `EXPEDITION_QA PASS all six` | 同一角色按六区依次校验药圃、祭坛、藏箱、首通与奖励。 |
| XR | [build/final-acceptance/story-world/expeditions-restart.log · L522][f167] | `EXPEDITION_QA PASS restart` | 重启复读六印及稀有戒。 |
| M | [build/final-acceptance/mined-final/test.log · L526][f199] | `RITUAL_SUPPLY_QA PASS 63 mined, 18 rituals, zero remaining` | 实际挖取祭材，压缩修炼时间，随后脚本完成六域。 |
| F | [build/final-acceptance/network/server/flight.log · L639][f218] | `FLIGHT_NETWORK_QA PASS landing at BlockPos{x=18001, y=280, z=13037}` | 回环专服跨区块降落。 |
| FO | [build/final-acceptance/network/LanB/game/flight-result.txt · L1][f219] | `PASS synchronized mounted rider across chunks at BlockPos{x=18001, y=280, z=13032}` | 第二个客户端记录跨块骑乘。 |
| FP | [build/realm-client-qa/observer/result.txt · L1][f217] | `PASS rider stood, sat by entity interaction, stood by item use, landed; observer received seated pose in flight` | 早期专项客户端记录站立、坐下、站起与观察者收包。 |
| R | [build/final-acceptance/network/server/launch.log · L697][f240] | `RING_NETWORK_QA transferred 37 emeralds, one ring, two clients` | 双客户端同一枚戒指交接。 |
| RC | [build/final-acceptance/network/LanA/game/result.txt · L1][f241] | `PASS ring click, server reconciliation and two-player travel` | 客户端真实菜单与服务端校正。 |
| L | [build/final-acceptance/legacy-world/upgrade.log · L525][f194] | `MIGRATION_QA PASS upgrade VoyageC dream position, rank, school, manuals, relic, signed ending, six seals and 23 emeralds` | 上一候选世界升级。 |
| LR | [build/final-acceptance/legacy-world/restart.log · L522][f195] | `MIGRATION_QA PASS upgrade VoyageC dream position, rank, school, manuals, relic, signed ending, six seals and 23 emeralds` | 升级后再次重启。 |
| CR | [build/final-acceptance/crash-world/recovery.log · L521][f245] | `MIGRATION_QA PASS upgrade VoyageC dream position, rank, school, manuals, relic, signed ending, six seals and 23 emeralds` | 保存前强退后重开，上一保存点可读。 |
| BOSS | [build/final-acceptance/network/server/combat.log · L643][f227] | `CLIENT_FIGHT_QA result=win guardian_hp=0.0 player_hp=30.513338 min_hp=30.513338 ticks=160 final_seal=true` | 普通难度，预置羽化与配装，真实客户端脚本作战一次胜利。 |
| LOSS | [build/final-acceptance/combat-world/combat.log · L578][f226] | `FINAL_FIGHT_QA result=loss guardian_hp=180.0 player_hp=0.0 min_hp=0.0 ticks=95 swings=0` | 模拟角色零次挥击、95 刻战败。属于另一用例。 |
| LONG | [build/final-acceptance/soak-project/drain.log · L762][f344] | `SOAK_QA PASS final loaded=524/524 drain_ticks=4` | 无客户端，四路线 144000 逻辑刻，等待尾部请求完成。 |
| UI | [build/dao-qa/run/result.txt · L1][f276] | `PASS seven UI sections, synced journal and school, relic bind/equip/unequip, backpack ring deposit/reopen/withdraw` | 早期客户端，七个界面、法宝炼化装备卸下与戒库存取。 |
| TC | [build/technique-qa/client-final/result.txt · L1][f207] | `PASS synced registry, learned attachment, codex equip button and equipped attachment` | 早期客户端图鉴按钮与学习装备附件同步。 |
| ART | [build/support-client/run/result.txt · L1][f300] | `PASS relic equip and refining tooltips; alchemist purchase and sale via client buttons` | 早期客户端查看法宝提示、炼丹师买卖。 |
| SX | [build/sect-qa/client/result.txt · L1][f303] | `PASS five schools, master model, audience screen` | 早期客户端五宗、宗主模型与会见界面。 |
| XC | [build/expedition-qa/client/result.txt · L1][f317] | `PASS six rendered sanctuaries` | 早期客户端六域据点渲染。 |
| STOP | [build/guide-retest/final-immediate/stop.log · L566][f341] | `ThreadedAnvilChunkStorage: All dimensions are saved` | 四锚同刻停服复测。 |
| OLD | [build/engineering-audit-224513/natural-shutdown-threads.txt · L381][f340] | `at net.minecraft.server.level.ChunkMap.lambda$scheduleUnload$12(minecraft@1.21.1/ChunkMap.java:535)` | 早期自然四锚立即停服卡住的线程栈。 |
| OLDVAULT | [build/release-validation/legacy-ring/game/withdrawn.txt · L1][f339] | `ring emeralds=0 inventory emeralds=82` | 早期戒指样本取回后的客户端记录。 |
| RELUI | [build/relic-client-check/run/result.txt · L1][f284] | `PASS seven client definitions and models, synced binding, codex equip button and equipped slot` | 早期客户端七件基础器定义、模型与装备按钮。 |


## 失败与复测记录

| 项目 | 留存记录与本轮判定 |
|---|---|
| 幽墟空冥石 | 本轮对 MIN-13 做只读配置核对。逐一展开三个幽墟群系的 `features`，查各自挂接的区域矿床及其 configured feature 输出。预期至少一个空冥来源，实际三个群系均为零。W 中两份种子生成样本与配置一致。FAIL 归于后续资源设计条款。 |
| 天然祭材专项 | 两份先行运行分别报 `natural supply harvest 0/0`、`63/0`，后续记录实际采得 63 枚并完成 18 次仪式。CULT-03 引用最后通过的专项。[首轮][f352] · [第二轮][f353] · [复测][f199] |
| 区块负载收尾 | 早期运行在最终目标加载前报 `45/49`；后续探针单独等待剩余请求，记录 `524/524`、排空 4 刻。两次均为模拟负载。[先行日志][f354] · [排空复测][f344] |
| 立即停服 | 早期卡住留下卸载线程栈，之后同刻停服分别在移除模拟玩家、保留真实客户端时保存成功。原故障复现条件待定，OPS-06 保留 PARTIAL。[线程栈][f340] · [模拟复查][f341] · [双端复查][f218] |
| 最终试炼 | 模拟玩家零挥击时战败，预置羽化与钻石配装的客户端脚本获胜并取得终印。两项各有独立记录，不能据此给正常生存玩家估计胜率。[模拟战斗][f226] · [客户端战斗][f227] |
| 异常恢复 | 测试用进程主动在保存前强退，重启恢复到戒库 23 枚的旧保存点。写盘中途、不同时间点背包与戒库组合、生产服异常断电均留待验证。[中断位置][f355] · [恢复断言][f245] |

[f1]: <build/final-acceptance/package-sha256.txt>
[f2]: <gradle.properties>
[f3]: <HERITAGE.md>
[f4]: <CLOUD_COMPASS.md>
[f5]: <GUANDI.md>
[f6]: <docs/梦墟问道/游戏设计文档.md>
[f7]: <docs/梦墟问道/五章任务与结局.md>
[f8]: <docs/梦墟问道/异世界地理图册.md>
[f9]: <docs/梦墟问道/矿物与地下资源.md>
[f10]: <docs/梦墟问道/视觉设计与制作交接.md>
[f11]: <docs/梦墟问道/任务系统游玩说明.md>
[f12]: <docs/梦墟问道/世界生成联测.md>
[f13]: <docs/梦墟问道/六区资源成长与探索实施方案.md>
[f14]: <docs/梦墟问道/六域行录.md>
[f15]: <docs/techniques.md>
[f16]: <docs/realm-combat.md>
[f17]: <docs/relics.md>
[f18]: <docs/五大宗门.md>
[f19]: <docs/1.0.0-发行说明.md>
[f20]: <AUDIT_REPORT.md>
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
[f183]: <src/main/java/com/example/examplemod/mineral/MineralTalisman.java>
[f184]: <src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ascension_seal.json>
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
[f344]: <build/final-acceptance/soak-project/drain.log>
[f345]: <src/main/java/com/example/examplemod/quest/Place.java>
[f346]: <build/expedition-qa/client-src/ExpeditionView.java>
[f347]: <art/generated/realm_combat.png>
[f348]: <art/generated/dream_mineral_reference_v1.png>
[f349]: <art/generated/storage_rings.png>
[f350]: <build/heritage-qa/run/results.txt>
[f351]: <build/heritage-qa/java/com/example/examplemod/heritage/HeritageQA.java>
[f352]: <build/final-acceptance/mined-progression/test.log>
[f353]: <build/final-acceptance/mined-dream/test.log>
[f354]: <build/final-acceptance/soak-project/extended.log>
[f355]: <build/final-acceptance/crash-world/crash.log>
