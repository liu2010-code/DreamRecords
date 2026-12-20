# 阶段7：器灵 Boss 正式美术资源接入报告

## 结论

本阶段已把四个器灵 Boss 从导引者 Humanoid 占位渲染改为独立的低面数方块部件模型，并接入四张独立 PNG 贴图。青誓优先完成，莲华、清辉、明寂沿用同一套性能受控的模型骨架与各自主题部件。源码编译通过。

## 参考资产与取舍

本次生成并保存了四张 ChatGPT 人物参考图：`art/generated/boss_refs/qing_shi_reference.png`、`lian_hua_reference.png`、`qing_hui_reference.png` 和 `ming_ji_reference.png`。它们分别吸收了仓库中已有的 `art/generated/qinglong_yanyuedao.png`、`golden_prayer_beads_*`、`teal_hijab_*` 和 `wisp_torch_*` 主题资产。参考图只用于轮廓、配色和部件设计，未直接当作实体模型或贴图。

## 已接入内容

| Boss | 模型文件 | 独立贴图 | 主题部件 | 动画状态 |
|---|---|---|---|---|
| 青誓 | `SpiritBossModel.Profile.QING_SHI` | `textures/entity/boss/qing_shi.png` | 偃月护臂、肩甲、青冠 | 待机、移动、攻击/冲击、受击、封印/共鸣、死亡 |
| 莲华 | `SpiritBossModel.Profile.LIAN_HUA` | `textures/entity/boss/lian_hua.png` | 莲台冠、佛珠护臂、肩甲 | 待机、移动、攻击/循环、受击、镜像/净念、死亡 |
| 清辉 | `SpiritBossModel.Profile.QING_HUI` | `textures/entity/boss/qing_hui.png` | 头巾、镜面环、肩甲 | 待机、移动、攻击/风场、受击、镜面/移位、死亡 |
| 明寂 | `SpiritBossModel.Profile.MING_JI` | `textures/entity/boss/ming_ji.png` | 灯冠、火炬护臂、肩甲 | 待机、移动、攻击/灯火、受击、暗廊/返光、死亡 |

动画由服务端同步的 `animationState()`、移动摆臂、受击窗口和死亡窗口驱动，客户端只做确定性的姿态插值。模型使用原版 `HumanoidModel` 骨架和少量附加立方体，避免额外骨骼库与高面数模型，客户端多人加载走实体类型已有的标准注册。

技能视觉使用现有原版粒子并补充主题音效。青誓冲击使用附魔粒子和铁傀儡攻击声，莲华循环使用末地烛粒子和紫水晶音，清辉风场使用云粒子和鞘翅风声，明寂暗廊使用末地烛粒子和灵魂离去声。

本轮继续接入了 `BossSkillEffects` 主题特效类，新增青色偃月弧环、粉金莲环、青白镜面风环和橙色火焰环。技能数值与安全窗口记录在 `BOSS_SKILL_DESIGN.md`，并将法宝的破甲、金钟、头巾风场和火炬点燃意象映射到 Boss 技能。

## 验证

- `gradle compileJava --no-daemon`：BUILD SUCCESSFUL。
- `gradle runGameTestServer --no-daemon`：72 个 GameTest 全部通过。
- 四张人物参考图已保存到 `art/generated/boss_refs/`，可作为后续 Blockbench/模型迭代的设计基准。
- 贴图为四个独立 128×128 PNG，位于 `src/main/resources/assets/dreamrecords/textures/entity/boss/`。
- 尚未完成真实 NeoForge 客户端进入世界后的逐 Boss 视觉检查，也没有多人客户端截图证据。当前报告不把源码编译当作游戏内模型验收。
- 原有 Boss GameTest 仍覆盖服务端阶段与技能状态，未覆盖客户端渲染帧。
- 明寂阶段切换已改为按灯阵进度门控，避免高额伤害在测试或多人集火时跳过影迹回廊。

## 后续验收清单

1. 启动 NeoForge 客户端，在关帝、开元、清净、草庵站点分别召唤 Boss。
2. 逐项观察待机、移动、普通攻击、受击、技能触发和死亡姿态。
3. 使用第二客户端确认四类纹理和动画同步，无紫色缺失纹理或模型错位。
4. 记录截图、帧率和资源包日志后再把本报告的客户端项改为 PASS。

## 队伍平衡

四个 Boss 已接入队伍调谐机制，详情见 BOSS_BALANCE_DESIGN.md。它按附近参战玩家的有效法宝平均评分将 Boss 生命限制在基础值的 85% 至 115%，并给低评分玩家提供场内短时探索共鸣。

