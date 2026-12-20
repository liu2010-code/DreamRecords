# 四大器灵 Boss 开发计划

## 阶段 0 审计结论

审计范围覆盖 `src/main/java`、`src/main/resources`、Gradle 配置和现有探索奖励链路。当前没有修改游戏代码，也没有改动建筑 NBT、数据包或资源。

项目已经具备以下基础。

- 四座建筑均有独立的 NeoForge `Structure` 与 `StructurePiece` 实现。
- 四座建筑均通过现有世界生成数据包进入主世界，不需要重新制作结构。
- 四件目标奖励物品已经注册，均有现成功能和资源。
- 已有 `ServerBossEvent`、生命值阶段、战斗遥测和参与者奖励的示例。
- 已有遗址识别、讲述者实体、宝箱安装、玩家任务簿和一次性奖励持久化。
- 当前没有四 Boss 通用实体、通用技能调度器、专用 Boss 模型或动画框架。

## 1. 现有建筑与生成方式

| 遗址 | 结构注册 ID | 主要代码 | 结构资源 | 生成方式 | 现有定位数据 |
|---|---|---|---|---|---|
| 关帝庙 | `dreamingofvisitingcoraltrees:guandi_temple` | `worldgen/GuandiStructure.java`、`GuandiPiece.java` | `data/dreamingofvisitingcoraltrees/structure/guandi` | `random_spread`，间距 24，分离 20。代码会检查村庄或掠夺者前哨锚点、地形和其他结构间距 | `Landmark.GUANDI`，`Precinct.blueprintOrigin()`，`containsCompassVisitor()` |
| 开元寺 | `dreamingofvisitingcoraltrees:kaiyuan_temple` | `worldgen/KaiyuanStructure.java`、`KaiyuanPiece.java` | `data/dreamingofvisitingcoraltrees/structure/kaiyuan` | `random_spread`，间距 72，分离 32，并避开村庄九区块 | `Landmark.KAIYUAN`，同一 `Precinct` 接口 |
| 清净寺 | `dreamingofvisitingcoraltrees:qingjing_mosque` | `worldgen/QingjingStructure.java`、`QingjingPiece.java` | `data/dreamingofvisitingcoraltrees/structure/qingjing` | `random_spread`，间距 32，分离 16，并使用 `qingjing_avoids` 结构集标签 | `Landmark.QINGJING`，同一 `Precinct` 接口 |
| 草庵 | `dreamingofvisitingcoraltrees:caoan` | `worldgen/CaoanStructure.java`、`CaoanPiece.java` | `data/dreamingofvisitingcoraltrees/structure/caoan` | `random_spread`，间距 32，分离 12。代码会检查山地肩部、坡度和高度 | `Landmark.CAOAN`，同一 `Precinct` 接口 |

结构资源现状如下。

- 原始结构 NBT 数量分别为关帝庙 81、开元寺 72、清净寺 40、草庵 25。
- 紧凑结构 NBT 数量分别为关帝庙 25、开元寺 25、清净寺 20、草庵 12。
- `SiteScale` 保留原始蓝图坐标，并把紧凑版本压到约 160 格的本地宽度。已存档的旧结构会根据包围盒尺寸继续使用原始瓦片。
- 结构 JSON 均使用 `top_layer_modification`，地形修整和分片放置由对应 `StructurePiece.postProcess()` 完成。
- `CompassExploration` 每 20 tick 检查玩家脚下的现有结构起点，调用 `SiteCaches.prepare()` 安装讲述者和遗址宝箱。Boss 应接入这条识别链路，不应新建主世界锚点或替换结构 NBT。

## 2. 四件目标奖励物品

