# Dreaming of visiting coral trees 异世界系统工程审计

审计日期 2026-12-06。对象为当前工作区的模组 1.0.0，Mod ID 为 `dreamingofvisitingcoraltrees`，Minecraft 1.21.1、NeoForge 21.1.267、Java 21、Gradle 9.2.1。工作区无可用 Git 元数据，审计以隔离副本的输入和 JAR 指纹标识版本。基线审计 JAR SHA-256 为 `AE3CDC78DEC54B1099BEBD92F6637834D744889CED890C707FABF9C835722805`。12 月 7 日复核的候选 JAR SHA-256 为 `FBFAA99EB5E077D198329B6D5CE3C85CFEA59BB06D18F83E72E55D0697D887AB`，文件位于 `build/libs/dreamingofvisitingcoraltrees-1.0.0.jar`。基线审计时的源码隔离对比不涵盖本次跟进改动。

**总体结论。** 已实现的世界、战斗、戒库、宗门与主线有实际运行证据。四档矿石纯度与灵脉系统没有进入运行链路。本轮修复了讲述者死亡后卡住 M01 及单枚损坏戒库影响其他戒指的故障。最终候选包在四种配置各通过 59 项 GameTest。版本仍为发行候选，默认资源生存全程、多小时多人稳定性、更早历史存档和异常保存边界尚待验收。

**状态口径。** PASS 表示该行限定范围内有充分证据。PARTIAL 表示已实现一部分，或实际覆盖有明确边界。FAIL 表示确认存在错误或所要求的行为明确缺失。UNVERIFIED 表示证据不足。新旧日志分别注明。下文文件路径未另标注时，以 `src/main/java/com/example/examplemod/` 或 `src/main/resources/data/dreamingofvisitingcoraltrees/` 为基准。

## 1. 工程完整性

| 检查项 | 状态 | 结果 |
| --- | --- | --- |
| 构建及编译 | PASS | 独立副本 `build` 成功并产出 JAR，未见项目编译错误。基线有一处 Gradle DSL 弃用警告，本轮已修正。 |
| 注册表与数据 | PASS | mod 目录加载实际 JAR，四配置均启动并运行 GameTest。独立解析 912 个资源 JSON，追踪维度 15 个群系及各群系第 6 阶段的矿物 placed/configured feature 引用。扫描仅覆盖仓库内已有资源。 |
| 空方法、TODO、FIXME、占位内容 | PARTIAL | Java 和 JSON 源码关键词扫描未找到 TODO/FIXME。地形表层与洞穴由 `DreamColumn` 写入，生成器的空表层、雕刻回调有对应实现。临时门和飞剑采用不保存实体，空 NBT 回调与此一致。空 `register()` 还被用作静态初始化入口。模板物品、输出与示例配置仍在运行包中，见 A-009。 |
| 重复注册 | PASS | 实际 JAR 启动与注册检查未报重复 ID。方块与其方块物品使用同名 ID 属不同注册表。 |
| 重复逻辑与可达性 | PARTIAL | 功法卷、旧矿物右击物、本命法宝与旧宝印均有玩家入口，两个戒库也各有用途。多个系统各写物料扣减逻辑，主类混入示例和多系统装配。未做全 Java 调用图或全分支覆盖，见 A-009。 |
| 客户端与服务端职责 | PARTIAL | 玩家操作由 `ServerPlayer`、菜单会话和服务器校验处理，客户端负责界面及渲染。附件面向本人同步，飞剑由服务端移动。真实客户端验证了剧情菜单和联机任务簿，本轮双端另验证了戒库转交、重连、御剑观察与落地，详见第 9 节。 |
| 存档与异常处理 | PARTIAL | 正常重启、死亡与分项旧资料可读有证据。本轮已覆盖单枚戒库损坏和保存前异常退出。独立文件的非一致快照与未识别剧情阶段仍缺恢复验证，见 A-003、A-004、A-011。 |
| 类规模与责任边界 | PARTIAL | 非空行统计中主 Mod 类约 393 行，聚集注册、配置、模板日志、事件和展示入口。剧情、飞行、戒库与宗门已有各自模块，审计未发现必须整类重写的证据。 |
| NeoForge API | PASS | 钉定 NeoForge 21.1.267 的编译、启动和测试通过。未验证其他 NeoForge 版本，Gradle DSL 警告单列。 |
| 可选依赖 | PASS | 最终候选 JAR 在空环境、仅 Curios 9.6.1、仅 Jade 15.10.6、两者并装各通过 59 项。无可选依赖的开发客户端也通过五章界面检查。Curios 头饰运行分支受加载检查保护。Jade 专用功能范围见 A-008。 |

