# 现有代码复用清单

## 建筑定位和生成

| 文件或符号 | 可复用内容 | 使用边界 |
|---|---|---|
| `worldgen/GuandiStructure.java`、`KaiyuanStructure.java`、`QingjingStructure.java`、`CaoanStructure.java` | 现有结构注册、地形检查、结构起点 | 只读定位，不改生成条件 |
| `worldgen/*Piece.java` | `Precinct` 实现、蓝图原点、紧凑和原始尺寸判断 | Boss 只调用公开接口，不复制地形修整 |
| `heritage/Precinct.java` | `blueprintOrigin()`、`point()`、`interior()` | 作为 Boss 位置和竞技场范围的统一坐标来源 |
| `heritage/Landmark.java` | 四座遗址的稳定枚举、缓存点和宝库点 | 作为 Boss 站点键，不新增主世界锚点 |
| `cloudcompass/CompassExploration.java` | 通过现有 `StructureStart` 识别遗址 | Boss 激活前确认玩家确实位于现有遗址 |
| `heritage/SiteCaches.java` | 区块附件、一次性设施安装和宝箱定位 | 不重装宝箱，不替换既有宝箱奖励 |

## 实体、AI 和 Boss UI

| 文件或符号 | 可复用内容 | 使用边界 |
|---|---|---|
| `cultivation/RealmCombat.java` | `DeferredRegister<EntityType<?>>`、属性注册、实体事件总线写法 | 新建独立 Boss 注册器，避免把 Boss 塞进修炼模块 |
| `cultivation/RealmGuardian.java` | `ServerBossEvent`、观察者管理、阶段计算、施法前摇和恢复窗口 | 提取通用模式，不能直接继承其武器和 Vindicator 语义 |
| `exploration/SanctuaryBattle.java` | 范围内玩家、固定 telegraph 中心、参与者命中记录、离场清理 | 奖励逻辑改走四站点共享认领，不复用远征站点条件 |
| `heritage/SiteGuide.java` | 现有四站点实体、限制区、交互菜单和持久化 home | 作为 Boss 开启入口，不创建第四套 NPC |
| `sect/SectResident.java` | 近战目标选择和限制区 AI | 仅复用目标选择写法 |

## 奖励、任务和持久化

| 文件或符号 | 可复用内容 | 使用边界 |
|---|---|---|
| `heritage/Journal.java` | 玩家模组 CompoundTag、幂等 `mark()` | 建议写入 `boss.<site>.cleared` 和 `boss.<site>.rewarded` |
| `heritage/DaoJournal.java` | 站点进度缓存、登录和重生刷新 | 只有需要 UI 快速读取时再增加位，不改变现有条目位含义 |
| `heritage/RelicClaims.java` | 四站点目标物品映射、世界收据、背包满处理、原子保存 | Boss 和宝箱共享一次性认领，避免重复奖励 |
| `quest/Ledger.java`、`quest/StoryJournal.java` | `DreamVoyage` 任务簿、登录恢复和交互命令 | Boss 清除状态不要混入主线任务步骤，除非产品明确要求任务绑定 |
| `relic/Relics.java`、`RelicState.java` | 附件序列化、数据驱动能力和玩家状态 | 四件目标物品不注册到此遗物系统 |
| `Abodes`、`CompassData`、`SectVacancies`、`RingVaults` | 世界级 `SavedData` 使用范例 | 只有需要跨实体协调时才新增 Boss SavedData |

## 模型、动画和粒子

| 文件或符号 | 可复用内容 | 使用边界 |
|---|---|---|
| `heritage/GuideRenderer.java` | HumanoidModel、LayerDefinition、站点部件 | Boss 第一版使用原版模型体系 |
| `sect/SectRenderer.java` | 变体贴图、站点和职业渲染器注册 | 可作为四 Boss 变体渲染器模板 |
| `ManiTorchParticles.java` | 客户端粒子 provider、手持物品发射器、粒子生命周期 | 可复用粒子实现，不把 Boss 服务器逻辑放入客户端类 |
| `technique/TechniqueVisuals.java` | SimpleParticleType 注册和服务端环形粒子 | 可作为技能粒子注册模板 |
| `GoldenBellRenderer.java` | 半透明球壳、环线和渲染阶段 | 只复用渲染技术，不耦合开元佛珠开关状态 |
| `WeaponLightning.java` | 物品局部空间闪电带 | 仅当 Boss 视觉需要类似效果时复用算法 |

## 可选依赖

| 文件或配置 | 可复用内容 | 备注 |
|---|---|---|
| `build.gradle` | Curios `compileOnly` 依赖 | 已有，不新增硬依赖 |
| `neoforge.mods.toml` | Curios optional 依赖声明 | 已有，Boss 不依赖 Curios 才能战斗 |
| `HijabCurios.java`、`HijabAura.java` | `ModList` 运行时判断和 Curios head 槽位读取 | 可作为可选槽位兼容模板 |
| Jade | 当前无可复用代码 | 后续必须隔离集成并保持未安装时无类加载错误 |