| 目标奖励 | 现有物品 ID | 注册位置 | 当前功能 | 当前探索奖励来源 |
|---|---|---|---|---|
| 青誓·偃月器灵奖励青龙偃月刀 | `dreamingofvisitingcoraltrees:qinglong_yanyuedao` | `Dreamingofvisitingcoraltrees.QINGLONG_YANYUEDAO` | `QinglongBladeItem`。下界合金剑基础，攻击加成 25，扩大横扫命中盒和交互距离，固定最低耐久附魔 III，挥砍和命中会使持有者短暂虚弱，晶体攻击会施加破甲效果 | `RelicClaims.relic(Landmark.GUANDI)` |
| 莲华·照心器灵奖励开元佛珠 | `dreamingofvisitingcoraltrees:kaiyuan_prayer_bead` | `Dreamingofvisitingcoraltrees.KAIYUAN_PRAYER_BEAD` | `KaiyuanPrayerBeadItem`。右键切换 `GoldenBell.ACTIVE`，启用金色护罩，清除有害效果并排斥范围内生物。`GoldenBell` 还拦截来自生物的伤害、投射物、传送和部分爆炸 | `RelicClaims.relic(Landmark.KAIYUAN)` |
| 清辉·守界器灵奖励清净头巾 | `dreamingofvisitingcoraltrees:teal_hijab` | `Dreamingofvisitingcoraltrees.TEAL_HIJAB` | `TealHijabItem`。可装备头部。`HijabAura` 在半径 10 格内把敌对生物设为无 AI，并在离开范围后恢复。Curios 存在时也可从 `head` 槽位生效 | `RelicClaims.relic(Landmark.QINGJING)` |
| 明寂·燃灯器灵奖励摩尼火炬 | `dreamingofvisitingcoraltrees:wisp_torch` | `Dreamingofvisitingcoraltrees.WISP_TORCH` | 普通注册物品。`WispTorchEffects` 为持有者提供动态光源，并每 5 tick 点燃半径 10 格内的生物。客户端使用 `ManiTorchParticles` 发射火焰和火星 | `RelicClaims.relic(Landmark.CAOAN)` |

这些物品是普通物品注册项，不属于 `relic` 数据包注册表。当前独立的遗物系统包含七个数据驱动遗物和 `RelicVessel`，不能把四件目标物品再次注册为遗物或新物品。

### 奖励一致性建议

推荐 Boss 击败后调用现有 `RelicClaims` 的同一站点认领逻辑，或者抽出等价的共享认领服务。这样每座遗址的宝物只会在宝箱和 Boss 两条路径中成功发放一次，保留现有 `Journal` 标记、世界文件收据和集成服原子保存行为。Boss 重试只更新战斗状态，不重复发放。

如果产品要求宝箱和 Boss 各发一件，需要先明确这是有意的双份奖励，再设计第二个独立奖励键。当前计划不引入第二份奖励。

## 3. 当前实体、AI 和 Boss UI 架构

### 实体注册

实体注册分散在多个 `DeferredRegister<EntityType<?>>` 中。

- `RealmCombat` 注册 `sword_flight` 和 `realm_guardian`。
- `DreamGate` 注册不可保存的 `dream_gate`。
- `SiteGuide` 为四座遗址注册四个讲述者实体。
- `FerryActor` 注册两个不可保存的任务演员。
- `SectResident` 为宗门驻地注册居民实体。

Boss 开发建议新增一个独立的 `BossEntities` 注册器，并注册一个可保存的 `artifact_spirit_boss` 类型。站点、变体、阶段、冷却和绑定结构起点写入实体持久化数据。四个站点共享实体类型可以减少属性、AI 和网络同步重复，客户端根据站点变体选择皮肤和模型。若后续需要完全不同的碰撞体，再拆为四个实体类型。

### AI 与技能

- `SiteGuide` 使用 `FloatGoal`、`MoveTowardsRestrictionGoal`、随机漫步、注视和关帝专用近战目标。
- `SectResident` 使用近战、限制区移动、注视和 `NearestAttackableTargetGoal`。
- `RealmGuardian` 继承 `Vindicator`，在 `customServerAiStep()` 中维护延迟、施法、恢复、环形预警和近战门控。
- `SanctuaryBattle` 通过事件监听和实体持久化数据维护战斗范围、参与者、脉冲 telegraph、掉落奖励和离场清理。

没有发现共享的 Boss 技能调度器或通用阶段控制器。建议提取一个只负责计时和阶段切换的服务，把各站点技能实现为独立策略。不要直接复制四份 `customServerAiStep()`。

### Boss 血条与阶段

当前确实已有 Boss 血条和阶段示例。

- `RealmGuardian` 持有 `ServerBossEvent`，在 `startSeenByPlayer` 和 `stopSeenByPlayer` 管理观察者。阶段由生命值比例计算为三段，血条名称和进度每 tick 更新。
- `SanctuaryBattle` 为高等级远征守卫建立 `WeakHashMap<Mob, ServerBossEvent>`，按玩家和祭坛范围动态加入血条观察者。深渊守卫通过持久化标签切换内外脉冲。

