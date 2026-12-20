# 异世界按序整改与复验

2026-12-13 · Minecraft 1.21.1 · NeoForge 21.1.267 · JDK 21

**V1.0 发布验收仍为 FAIL。** 本轮保留[阶段 10 总审计](FINAL_AUDIT_REPORT.md)、[133 项冻结表](FINAL_REQUIREMENT_TRACEABILITY.md)及[遗留清单](REMAINING_ISSUES.md)。下表为本轮增量结果。没有复测的条目保留原结论。未重排五章、调整难度、下调突破门槛或重置生存角色。

|顺序|需求|本轮状态|直接证据和限制|
|---|---|---|---|
|1|GEO-09 区块衔接、生成顺序与同种子重放|PASS|两个种子各四档同窗，逐矿、逐脉相同。另测旧档和新档重载。范围限梦境和已测窗口。|
|2|OPS-07 默认生存同角色通关|PARTIAL|原角色由筑基中期升到金丹初期，实采灵脉，清净寺登记，完成 M07、M08，M09 第一步。尚未通关。|
|3|OPS-10 多小时真实多人探索、内存、高延迟、事务掉线|PARTIAL|多种环境分别记账，见下文。|
|4|OPS-05 历史服联合迁移|PARTIAL|旧候选整服通过两次加载。未取得更早的真实整服及缺地标样本。|
|5|OPS-06 生成、传送后安全关服|PARTIAL|三次四锚模拟未复现旧挂起。还缺原故障线程栈和相同时序的双端重复试验。|
|6|MIN-14 四档矿质与鉴定|PASS|天然 48/48，逐种逐档取一个样本回读区域文件，结合[既有掉落和加工验证](ORE_QUALITY_REPORT.md)及[客户端模型证据](BUILD_AND_RUNTIME_REPORT.md)。|
|6|MIN-15 保级加工、配方及纯度效果传递|PARTIAL|加工、权重穷举及 177 格复算通过。富矿改用矿种注册名二次定档，未满足原设计的单次抽样规则。|
|6|MIN-16 天然灵脉、发现和开采|PASS|七属四级专服验证，同档文字寻脉、采集、重登，独立副本关闭粒子绘制后定位成功。未实现方案草稿中的独立寻脉灯和宗门勘探图。|
|6|MIN-17 灵脉对植物和宗门设施的影响|PASS|触发实际自然生长逻辑和共修阵结算，含模拟玩家隔离。真实玩家共修现场仍为 UNVERIFIED。|

## 构建、安装和证据版本

- [正式 JAR 归档](qa-results/stage11/halo/dreamingofvisitingcoraltrees-1.0.0.jar) SHA-256 `87b2c99a0aca6f8a13a933960b11c59b8a53b4594ff9b1edc0830a4e5ff6f2cb`。执行 `gradlew.bat --offline --no-configuration-cache --console=plain build` 成功，处理资源并生成校验。保留[完整日志](qa-results/stage11/halo/build.log)。编译有弃用 API 提示。Gradle 的普通 `test` 无源码，以下 GameTest 单独执行。本轮未重跑数据生成。
- [四组 GameTest](qa-results/stage11/release-halo/exits.txt) 各自 70/70。另做了[四组新服和客户端两次启动](qa-results/stage11/live-halo/exits.txt)。无依赖、仅 Curios 9.6.1、仅 Jade 15.10.6、同时安装，两次采集后余量均为 108、96，背包矿料 1、2，玩家和戒指身份保持，戒内 23 颗绿宝石。检查过正常关服。实包日志分别见 [无](qa-results/stage11/live-halo/none-read.log)、[Curios](qa-results/stage11/live-halo/curios-read.log)、[Jade](qa-results/stage11/live-halo/jade-read.log)、[双装](qa-results/stage11/live-halo/both-read.log)。此组由隔离探针预置物品和坐标，只用于兼容回归。
- [上次发行候选备份](qa-results/stage11/before-dreamingofvisitingcoraltrees-1.0.0.jar)、[首轮修复](qa-results/stage11/first.jar)、[第二轮修复](qa-results/stage11/final/)分开保留。`build/libs` 为滚动输出，旧报告按归档哈希复核。专服地质扫描、迁移、断线等由含探针的开发运行验证，不能等同于最终包实玩。

## 1　地质回归

