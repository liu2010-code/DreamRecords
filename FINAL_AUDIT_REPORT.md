# 阶段 10 · 异世界系统最终审计

**V1.0 正式发布判定为 FAIL，建议继续保留发行候选。** 本次在当前源码的隔离副本复现了区块请求顺序改变区域矿种的反例。单一生存角色只推进到筑基中期和 M07，仍缺羽化终局、多小时真实多人和更早整服迁移证据。[现行发行说明](docs/1.0.0-发行说明.md)也将后三项列为待验。

2026-12-13 · Dreaming of visiting coral trees 1.0.0 · Windows / Java 21 / Minecraft 1.21.1 / NeoForge 21.1.267

[133 项完整矩阵](FINAL_REQUIREMENT_TRACEABILITY.md) · [31 项遗留及工程问题](REMAINING_ISSUES.md) · [本轮比较数据及哈希](qa-results/stage10/comparison.json)

## 验收范围和结果

| 比较范围 | PASS | PARTIAL | FAIL | UNVERIFIED | 合计 |
|---|---:|---:|---:|---:|---:|
| 第二轮冻结 | 99 | 22 | 1 | 11 | 133 |
| 阶段 10 | 102 | 30 | 1 | 0 | 133 |

原有 99 项中 98 项保留 PASS，GEO-09 改为 FAIL。原失败项 MIN-13 已通过。原 11 项 UNVERIFIED 中 3 项通过、8 项部分通过。原 22 项 PARTIAL 均有未闭合的子项，保留原判定。**需求行的 UNVERIFIED 为 0，后期生存和终局实玩仍为 UNVERIFIED。** 一行中已有实测的部分可以支持 PARTIAL，不能替代整项完成。

| 证据层次 | 状态 | 结论适用范围 |
|---|---|---|
| 代码实现完整性 | PARTIAL | 六项原缺失功能均找到实际运行路径。植物和宗门设施的灵脉结算、富矿权重等仍有缺口。 |
| 正式 Gradle 构建 | PASS | 阶段 10 隔离重建成品与工作区候选逐字节哈希一致。 |
| 已归档成品 GameTest | PASS | 当前哈希四配置各 70 项必测通过。新增的顺序对照独立判定为 FAIL。 |
| 实际图形客户端启动和入梦 | PASS | 当前哈希四组客户端均有载入、入梦、醒来、查询与保存记录，阶段 10 复核原记录。 |
| 关键玩法客户端覆盖 | PARTIAL | 实采、御剑、戒库、突破与部分剧情有证据。未实玩特殊任务全链和自筹终局。 |
| 单人及多人数据可靠性 | PARTIAL | 已测重启、独立归属及竞争可对账。更早整服、长时弱网、部分异常停服场景仍缺证据。 |
| 同角色完整默认生存通关 | UNVERIFIED | 只有分段记录。OPS-07 依已有分段判 PARTIAL。 |

本次执行了重建、三次专服扫描、坐标对比和历史证据校验。没有重开图形客户端、跑新生存周目或重跑全部历史套件。历史 PASS 只适用于原用例和记录版本，不能外推为当前包逐项重测。未修改源码、资源、Gradle 配置、原报告或原测试存档。

## 本轮实测发现 · GEO-09