两者都不是全局通用系统。新 Boss 应保留血条观察者按范围更新的方式，并把阶段写入实体数据或由生命值稳定推导。不能依赖 `WeakHashMap` 保存跨重载的战斗状态。

## 4. 任务、奖励和持久化现状

- `Journal` 把玩家站点进度写入 `Player.PERSISTED_NBT_TAG` 下的模组 CompoundTag。
- `DaoJournal` 将站点条目压缩为附件位图，并在登录和重生时刷新。`Landmark` 已包含四座目标建筑。
- `Ledger` 把 `DreamVoyage` 任务状态存进同一玩家任务簿。`StoryJournal` 提供任务查看、移动、交互和重登恢复。
- `RelicClaims` 使用世界 `data/<modid>_claims/<site>.dat` 收据、玩家 `Journal` 标记和强制保存，解决宝物发放、掉线和集成服 host 镜像的一致性。
- `SiteCaches` 使用区块附件 `precinct_fixtures` 保证讲述者和宝箱只安装一次。
- 工程中还有 `Abodes`、`CompassData`、`SectVacancies`、`RingVaults` 等 `SavedData`，但没有 Boss 专用的 `SavedData`。

建议把每站点一次性击败状态放入 `Journal`，把当前战斗实例、绑定结构原点和阶段放入 Boss 实体持久化数据。只有当设计需要一个跨实体、跨区块的队伍战斗协调器时，才新增世界级 `SavedData`。奖励发放继续复用 `RelicClaims` 的幂等逻辑。

## 5. 模型、动画和粒子框架

- 没有 GeckoLib、动画控制器或通用骨骼动画框架。
- `GuideRenderer` 和 `SectRenderer` 使用原版 `HumanoidModel`、`LayerDefinition` 和 `CubeListBuilder` 添加帽子、胡须、灯、念珠等部件。
- 客户端通过 `DreamingofvisitingcoraltreesClient` 注册实体渲染器、物品姿态、粒子 provider 和自定义渲染事件。
- `ManiTorchParticles` 提供 `mani_spark` 和 `mani_flame` 两种粒子。`TechniqueVisuals` 和 `RelicAssets` 提供可复用的简单粒子注册模式。
- `GoldenBellRenderer` 和 `GoldenGateRenderer` 展示了透明球壳、闪电带和 `RenderLevelStageEvent` 自定义渲染模式。

推荐第一版 Boss 使用原版 `HumanoidModel` 加自定义部件、实体贴图、简单粒子和 `ServerBossEvent`。暂不引入新的动画库。需要复杂动画时再单独评估客户端依赖和服务器隔离。

## 6. 推荐实现架构

1. 通过现有 `SiteGuide` 菜单或站点内既有交互点开启挑战。开启条件读取 `Landmark` 和 `Journal`，不新增方块、结构、主世界锚点或新的生成数据。
2. 由 `BossEntities` 注册一个可保存的 `artifact_spirit_boss`。实体持有站点变体、结构起点、当前阶段、技能计时、参与者 UUID 和奖励状态。
3. 用一个 `ArtifactSpiritBoss` 基类复用目标选择、限制范围、重载恢复、Boss 血条和参与者清理。四个站点只提供属性、技能策略、颜色、名称和粒子配置。
4. 复用 `Precinct` 的 `blueprintOrigin()`、`Landmark.point()` 和 `interior()` 检查 Boss 位置与玩家范围。结构不存在或位置不在现有遗址内时，不生成 Boss。
5. 阶段切换使用稳定的生命值阈值，并在切换瞬间执行一次技能初始化和提示。不要让每 tick 重复触发阶段技能。
6. 击败时先写入玩家完成标记，再通过共享认领逻辑发放对应既有物品。背包满、掉线和重复击败必须保持幂等。
7. 为服务器增加实体重载、多人参与、离场清理、奖励重试和结构定位 GameTest。客户端再增加模型、粒子和渲染手测。

## 7. 阶段 0 的明确边界

- 不重新制作或替换四座建筑结构文件。
- 不新增其他主世界锚点。
- 不重复注册四件目标物品。
- 不改写现有 `RelicClaims`、宝箱、任务簿和探索奖励行为。
- Curios 保持可选并继续用 `ModList` 运行时判断。
- Jade 当前没有依赖、代码引用或集成资源。后续若加入信息提示，必须使用可选集成并在未安装 Jade 时完全跳过。