## 2. 世界生成与资源

| 检查项 | 状态 | 结果 |
| --- | --- | --- |
| 六区与十五群系 | PASS | 云海、幽竹、寒霄、幽墟、九霄、归墟均有实地采样。维度解码要求完整的群系键集合，高低层按三维群系选择。实际采样含云海仙山、灵雾花谷、青松古岭、翠竹幽林、灵药溪谷、万木灵境、万年雪峰、玄冰洞天、古仙城遗址、寂灭荒林、沉渊古墓、凌霄仙境、星河天池、无尽归墟、混沌裂界。 |
| 区域地貌 | PASS | `DreamAtlas` 提供区域掩模，`DreamColumn` 生成不同岩层、水位和剖面。真实区块检测到浮岛底部空气、瀑柱、天池水层、六区洞厅和寒霄融水洞口。山脊、潮岸和裂谷已计入地形检查。 |
| 过渡、断层与异常空洞 | PARTIAL | 固定剖面积分离区块接缝与区块内部坡度检查，抽样无接缝异常。归墟存在设计内的局部贯穿裂隙。远端流域是镜像周期地理，任意种子、长距离折返边界和徒步连续性未全面覆盖，见 A-006。 |
| 矿室与遗迹 | PASS | 检查实际矿物方块及六个洞厅奖励箱，重启比较 54 区块、6 宝箱。自然四锚与六域药藏另有实跑覆盖。空冥石、寒髓晶、归墟晶核具独立矿室配置，矿体受区域、高度和母岩约束。 |
| 六种核心矿 | PASS | 云纹灵石、青木灵晶、寒髓晶、幽墟玄铁、天星砂、归墟晶核均发现实际矿格。矿石、矿料、精材及冶炼配方分别存在，采掘和处理由矿物 GameTest 核查。 |
| 六种辅助矿及分布 | PASS | 赤炎晶、紫雷石、月华玉、空冥石、星辰铁、玄阴石均有实际区块证据。空冥石配置和实测在云海及九霄下层的云海群系出现。实施方案中的幽墟主产属于拟议布局。 |
| 普通、精纯、上品、极品矿石纯度 | FAIL | 矿石当前没有纯度方块状态和矿料品质组件。原矿与精材是不同加工物品，丹药有独立三档。未见矿石鉴定、保级熔炼或四档实际效果。见 A-001。 |
| 灵脉等级、范围、浓度、储量 | FAIL | 普通矿床配置存在高度、形状、半径与母岩约束，但无可勘测灵脉对象、等级、浓度、三维影响范围和耗竭账本。见 A-002。 |
| 灵脉对修炼与聚灵阵 | FAIL | 打坐收益来自境界基础量和洞府加成。聚灵阵按境界、功法和玩家到阵核的距离脉冲结算。目前没有读取天然灵脉。见 A-002。 |
| 矿物进入炼丹、法宝、储物、阵法 | PASS | 青木灵晶参与开炉及丹药等级，寒髓晶与赤炎晶参与丹砂，赤炎晶可炼化培养法宝、月华玉参与铭纹，空冥石和月华玉用于戒指，幽墟玄铁与玄阴石参与镇潮阵盘。矿物、戒指、各道 GameTest 核查具体交易、消耗或效果。 |
| 生成性能与内存 | PARTIAL | 同步前沿区块有明显长尾。双种子短程、四路线模拟结果见第 7 节。补测双客户端两条独立路线，共 2,400 刻；长时堆趋势及多机器基准不足，见 A-005。 |

## 3. 修仙、储物与法宝