1. 种子 9001，旧反例在寒霄 `(-776,177,-1138)` 与幽墟 `(1424,-31,127)`。相邻区块的走向矿脉争同一格。对比[正序打点](qa-results/stage11/trace-forward/survey.log)和[逆序打点](qa-results/stage11/trace-reverse/survey.log)。仅生成期间、未鉴定且符合母岩、群系和标签条件的矿格按注册名仲裁。第一次修复消除了这两格差异，但[第二种子仍差六格](qa-results/stage11/order61027.json)，该次为 FAIL。
2. [追加追踪](qa-results/stage11/extra-forward/survey.log)定位到九霄证席铺面 `(1424,225,-652)` 被穿透，以及归墟 `(2311,-43,992)` 先写玄阴石导致晶核室取消。保护站点铺面，允许启用替代规则的完整矿室优先，保留幽墟矿室例外。仅梦境基础矿处理煤、铁、铜优先序。见 [DreamDeposit](src/main/java/com/example/examplemod/mineral/DreamDeposit.java)、[VoyageSites](src/main/java/com/example/examplemod/quest/VoyageSites.java)和[矿脉标签](src/main/resources/data/dreamingofvisitingcoraltrees/tags/block/minerals/walk_ores.json)。
3. 第二版已测[同序重跑](qa-results/stage11/final/order9001.json)。富矿改动后重新跑八个独立新世界，每档 1,536 个梦境区块和 64 个主世界区块。以下列出每档数量，按世界坐标和完整方块状态比较。限制组使用 `-XX:ActiveProcessorCount=2 -Dmax.bg.threads=1`。没有推断所有种子、异种矿室互相覆盖或任意数据包都无差异。

|种子|区域矿|基础矿|脉心和脉纹|梦境正序对逆序、乱序、限制组的差异|主世界三组差异|
|---|---:|---:|---:|---|---|
|[9001](qa-results/stage11/halo/order9001.json)|52,749|433,141|365|0 / 0 / 0|993 / 327 / 0|
|[61027](qa-results/stage11/halo/order61027.json)|52,626|417,364|310|0 / 0 / 0|181 / 66 / 0|

[富矿改动前的 9001 档](qa-results/stage11/halo/reload-9001.json)与[改动后的 61027 档](qa-results/stage11/halo/reload-61027.json)均从逆序世界复制并正序重载，四组差异均为零。GEO-10 维持 PARTIAL。上述主世界样本未切换模组，不足以归因。后续仍需对照原版和启用模组的同配置重放。

## 2　同档生存

`survivalOwner`，UUID `cbb742cf-f623-3abf-becf-74c4b0ee719d`，种子 `65108896479701`，普通难度、生存、关闭作弊。由[客户端测试脚本](tools/stage9-next/src/main/java/survivalqa/Walk.java)模拟按键、寻路、采掘、背包点击、战斗及已解锁玩家指令。使用过露天岩面查询、客户端已渲染 NPC 查询和地形代码辅助导航。无发物、改境界、跳任务或回滚。实际进度和预置实例分离。

- 早期在 [首轮包](qa-results/stage11/coast.log)及 [483f 包](qa-results/stage11/ridge.log)向清净寺飞行。首次低血量原因缺直接证据。[调息返程](qa-results/stage11/rescue.log)后保存 B-refuge。换正式包后出现夜间怪物、爆炸、箭伤和水底溺水，低生命保护退出后都从当次存档继续。场景日志见[渡口](qa-results/stage11/sunrise.log)、[搭高打坐](qa-results/stage11/shelter.log)、[溺水](qa-results/stage11/roadNorth.log)、[上浮及抵达](qa-results/stage11/roadSwim.log)。水底着陆后脚本原来仍等待灵气，已补上浮操作。飞行遇屋檐反复起降仍属体验风险。
- [钻石镐无法挖灵草方块](qa-results/stage11/bore.log)，需钻石级锹。转回旧矿口，从地表露天岩石侧入。采得原石 202 块和一份云纹灵石矿料。[脉心存档](qa-results/stage11/B-core.zip)逐文件通过 68 项校验。见下文勘探记录。
- 曾误用主世界坐标在梦境寻祭台，未触发仪式。[飞剑在主手时拒绝](qa-results/stage11/recoverAltar.log)。换手后于主世界 `(16,78,3)` 正常仰望和潜行，先[筑基后期](qa-results/stage11/foundation.log)再[金丹初期](qa-results/stage11/golden.log)，原石 202 → 200 → 198。重登金丹初期、修为 1063。[突破截图](qa-results/stage11/piloting/golden-after.png)及[70 文件备份](qa-results/stage11/B-golden.json)。
- 清净寺 `(1704,78,-3879)` [探索登记](qa-results/stage11/roadSwim.log)。[远距离拒交](qa-results/stage11/court.log)，到外庭 `(1717,77,-3858)` 后 [M07 货签 1/2 → 2/2](qa-results/stage11/merchant.log)，[NPC 画面](qa-results/stage11/piloting/merchant-guide.png)。[重登重复提交拒绝](qa-results/stage11/roadRuin.log)。目前只确认探索登记和货签交互，未确认清净寺全套探索奖励。[114 文件存档](qa-results/stage11/B-merchant.zip)留在 NPC 身边。

