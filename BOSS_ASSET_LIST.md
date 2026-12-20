# 四大器灵 Boss 资产清单

本清单区分现有可复用资产和后续需要新增的 Boss 资产。阶段 0 只记录，不创建资源文件。

## 1. 现有建筑资产

| 资产 | 路径 | 状态 | 备注 |
|---|---|---|---|
| 关帝庙结构瓦片 | `src/main/resources/data/dreamingofvisitingcoraltrees/structure/guandi/*.nbt` | 已有 | 81 个原始瓦片 |
| 关帝庙紧凑瓦片 | `.../structure/compact/guandi/*.nbt` | 已有 | 25 个紧凑瓦片 |
| 开元寺结构瓦片 | `.../structure/kaiyuan/*.nbt` | 已有 | 72 个原始瓦片 |
| 开元寺紧凑瓦片 | `.../structure/compact/kaiyuan/*.nbt` | 已有 | 25 个紧凑瓦片 |
| 清净寺结构瓦片 | `.../structure/qingjing/*.nbt` | 已有 | 40 个原始瓦片 |
| 清净寺紧凑瓦片 | `.../structure/compact/qingjing/*.nbt` | 已有 | 20 个紧凑瓦片 |
| 草庵结构瓦片 | `.../structure/caoan/*.nbt` | 已有 | 25 个原始瓦片 |
| 草庵紧凑瓦片 | `.../structure/compact/caoan/*.nbt` | 已有 | 12 个紧凑瓦片 |
| 世界生成定义 | `src/main/resources/data/dreamingofvisitingcoraltrees/worldgen/structure/*.json` | 已有 | 四个结构注册 ID |
| 结构集定义 | `.../worldgen/structure_set/*.json` | 已有 | 随机散布、避让和盐值已配置 |
| 生物群系标签 | `.../tags/worldgen/biome/has_*.json` | 已有 | 四座建筑的生物群系候选 |

Boss 不需要复制这些 NBT，也不需要修改结构集或生物群系标签。

## 2. 现有奖励物品资产

| 物品 | Java 注册 | 模型 | 贴图 | 可复用功能 |
|---|---|---|---|---|
| 青龙偃月刀 | `QINGLONG_YANYUEDAO` | `models/item/qinglong_yanyuedao.json`、`qinglong_handheld.json` 及晶体变体 | `textures/item/qinglong_yanyuedao.png` | `QinglongBladeItem`、晶体注入、武器闪电、玩家挥砍姿态、破甲效果 |
| 开元佛珠 | `KAIYUAN_PRAYER_BEAD` | `models/item/kaiyuan_prayer_bead.json` | `textures/item/golden_prayer_beads.png` | `KaiyuanPrayerBeadItem`、`GoldenBell` 护罩、透明球壳渲染 |
| 清净头巾 | `TEAL_HIJAB` | `models/item/teal_hijab.json`、`teal_hijab_worn.json` | `textures/item/teal_hijab.png`、`teal_hijab_worn.png` | `TealHijabItem`、`HijabAura`、可选 Curios 头部槽位 |
| 摩尼火炬 | `WISP_TORCH` | `models/item/wisp_torch.json` | `textures/item/wisp_torch.png` | `WispTorchEffects` 动态光照和点燃，`ManiTorchParticles` 客户端火焰 |

四件物品均已出现在 `Dreamingofvisitingcoraltrees.java` 的 `ITEMS` 注册器中。Boss 实现只应引用这些 DeferredItem，不得追加同名或别名注册。

## 3. 现有实体外观资产

| 资产 | 路径 | 复用方式 |
|---|---|---|
| 四座讲述者贴图 | `assets/dreamingofvisitingcoraltrees/textures/entity/guides/{guandi,kaiyuan,qingjing,caoan}.png` | 可作为 Boss 颜色和服饰设计参考。Boss 第一版可直接使用独立贴图，避免把讲述者贴图语义混用 |
| 宗门居民贴图 | `textures/entity/sects/<sect>/*.png` | 可复用 HumanoidModel 的贴图尺寸和衣饰分层习惯 |
| 讲述者模型部件代码 | `heritage/GuideRenderer.java` | 可复用 `LayerDefinition`、帽子、头巾、胡须、灯和念珠部件写法 |
| 宗门居民渲染器 | `sect/SectRenderer.java` | 可复用 HumanoidModel 注册和按变体选择贴图的模式 |

当前 `models/entity` 目录没有可直接使用的 Boss 模型文件。实体外观主要由 Java 模型部件和实体贴图组成。

## 4. 现有粒子、声音和渲染资产

| 资产 | 路径或 ID | 用途 |
|---|---|---|
| 摩尼火星 | `mani_spark`、`particles/mani_spark.json`、`textures/particle/mani_spark.png` | 草庵主题技能或奖励展示 |
| 摩尼火焰 | `mani_flame`、`particles/mani_flame.json`、`textures/particle/mani_flame.png` | 草庵主题技能、火炬光效 |
| 技能玉色粒子 | `technique_jade` | 绿色防护或蓄力提示 |
| 技能雷色粒子 | `technique_thunder` | 雷击或打断提示 |
| 遗物粒子 | `relic_tide_needle` 等七项 | 仅属于独立遗物系统，除非主题匹配，不应改写其定义 |
| 金色球壳 | `GoldenBellRenderer` | 可复用透明球壳和环线渲染方式，不能把开元佛珠效果硬编码为 Boss 技能 |
| 闪电带 | `WeaponLightning` | 可复用透明带状渲染技术，目标物品晶体注入已有专用路径 |

当前没有四 Boss 专用声音、Boss 蓄力动画、命中动画或攻击粒子包。

## 5. 后续建议新增资产

下表是实现阶段的最小新增集合。具体文件名应在 Boss 方案确认后冻结。

| 资产类别 | 建议数量 | 关帝庙 | 开元寺 | 清净寺 | 草庵 |
|---|---:|---|---|---|---|
| Boss 实体贴图 | 1 至 2 张每站 | 青色、赤金武备 | 金色莲华、佛珠 | 青灰边界、头巾纹样 | 暗金灯焰、摩尼纹样 |
| HumanoidModel 部件 | 1 套每站 | 偃月、披挂 | 莲台、念珠 | 守界环、头巾 | 灯盏、浮焰 |
| 技能粒子 | 1 至 2 种每站 | 青誓弧光 | 莲华花瓣 | 守界网格 | 摩尼火星复用或强化 |
| 技能声音 | 1 至 2 个每站 | 刀鸣或钟鼓 | 木鱼或钟声 | 石门或回响 | 灯火与低频燃鸣 |
| Boss 名称和阶段文本 | 4 组 | `boss.guandi.*` | `boss.kaiyuan.*` | `boss.qingjing.*` | `boss.caoan.*` |
| Boss 资源模型文件 | 可选 | 第一版可不新增 | 第一版可不新增 | 第一版可不新增 | 第一版可不新增 |

第一版优先使用原版实体模型、现有粒子 provider 和自定义 `RenderLevelStageEvent`。复杂模型、骨骼动画和额外客户端依赖不属于阶段 0 的必要资产。

## 6. 可选依赖资产

- Curios 已在 `build.gradle` 使用 `compileOnly`，并在 `neoforge.mods.toml` 声明为可选依赖。现有代码通过 `ModList` 判断是否启用。
- Jade 当前没有 Gradle 依赖、模组元数据声明、Java 引用或资源。若后续加入提示，应放入隔离的可选集成类，未安装 Jade 时不加载。