| 检查项 | 状态 | 结果 |
| --- | --- | --- |
| 境界、小境界、基础修炼 | PASS | 凝气、筑基、金丹、元婴、化神、婴变、羽化各初中后三期。逐阶自动测试覆盖修为增长、成功扣除、灵气回补、属性及死亡生命周期。 |
| 突破 | PASS | 命令要求錾制石砖、着地、灵石原石、足量修为和灵气。80 刻仪式、姿态与被打断路径有测试。各阶段成功支付后升级。祭材在开坛时消费，失败成本属现有规则。 |
| 功法学习、装备、熟练度与施法 | PASS | 当前 13 份数据定义。服务器核对学习和装备、门槛、目标、灵气、冷却、无效施法返还，区分个人熟练度。代表性功法、组合效果、保存和换装防绕冷却具 GameTest 证据。 |
| 御剑门槛、起落、剑遁 | PASS | 筑基起飞、元婴突进、婴变剑遁、羽化强化。服务端执行扫掠碰撞、灵气扣除、落地和安全脱离。测试含障碍、灵气与锁定路径。 |
| 飞行同步与长程 | PARTIAL | 服务端实体是位置权威，已复核骑乘与状态路径。双端见证了跨区块飞行和落地，真实高延迟及飞行中断线仍待测，见 A-007。 |
| 成长与战斗平衡 | UNVERIFIED | 默认普通打坐至羽化初期的修为预算为 95 分钟，另需 18 次仪式、63 枚祭材，未扣除奖励和洞府增益。脚本会压缩时间、供给祭材及加速击杀。未取得自然采集耗时、三阶段 Boss 对局和不同装备的实战统计。见 A-012。 |
| 五阶储物戒指与容量 | PASS | 纳物戒系列默认 18/27/36/45/54 格，可配置。六印归潮戒沿用第五阶容量而有自己的戒库身份。留舱戒是独立的九格玩家储物路径。菜单可开仅作前置，存取、叠加计数、组件保持和升级均有断言。 |
| 单枚戒指独立，移动、升级、死亡 | PASS | 世界戒库使用独立 UUID 与服务器凭据。测试覆盖背包、副手、拾取转交、掉落和死亡、升级组件承接、旧容量与创造克隆。旧戒指实际副本在客户端完成 82 枚绿宝石存取和重启。 |
| 防复制、并发操作、覆盖与丢失 | PARTIAL | 已测重放、锚定位移、凭据和单活跃菜单，未观察到这些路径发生复制。双客户端转交与保存前进程中断已复测；市场类第三方模组、写盘中断及不一致备份组合仍缺证据，见 A-003、A-007。 |
| 七境界法宝成长 | PASS | 数据注册 8 件本命法宝覆盖七个大境界，化神有引霆扇和九霄浑天仪两件。法宝有境界限制、被动、耐久、主动、冷却、修复和训练。七种技能行为有测试；浑天仪另由六域奖励路径检查获取。 |
| 法宝装备、卸下与低阶培养 | PASS | 行为层校验炼化入藏、境界、装备、卸下、成长与铭纹，满级进阶保留招式和冷却并增加成长值。低阶能升级到更高阶段，功能价值已经实现。 |
| 法宝伤害与数值膨胀 | UNVERIFIED | 数据定义与成长状态各有范围检查，威力仍会叠加阶段、铭纹和功法搭配。技能实效已测，高阶与低阶长期收益、组合上界下的真实战斗平衡尚未评估，见 A-012。 |

## 4. 宗门、NPC、主线与终局

| 检查项 | 状态 | 结果 |
| --- | --- | --- |
| 太虚剑宗、丹霞仙宗、玄武山宗、天衍宗、幽墟古宗建筑与 NPC | PASS | 五座自然生成驻地各实查五职位、五标牌、酿造台和安全站位。测试推进驻地刻并触发太虚宗主补员。测试脚本虽然把最后一行标成 `restart and replacement`，本次该脚本只有一次服务端启动，证据仅支持生成和补员。 |
| 对话、委托、声望、传承、中立及敌对 | PASS | 弟子接取、长老查阅、物资交付、声望、交易与传承有 GameTest。攻击会降低个人本宗声望、暂时阻止服务和触发反击。四个现世宗门可拜师，幽墟是可交互和学习传承的遗影宗门，源码明确保留原有师承。跨版本实际声望联合迁移见 A-011。 |
| 四锚与真实入梦 | PASS | 固定种子自然生成关帝庙、开元寺、清净寺、草庵，通过访客菜单开启第一章，辨认拓纹后切换到梦境。测试在现场附近设置加载票和传送起点。候选包既有专服斧门测试另验证开门、过期和双向返回点。 |
| 讲述者死亡后的任务连续性 | PASS | 四处自然古迹均已验证原 UUID 补位、M01 拓纹提交与实际入梦。关帝庙另验证死亡后停服，同一角色重登继续。 |
| 梦入仙域 M01–M03 | PASS | 问渡、拓纹、三根松缆、借戒、取线、缝袖和听完十八声。错误拓纹、提前回话、重复领取状态、死亡后借戒和个人储物有执行证据。 |
| 仙门寻道 M04–M06 | PASS | 开元寺同墨账页接交班台。四门试学不登记为拜师，正式选师和救援后开放具体功法并核对两岸答铃。 |
| 幽墟往事 M07–M09 | PASS | 清净寺货签、沉城值房及重放拼印、返照录奖励、草庵自述与照汐出庭。 |
| 九霄问道 M10–M12 | PASS | 三席证据、中央算席移动名签、停旧封、实演交班和开启归墟节点。 |
| 归墟渡劫 M13–M15 | PASS | 牵渡、架桥、三浪报标与署名。三结局均执行，第三结局要求 H03 和相关前置。脚本验证撤回草签、禁止重复署名、两人自愿协作和个人状态隔离。 |
| 主线自然探索体验 | PARTIAL | 任务脚本会前往目标坐标并使用期望答案，真实客户端验证五章的代表性界面。未以普通玩家盲走全程，也未测旧生成区块所有标志物缺失的路线，见 A-011、A-012。 |
| 六域挑战 | PASS | 区域祭坛、首通印记、重复召唤限制、奖励去重和同角色羽化后完成终局已执行。归墟挑战最低门槛为婴变后期与前五印，破境至羽化后仍可挑战。挑战脚本加速战斗，实际难度独列。 |

