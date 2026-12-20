# 阶段 6 · 特殊修仙任务交付报告

2026-12-12　｜　Minecraft 1.21.1　｜　NeoForge 21.1.267　｜　JDK 21

**已按确认方案实现羽化献核和守阵轮值。** 构建成功，67 项必测 GameTest 全部通过。专服完成了五章、六域、轮值、献核、突破失败重试和重启续做。旧羽化角色在独立副本中补做成功，保留原境界与署名。尚未测量无辅助生存耗时或进行真人联机试玩。

[模组成品](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) · [SHA-256](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar.sha256) · [玩家操作指南](docs/梦墟问道/任务系统游玩说明.md#归墟交班) · [突破说明](docs/realm-combat.md)

## 任务入口与成长路线

依据[需求矩阵 EXP-09](REQUIREMENT_TRACEABILITY.md#L123)、[整改路线 EXP-09](REMEDIATION_ROADMAP.md#L82)、[六区实施方案](docs/梦墟问道/六区资源成长与探索实施方案.md#L94)和本阶段确认的方案实施。两项任务独立于 M01–M15、S01–S04 和 H01–H03。主线任务簿新增「归墟交班」入口，原来的章节、前置、协作及三结局条件均未改动。

1. 进入婴变后期，取得前五印。持潮灯草在归墟六印镇潮坛完成试炼。保留原六域首通与重复奖励，首通已有两核，交班不额外发放首通晶核。
2. 打开 `/mengxu` 点「归墟交班」，或输入 `/specialquest status` 查看个人进度、阵脚与材料。持镇潮阵盘右击磁石，阅读前班守潮者的交班记录，在聊天栏接班或接取献核。也可在坛旁执行 `/specialquest guard start` 和 `/specialquest yuhua start`。无需入宗或先完成结局。
3. 按照终阵图完成守潮，获得永久守阵见证。可将补阵、引渡穿插进行。三项齐全后，持阵盘回本坛右击磁石并确认，每轮合领一核。领完才可主动开启下一轮。
4. 催动归墟羽化宝印，取得 `FirstAscension`。主手持精制归墟晶核潜行右击阵心磁石，确认献核。若自己制作宝印，[原配方](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/minerals/ascension_seal.json)消耗两核，另献一核，首通加一次完整轮值正好提供三核。
5. `/cultivation` 显示羽化条件。仅婴变后期升羽化初期需要见证、催印和献核三条记录。缺项时开坛不扣祭材，实际晋升时复核。若四秒仪式中断，普通祭材按原规则消耗，三条记录保留。重试无需再献核。

## 实际目标与结算

| 任务 | 服务端核验 | 结果 |
|---|---|---|
| 羽化献核 | 已接取，完成归墟首通，具备见证和印记。原坛确认时核验主手精材 `abyss_core`，不限纯度，不收矿料 | 每人只扣一枚，增加 1200 修为，恢复 12 灵气且不超过上限。无额外宝印，保留催印行为的独立意义 |
| 补阵 | 持阵盘按东、西顺序检查磨制玄武岩。回磁石时复核两处阵脚及主手一叠至少两枚 `yin_stone` | 确认后扣两枚玄阴石，登记本轮补阵 |
| 引渡 | 持 `tide_bloom` 潜行依次右击候渡台、系绳桩、报标台深色橡木木板。三点 X 为 2408、2417、2440，Y=48，Z=907 | 逐站记录，末站扣一株潮灯草。重复点击、逆序均不多扣。主线候渡台位置保持不变 |
| 守潮 | 在本坛磁石上持阵盘执行 `/zhen guard`。只计算本人在该阵有效范围内的在线刻数。每满 600 刻持阵盘依次点北、东、南阵脚 | 第三次报标登记个人见证和本轮守潮。离阵、阵法失效、下线暂停。东阵脚两项同时可用时，一次点击只记报标，再点才记检查 |
| 合领 | 已补阵、引渡三站、守潮三段，持阵盘在绑定的磁石确认 | 一枚晶核，优先合并同组件堆叠。背包满保留待领，不落地，不清空进度 |

读取 [abyss.nbt](src/main/resources/data/dreamingofvisitingcoraltrees/structure/expeditions/abyss.nbt) 后核对了模板和生成坐标。首坛磁石为 `(2328,41,1032)`，原代码检查了地面 Y=40。四个阵脚位于地面东西南北各五格。按 `Sanctuary.ABYSS.center` 解析周期祭坛，每轮绑定接班地点。引渡使用 `VoyageSites` 生成的固定栈桥。交班记录和终阵图通过任务簿文本展示，交互依托真实磁石、守阵和物品。

## 存档与防重

- `Journal.pages` 将记录保存在本人持久 NBT。`special.yuhua.started`、`special.yuhua.claimed`、`special.guard.witness`、`FirstAscension` 继续读取原键。`special.duty` 保存版本、轮次、已领轮次、阵基、已查阵脚、补阵交付、引渡站数、报标段数和本段刻数。队伍协作不代交、不代领。
- 首次接新版轮值时，旧 `special.guard.started` 为真且未领的有效报标折算为最多两段。旧奖励不补发，已有见证、已献核和已羽化境界均保留。旧羽化角色可自愿补做，境界内部晋阶无需回补。
- 确认链接只对发起玩家当前连接生效。每次生成随机标识，30 秒有效，确认时复核存活、非旁观、维度、方块、交互距离、轮次、槽位、物品组件及数量。取消、离坛、换手、重登或已用链接不能结算。持久进度保留，需重新右击取得确认链接。扣材、记账和发奖由服务端线程串行执行。测试覆盖正常保存与重启，未模拟进程异常退出或存档回滚。

## 验证结果

| 结果 | 实测范围与证据 |
|---|---|
| 通过 | [构建](build/special-quests/build.log) 与 [67 项必测 GameTest](build/special-quests/tests-final.log)。逐项移除羽化所需三条记录，直接晋升均被拒绝，修为和灵气未变化 |
| 通过 | [五章专服](build/special-quests/story.log) 与 [重启](build/special-quests/restart.log)。四师承、三结局、双人协作、隐藏任务、署名与回访 |
| 通过 | [六域和特殊任务专服](build/special-quests/final/quest.log)。同一已署名角色先修至婴变后期，六域实际召唤并首通，分别完成三项交付，合领一核，按配方取得并催动宝印，献核，故意中断仪式后成功重试。任务前后主线账本除原有布阵百艺委托外一致 |
| 通过 | 同次专服验证双人同坛进度隔离、第二座周期祭坛拒绝异坛推进、重登、死亡重生、阵外暂停、提前报标、重复和错序引渡、缺料、满包、取消、换手、离坛、跨玩家确认、旧轮次重放及重复提交 |
| 通过 | [第二轮重启续做](build/special-quests/final/restart.log)。已领第一轮，第二轮累计 173 刻时关服。重启后重新布阵，追加 427 刻，首段正常报标，旧献核和已接轮值不能重领 |
| 通过 | 从 `build/final-acceptance/story-world/world` 复制历史羽化初期角色。完成[旧档补做](build/special-quests/legacy-final/quest.log)和[再次重启](build/special-quests/legacy-final/restart.log)，核对签名、境界、扣三核、见证和献核去重。原存档未修改 |

**验证边界**　专服使用种子 61027 的独立测试世界和历史存档副本。测试玩家通过模拟连接发送交互，读取服务端聊天确认链接并执行。测试加速打坐、守阵计时和守关战，直接定位目标，预置部分材料和工具。未运行图形客户端或真人长时联机，未验证草案的每轮 30–45 分钟目标。守潮固定累计 1800 个有效刻，20 TPS 下约 90 秒，备料玩家可能明显快于草案目标。

## 实现与复测入口

- [SpecialQuests](src/main/java/com/example/examplemod/quest/SpecialQuests.java) 处理接取、状态、确认和献核。[GuardDuty](src/main/java/com/example/examplemod/quest/GuardDuty.java) 处理轮值目标和合领。[StoryJournal](src/main/java/com/example/examplemod/quest/StoryJournal.java) 增加入口。
- [Expeditions](src/main/java/com/example/examplemod/exploration/Expeditions.java) 统一分流磁石操作。[Formations](src/main/java/com/example/examplemod/arts/Formations.java) 提供个人有效守阵判定。`Rank`、`CultivationCommands`、`BreakthroughRitual`、`Cultivation` 分别负责境界判断、条件展示、开坛检查和晋升复核。
- [专服测试](tools/expedition-qa/java/SpecialQuestAudit.java) 由 [ExpeditionAudit](tools/expedition-qa/java/ExpeditionAudit.java) 调用。通过 `tools/expedition-qa/init.gradle` 在隔离目录运行两次 `runServer` 可验证新档与重启。在带有已署名 VoyageC 的测试副本目录放置 `continue-voyage` 可衔接五章。专服测试会修改测试世界并停服，请只用副本。
- 调整了 `CultivationGameTests` 的三项门槛断言。御剑、法宝与独立战斗测试通过 `GameTestPlayers.ascensionRecords` 准备后期角色。六域专服主测试实际完成任务，不使用该准备方法。本轮未重跑独立图形战斗脚本。

成品 SHA-256 为 `f1ddf8d7378548af2191934d319577b59ae84c9a80e33d5a9c4b50e8b186414d`。
