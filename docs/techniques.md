# 功法系统

按 **K** 打开功法图鉴。手持秘籍右键学习，境界不足或已经学会时会保留秘籍。图鉴可查看全部、已学习和收藏的功法。每类功法有一个装备槽，装备同类的另一门功法时会替换原有功法。可从图鉴施展，也可在按键设置的「修炼功法」分类里给五个装备槽绑定快捷键。

| 功法 | 类别 · 品质 | 最低境界 | 合成材料（另需一本书） | 效果 |
| --- | --- | --- | --- | --- |
| 青元调息诀 | 心法 · 凡品 | 炼气初期 | 小麦种子 | 恢复自身生命 |
| 紫霆指 | 术法 · 良品 | 炼气初期 | 铜锭 | 命中视线内十二格以内的一只敌对生物 |
| 铁衣功 | 炼体 · 凡品 | 炼气初期 | 铁锭 | 获得短时间抗性 |
| 踏风秘术 | 秘术 · 良品 | 炼气中期 | 羽毛 | 获得短时间速度 II |
| 回春阵 | 阵法 · 珍品 | 炼气后期 | 紫水晶碎片 | 为自身和五格内同队玩家施加生命恢复 |

每次成功施展增加 5 点该功法的熟练度，上限为 100。每 25 点熟练度增加 1 点威力。青元调息诀装备时，紫霆指少耗 2 点灵气、额外增加 2 点威力，回春阵少耗 3 点灵气。学习记录、收藏、装备及尚未结束的冷却随玩家存档保存。玩家换装、死亡或重连后，仍须等世界时间走完剩余冷却。

管理员可用 `/technique kit` 领取内置秘籍。普通玩家也能用 `/technique favorite|equip|unequip|cast <功法 ID>` 执行与图鉴按钮相同的操作。

## 新增功法

在数据包的 `data/<命名空间>/dreamingofvisitingcoraltrees/technique/<功法名>.json` 增加定义，再重新加载世界。以[紫霆指定义](../src/main/resources/data/dreamingofvisitingcoraltrees/dreamingofvisitingcoraltrees/technique/thunder_finger.json)为例，注册的功法 ID 为 `<命名空间>:<功法名>`。新增数值变体或联动可以复用现有行为。现有行为有 `mend`、`bolt`、`guard`、`wind` 和 `sanctuary`。

- `rank` 使用修炼系统的境界 ID，如 `qi_condensation_early`。耗气使用整数，冷却和持续时间以游戏刻为单位。
- `power` 用作回复量、伤害量或时长加成。`links` 可列出已装备的搭配功法、灵气减免和威力加成。
- 图鉴图标使用 `icon` 指定的 24×24 PNG。名字和简介通过 `technique.<命名空间>.<功法名>` 及其 `.description` 翻译键提供。
- 参考[紫霆指合成配方](../src/main/resources/data/dreamingofvisitingcoraltrees/recipe/technique/thunder_finger.json)发放秘籍。物品组件 `minecraft:custom_data` 中的 `technique` 字段指向功法 ID。需要独立书封时，同时通过资源包提供对应的物品模型。
- 已学状态按功法 ID 保存。临时移除定义后，重新提供相同 ID 即可恢复图鉴条目和熟练度。

青元调息诀和紫霆指的[视觉参考](../art/generated/techniques.png)由 ChatGPT 生成。游戏资源从画稿裁切、去底和缩放得到，其他三本秘籍使用调色变体。图鉴图标、书封和重点施法粒子随模组资源打包。