## 5. 未实现项与表面覆盖

| 功能 | 状态 | 审计边界 |
| --- | --- | --- |
| 四档矿石纯度、鉴定及保级加工 | FAIL | 规划有文档，运行链路缺失，见 A-001。 |
| 灵脉等级、浓度、储量及其修炼和阵法联动 | FAIL | 矿床参数及传送文案覆盖其他机制，见 A-002。 |
| Jade 专用数据展示 | PARTIAL | 可安装共存，未实现专用提示，见 A-008。 |
| 剧情现场操作与通用技能 | PARTIAL | 章节有真实操作和奖励。个别描述是剧情动作，如 M08「用返照录」可以在习得前完成，通用技能与任务动作各自结算，见 A-015。 |

## 6. 问题清单

| 编号 · 状态 · 严重程度 | 涉及文件 | 描述与复现 | 建议修复 |
| --- | --- | --- | --- |
| A-001 · FAIL · 高 | `mineral/DreamMinerals.java`、`mineral/DreamDeposit.java`、矿石 loot table 与矿料冶炼配方 | 对照实施方案的四档。查看注册、生成的方块状态、采掘和熔炼的栈组件，只有矿种和处理阶段。矿石品质无运行路径；丹药 `ElixirGrade` 不为矿石保存纯度。 | 如列入当前发布承诺，先确定旧方块及旧栈的默认档，再补固定抽样、掉落、熔炼与展示的端到端测试。 |
| A-002 · FAIL · 高 | `mineral/DreamDeposit.java`、`cultivation/Cultivation.java`、`arts/Abodes.java`、`arts/Formations.java` | 在矿点内外对照相同境界打坐与聚灵阵，按实现只由境界、洞府、阵核距离等驱动。方案中的灵脉等级、勘测、储量及灵气浓度未实现。云界盘的「灵脉跃迁」是传送入口。 | 决定正式发布的功能边界。列入时应有独立灵脉状态、服务器扣减与多人并用验证。 |
| A-003 · PARTIAL · 高 | `storage/RingVaults.java`、`storage/StorageRingGameTests.java` | 损坏数量字段的戒库现单独封存，健康戒库在取物、保存和重读后数量正确。隔离专服在取出 7 枚后、写盘前退出，重启还原为戒中 23 枚、背包 0 枚。 | 写盘中途退出、持有者与戒库分别回档仍缺一致性保障。请从同一时间点还原整档。 |
| A-004 · PASS · 高 | `heritage/SiteCaches.java`、`heritage/SiteGuide.java`、`tools/quest-qa/java/NaturalAnchorAudit.java` | 诊断记录显示区块仍跟踪生命值为零、死亡动画未推进的讲述者。地点检查现在清理占用原 UUID 的遗体，并在随后一次检查补位。四处实际结构均提交拓纹并入梦。 | 原问题关闭。原址被玩家封堵时需腾出两格空间并保留可站立地面。 |
| A-005 · PARTIAL · 中 | `worldgen/dream/DreamChunkGenerator.java`、`worldgen/dream/DreamColumn.java`、`quest/StoryTravel.java` | 生成按列计算方块；寻找安全落脚点可同步请求未加载区块。用双种子前沿探针测同步加载长尾，再使用四路线区块票对照每刻执行时间。短时采样已有，首次传送与真实并发未达到发布证据。 | 优先对出生与传送迟滞做性能剖析，确定热点后再考虑预生成或异步等待；以真实客户端与堆采样复测。 |
| A-006 · PARTIAL · 中 | `worldgen/dream/DreamAtlas.java`、`exploration/Sanctuary.java`、`sect/SectSites.java`、`quest/VoyageSites.java` | 对比坐标沿 X 加 11200 或 Z 加 8600，宏观版图及六域位置按周期重复。宗门和剧情驻地依靠固定坐标；旧已生成区块也没有统一补建。周期是明确行为，不将它判为随机生成故障。 | 在说明中标出重复范围和固定设施坐标。补测旧档已生成关键地块时的正常抵达与任务回退。 |
| A-007 · PARTIAL · 中 | `storage/RingMenu.java`、`cultivation/SwordFlight.java`、`tools/network-qa/` | 两个实际客户端分别存取并转交同一枚戒指。双端重登核对 37 枚绿宝石和空戒库，随后共同观察跨区块骑乘及落地。 | 人为高延迟、长距离飞行和事务中途断线仍待验证。 |
| A-008 · PARTIAL · 低 | `src/main/templates/META-INF/neoforge.mods.toml`、`build.gradle`、`HijabCurios.java` | 四配置加载均通过。Curios 有条件注册与头饰功能；未发现 Jade 插件注册或专用信息提供器。装 Jade 能共存。 | 对外明确 Jade 共存帧范围。如需显示矿物或修仙信息，再定义 Jade 的接入范围与禁用策略。 |
| A-009 · PARTIAL · 低 | `Dreamingofvisitingcoraltrees.java`、`DreamingofvisitingcoraltreesClient.java`、`Config.java`、`sect/SectRecords.java`、`relic/Relics.java` | 创造栏可见模板示例物品，启动会打印示例日志。多个扣费入口各自遍历库存；未发现重复注册故障。主类兼管示例、注册、展示和事件。 | 清查模板资产的旧存档使用情况后再迁移或隐藏；只在扣费语义明确一致时复用。 |
| A-010 · PARTIAL · 中 | `build.gradle`、`.github/workflows/build.yml` | 已更正弃用的 URL 属性写法，CI 加入 GameTest，并检查通过标志。本机四配置均通过。 | 本地工作区没有远程 CI 本次运行记录。 |
| A-011 · PARTIAL · 高 | `heritage/Journal.java`、`quest/Ledger.java`、`storage/RingVaults.java` | 上一候选版同角色联合迁移及再次重启已通过，覆盖七阶中的羽化初期修为、功法、装备法宝、师承、剧情、戒库、印记、维度与坐标。 | 更早版本真实玩家世界、旧声望账目和未知剧情阶段仍需样本。 |
| A-012 · UNVERIFIED · 高 | `cultivation/CultivationConfig.java`、`cultivation/BreakthroughRitual.java`、`relic/Relics.java`、`exploration/Expeditions.java` | 按默认资源曲线从新世界正常采集、成长、通关的实玩未完成。脚本预置资源或加速，无法判断工时、瓶颈、Boss 胜率与法宝强度分布。 | 先留存至少两份计时流程及攻击、受伤、失败成本数据，然后再讨论平衡值。 |
| A-013 · PASS · 低 | `docs/梦墟问道/矿物与地下资源.md`、`docs/梦墟问道/六区资源成长与探索实施方案.md`、`mineral/MineralTalisman.java` | 已修订矿物文档中将完整境界晋升列为后续系统的过时说明。旧羽化宝印留下首用印记，独立于实际羽化境界；方案中的四档和灵脉仍是拟议设计。 | 发布资料分开列出已实现机制、旧宝印行为和计划内容。 |
| A-014 · FAIL · 中 | `tools/quest-qa/java/NaturalAnchorAudit.java`、运行栈 `ChunkMap.scheduleUnload/processUnloads` | 自然四锚脚本完成最后一次跨维度移动、移除模拟玩家和区块加载票后，当刻停服。四次入梦全部通过，但该次运行关服卡在保存世界，服务器线程在区块卸载回调消耗 CPU，超过六分钟后只终止该审计 JVM。隔离脚本推迟 100 刻停服后保存成功；正常游戏触发及根因尚未确认。 | 在自然古迹测试中分步确认玩家移除、加载票释放和区块卸载，再触发停止，加入关服超时和线程快照。另测真实服务器在生成及传送期间立即停止。 |
| A-015 · PARTIAL · 低 | `quest/Story.java`、`quest/StoryActions.java`、`quest/SceneTrial.java` | 用未学返照录的角色到 M08 值房，选「用返照录看涨潮前一刻」。该节点的行为是推进现场证词，真正习得功法发生在抄录原簿时。若以文案推断必须使用通用功法，会误读触发条件。 | 说明这是岑墨主持的现场操作，保留实际习得步骤。若设计要求两者联动，先确认任务顺序和低境界可达性。 |

