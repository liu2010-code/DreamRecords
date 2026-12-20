# 八方云界盘

适用于 Minecraft 1.21.1、NeoForge 21.1.267。物品 ID 为 `dreamingofvisitingcoraltrees:bafang_cloud_compass`。它可以在模组创造栏取得，也可以用工作台合成。获得紫水晶碎片后，配方书会解锁对应条目。

| 左 | 中 | 右 |
|---|---|---|
| 金锭 | 紫水晶碎片 | 金锭 |
| 紫水晶碎片 | 末影之眼 | 紫水晶碎片 |
| 金锭 | 钻石 | 金锭 |

在主世界主手或副手持盘右键。选择建筑后，在「八方寻踪」发起免费探测。青玉盘上的金色指针随持有者转向，界面显示方位角和距离区间。近距离时，快捷栏上方持续提示建筑名称与方位。

「灵脉跃迁」与「永久传送」使用背包中的空间灵石供能。1 个回响碎片搭配 1 个灵石原石或灵石，可以无序合成 1 枚空间灵石。跃迁界面会显示预计行程、余程和空间灵石开销。确认后请在原处等待区块准备完毕。实际抵达后按水平距离向上取整扣费，预算中至少计一枚空间灵石。跨维度、关闭界面、离开原位或收起云界盘会取消待执行的行程。界面显示估算区间，服务器使用精确距离保留最后一段步行路程。

亲自进入建筑并站在有效范围内的安全地面上，即可解锁「永久传送」。探索进度跟随玩家 UUID，丢失或重新合成云界盘后仍能使用。同一类型解锁多个实例时，回程默认选择距离当前位置最近的已解锁锚点。

![游戏内灵脉跃迁界面](art/cloud_compass/leap-screen.png)

## 建筑与锚点

下列注册路径均属于 `dreamingofvisitingcoraltrees`。每个实例以维度、结构 ID 和起始区块识别。该实例的第一位探索者在有效步行区域内通过安全检查的位置，成为共享锚点。后来的玩家仍需独立探索。回程会再次检查结构与落点，必要时在目标区块内水平八格、垂直两格内寻找替代位置。

| 建筑 | 注册路径 | 有效探索范围 |
|---|---|---|
| 泉州关帝庙 | `guandi_temple` | 模板的铺装地基掩码和台基上方的步行高度 |
| 泉州开元寺 | `kaiyuan_temple` | 寺院院区平面边界和建筑基准高度附近 |
| 泉州清净寺 | `qingjing_mosque` | 寺院主体平面边界和建筑基准高度附近 |
| 泉州草庵 | `caoan` | 扣除外围整地带后的模板区域，按每一列地形剖面计算高度 |

四种判定都采用实际保存的结构片段及其原始或缩小版比例。探测会优先查找搜索范围内最近的未探索实例，范围内只有已探索实例时可重新指向它们。范围内无结果时，界面会告知本次寻踪失败。自然建筑的稀有程度仍取决于种子、群系和原有生成条件。

## 服务端配置

配置文件为实例目录的 `config/dreamingofvisitingcoraltrees-server.toml`。单个存档可在 `serverconfig` 中放置同名文件覆盖默认配置。

| 参数 | 默认值 | 含义 |
|---|---:|---|
| `scanCooldownSeconds` | 30 | 探测冷却秒数 |
| `scanPlacementRings` | 12 | 原生随机分布网格的搜索半径，各建筑网格间距沿用世界生成配置 |
| `nearBlocks` / `middleBlocks` / `farBlocks` | 100 / 500 / 2000 | 距离提示分级点，由近到远采用 10、50、250、1000 格的区间 |
| `maxLeapBlocks` | 2500 | 单次跃迁最大水平距离 |
| `remainingTrailBlocks` | 400 | 跃迁后与目标起始区块中心保留的最小水平距离 |
| `leapBlocksPerStone` / `recallBlocksPerStone` | 500 / 1000 | 跃迁及回程时每枚空间灵石 `spatial_spirit_stone` 可支付的水平距离 |
| `leapCooldownSeconds` / `recallCooldownSeconds` | 75 / 30 | 两种行程各自独立的成功冷却 |

## 实现与文件清单

Java 新类位于 `src/main/java/com/example/examplemod/cloudcompass/`。

| 类或资源 | 职责 |
|---|---|
| `CloudCompassItem`、`CompassMenu`、`CompassScreen` | 右键打开服务端菜单，三个客户端功能页。使用原版容器按钮数据包及菜单属性同步。服务端检查当前菜单、持盘状态、维度和请求频率。客户端只发送操作与建筑索引。 |
| `CompassSite`、`CompassFootprint` | 维护支持的结构注册键，连接结构片段自身的探索规则。后续同类地点可以复用寻踪、计费和权限逻辑。 |
| `CompassSearch`、`CompassGuidance` | 使用原生随机分布和结构存在性检查，按距离排序，多玩家任务轮流推进。仅在需要时请求 `STRUCTURE_STARTS`。缓存最多 4096 个检查结果。物品只同步指针方向。 |
| `CompassExploration`、`CompassData` | 每位玩家每秒在脚下区块校验一次。维度 `SavedData` 分别保存共享实例锚点及 UUID 对应的候选、探索授权、选择、冷却。 |
| `CompassTravel`、`CompassEffects`、`CompassConfig` | 异步准备目标区块，复核安全地面、身体空间、液体、危险方块、邻近陡坎、世界边界和能源，再执行传送。成功后扣费，播放青金色粒子环与音效。 |
| `CompassGameTests`、现有 `gametest/GameTestPlayers.java` | 云界盘回归测试和共用的测试玩家登录辅助。 |
| 现有 `Dreamingofvisitingcoraltrees.java`、`DreamingofvisitingcoraltreesClient.java` | 注册物品、创造栏、服务端配置、菜单、客户端界面和指针模型属性。 |
| 现有 `worldgen/{Guandi,Kaiyuan,Qingjing,Caoan}Piece.java` | 实现对应模板的探索范围判断。 |
| `assets/dreamingofvisitingcoraltrees/models/item/bafang_cloud_compass*.json`、`textures/item/bafang_cloud_compass*` | 盘体、动态莲纹和八方向指针。图源位于 `art/generated/bafang_cloud_compass.png`。 |
| `assets/dreamingofvisitingcoraltrees/lang/{zh_cn,en_us}.json` | 物品、目标建筑、操作、权限和失败反馈文本。 |
| `data/dreamingofvisitingcoraltrees/recipe/bafang_cloud_compass.json`、`advancement/recipes/equipment/bafang_cloud_compass.json` | 工作台配方及配方书解锁。 |

## 验证记录

- Gradle 发布构建成功，独立 GameTest 服务器 23 项必需测试全部通过，包含本功能的 4 项。覆盖精确配方、个人存档往返、同类多个锚点、两次连续跃迁、冷却、余程、能源不足、重复请求、危险地面、真实结构片段解锁、锚点失效及失败免扣费。
- 在种子 `61027` 的普通地形专用服务器，以测试玩家实际探测并进入四座自然生成建筑。寻踪取得候选时，各建筑起始区块均有尚未完整加载的实测案例。已探索清净寺后，在当地重新寻踪选中了另一个未探索实例。
- 关闭并重启专用服务器后，同 UUID 的玩家保留了四处目标与解锁记录，成功传回先前卸载的草庵区块。第二个同时在线的测试玩家未获授权，回程尝试未扣费。
- 独立测试环境未安装 Curios 和 Jade。客户端使用物品右键打开菜单，切换三个功能页并截图。验证通过自动化客户端和服务端测试玩家完成。首版支持主世界上述四类自然结构。