- [沉城入口](qa-results/stage11/roadQuay.log)落地后走至 `(1461,24,159)`，[M07 完结](qa-results/stage11/recoverStore.log)，取得帆料货签及回执后的口粮记录。值房打开骑缝印时出现[画面和按钮不一致](qa-results/stage11/piloting/recoverStore-screen.png)，首帧正文为骑缝印，按钮显示左针眼、右针眼和袖底回针。工具因未列入允许界面而退出。加入界面支持后再打开，[等待同步后的界面](qa-results/stage11/piloting/recoverSeal-seal.png)可右移两次、合印、读交班令，接着抄录并[完成 M08](qa-results/stage11/recoverSeal.log)，取得原簿副本、未发交班令、返照录。[重登仍是 M09 第一步](qa-results/stage11/rescueArchive.log)。
- 默认 12 圈，清净寺和北行后 `(1720,69,-5699)` 均返回附近未找到草庵，见[第一次](qa-results/stage11/shrine.log)和[第二次](qa-results/stage11/roadClue.log)。[续玩存档](qa-results/stage11/B-north.zip)及[163 文件校验](qa-results/stage11/B-north.json)，金丹初期、修为 1063、生命 22、饱食度 11、原石 198、累计死亡 2。保留真实生存进度。首轮四锚顺序、关帝庙、草庵、后续章节、羽化及终局均未由该角色完成。
- [同种子独立诊断](qa-results/stage11/surveyNorth/survey.log)仅在诊断服扩大至 32 圈，出生点可定位三种古迹，草庵仍无结果。换到距原点 32,000 格的东南西北四处，以模拟玩家独立探测，[四处均验证有效结构起点](qa-results/stage11/surveyFar/survey.log)，有并发加载初期落后 61 刻告警。北侧样本 `[459,-1108]` 对应中心 `(7352,-17720)`，距 B 档北行存点约 1.33 万格。未证明它是最近的草庵，未将诊断坐标计作生存到访。
- 地标可达性 PARTIAL。建议仅在 M09 普通寻址无结果后，按玩家请求逐环扩展，保留异步预算，给出进度和可取消提示。必须核实真实起点才指引，不能自动发奖励或跳过 NPC。首帧按钮呈现 FAIL，建议在试炼类型同步后才启用按钮，并在同一帧根据菜单状态刷新正文和标签。两项先记录方案，未修改主线或试炼判定。

## 3　多人运行

[双客户端专服](qa-results/stage11/net1/server/launch.log)使用独立开发副本，回环连接和和平难度。测试工具预置 37 颗绿宝石和一枚戒指，两端发出存取操作，随后每 300 刻两人各到一个新位置。移动量为 32 格，日志存在对应的移动过快告警。该测试使用早于正式包的源码副本，不计入单人生存，也不代表真实公网环境。

### 两小时长测与高延迟断线

- [服务端统计](qa-results/stage11/net1/results.json)、[甲端](qa-results/stage11/net1/LanA/instance/result.txt)、[乙端](qa-results/stage11/net1/LanB/instance/result.txt)均已核对。01:44:31 至 03:44:31，7,200 秒、144,000 刻、960 次到达、240 个 600 刻窗口。全部窗口两名角色 UUID 不变，绿宝石分别 0 和 37，最后复开戒库为空。03:44:32 完成保存，三进程退出码均为 0。实测为两客户端脚本操作和专服定点加载，未做多小时人工自由玩法。
- 各窗口单刻耗时 P95 为 1.65–5.60 ms，最大单刻 538.51 ms。抽样已用堆 343–936 MiB，首尾十分钟中位数由 487 升至 759 MiB。未做同负载静置和垃圾回收后的基线对比，无法排除持续增长。802 条移动过快告警均为 32 格，与传送步长相符，不能据此断言没有位置回弹。
- 在另一套隔离开发服和两台客户端实例，经[本地延迟脚本](qa-results/stage11/weak.py)为两个方向分别加入 160 ms 延迟。[415 个转发批次](qa-results/stage11/weak1/delay.json)最小单向延迟 160.02 ms，中位 166.24 ms。乙方右键拆分后，[服务器主动断开乙方连接](qa-results/stage11/weak1/server/launch.log)，光标 19、戒库 18。关服后[读取双方玩家文件、戒库和地面实体](qa-results/stage11/reconciled.json)，双方背包 0、戒内 18、地面 19，总数仍为 37。两组均只有一个戒库，持有人、戒指 ID 和检查点一致。核对脚本见 [reconcile.py](qa-results/stage11/reconcile.py)。
- [模拟断线](qa-results/stage11/relogin/relog.log)及[重启](qa-results/stage11/relogin/relog-restart.log)另证 11 在戒内、12 落地，总数 23，原飞剑消失且重登未骑乘。两种断线均存在掉落物被捡走或消失的风险。建议后续为断线光标增加按玩家保管的恢复机制，测试背包满、重登、二次断线及存档回放前，不能判定保管安全。尚未做公网断网、丢包、进程崩溃和多小时高延迟联合测试。