## 7. 执行记录与复核方法

基线审计隔离输出根目录为 [build/engineering-audit-224513](build/engineering-audit-224513)。测试脚手架只写入该目录，回环专服使用临时存档。GameTest 命令的 `package-test.gradle` 将开发源集从运行配置中移除，`mods` 目录装入基线 SHA-256 对应的 JAR。测试成功以日志的明确标志核验，单用 Gradle 退出码无法确认自定义审查脚本的断言。

| 测试 | 状态 | 本轮结果与日志 |
| --- | --- | --- |
| `gradlew --offline --warning-mode all build` | PASS | 6 个构建任务，编译成功。传统 JUnit 型 `test` 报 `NO-SOURCE`。GameTest 另行启动。[构建日志](build/engineering-audit-224513/package/build.log) |
| 游戏服务端与注册表四配置 | PASS | 四组各 58 项。基础组的 Curios 条件测试不会执行库特有断言；含 Curios 组会进入实际分支。[基础](build/engineering-audit-224513/package/base.log) · [Curios](build/engineering-audit-224513/package/curios.log) · [Jade](build/engineering-audit-224513/package/jade.log) · [并装](build/engineering-audit-224513/package/both.log) |
| 四个自然古迹入口 | PASS | 四次完成真实交互和维度切换，日志含 `NATURAL_ANCHOR_QA PASS all four`。[天然四锚](build/engineering-audit-224513/natural-False.log) |
| 四锚脚本立即关服 | FAIL | 区块卸载回调持续运行，本次保存关闭未完成，见 A-014。[线程栈](build/engineering-audit-224513/natural-shutdown-threads.txt) · [第二份线程栈](build/engineering-audit-224513/natural-shutdown-threads-second.txt) |
| 四锚完成后延迟关服 | PASS | 隔离用例保留四次入梦动作，并在完成后等待 100 刻才关服。所有维度保存通过。[复跑日志](build/engineering-audit-224513/natural-grace/grace.log) |
| NPC 死亡复现 | FAIL | `GUIDE_DEATH_QA REPRO`，本任务验证的是产品缺陷。[复现日志](build/engineering-audit-224513/guide-repro/guide.log) |
| 五宗门建筑及补员 | PASS | 五个地点、25 角色、标牌及设施均通过，推进至少 2700 刻后复查。[宗门日志](build/engineering-audit-224513/sects/sects.log) |
| NeoForge 开发客户端 | PASS | 五章代表场景控件发出真实客户端操作，服务器检查点确认完成。[结果](build/engineering-audit-224513/client/game/result.txt) · [启动日志](build/engineering-audit-224513/client/client.log) |
| 两个真实客户端连接回环专服 | PASS | Curios 和 Jade 并装，两端同时在线、各自命令往返。此项覆盖登录与任务簿网络入口。[客户端 A](build/engineering-audit-224513/network/LanA/game/result.txt) · [客户端 B](build/engineering-audit-224513/network/LanB/game/result.txt) |
| 五章剧情及存档重启 | PASS | 四种师承、三结局、双人同意协作、旧任务记录、重新登录和继续旅行。重启复查个人进度、署名及戒指。[初次测试](build/engineering-audit-224513/quest-replay-False.log) · [重启](build/engineering-audit-224513/quest-replay-True.log) |
| 签署主线后的羽化和六域 | PASS | 复制剧情存档，使用同一角色通过打坐处理器与坛上仪式升至羽化，六处首通后重启复查。压缩打坐时间并加速击杀。[初次测试](build/engineering-audit-224513/expedition-replay-False.log) · [重启](build/engineering-audit-224513/expedition-replay-True.log) |
| 世界生成、行进、重启及重放 | PASS | 两种子各四阶段通过，矿格逐坐标一致。数据与采样边界如下。[本轮探针输出](build/engineering-audit-224513/terrain.log) |

