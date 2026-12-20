# 阶段 3 · 矿物纯度与保级加工

2026-12-12，Minecraft 1.21.1，NeoForge 21.1.267，Java 21。覆盖 MIN-14 和 MIN-15。六种核心矿及六种辅助矿均接入四档纯度。构建成功，原有 59 项和新增 8 项 GameTest 全部通过。成品 SHA-256 为 `769506c023f7522d08c940f1da52ddfea01f3c31982f6e838aac68bf81aa70d5`。[成品 JAR](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) · [最终测试日志](build/ore-quality/acceptance.log)

## 玩家操作与成本

| 操作 | 投入与结果 |
|---|---|
| 辨矿 | 普通、精纯、上品、极品分别显示散纹、连纹、双纹、星纹。矿石方块、手中矿石、矿料、精材均有形状差异，物品提示另显示纹样。 |
| 鉴定 | 潜行右击制图台，主手持矿，副手一张纸，鉴定一份。再次鉴定已知材料会显示档名。 |
| 保级加工 | 矿料放入熔炉或高炉，精材继承纯度和鉴定状态。出料槽已有另一档或另一鉴定状态时，先取走已有产物。 |
| 精炼 | 潜行右击锻造台。主手三份已鉴定、同矿同档的精材，副手一份下界石英，产出一份已鉴定的高一档精材。普通升精纯，精纯升上品。从普通精材起步，升一份上品共需九份精材、四份石英；九份都待鉴定时另需九张纸。 |
| 极品 | 天然矿格或区域箱矿样可产出。精炼上限为上品。精准采集后放回会恢复原矿格档次，时运沿用原数量规则。 |