[第二轮原测](REQUIREMENT_TRACEABILITY.md#L78)每种子核对 71,578 对相邻柱，最大高差 3 格，同序独立重放分别匹配 25,582 和 25,652 个矿格。[整改路线](REMEDIATION_ROADMAP.md#L149)指出尚缺有意改变请求顺序的试验。本次按该项原名中的“生成顺序”，采用同种子、同窗口、仅改变请求顺序后区域矿逐格一致的判据。

阶段 4 原[正序](build/spirit-veins/check/9001/ores.csv)和[逆序](build/spirit-veins/check/9001-reverse/ores.csv)清单已含下列两处差异。该报告的 52,749 格一致结论针对灵脉开关。阶段 10 用现有[扫描入口](tools/spirit-vein-qa/run.py)和[专服探针](tools/spirit-vein-qa/java/VeinSurvey.java#L31)，取种子 9001，各建一个正序、逆序、再次正序的新世界。每次按[相同窗口](qa-results/stage10/forward/areas.txt)读取六区各 16×16、主世界 8×8，共 1,600 个区块。逆序只反转各窗口内的区块请求。使用 CSV 引号规则解析完整方块状态，以窗口、X、Y、Z 为唯一键。三组均完成扫描、全维度保存和退出。

| 位置 | 正序及重复正序 | 逆序 |
|---|---|---|
| 寒霄 `(-776,177,-1138)` | `frost_marrow_ore` 普通 | `thunderstone_ore` 普通 |
| 幽墟 `(1424,-31,127)` | `ruin_iron_ore` 精纯 | `yin_stone_ore` 普通 |

| 样本 | 正序与再次正序 | 正序与逆序 |
|---|---|---|
| 52,749 格梦境区域矿 | 坐标、矿种、纯度相同 | 坐标集合相同，两格换矿，其中一格变档 |
| 24 核及 341 格脉纹 | 365 条排序后相同 | 365 条排序后相同 |
| 433,141 格梦境原版矿 | 4 格状态不同 | 105 格状态不同 |
| 主世界原版矿 | 22,226 对 22,236，分别独有 63、73 格 | 22,226 对 22,251，分别独有 448、473 格，共有坐标中 72 格状态不同 |

原始记录见[正序日志](qa-results/stage10/forward/survey.log)、[逆序日志](qa-results/stage10/reverse/survey.log)、[重复日志](qa-results/stage10/repeat/survey.log)和相应的[正序矿表](qa-results/stage10/forward/ores.csv)、[逆序矿表](qa-results/stage10/reverse/ores.csv)、[重复矿表](qa-results/stage10/repeat/ores.csv)。[比较文件](qa-results/stage10/comparison.json)保留计数、原状态和校验值。

**GEO-09 为 FAIL。** 总数不变仍会改变玩家在同一格取得的材料。反例早于当前包，本次没有证据认定为最近一次修复引入。跨区块矿床写入竞争有待跟踪，尚无证据归因于灵脉。主世界同序也有波动，三次都开着梦境，无法据此判定梦境改变了主世界。GEO-10 继续为 PARTIAL。本次未重新测量全图接缝。

## 旧失败项和六项原缺失功能

**MIN-13 空冥石的产区按资源方案调整为幽墟主产、云海稀有副产，FAIL → PASS。** [阶段 2 四种子对照](VOIDSTONE_FIX_REPORT.md)中，幽墟 872 个适宜区块出 101 室、303 格。每百适宜区块幽墟 34.75 格，云海 12.57 格，比值 2.76，超过首测目标 2。旧 512 块无补刷，新 190 块出 11 室。[核验原件](build/voidstone-phase2/final/verification.json)可复查。当前包的三个幽墟群系和四个空冥矿室配置与该次候选一致。本轮 9001 的幽墟、云海窗口分别检出 81、39 格，窗口没有按适宜区块归一化，不能代替历史四种子统计。跨区长期平衡另见 EXP-11。

首轮工程审计另外记过三个 FAIL。A-001 四档纯度和 A-002 灵脉均已从无实现推进到 PARTIAL。A-014 卸载挂起的后续样本能正常关服，历史根因仍未定位，保留 PARTIAL。首轮 A-001 至 A-015 全部另列于[工程问题复核](REMAINING_ISSUES.md#工程问题复核)。

| 原编号与原名 | 状态 | 实现与实测判断 |
|---|---|---|
| **MIN-14** 普通、精纯、上品、极品四档，掉落、分堆、已鉴定状态与独立纹理 | PARTIAL | 设档 48 组合与客户端 144+48 模型选择有实测。天然档位跨阶段仅 46/48，缺极品归墟晶核、极品紫雷石。未采到不能推断概率为零。[样本](qa-results/stage10/comparison.json) |
| **MIN-15** 保级加工、配方及纯度效果传递 | PARTIAL | 四档熔炼、高炉、漏斗、精炼、最低主材档及成品效果有断言。三种来源各覆盖 1,000 个取值。未见富矿权重接入与匹配灵脉的实测。[加工结果](ORE_QUALITY_REPORT.md) |
| **MIN-16** 四级七属性天然灵脉、范围、浓度、储量、发现与开采 | PARTIAL | 三种子 72 核 839 脉纹，四级七属、三维边界和采集有证。实际客户端在预定位核心采集，关粒子自主寻脉未证。[生成](SPIRIT_VEIN_GENERATION_REPORT.md) · [实采](BUILD_AND_RUNTIME_REPORT.md) |
| **MIN-17** 灵脉影响打坐、植物、洞府、聚灵阵与宗门设施 | PARTIAL | 脉内外打坐、洞府及阵法有收益对照，未查到植物生长和宗门设施读取场域的结算路径。[场域实测](SPIRIT_VEIN_GAMEPLAY_REPORT.md) |
| **MIN-18** 灵脉多人扣量、耗竭和重载幂等 | PASS | 两 UUID 同刻争最后 12 点仅一人取得，争最后 1 点仅一阵强化。区块卸载及重启读回正确。仅限正常保存和已测异常。[并发](build/vein-play/run-lo9wv27n/61027/play.log) · [重启](build/vein-play/run-lo9wv27n/61027/restart.log) |
| **EXP-09** 跨境任务、献核、守阵见证及轮值保底晶核 | PASS | 确认方案的三项轮值合领一核、催印与一次献核、突破中断重试、旧羽化补做、满包待领和双人隔离有专服实测。未作生存通关。[任务](build/special-quests/final/quest.log) · [续做](build/special-quests/final/restart.log) · [旧档](build/special-quests/legacy-final/restart.log) |

[阶段 3](ORE_QUALITY_REPORT.md)两种子天然矿表合计 41/48。阶段 10 三次同种子各 43/48。再合并阶段 4 的 61027、9001、20261212 三份天然清单后为 46/48，重复样本仅取并集。缺极品归墟晶核与极品紫雷石不能推断它们不会生成。[纯度测试](src/main/java/com/example/examplemod/mineral/OreQualityGameTests.java)与[客户端模型](build/ore-quality/client/quality-models.txt)证明设档行为。旧 354 个云纹矿格读为普通。上品阵盘 2,784 刻对普通 2,400 刻有成品效果记录。[矿床](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L96)读取 chamber、deposit，[箱样](src/main/java/com/example/examplemod/mineral/OreSample.java#L19)读取 regional_cache。未找到 rich_core 对应的抽样调用。

[阶段 4](SPIRIT_VEIN_GENERATION_REPORT.md)覆盖 4,608 个梦境区块，36 条灵脉跨区块。[阶段 5](SPIRIT_VEIN_GAMEPLAY_REPORT.md)使用不同 UUID 的模拟玩家，验证同刻扣量、卸载再读、重启及写入失败拒绝发物。最后 12 点仅发一份，最后 1 点仅强化一阵。[重启结果](build/vein-play/run-lo9wv27n/61027/restart.log)可复查。储量和玩家文件分别写盘，断电窗口仍有损失风险。

[阶段 6 确认方案](SPECIAL_QUEST_REPORT.md)中，婴变后期在归墟完成见证、催印和献核才可晋升。献一枚精制晶核一次性增加 1,200 修为、回复至多 12 灵气。补阵、引渡、守潮 1,800 有效刻后每轮合领一核。[新档专服](build/special-quests/final/quest.log)覆盖双人同坛隔离、满包待领、重复提交拒绝与突破中断重试。[第二轮续做](build/special-quests/final/restart.log)首段 173 加 427 刻，[旧羽化角色补做](build/special-quests/legacy-final/quest.log)保留境界和署名。五章脚本及个人分支有记录，默认生存轮值工时仍 UNVERIFIED。

## 五项原待验证需求及原 22 项部分实现

[阶段 7 专项](UNVERIFIED_VERIFICATION_REPORT.md)五项都有执行记录。按原目标复核，仅 RING-06 有足够证据完全通过。

| 原编号与原名 | 状态 | 证据及边界 |
|---|---|---|
| **GEO-10** 不改变主世界原版矿位及地形 | PARTIAL | 16 世界对照中限制并发组逐格相同。默认并发同配置也有波动，开关只移除维度 JSON。阶段 10 未切换模组。[阶段 7](UNVERIFIED_VERIFICATION_REPORT.md#geo-10) |
| **CULT-10** 长期成长曲线和不同功法法宝流派的战斗平衡 | PARTIAL | 20 次加速突破、18 次固定靶施法和一份未完生存档。缺两份自筹计时及分流派对战。[专项](UNVERIFIED_VERIFICATION_REPORT.md#cult-10) |
| **RING-06** 写盘过程中异常退出、不同时间点库存与戒库混用 | PASS | 阶段 7 混档曾出现 23 变 16 或 30。修复后错批拒开，故障恢复 7+16，客户端两次 12+11，64 模拟连接重启总量 1,472。[初修](RING_06_FIX_REPORT.md) · [恢复](build/ring06/ownerCheck.log) · [负测](build/ring06/faultFinal.log) |
| **OPS-07** 单人从新世界默认生存起步，自筹资源至羽化并完成五章和终局 | PARTIAL | 同档正常推进到筑基中期，M06 完结、M07 第 1/2 步。四锚顺序、后期和终局未完成。[原档](SURVIVAL_PLAYTHROUGH_REPORT.md) · [续验](SURVIVAL_CONTINUATION_REPORT.md) |
| **OPS-10** 多小时真实多人探索、内存趋势、高延迟及事务中途掉线 | PARTIAL | 阶段 7 短测 480/480，模拟掉线与重启对账。旧双端 2,400 刻，缺多小时真实弱网和堆趋势。[专项](UNVERIFIED_VERIFICATION_REPORT.md#ops-10) |

[戒库修复](RING_06_FIX_REPORT.md)和[风险复测](RING_06_RISK_REPORT.md)覆盖故障注入、持有人内嵌存档恢复、日志截断、错批拒开及重放。单人图形界面连续两次读回 12+11。[64 个模拟连接、1,024 个戒库](build/ring06/riskFinal.log)重启后合计 1,472 枚。阶段 7 另一次[断线回调](build/unverified-qa/delayed/relogin/relog-restart.log)为库 11、地面 12，地面物仍可能被拾走或消失。真实物理断电与磁盘满不在 PASS 范围。

原 22 项覆盖古迹 1、地理 2、探索 4、修炼 1、法宝 2、宗门 1、剧情 2、工艺 1、运行 2、设计细项 6。幽墟空冥、纯度成品、洞府阵法、旧羽化角色和关服均有进展，仍缺完整路线或对应边界实测。[逐条复验表](REMAINING_ISSUES.md)保留全部原名、已验范围和退出条件。

## 构建、客户端与可选依赖

[当前成品](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar)与本次重建的 SHA-256 同为 `6fcd97d0db1f95623eb1219e7c9933186ec8c2fbfc42759b87c593edb4915699`。使用全新输出目录、项目 Wrapper 和正式配置执行 `gradlew.bat --offline --no-configuration-cache --no-build-cache --console=plain --warning-mode all build`。本机已有离线依赖及 NeoForm 中间缓存。[构建日志](qa-results/stage10/build.log)记录 10 秒、7 个任务执行成功，仍有弃用 API 提示。`test NO-SOURCE` 不提供单测覆盖。资源处理执行成功。历史阶段 8 单独执行过 runData，写入 0，本轮未重跑数据生成。

当前 JAR 的 ZIP 校验正常，318 个编译文件及 1,874 个处理后资源与工作区输出相符，1,072 个 JSON 可解析，未混入生存探针。阶段 10 的三次扫描通过[现有初始化脚本](tools/spirit-vein-qa/init.gradle)加入探针后启动开发专服，各次核对 318 个生产类均与重建相同。成品直接装载的证据来自下表。

| 当前包安装组合 | 成品 GameTest | 实际图形客户端 | 组合结论 |
|---|---|---|---|
| 两者均无 | [70/70](qa-results/stage9-next/final-packed/none-test.log) | [读档、入梦、醒来、任务查询和保存](qa-results/stage9-next/final-none.log) | PASS |
| 仅 Curios | [70/70](qa-results/stage9-next/final-packed/curios-test.log) | [读档、入梦、醒来、任务查询和保存](qa-results/stage9-next/final-curios.log) | PASS |
| 仅 Jade | [70/70](qa-results/stage9-next/final-packed/jade-test.log) | [读档、入梦、醒来、任务查询和保存](qa-results/stage9-next/final-jade.log) | PASS |
| Curios 与 Jade | [70/70](qa-results/stage9-next/final-packed/both-test.log) | [读档、入梦、醒来、任务查询和保存](qa-results/stage9-next/final-both.log) | PASS |

四组跑的是同一套 70 项，共 280 次用例执行。[退出记录](qa-results/stage9-next/final-packed/exits.txt)均为 0。每组有两条戒库检查点不匹配的预期负测错误。四个客户端分别使用 B-middle 副本，仅 final-none 继续推进剧情。Curios 9.6.1 与 Jade 15.10.6 在上述范围可选。Curios 有条件接入头饰槽，Jade 共存有证，专属信息面板未验收。

[阶段 8](BUILD_AND_RUNTIME_REPORT.md)的旧包 `cc774849…` 另有八次图形启动、八次普通专服和四组各 67 项测试。四组灵脉在预定位后实采并重启，120 → 108 → 96。戒库重启后戒内 23、包内 0。首次进梦有探针协助。历史双客户端另验证了 37 枚绿宝石转交、重登及御剑同步，时长仅 2,400 刻。离线回环及本地客户端成功不能覆盖在线认证、局域网发现与公网弱网。

## 生存和回归边界

[阶段 9](SURVIVAL_PLAYTHROUGH_REPORT.md)与[续验](SURVIVAL_CONTINUATION_REPORT.md)为真实客户端脚本操控，读取已加载地形辅助寻路。单人 B 档 UUID 为 `cbb742cf-f623-3abf-becf-74c4b0ee719d`。未将 A 档、模拟玩家、预置配装或兼容性分支合并进进度。

| 生存阶段 | 状态 | 证据终点 |
|---|---|---|
| 主世界探索 | PARTIAL | B 档完成开元寺后入梦。清净寺仅获得方位，关帝庙和草庵未完成，四处先于首次入梦的顺序未验证。 |
| 初期修炼 | PASS | 完成凝气、制戒存取、筑基与御剑。续验有[实采](qa-results/stage9-next/stones.log)、[受阻降落](qa-results/stage9-next/shaft.log)及[筑基中期](qa-results/stage9-next/altar.log)记录。 |
| 中期探索 | PARTIAL | 太虚剑宗、分潮针 2 级、M06 [结算](qa-results/stage9-next/listen.log)及[重登拒重](qa-results/stage9-next/bellCheck.log)。交班铃为剧情记录。幽竹、寒霄、天然寻脉和组合功法实战未走完。 |
| 后期修炼 | UNVERIFIED | 无此角色完成幽墟采矿加工、洞府阵法、化神、婴变、天宫和归墟的证据。 |
| 终局试炼 | UNVERIFIED | 无此角色羽化、献核、轮值、M15 和终局结算。普通难度预置配装 160 刻获胜只支持 OPS-08。 |

[最新备份](qa-results/stage9-next/B-latest.zip)在主世界 `(16,78,3)`，筑基中期、修为 1,048、灵气 60/60、M07 第 1/2 步、累计死亡 2 次。清净寺方位为 X 1704、Z −3880。

此前寻址同刻重连曾被旧连接占位而[失败](qa-results/stage9-next/fastBefore.log)。修复后[12 环](qa-results/stage9-next/fastDefault.log)在该种子仍漏远处草庵，[24 环](qa-results/stage9-next/fastAfter.log)五个模拟连接各获一次正确回复，旧连接零回复，未推进 M01。结合[生存风险修复](SURVIVAL_RISK_FIX_REPORT.md)，未确认新的串号或奖励复制回归。GEO-09 是本轮确认的历史遗漏，尚无法确定首次引入版本。

## 证据可追溯性

已读[首轮审计](AUDIT_REPORT.md)、[第二轮矩阵](REQUIREMENT_TRACEABILITY.md)、[整改路线](REMEDIATION_ROADMAP.md)及上文链接的阶段 2 至 9 全部指定报告。另核对[空冥石根因](VOIDSTONE_ROOT_CAUSE.md)、戒库两份修复报告及生存修复与续验。按哈希区分同名 1.0.0 文件。

- 复核阶段 7 三批日志摘要，38、33、63 条均匹配。[阶段 8 清单](qa-results/stage8/evidence.sha256)45 条中 44 条在原址匹配。唯一变化是滚动更新的 build/libs，历史哈希仍可由[留存实例](qa-results/stage8/matrix/both-client/mods/dreamingofvisitingcoraltrees-1.0.0.jar)核实。
- 本轮执行 `python tools/stage9-qa/verify.py` 与 `python tools/stage9-next/verify.py`。前者核对 572 项摘要、六份备份和 284 处链接。后者复查前轮及当前矩阵、22 个会话、195 个身份样本、111 张截图和两份备份的 47、56 个文件。会话包含提前停止及兼容副本。[续验清单](qa-results/stage9-next/SHA256SUMS.txt)可复核。
- 对照阶段 8 和戒库风险复测包，当前包各有 24 个非目录条目差异，戒库、灵脉和特殊任务相关类未见差异。相对上一轮 `a5f22532…` 仅四个寻址相关类条目变化。相同类不能证明所有依赖和运行条件都相同。

**发布建议**　先处理 GEO-09 并复验，再以同一候选补齐生存、多人、迁移和停服证据。未通过项按[遗留清单](REMAINING_ISSUES.md)逐条复审。本次审计未调整发布范围。
