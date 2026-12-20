# BOSS_LIANHUA_REPORT

## 实现范围

已在公共 Boss 框架上新增 `KaiyuanBoss`，对应开元寺 `KAIYUAN` 地标和开元佛珠奖励。青誓·偃月器灵的源码未修改。

## 战斗实现

- 第一阶段 `lotus_cycle` 按服务端 tick 计算三种同心莲台范围。粒子、范围伤害和安全区由服务端决定，玩家可通过范围差异观察安全位置。
- 第二阶段 `mirror_reveal` 每次生成固定三体照心幻影，其中一个由服务端明确标记为真目标并发光。幻象状态通过实体同步和持久化字段保存。攻击假目标会受到适度魔法伤害并使该幻象消失，真目标可正常承受伤害。
- 第三阶段 `purity_formation` 生成最多四个净念节点。节点按 `0→1→2→3` 的服务端顺序激活，错误节点反馈并造成小额伤害。节点在 Boss 死亡、离开阶段或已激活时清理。
- 动画状态通过 `SynchedEntityData` 的 `ANIMATION` 字段同步，包含 `lotus_idle`、`lotus_cycle`、`heart_mirror`、`mirror_reveal`、`purity_formation`、`node_resonance` 和 `purity_pulse`。

## 工程与安全

- `BossFramework` 新增开元寺专属启动路由、锁检查、伤害贡献记录和奖励结算，复用既有幂等奖励与离线补发机制。
- 实体上限为单 Boss、四节点和每次最多三幻象。幻象 90 tick 超时清理，节点由阶段和 Boss 存活状态清理，不会无限生成。
- 技能只作用于 Boss 附近玩家，不写入方块，不替换或修改开元寺结构。
- 客户端新增金白色主题渲染注册，使用 `kaiyuan.png` 纹理路径作为独立资源入口。

## 验证

- `gradlew.bat compileJava --no-daemon`：BUILD SUCCESSFUL。
- 已补充中文名称、阶段提示、节点反馈和幻象名称。
- 尚未进行真实 NeoForge 专用服务器中的多人战斗、断线重连和客户端视觉验收。当前报告结论限于源码编译和服务端路径审查。
