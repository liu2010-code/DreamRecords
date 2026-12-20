# 四大器灵 Boss 技术风险清单

| 风险 | 级别 | 现状依据 | 缓解措施 |
|---|---|---|---|
| 宝箱和 Boss 重复发放同一件物品 | 高 | `RelicClaims` 已把四件物品绑定到四座 `Landmark` | 两条路径共享一次性认领。沿用 `Journal` 和世界收据，不直接 `spawnAtLocation` |
| Boss 生成在结构外或旧结构版本错误位置 | 高 | 结构同时有原始和紧凑瓦片，`Precinct` 已处理两种坐标 | 保存 `StructureStart` 推导出的原点和 `originalSize`，生成前检查 `interior()` 和结构起点 |
| Boss 实体重载后血条和阶段丢失 | 高 | `SanctuaryBattle` 的血条映射是 `WeakHashMap`，不持久化 | 阶段、站点、技能计时和绑定原点写入实体 NBT。血条观察者每 tick 从实体状态重建 |
| 多人同时挑战导致奖励署名或重复结算 | 高 | 远征系统按命中玩家记录参与者，遗址奖励按附近玩家结算 | Boss 使用攻击参与者 UUID 集合，死亡只执行一次结算，奖励逐玩家走幂等认领 |
| 玩家离开遗址后 Boss 继续在世界中游荡 | 中 | 现有讲述者和远征守卫都有限制区或离场清理 | 绑定 `Precinct` 范围，离开超时后回位、暂停或消散。规则需在设计阶段固定 |
| GoldenBell、HijabAura 对 Boss 产生全局控制效果 | 高 | 两者按 `Mob`、`Enemy` 和玩家范围处理，可能影响新 Boss | 明确 Boss 是否可被护罩排斥、无 AI 或伤害免疫。必要时使用 Boss 标签或事件白名单 |
| WispTorch 点燃逻辑对 Boss 造成过强持续伤害 | 中 | `WispTorchEffects` 每 5 tick 点燃半径 10 格生物 | 先定义 Boss 的 `fireImmune`、燃烧伤害和阶段抗性，再复用摩尼火焰视觉 |
| Qinglong 破甲混入 Boss 防御计算 | 中 | `QinglongArmorMixin` 在生物护甲吸收前施加 `ARMOR_REND` | Boss 的护甲和破甲交互应写入平衡测试，不要通过移除 Mixin 绕过现有武器功能 |
| 结构生成和 Boss 激活时区块未加载 | 中 | `SiteCaches.prepare()` 已检查区块可用性 | 激活前要求结构起点、出生点和附近玩家区块已加载。避免后台强制加载大量区块 |
| 服务器端误加载客户端模型或 Curios 渲染器 | 高 | 客户端入口已独立，但 Curios 渲染器是客户端类 | Boss 共用实体逻辑和客户端渲染注册分离，Curios 代码继续只在客户端注册 |
| Jade 集成造成缺失依赖崩溃 | 中 | 当前项目没有 Jade 依赖或引用 | 先不集成。未来使用独立可选类和 `ModList` 判断，禁止公共类直接引用 Jade 类型 |
| 没有动画框架导致视觉范围膨胀 | 中 | 当前没有 GeckoLib 或动画控制器 | 第一版限定 HumanoidModel、部件旋转、粒子和血条。复杂动画单独立项 |
| 结构原点坐标和 `Landmark.point()` 被重复定义 | 高 | 四座遗址已经有稳定 `Landmark` 点位 | Boss 只从 `Precinct` 和 `Landmark` 取位置，不在 Boss 类中写第二份坐标表 |
| 既有任务簿被 Boss 状态覆盖 | 中 | `Ledger` 与 `Journal` 共用玩家 CompoundTag | Boss 使用独立命名空间键，不改 `DreamVoyage` 的主线步骤和奖励字段 |
| 世界收据、玩家数据和背包写入不一致 | 高 | `RelicClaims` 已专门处理集成服 host 镜像和原子保存 | 不新写简化奖励代码。复用或抽取 `RelicClaims` 的事务边界 |
| Boss 死亡掉落和原版掉落重复 | 中 | `RealmGuardian` 直接 `spawnAtLocation`，远征守卫使用事件奖励 | Boss 奖励集中在一次死亡处理器中，关闭目标物品的普通掉落，测试死亡事件只触发一次 |