纸与下界石英的投入经本阶段确认。工位复用制图台和锻造台，潜行及主手矿物共同触发。其余权重和倍率取自原设计。[设计第 4 节](docs/梦墟问道/六区资源成长与探索实施方案.md#L49) · [工位交互](src/main/java/com/example/examplemod/mineral/MineralWorkstations.java)

## 来源与加工

| 来源 | 普通 | 精纯 | 上品 | 极品 |
|---|---:|---:|---:|---:|
| 常规矿脉、露头 | 84% | 14% | 1.9% | 0.1% |
| 地下矿室 | 65% | 28% | 6.5% | 0.5% |
| 区域箱内已有矿样条目 | 55% | 34% | 10% | 1% |

十二矿沿用原物品和方块 ID。矿床按种子、配置特征及方块位置定档，不消耗矿床布局随机数。箱内一次矿样掉落按栈抽档。大型灵脉富矿权重按设计预留，后续天然灵脉阶段启用。旧矿格与缺省物品读为普通、未鉴定。矿格使用方块状态，物品用持久化且同步的数据组件；普通未鉴定物品省略缺省组件，可与旧库存合并。[矿床生成](src/main/java/com/example/examplemod/mineral/DreamDeposit.java) · [掉落、放置与酿造](src/main/java/com/example/examplemod/mineral/DreamMinerals.java) · [来源权重](src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/ore_source) · [区域箱函数](src/main/java/com/example/examplemod/mineral/OreSample.java)

对阶段 2 成品逐份比较 65 个既有配方。全部保留原编号、原料、产物及原有数值。32 个配方更换序列化器，包括 24 个烧炼配方、两条丹砂路线、五条含区域矿物的法宝配方及镇潮阵盘。普通档维持原收益。[比较明细](build/ore-quality/recipe-compatibility.json) · [配方实现](src/main/java/com/example/examplemod/mineral/QualityRecipes.java) · [矿物与耗材标签](src/main/resources/data/dreamingofvisitingcoraltrees/tags/item)

## 实际效果

四档倍率依次为 1.00、1.08、1.16、1.25。参与配方的多种区域矿物取最低档，纸、普通金属等辅料不参与取档。成品保存有效档与适用的效果百分比，已有法宝绑定记录缺省普通。服务器对正值按最近整数舍入。[组件与舍入](src/main/java/com/example/examplemod/mineral/OreQuality.java) · [数据包倍率](src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/ore_effect)

| 运行路径 | 验收实测 |
|---|---|
| 青木、寒髓、赤炎 → 三相丹砂 → 蜜瓶酿还春丹 → 服用 | 将一个主材依次改为四档，另外两个固定极品，再生持续 160、173、186、200 刻。 |
| 营火上炼丹炉 → 青木还春丹 → 服用 | 同为良品丹药，普通青木精材提供 320 刻，极品青木精材提供 400 刻。原凝气丹即时恢复沿用原值。 |
| 工作台制作照心莲灯 → 绑定收藏 → 强化 | 极品青木令初始耐久上限从 36 提至 45。随后消耗一份极品赤炎精材，未联动强化由 8 增至 10 点培养进度，得到二级、余 6 点。 |
| 工作台制作镇潮阵盘 → 启动守阵 | 上品主材使一次阵法持续 2784 刻，普通基准为 2400 刻。 |

[炼丹](src/main/java/com/example/examplemod/arts/Alchemy.java) · [法宝使用与强化](src/main/java/com/example/examplemod/relic/Relics.java) · [收藏持久化](src/main/java/com/example/examplemod/relic/RelicState.java) · [阵法](src/main/java/com/example/examplemod/arts/Formations.java)

## 实际世界与存档

两个固定种子使用最终 JAR，各新建一份世界。每种子按相同六区域坐标请求 318 个样区区块，等待邻区装饰完成。专服记录所有矿格坐标，停服后逐坐标解码对应 Anvil 区块的方块状态。下表仅计本模组十二矿。

| 种子 | 样区区块 | 矿格 | 普通 | 精纯 | 上品 | 极品 |
|---|---:|---:|---:|---:|---:|---:|
| 61027 | 318 | 10,977 | 9,201 | 1,514 | 245 | 17 |
| 9001 | 318 | 10,641 | 8,902 | 1,536 | 185 | 18 |
| 合计 | 636 | 21,618 | 18,103 | 3,050 | 430 | 35 |

两种子合计观察到全部十二矿。归墟晶核只在 9001 样区找到两格，分别为普通、精纯。上表混合了矿室和常规矿床，不能用于估计某一种矿的单独极品率。另用最终 JAR 重启两份同种子阶段 3 测试存档，再次读出全量矿格；坐标、矿种与纯度清单和新建世界逐字节相同。阶段 2 的 61027 存档副本另取 16 个旧区块，354 格云纹矿逐格与历史坐标吻合，全部读为普通。[61027 逐格结果](build/ore-quality/release-61027-grades.csv) · [9001 逐格结果](build/ore-quality/release-9001-grades.csv) · [61027 重载](build/ore-quality/reload-summary.json) · [9001 重载](build/ore-quality/second-reload-summary.json) · [旧档抽查](build/ore-quality/legacy-summary.json)

## 专项验收与边界

- 十二矿四档全部经过时运、精准采集、实际放置及两类烧炼配方。该矩阵用设档矿格覆盖 48 种组合。另以实际区域箱战利品表取到四档，并将矿样存箱、序列化、恢复、取出。
- 对四档空冥石分别驱动真实熔炉和高炉方块实体，测试异档出料堵塞、清空后连续烧两份，以及漏斗取出后组件一致。玩家通过服务端右击工位完成九换一，尝试用三份上品继续升档后，材料和石英数量均保持原值。
- 物品测试核验异档分堆、鉴定状态分堆、旧栈兼容，以及玩家四档库存退出落盘、同一角色重登后逐格保留。箱子测试使用方块实体序列化还原；世界重启测试另见上节。
- 独立客户端对十二种矿的矿料、精材和方块物品解析四档模型，共 144 个物品选择；地面矿石另测 48 个方块选择。每组四个实际模型均不同，均成功加载。此项检验模型与资源可用性，未做玩家视觉辨识度测评。

[矿物专项用例](src/main/java/com/example/examplemod/mineral/OreQualityGameTests.java) · [法宝用例](src/main/java/com/example/examplemod/relic/RelicGameTests.java) · [炼丹及阵法用例](src/main/java/com/example/examplemod/arts/ArtsGameTests.java) · [客户端验收结果](build/ore-quality/client/quality-models.txt) · [专服复测启动脚本](build/ore-quality/world-test.py) · [区块读取脚本](build/ore-quality/scan.py)