## 4、5　迁移和关服

- 首轮开发服以旧候选世界的副本进行[升级](qa-results/stage11/legacy/upgrade.log)与[再启动](qa-results/stage11/legacy/restart.log)，VoyageC 的梦境位置、羽化初期、师承、功法、法宝、终章签名、六印、同戒 23 颗绿宝石均通过。仍需更早服主备份，核对声望、未知阶段、地标缺失地块和领取去重。不能用新建世界反推历史兼容。
- 61027 四处天然古迹、讲述者补位和 M01 提交后，两次同刻停服和一次延后 100 刻停服，均完成保存。见[同刻一](qa-results/stage11/immediate/anchors.log)、[延后](qa-results/stage11/delayed/anchors.log)、[同刻二](qa-results/stage11/immediate2/anchors.log)。保留旧 A-014，补测真实双端不同退出顺序，若卡住需采集卸载线程栈。

## 6　灵脉与矿质

- [四种子存盘回读](qa-results/stage11/halo/disk.json)共 146,517 个区域矿，十二矿每种四档各选一例，逐个核对 `.mca` 中矿种、纯度和未鉴定状态。极品归墟晶核在种子 43117 的 `(2424,-26,860)`，极品紫雷石在 -71237 的 `(-1076,204,-1096)`。样本覆盖不能替代概率分布检验。
- [天然脉生成](src/main/java/com/example/examplemod/worldgen/dream/NaturalSpiritVeins.java)在新地块生成末期处理匹配矿。采用本轮设计值，地质影响限制为三维 16 格且不超过场域半径，大型、极品的内带按脉臂长度，默认 11、15 格。只读取生成窗口，不读取玩家或运行期索引。按种子、矿种注册名及坐标重新确定最终档位，不择优，重载和放回均不触发。此处使用矿种注册名，未持久化原始 configured feature ID。外带用 `chamber` 权重 650/280/65/5，核心用 `rich_core` 420/400/160/20。若要求整个 28/44/64 格修炼场均生效，仍需扩展生成窗口并重新复验。
- [独立 Python 复算](qa-results/stage11/check_halo.py)对比[61027](qa-results/stage11/halo/verified-61027.json)和[9001](qa-results/stage11/halo/verified-9001.json)。177 格中 28 格内带，149 格外带，116 格跨区块，82 格较之前改变档位，预测差异 0。余下 105,198 格区域矿未改动，矿位、脉心、脉纹未改动。权重边界由 [GameTest](src/main/java/com/example/examplemod/mineral/OreQualityGameTests.java) 穷举。
- **MIN-15 的设计差异。** [原设计第 51、60 行](docs/梦墟问道/六区资源成长与探索实施方案.md#L51)要求由种子、矿床 ID 和位置一次确定品位。[首次写矿](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L150)已调用 `sample`，随后 [enrich](src/main/java/com/example/examplemod/mineral/DreamDeposit.java#L116) 对符合条件的矿换用方块注册名再调用 `sample`。复算一致证明当前算法稳定，不能证明符合单次抽样。建议生成时保留矿床来源及归属，等候选脉和矿室冲突解决后用同一矿床 ID 一次取档。加入同矿不同矿床 ID、跨区块、生成中断重载和旧档不变的用例。先核对 16 格界限，不在本轮扩大生成窗口。
- 新增文字勘测，手持紫水晶碎片用 `/lingmai`，仅在 96 格内查询已加载、完整核心，返回方位、高差和每 8 格的距离区间。进入有效场才给精确位置。无粒子依赖。生存测试从[渡口](qa-results/stage11/bearing.log)开始，先遇工具限制，改从[已知露头](qa-results/stage11/quarry.log)向下挖至 [Y=60](qa-results/stage11/descend.log)，沿[东南同高 32 格内](qa-results/stage11/seam.log)抵达[首次精确读数](qa-results/stage11/nearcore.log)。全程未用核心扫描或预设脉心坐标。最低粒子设置为 `MINIMAL`，并未禁用客户端全部粒子绘制。在 `(-53,60,87)` 仰视 `(-53,63,87)` 的普通灵脉，潜行执行 `/lingmai collect`，[采集](qa-results/stage11/draw.log)后 120 → 108，[重登](qa-results/stage11/returnCore.log)仍为 108，背包一份矿料。[截图](qa-results/stage11/piloting/returnCore-persisted.png)。
- **关闭粒子绘制后重新定位 PASS。** 在 B-core 的独立副本中使用同一 JAR，通过[仅测试客户端加载的探针](qa-results/stage11/darkHost/src/main/java/survivalqa/probe/NoParticles.java)在 `ParticleEngine.render` 入口取消绘制。先[沿原矿道退至场外](qa-results/stage11/darkRetreat.log)并存盘。再次启动后[输入路线](qa-results/stage11/darkFind.route)只有选择紫水晶、执行勘测和结束。[客户端脚本](qa-results/stage11/darkHost/src/main/java/survivalqa/Walk.java)根据实际聊天回执移动和采掘。起点 `(-81,60,78)` 读到[东南 32 格内](qa-results/stage11/dark/darkFind-step1.png)，`(-71,60,88)` 读到[东 24 格内](qa-results/stage11/dark/darkFind-step2.png)，在 `(-65,60,88)` 读到精确坐标。最终准星命中 `(-53,63,87)` 的普通脉心，最后取证时已取消 2,976 次绘制调用。[完整日志](qa-results/stage11/darkFind.log)与[命中截图](qa-results/stage11/dark/darkFind-proof.png)可交叉核对。存量 108/120，此次只定位，没有再次采集，未把副本进度并入 B-north。
- [药草](src/main/java/com/example/examplemod/exploration/MedicinePatch.java)基础成熟未命中时，匹配最强有效场可多一次 5/10/15/20% 的成长机会，储量不变。四档各 200 次，额外成熟分别 14、20、30、38。见[前三档](qa-results/stage11/vein/trial4/herbs/herbs.log)及[极品](qa-results/stage11/vein/trial4/supreme/supreme.log)。
- [共修阵](src/main/java/com/example/examplemod/arts/Formations.java)沿用磁石和镇潮阵盘。拜师后站在灵脉内磁石上，手持阵盘用 `/zhen school`，消耗 8 灵气。阵主在场时同门落地潜行每 40 刻按人扣 1 储量。统一使用世界时间，个人聚灵阵优先，同刻去重。模拟三名玩家，阵主重登后仍有效，阵主和同门各扣 1，异宗与同刻重入不扣。个人阵扣 1，耗竭无共修收益，拆阵后清除。[第二轮失败](qa-results/stage11/vein/trial2/herbs/herbs.log)漏计首次布阵委托 +12，已在测试里单独断言，并以布阵后为基线。为隔离分支，探针清除测试角色当刻标记并预扣至耗尽。见[第三轮](qa-results/stage11/vein/trial3/herbs/herbs.log)及[末轮四组汇总](qa-results/stage11/halo/test_halo.txt)。共修阵的玩法和具体计费是本轮选定的实现方式。

## 发布判定与后续顺序

本轮对 9 个编号给出增量判定。4 项 PASS（GEO-09、MIN-14、MIN-16、MIN-17），5 项 PARTIAL（OPS-07、OPS-10、OPS-05、OPS-06、MIN-15）。原 31 项遗留中其余 22 项保留在[冻结清单](REMAINING_ISSUES.md)，原清单仍有 27 项未通过。新发现的试炼按钮显示错误单独记为 FAIL。

1. 先解决生存 M09 在大范围无命中时的引导，复测首帧按钮，再从 B-north 继续草庵及后续五章。按正常流程先取得守阵见证和献核记录、羽化印记，再尝试羽化。继续记录终局试炼和奖励，禁止把模拟测试当作同角色通关。
2. 对断线光标掉落、堆趋势和移动告警分别做重连、相同负载静置、非探针移动对照。保留原始存档以便核对。
3. 取得更早真实整服备份后在副本做升级与二次重启。继续补测曾卡住的四锚关服时序。所有待验证子项仍按原门槛验收。
4. 按第 6 节修正 MIN-15 的矿床来源和抽样时点后，重新构建并复跑双种子四种顺序、加工、重载和四组依赖矩阵。
