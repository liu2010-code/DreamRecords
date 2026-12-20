# BOSS_QINGSHI_REPORT

## 范围

阶段2只实现关帝庙的青誓·偃月器灵，对应法宝 `dreamrecords:qinglong_yanyuedao`。未开发其他三个 Boss。

## 实现结果

- 新增独立实体 `QingShiBoss`，独立注册 ID `dreamrecords:qing_shi_boss`。
- 独立 AI 目标和近战行为，服务端维护阶段、技能冷却、攻击节奏和伤害判定。
- 第一阶段“青誓回响”提供近战、范围冲击和 `boss.qingshi.warn.shockwave` 预警。冲击使用服务端 `mobAttack` 伤害，玩家可通过距离和防御应对。
- 第二阶段“ 三誓封印”在生命值降至三分之二时生成三个独立的 `qing_shi_seal_node` 实体。节点保存 Boss UUID、挑战锁和节点索引，右键交互回到 Boss 的服务端 `activateSeal`。阶段二对玩家伤害减免为 85%，三枚节点可由不同玩家分别解除，重复交互不会重复计数。
- 三枚封印全部解除后进入第三阶段“守界共鸣”，使用 `guard_combo` 连击组合与新的攻击节奏，不依赖单纯提高生命值和伤害。
- 新增 `animationState()` 和 `triggerAnimation(String)` 接口，状态包括 `shockwave`、`seal_awakening`、`seal_break`、`guard_combo`、`final_resonance`。
- 独立绿色 Boss 血条，使用 `ServerBossEvent`。
- 关帝庙启动路径改为创建青誓实体，继续复用公共挑战锁、站点实例、参与者记录、离线待领奖励和幂等发放。击败后奖励青龙偃月刀，并由公共 Journal 记录 `boss.rewarded.guandi`。
- 新增 `QingShiRenderer`。当前 Boss 和封印节点使用关帝导引纹理与简化 Humanoid/占位节点渲染，代码和本报告均将其标记为占位资源，未宣称最终视觉完成。

## 验证

- `./gradlew.bat compileJava --no-daemon`：BUILD SUCCESSFUL。
- `./gradlew.bat runGameTestServer --no-daemon`：BUILD SUCCESSFUL。
- GameTestServer 运行 71 个 required tests，全部通过。
- 新增 `QingShiBossGameTests.qingShiThreePhaseSealFlow`，覆盖独立实体注册、二阶段节点生成、三枚服务端封印解除、三阶段动画状态和最终击杀。

## 已知边界

- 本阶段完成的是代码级 NeoForge GameTest 流程，尚未替代真实多人客户端在关帝庙自然生成结构中的长时生存回归。
- 节点的视觉仍是占位渲染，尚无专属模型、骨骼动画和定制粒子资源。
- 公共框架原有的全项目测试日志仍可能出现存储环相关告警，本次青誓测试本身未复现崩溃，最终 71 个 required tests 通过。