### 既有运行结果复阅

- 上一候选剧情存档副本通过读取签名、借戒和独立支线。更早的戒指存档副本重启后库存数量由 82 枚存入、重启读取 82 枚、取回 82 枚确认。[剧情迁移](build/release-validation/previous-build-save/isolated-restart.log) · [戒指重启](build/release-validation/legacy-ring/game/verified.txt) · [取回](build/release-validation/legacy-ring/game/withdrawn.txt)
- 四路线短压使用 3 GiB 堆上限，2,400 刻请求 476 个目标区块并全部加载。600 刻窗口 P95 为 15.65–22.64 毫秒，4 刻超过 50 毫秒，堆末点 486–628 MiB。此运行使用区块票模拟并发生成。[四路线日志](build/release-validation/soak/soak.log)
- 实际斧门往返需专服自定义维度。普通 GameTestServer 的同名用例允许切换为维度配置解码检查；实际穿门的证据来自既有专服独立运行。[斧门日志](build/release-validation/package-project/gate.log)

### 区块采样口径

- `tools/dream-world-qa/run.py --seeds 61027 9001` 对每个种子运行 generate、restart、ticks、replay。首轮每种子采 830 区块，检查群系和矿格、浮山、洞厅等，并记录 54 区块及 6 宝箱重启指纹。重放比对 CSV 字节。行进用逐步改变的加载票，统计每刻执行时间与墙钟间隔。
- 本轮多个相互隔离的测试进程共享同一台机器。绝对耗时是本机观察，不作为硬件最低要求或统计上限。堆读数是阶段结束快照。

| 实测指标 | 种子 61027 | 种子 9001 |
| --- | ---: | ---: |
| 重放完全一致的矿格 | 25,582 | 25,652 |
| 地貌剖面采样对数、最大接缝、区块内最大坡差 | 71,578／3／4 格 | 71,578／3／5 格 |
| 浮岛下空气柱、瀑柱、带底天池水柱 | 2,441／3／3,867 | 1,709／3／3,823 |
| 梦境前沿同步请求 P50／P95／最大值 | 31.42／93.14／587.44 ms | 31.69／83.59／582.63 ms |
| 行进服务器刻 P95／最大值 | 6.07／24.01 ms | 10.55／36.86 ms |
| 行进刻超过 50 ms | 0／160 | 0／160 |
| 生成／重启／重放阶段末已用堆 | 580／443／613 MiB | 572／341／546 MiB |

## 8. 正式发布尚待验收

- 完成新世界默认配置的自然生存通关，实际采集祭材，记录各阶段耗时、失败成本及最终试炼难度。
- 补充多小时联机、高延迟、区块持续生成时的堆趋势，以及磁盘写入过程中断与更早版本玩家世界的恢复验证。A-014 的模拟玩家立即退出用例曾卡住，正常双客户端运行中另有成功关服样本。
- 四档矿物纯度和天然灵脉仍属未实现设计。Jade 已验证共存，专属 HUD 尚未实现。

## 9. 12 月 6–7 日候选包复测

| 验收范围 | 实际结果与证据 |
| --- | --- |
| 当前包、四种依赖配置 | 同一 SHA-256，在无可选依赖、仅 Curios、仅 Jade、两者并装各通过 **59/59**。新增损坏戒库回归。GameTest 直接加载 `mods` 目录的 JAR。[构建](build/final-acceptance/build.log) · [基础](build/final-acceptance/base.log) · [Curios](build/final-acceptance/curios.log) · [Jade](build/final-acceptance/jade.log) · [并装](build/final-acceptance/both.log) |
| 四处死亡、同一角色继续 | 自然结构、种子 61027，四名 NPC 逐一死亡后按旧 UUID 补位。第二个新世界在关帝庙讲述者死亡后停服，重启核对同一角色仍停在 M01 拓纹步骤，成功入梦。两次跑完四处并保存。[四锚](build/guide-retest/four-b.log) · [死亡停服](build/guide-retest/final-death-restart/death.log) · [重登继续](build/guide-retest/final-death-restart/rejoin.log) |
| 双客户端交接与新区块 | 本机两个独立客户端并装 Curios 和 Jade。一端用菜单存入 37 枚绿宝石，服务端通过掉落和拾取交接戒体，另一端用菜单取回，服务器核对原持有人与戒内均为 0。随后在两条路线每 100 刻移动一次，共 2,400 刻、48 次到达。四个窗口服务端刻 P95 为 12.33、7.64、7.40、7.66 ms，最高单刻 820.05 ms，窗口末已用堆为 375、426、408、414 MiB。日志包含初始化卡顿和路线传送位置校正警告。[服务端](build/final-acceptance/network/server/launch.log) · [客户端 A](build/final-acceptance/network/LanA/game/result.txt) · [客户端 B](build/final-acceptance/network/LanB/game/result.txt) |
| 重连、御剑与立即停服 | 同一世界重开，两端重连后检查戒库和库存总量。预置金丹与飞剑，骑手通过客户端用剑、跨区块并发送落地指令。骑手和观察者均在 Z=13032 记录同一骑乘，服务器确认 Z=13037 安全落地，随即跨维度并在同一刻执行正常 stop，四维度保存完成。该样本保留在线玩家，A-014 原复现还含主动移除模拟玩家及加载票。[服务端](build/final-acceptance/network/server/flight.log) · [骑手](build/final-acceptance/network/LanA/game/flight-result.txt) · [观察者](build/final-acceptance/network/LanB/game/flight-result.txt) |
| 跨系统迁移 | 复制原先的 VoyageC 羽化角色，在旧候选代码中装备云鹤仙冠、向六印归潮戒存入 23 枚绿宝石。在本次代码中读入并再次重开，核对梦境坐标、境界修为、宗门、已学功法、已装备法宝、署名、六印、戒指 UUID 和数量。[旧版准备](build/final-acceptance/legacy-world/old.log) · [升级](build/final-acceptance/legacy-world/upgrade.log) · [二次启动](build/final-acceptance/legacy-world/restart.log) |
| 保存前异常退出 | 仅在一次性副本取出 7 枚，确认戒内 16、背包 7，再于下一次保存前退出测试 JVM（退出码 74）。重启读到原检查点的戒内 23、背包 0，同角色的其他检查仍通过。[强停](build/final-acceptance/crash-world/crash.log) · [恢复](build/final-acceptance/crash-world/recovery.log) |
| 五章至六域 | 同一测试存档先验证四师承、三结局、双人协作与重启，再由已署名角色打坐与突破至羽化、完成六域、重启核对。脚本加速修炼与击杀。[五章](build/final-acceptance/story-world/story.log) · [剧情重启](build/final-acceptance/story-world/story-restart.log) · [六域](build/final-acceptance/story-world/expeditions.log) · [终局重启](build/final-acceptance/story-world/expeditions-restart.log) |
| 自然矿料至羽化 | 取已有主线署名的角色，在云海实际生成的区块用生存破坏与掉落拾取获得 63 枚灵石原石。18 次坛上仪式全部消耗这些原石，到羽化时余量为 0，随后六域首通。工具、移动和祭坛由夹具提供，打坐时间和后续六域击杀仍加速。[采矿与成长](build/final-acceptance/mined-final/test.log) |
| 同种子重放与新区块 | 两种子各完成 generate、restart、ticks、replay；25,582 与 25,652 个矿格逐坐标一致，各比对 54 区块和 6 个宝箱的重启指纹。前沿同步请求 P95 为 89.63 和 107.63 ms，行进刻 P95 为 6.14 和 17.55 ms。两组行进各 160 刻，均无执行超过 50 ms 的刻。[双种子日志](build/final-acceptance/terrain.log) |
| 区块加载持续请求 | 四条路线加速运行 144,000 个逻辑刻。第一版探针在截止刻即判定异步请求失败，结束时 45/49 就绪。复测沿相邻区块持续推进，保留加载票等待未完成请求，调度结束时 522/524 就绪，4 刻后全部就绪并正常保存。这是零客户端的加速测试。[截止即停止](build/final-acceptance/soak-project/extended.log) · [等待请求完成](build/final-acceptance/soak-project/drain.log) |
| 普通难度最终守关 | 实际客户端使用正常攻击包。测试角色预置羽化、五印及普通钻石甲剑，亲自采摘自然祭材并召唤 180 生命的守关者。12 次攻击、160 刻获胜，生命从 38 降至 30.51，服务端核对获得终局印记。另一次静止嵌入式角色在 95 刻阵亡、有效攻击为 0。两种条件各一局，不能估计胜率。[真实客户端](build/final-acceptance/network/LanA/combat.log) · [服务端](build/final-acceptance/network/server/combat.log) · [静止角色](build/final-acceptance/combat-world/combat.log) |
| 模拟玩家同刻停服复测 | 新世界中四人依次完成 NPC 死亡续任务与入梦。在最后一名模拟玩家传送、移除并释放加载票的同一刻停服，日志确认所有维度保存。基线曾发生卡住，目前未证实出现卡住的必要条件。[同刻关服](build/guide-retest/final-immediate/stop.log) |

四配置测试加载成品 JAR。需要内置探针的专服、客户端与旧档对照在隔离源码副本中运行，探针位于 `tools`，交付包不含这些专项探针。
