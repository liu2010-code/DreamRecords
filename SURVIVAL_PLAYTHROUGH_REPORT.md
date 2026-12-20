# 阶段 9 · 异世界完整生存流程验收

2026 年 12 月 12–13 日 · Minecraft 1.21.1 · NeoForge 21.1.267 · 梦探刺桐 1.0.0

**全流程 UNVERIFIED。** 本报告分开记录当次生存档中发生的事件和后续操作步骤。到达某个地标需要现场证据，物品需要来源与入包记录，晋升需要仪式后的境界读数。历史测试、预期坐标、切换维度时的资源加载和退出时的维度保存均不计入本轮进度。

**实测最远进度为筑基初期、太虚剑宗、M06「第二声铃」第 1 步。** B 档探索开元寺后入梦，完成 M01–M05，亲自制作飞剑和纳物戒，验证跨区块御剑和重登取物。主世界探索 PARTIAL，初期修炼 PASS，中期探索 PARTIAL，后期和终局 UNVERIFIED。尚未走完四处古迹，也没有羽化或通关证据。可查看[当前存档](qa-results/stage9/B-relic.zip)、[筑基结算](qa-results/stage9/continuation/client/initiate-after.png)、[御剑转向](qa-results/stage9/flight/client/trail4-turn.png)、[师承与主线](qa-results/stage9/journey/client/west-records.png)、[分项判定](#分项判定)和[人工续测清单](#人工续测清单)。

## 环境与证据规则

- A 档[初始世界](qa-results/stage9/fresh/world)由空目录专服生成，种子 `61027`，普通地形，普通难度，无奖励箱。[建档日志](qa-results/stage9/fresh.log)记录 `SURVIVAL`、在线 0 人、世界出生点 `(48,71,32)`。客户端只在首次启动复制这个无人新档，后续使用[同一个生存档](qa-results/stage9/client/saves/survival)。未导入以前阶段的物品、玩家或任务数据。
- 客户端使用 NeoForge ModDev 和独立输入记录模组 `survivalqa`，未安装 Curios、Jade。`mods` 目录中[实际安装的 JAR](qa-results/stage9/client/mods/dreamingofvisitingcoraltrees-1.0.0.jar) 与阶段 8 的 SHA-256 相同，为 `cc774849ae058a52c7ba27f8ec1056498f97725288325bcfb870ce6b1beb87ac`。
- 角色 `survivalOwner`，UUID `cbb742cf-f623-3abf-becf-74c4b0ee719d`。客户端自动控制视角、移动、潜行、跳跃和普通挖掘，读取状态并截图。使用玩家可用的任务、步行寻址和修炼入口。未开启创造、修改境界、传送赶路、修改存档、赠送物品、改变时间或直接写入任务进度。寻路使用加载区块和同种子旧测坐标辅助，不能据此评价玩家完全盲探索的体验。
- 预选种子的 `scout` 是单独的无人环境。[第三轮](qa-results/stage9/scout3.log)和[第四轮](qa-results/stage9/scout4.log)的地形预计算占用服务器线程过久，触发 60 秒看门狗。最终采用已知种子重新建档。这两次失败归入选种工具，不计入生存客户端的通过或失败。

## A 档 · 主世界寻路与初次修炼

| 会话 | 位置、境界和背包 | 任务及问题 | 证据 |
|---|---|---|---|
| 首登 | `(46,71,26)`，主世界，凝气初期，修为 0，灵气 20/20，空背包 | 收到任务簿提示。未问渡执行 `/mengxu travel` 被拒绝。`/mengxu locate` 收到搜索受理提示。首次短潜行结束读数仍为 0。未拾取原木，后在土坡受阻 | [日志](qa-results/stage9/first.log) · [出生](qa-results/stage9/client/first-spawn.png) · [拒绝入梦](qa-results/stage9/client/first-gate.png) · [土坡](qa-results/stage9/client/first-blocked.png) |
| 原地修炼 | `(70,70,52)`，落地潜行，修为 0 → 3 → 8 → 13 → 18 → 23 → 28 → 33 → 36，灵气 20/20 | 修为超过首次所需的 30。空手在普通地面执行玩家仪式 `/cultivation breakthrough`，游戏要求站在雕纹石砖上。仍为凝气初期，只验证了坛位拦截，未单独验证缺材。挖草方块拾取 2 个泥土 | [日志](qa-results/stage9/second.log) · [修为](qa-results/stage9/client/second-practice.png) · [开坛提示](qa-results/stage9/client/second-altar.png) |
| 重进与行进 | 同一坐标读回 36 修为、2 个泥土。继续至 `(382,63,396)`，共捡到 11 个泥土 | 上坡后涉水，未到讲述者处 | [日志](qa-results/stage9/third.log) · [重进](qa-results/stage9/client/third-resume.png) · [途中](qa-results/stage9/client/third-path1600.png) |
| 河岸 | `(382,62,396)` 至 `(378,61,403)` 附近，修为 36，泥土 11 | 两次在岸边来回游动，自动控制无法直接爬上岸。后改按可走地形绕行 | [第一次](qa-results/stage9/route.log) · [第二次](qa-results/stage9/crossing.log) · [岸边](qa-results/stage9/client/route-blocked.png) |
| 穿越森林 | `(383,66,418)` 上岸，经黑森林 `(522,67,621)` 到繁茂洞穴 `(569,24,671)`，生命降至约 8.5 | 寻路只考虑水平距离，连续下坡进入地下。停止并正常存档。无法从日志把途中每次受伤归因到具体来源 | [日志](qa-results/stage9/hike.log) · [上岸](qa-results/stage9/client/hike-path200.png) · [洞穴](qa-results/stage9/client/hike-end.png) |
| 死亡与重生 | `(567,24,664)` 被僵尸杀死。点击重生后在 `(53,71,34)` 恢复，背包为空，仍为凝气初期、36 修为、20 灵气 | 未回滚。原有 11 个泥土离开背包，死亡后修为保留。后续路线限制连续深降并绕开洞口 | [死亡日志](qa-results/stage9/escape.log) · [统计](qa-results/stage9/escape-stats.json) · [重生日志](qa-results/stage9/surface.log) · [重生截图](qa-results/stage9/client/surface-resume.png) |
| 地面绕行 | 绕开洞穴至 `(618,67,956)`，生命从 20 降至约 4.07，食物 17，修为 36。夜间停下保存 | 日志 22:00:43 受理寻址，22:03:17 返回关帝庙 `X 2728 Z 3128`。只获得方位，未到场。退出时 OpenAL 报 `Stop: Invalid name parameter` | [日志](qa-results/stage9/surface.log) · [夜间](qa-results/stage9/client/surface-end.png) |
| 尝试掩蔽 | 续登时有 2 丁香，挖掘后有 1 泥土。在 `(617,66,956)` 被苦力怕炸死。最后读数为生命 0、凝气初期、修为 36、灵气 20、空背包 | 停在死亡待重生。未完成主线、未取得古迹奖励。[统计](qa-results/stage9/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)记载 9 次退出、2 次死亡、步行 1946.19 米、游戏时间 14718 刻 | [日志](qa-results/stage9/shelter.log) · [死亡现场](qa-results/stage9/client/shelter-stop.png) |

**寻址性能待复测。** 本次从受理到返回约 154 秒，期间服务器报告落后 113898 毫秒、2277 刻。[寻址实现](src/main/java/com/example/examplemod/cloudcompass/CompassSearch.java)会查询候选区块的结构起点。尚无性能采样证明卡顿由寻址单独引起。建议在同种子新档与已缓存档分别对照站立、步行、请求方位三种情况，记录每刻耗时和区块加载耗时。

## B 档 · 开元寺与栖潮渡

A 档远途夜行两次死亡，另建 B 档验证出生地靠近古迹的路径。[无人地形预估](qa-results/stage9/surveyB.log)用于选种，未把预估世界复制给角色。[新建世界](qa-results/stage9/B/fresh.log)为种子 `65108896479701`，世界出生点 `(0,78,0)`，普通难度生存，零玩家。沿用同一离线角色名、UUID 和[同版模组](qa-results/stage9/B/client/mods/dreamingofvisitingcoraltrees-1.0.0.jar)，[B 档](qa-results/stage9/B/client/saves/survival)独立保存。A 档的 36 修为未带入。这里按游戏允许的任一古迹问渡验证入口，尚未走完指定的四处探索顺序。

| 会话 | 位置、境界和物品 | 任务及问题 | 证据 |
|---|---|---|---|
| 首登与绕墙 | `(-6,75,-10)`，凝气初期，修为 0、灵气 20、空背包。步行至 `(66,71,-43)` | 未问渡被拒。客户端能看到知客僧实体和普通箱。外墙阻挡短距离寻路，未得到奖励 | [日志](qa-results/stage9/B/temple.log) · [出生](qa-results/stage9/B/client/temple-spawn.png) · [门槛](qa-results/stage9/B/client/temple-gate.png) · [外墙](qa-results/stage9/B/client/temple-route1800.png) |
| 开元寺 | 绕至西侧 `X 36`，从南侧进入院落，在 `(67,71,-18)` 右键知客僧 | 22:15:58 收到“已探索泉州开元寺”。在对话点问渡、翻面、选尾缆，22:16:11 完成 M01「背面的刻痕」。得到渡牌证词和个人入梦凭据，背包仍空 | [日志](qa-results/stage9/B/court.log) · [讲述者](qa-results/stage9/B/client/court-guide.png) · [拓纹](qa-results/stage9/B/client/court-m01b.png) · [任务簿](qa-results/stage9/B/client/court-ledger.png) |
| 翻牌入梦 | 主世界 → `dreamingofvisitingcoraltrees:citong_dream` 的 `(0,94,0)`，群系 `cloud_peaks`，生命、食物均 20，修为仍为 0 | 收到渡亭湿脚印提示。群系本地化为“云海仙山”，与“云海仙境 · 听松亭”祭坛目标分开核对 | [落脚日志](qa-results/stage9/B/court.log) · [现场](qa-results/stage9/B/client/court-land.png) · [语言表](src/main/resources/assets/dreamingofvisitingcoraltrees/lang/zh_cn.json) |
| 重登与系缆 | 仍在梦境。依次步行至 `(5,94,0)`、`(12,94,1)`、`(20,94,-2)` 并使用各处任务簿动作 | 未系齐时主动醒来被拦截。22:17:36 完成 M02「空位有人」，解锁灯娘和渡亭回梦点 | [日志](qa-results/stage9/B/dock.log) · [第一缆](qa-results/stage9/B/client/dock-step0.png) · [第二缆](qa-results/stage9/B/client/dock-step1.png) · [第三缆](qa-results/stage9/B/client/dock-result2.png) |
| 借戒与取线 | `(19,94,1)` 获得 1 枚 `holdfast_ring`，手持时按任务簿取线。到 `(13,94,5)` 裂袖渡客处 | M03 达 3/4。缝袖弹出独立试炼界面，首次输入脚本无法处理，保留进度待重登。取线为剧情步骤，未看到单独线材入包 | [日志](qa-results/stage9/B/dock.log) · [借戒](qa-results/stage9/B/client/dock-result3.png) · [取线](qa-results/stage9/B/client/dock-result4.png) · [渡客](qa-results/stage9/B/client/dock-step5.png) |
| 重登缝袖 | 重登仍在 `(13,94,5)`，背包有留舱戒 1 枚，任务簿仍为 M03 3/4 | 重开试炼，依次点左针眼、右针眼、袖底回针。返回 `(16,94,2)` 等待点名，出现应答后提交。22:20:41 完成 M03「借你一格」，获得云壑通行，留舱戒仍为 1 枚 | [日志](qa-results/stage9/B/sew.log) · [原先界面](qa-results/stage9/B/client/dock-screen.png) · [左](qa-results/stage9/B/client/sew-sew28.png) · [右](qa-results/stage9/B/client/sew-sew56.png) · [回针](qa-results/stage9/B/client/sew-sew84.png) · [结算](qa-results/stage9/B/client/sew-result6.png) |
| 两岸往返 | 醒来回到开元寺 `(67,71,-18)`。再次翻牌落在灯娘旁 `(17,94,1)`，戒指还在 | 任务簿切到第二章 M04。六域行录的六处均未得印 | [日志](qa-results/stage9/B/sew.log) · [醒来](qa-results/stage9/B/client/sew-shore.png) · [返梦](qa-results/stage9/B/client/sew-return.png) · [六域](qa-results/stage9/B/client/sew-region.png) |
| 开元寺取证和接单 | 再次醒来，在 `(65,71,-16)` 找知客僧叠账页、接下委托。到功德堂 `(65,72,-5)` | M04「两份平安账」显示 2/2，仍需去四宗云壑交班台。首次开箱未成功，再试时准星落在箱前柱子上 | [接单日志](qa-results/stage9/B/merit.log) · [委托](qa-results/stage9/B/client/merit-notice0.png) · [重试日志](qa-results/stage9/B/cache.log) · [遮挡](qa-results/stage9/B/client/cache-miss.png) |
| 开隐藏箱、交付 | 调整视角打开 `(64,72,-4)` 箱子。实际拾取紫水晶碎片 5、钻石 3、附魔之瓶 12、附魔书 1、佛珠精华 1。回到 `(73,71,-20)` 交付 | 22:23:54 收到“委托酬谢 · 佛珠精华 × 1”。关窗后背包精华总数为 2。未领取开元佛珠遗珍 | [日志](qa-results/stage9/B/loot.log) · [箱内](qa-results/stage9/B/client/loot-hidden.png) · [取完](qa-results/stage9/B/client/loot-collected.png) · [交付](qa-results/stage9/B/client/loot-notice2.png) · [结算](qa-results/stage9/B/client/loot-end.png) |
| 留舱戒存取 | 原地右键开九格戒。紫水晶碎片按“背包 / 戒内”计为 `5 / 0 → 0 / 5`。关窗并退出，重登为 `0 / 5 → 5 / 0`。四次读数光标均空 | 这一组存取总量守恒。测试对象为剧情[留舱戒](src/main/java/com/example/examplemod/mineral/HoldfastRing.java)。纳物戒、六印归潮戒和多人戒库仍未验收 | [存入日志](qa-results/stage9/B/deposit.log) · [存前](qa-results/stage9/B/client/deposit-slots20.png) · [存后](qa-results/stage9/B/client/deposit-slots60.png) · [取回日志](qa-results/stage9/B/withdraw.log) · [重登](qa-results/stage9/B/client/withdraw-slots20.png) · [取后](qa-results/stage9/B/client/withdraw-slots60.png) |
| 听松亭 | 再次正常入梦，沿渡口向西走至 `(-53,99,6)`，现场确认 `(-56,99,8)` 磁石与 `cloud_peaks` 群系。落地潜行后修为 0 → 34，灵气 20 | 六域行录的云海仙境坐标与现场相符。仍是凝气初期，未开坛挑战 | [日志](qa-results/stage9/B/cloud.log) · [行进](qa-results/stage9/B/client/cloud-route300.png) · [磁石](qa-results/stage9/B/client/cloud-altar.png) · [行录](qa-results/stage9/B/client/cloud-book.png) · [修炼后](qa-results/stage9/B/client/cloud-practice.png) |
| 采药 | 重登保持 34 修为，步行到 `(-49,99,14)`。右键成熟雾铃花，植株 `ripe=true → false`，背包新增 `mist_bell × 1` | 已取得云海祭物。仍缺突破所需的灵石原石和雕纹石砖 | [日志](qa-results/stage9/B/herb.log) · [采前](qa-results/stage9/B/client/herb-plant.png) · [采后](qa-results/stage9/B/client/herb-picked.png) · [任务](qa-results/stage9/B/client/herb-end.png) |
| 伐木 | 在 `(-41,99,4)` 附近找到云杉。最初准星被叶片挡住，清掉叶片后实际拾取 2 块云杉原木 | 未拆听松亭立柱。角色手持留舱戒进行普通左键采集 | [受阻日志](qa-results/stage9/B/timber.log) · [遮挡](qa-results/stage9/B/client/timber-blocked.png) · [伐木日志](qa-results/stage9/B/wood.log) · [拾取](qa-results/stage9/B/client/wood-logs.png) |
| 制镐 | 2 块原木制成 8 块木板，合成工作台和 4 根木棍，余 2 块木板。工作台放在 `(-41,99,3)`，消耗 3 颗钻石和 2 根木棍制得钻石镐 1 把 | 首次开台时树叶遮挡。重登后调整准星，实际操作工作台 3×3 合成格。剩 2 根木棍、0 钻石 | [木作日志](qa-results/stage9/B/craft.log) · [工作台](qa-results/stage9/B/client/craft-recipe0-9.png) · [制镐日志](qa-results/stage9/B/pick.log) · [配方](qa-results/stage9/B/client/pick-recipe3-8.png) · [成品](qa-results/stage9/B/client/pick-made3.png) |
| 采矿受阻 | 钻石镐对 `(-41,98,5)` 的灵草方块无效。客户端在加载区块查找露出侧面的灵石，步行经 `(-87,110,42)` 到 `(-99,94,58)` | 从坡顶瞄准时命中上层灵土。查看下方方块和候选坐标只用于导航和排查，没有计为采集 | [挖掘日志](qa-results/stage9/B/mine.log) · [工具受阻](qa-results/stage9/B/client/mine-obstacle.png) · [坡地日志](qa-results/stage9/B/ledge.log) · [坡顶](qa-results/stage9/B/client/ledge-miss.png) |
| 侧面采矿 | 步行绕到 `(-100,93,57)`，对准 `(-100,93,56)` 的 `ling_stone`，钻石镐采集，背包 `raw_ling_stone` 从 0 增至 1。修为 34、灵气 20，生命 20、食物 20 | 已有首次祭材。当时尚未取得雕纹石砖 | [日志](qa-results/stage9/B/face.log) · [开采前](qa-results/stage9/B/client/face-rock.png) · [入包](qa-results/stage9/B/client/face-ore.png) |

**工具门槛。** [工具校验](src/main/java/com/example/examplemod/ToolGatedBlock.java)对错误工具返回零挖掘进度。[钻石级标签](src/main/resources/data/minecraft/tags/block/needs_diamond_tool.json)覆盖灵草、灵土和灵石。前两种需[铲](src/main/resources/data/minecraft/tags/block/mineable/shovel.json)，灵石需[镐](src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json)。本次实测了镐受阻和镐采石，未实测钻石铲。B 档使用开元寺箱内的钻石，其他种子或其他箱子未必给足 3 颗。

## B 档 · 祭坛与境界读数

| 会话 | 游戏内操作和读数 | 证据 |
|---|---|---|
| 返程取材 | 步行返回 `(-43,99,4)`。加载区块内检查未见可直接站立的雕纹石砖。用钻石镐从听松亭边沿 `X -48 Y 98 Z 4、3、2` 依次取 3 块普通石砖。测试世界这三格铺面已有改变 | [返程](qa-results/stage9/B/returnpath.log) · [回到工作台附近](qa-results/stage9/B/client/returnpath-site.png) · [取材](qa-results/stage9/B/bricks.log) · [铺砖](qa-results/stage9/B/client/bricks-brick0.png) |
| 合成祭坛 | 3 块石砖横排制得 6 块石砖台阶。2 块台阶竖排制得 1 块雕纹石砖，余 4 块台阶。树冠下首轮未放置，重登后放在 `(-42,99,4)`，上方树叶阻碍起跳 | [制作](qa-results/stage9/B/ritual.log) · [台阶](qa-results/stage9/B/client/ritual-recipe3-4.png) · [祭坛](qa-results/stage9/B/client/ritual-recipe3-9.png) · [放置日志](qa-results/stage9/B/ascend.log) · [现场](qa-results/stage9/B/client/ascend-placed.png) |
| 凝气初期 → 中期 | 清理树叶跳上 `(-42,100,4)`。修为 34、灵气 20、原石 1，22:48:33 开始普通玩家仪式，原石减至 0。仰望后潜行，22:48:37 游戏提示突破成功。22:48:38 查询为凝气中期、修为 8、灵气 11/30。原样记录含自然恢复和潜行修炼的读数 | [日志](qa-results/stage9/B/focus.log) · [开坛前](qa-results/stage9/B/client/focus-before.png) · [仰望](qa-results/stage9/B/client/focus-rise.png) · [收势](qa-results/stage9/B/client/focus-lower.png) · [成功](qa-results/stage9/B/client/focus-after.png) |
| 重登再采 | 登入时仍为凝气中期、修为 8、灵气 13。再次步行到 `(-100,93,57)` 采石，实际入包 1 块，下方有 1 块地面掉落。只将已入包的 1 块计为可用材料 | [日志](qa-results/stage9/B/quarry.log) · [重登](qa-results/stage9/B/client/quarry-gate.png) · [再采](qa-results/stage9/B/client/quarry-drops.png) |
| 回到坛边 | 重登持有 1 块灵石原石。步行返程，在工作台和树叶之间反复尝试上坛，自动寻路在 `(-41,99,5)` 停下 | [日志](qa-results/stage9/B/late.log) · [受阻](qa-results/stage9/B/client/late-blocked.png) |
| 凝气中期 → 后期 | 清理坛边树叶，跳上同一祭坛。落地潜行，修为从 8 增至 120。持 1 原石开坛、仰望并潜行，22:53:53 收到突破成功。原石余 0，修为 4、灵气 15/40 | [日志](qa-results/stage9/B/train.log) · [开坛前](qa-results/stage9/B/client/train-before.png) · [仰望](qa-results/stage9/B/client/train-rise.png) · [收势](qa-results/stage9/B/client/train-lower.png) · [结算](qa-results/stage9/B/client/train-after.png) |
| 筑基准备 | 重登核对凝气后期，下一次需要 270 修为、20 灵气和 1 原石。夜间走回矿点，在 `(-101,92,58)` 生命降至 8/22、食物 17，未拾得原石。画面右侧有骷髅，日志不足以判断所有伤害来源 | [日志](qa-results/stage9/B/slope.log) · [重登](qa-results/stage9/B/client/slope-gate.png) · [坡地](qa-results/stage9/B/client/slope-end.png) |
| 回岸保存 | 使用已解锁的醒来功能，22:57:15 回到主世界开元寺 `(73,71,-20)`。凝气后期、修为 4、灵气 40/40、生命 8、食物 17。M04 仍显示交班台，确认正常保存 | [日志](qa-results/stage9/B/wake.log) · [醒来](qa-results/stage9/B/client/wake-wake.png) · [任务簿](qa-results/stage9/B/client/wake-end.png) |

## B 档续测 · 死亡、拾回与筑基

封存回岸现场后，在[独立续玩目录](qa-results/stage9/continuation/client/saves/survival)复制同一 B 档并继续。沿用原角色、相同的正式模组和世界数据。续测中的死亡与物品损失保留，未恢复到前一备份。以下为连续的 13 次会话。

| 会话 | 实际进度、物品和问题 | 证据 |
|---|---|---|
| 夜间休整 | 在开元寺 `(73,71,-20)` 食用雾铃花，饱食度 17 → 18，获得速度效果，生命随后从 8 回到 9，饱食度回落至 17。原地潜行，修为 4 → 280。下次登入为 283 | [记录](qa-results/stage9/continuation/nourish.log) · [食用后](qa-results/stage9/continuation/client/nourish-ate.png) · [修炼](qa-results/stage9/continuation/client/nourish-end.png) |
| 白天回矿 | 等待自然天亮后再次翻牌，走到 `(-101,92,57)`。低处仍有掉落，本次另开采 1 块灵石，背包新增原石 1 块，无法确定是哪一块。生命降至 2。重登用醒来回主世界 `(73,71,-21)`，283 修为和原石保留 | [开采](qa-results/stage9/continuation/sunrise.log) · [掉落附近](qa-results/stage9/continuation/client/sunrise-edge.png) · [入包](qa-results/stage9/continuation/client/sunrise-end.png) · [回岸](qa-results/stage9/continuation/rescue.log) · [现场](qa-results/stage9/continuation/client/rescue-end.png) |
| 返坛失败 | 低生命返梦，23:09:42 在 `(-32,98,3)` 被骷髅射杀，背包清空。未开始筑基仪式。此处应先补给、恢复生命并准备防护 | [死亡日志](qa-results/stage9/continuation/foundation.log) · [死亡现场](qa-results/stage9/continuation/client/foundation-stop.png) |
| 正常重生 | 点重生后出现在主世界 `(-10,70,10)`，空背包，凝气后期、283 修为、40 灵气，M04 仍在交班台步骤。再次入梦步行拾回原石、钻石镐、2 份佛珠精华、12 瓶附魔之瓶、5 枚紫水晶碎片、2 木板和 2 木棍。留舱戒、附魔书和 4 块石砖台阶没有拾回。坛边又受伤至约 5.33，正常醒来回重生点 | [重生及拾回](qa-results/stage9/continuation/recover.log) · [重生](qa-results/stage9/continuation/client/recover-spawn.png) · [拾取](qa-results/stage9/continuation/client/recover-search400.png) · [撤离](qa-results/stage9/continuation/sheltered.log) · [主世界](qa-results/stage9/continuation/client/sheltered-end.png) |
| 就地取材 | 主世界土坡 `(-6,72,9)` 一度受阻。分层清理土石后走到 `(16,77,4)`，取下 `Z 4、3` 的两块石砖台阶。背包另有 9 泥土、1 圆石 | [坡下](qa-results/stage9/continuation/slabs.log) · [受阻画面](qa-results/stage9/continuation/client/slabs-blocked.png) · [尝试一](qa-results/stage9/continuation/rise.log) · [尝试二](qa-results/stage9/continuation/climb.log) · [取材](qa-results/stage9/continuation/stairs.log) · [入包](qa-results/stage9/continuation/client/stairs-done.png) |
| 制坛 | 2×2 合成格内竖排台阶。第一次用已占用的快捷栏槽交换结果未取出，关窗后材料退回。重登改用普通点击取出，成功合成并放置雕纹石砖 `(16,77,3)` | [首次尝试](qa-results/stage9/continuation/shorealtar.log) · [未放置](qa-results/stage9/continuation/client/shorealtar-placeStop.png) · [重试](qa-results/stage9/continuation/initiate.log) · [配方](qa-results/stage9/continuation/client/initiate-recipe3-3.png) · [祭坛](qa-results/stage9/continuation/client/initiate-placed.png) |
| 凝气后期 → 筑基初期 | 站上主世界 `(16,78,3)`。开坛前 283 修为、40 灵气、原石 1。23:23:40 持原石开坛，原石减至 0。仰望后潜行，23:23:44 收到“突破成功，已达筑基期初期”。查询为修为 19、灵气 20/50。游戏提示解锁基础御剑和调息疗伤 | [结算日志](qa-results/stage9/continuation/initiate.log) · [开坛](qa-results/stage9/continuation/client/initiate-before.png) · [仰望](qa-results/stage9/continuation/client/initiate-rise.png) · [收势](qa-results/stage9/continuation/client/initiate-lower.png) · [成功](qa-results/stage9/continuation/client/initiate-after.png) |
| 筑基重登 | 同一位置读回 `foundation_early`、修为 19，任务簿仍是 M04 第 2 步。使用游戏提示的 `/cultivation use mend` 共 5 次，生命从约 5.33 回至 23。末次采样灵气 38/50，饱食度 16 | [重登日志](qa-results/stage9/continuation/mend.log) · [任务簿](qa-results/stage9/continuation/client/mend-before80.png) · [首次疗伤](qa-results/stage9/continuation/client/mend-heal95.png) · [存档前](qa-results/stage9/continuation/client/mend-end.png) |

## B 档续测 · 采矿、熔炼和返梦

从筑基后检查点复制到[续玩目录](qa-results/stage9/flight/client/saves/survival)，使用相同的角色和模组。脚本的 `BATCH` 行记录输入，`S9 tick` 和 `menu` 行分别记录人物与菜单。辅助程序读取地下矿层，低血量时尝试游戏自带的调息疗伤。每次开采都需要走到交互距离内，瞄准并持工具挖掘。方块扫描和动作排队均不算入包。

| 环节 | 当次实测 | 证据 |
|---|---|---|
| 矿道入口 | 从主世界筑基祭坛步行到 `(3,77,-9)` 附近。首次长按挖掘没有破坏目标，未获铁料。保留该次结果，退出后调整独立客户端脚本，按准星命中调用生存客户端的开始和持续挖掘操作。正式模组没有改动 | [首次日志](qa-results/stage9/flight/trail.log) · [未挖动](qa-results/stage9/flight/client/trail-digging.png) · [重试脚本](qa-results/stage9/flight/trail2.java) |
| 粗铁和熔炉 | 在 `(4,78,-9)` 向下开掘，第一处铁矿 `(3,69,-10)`。第 1068 刻有粗铁 1、圆石 12。入梦后向西步行，第 1800 刻重新看到背包有 1 枚留舱戒，未用补领指令。无法由背包名称确认戒指实例标识。梦境工作台消耗 8 圆石合成熔炉。放置时遭到攻击，调息后醒来。第 2577 刻回到矿道，生命 17、灵气 8 | [会话日志](qa-results/stage9/flight/trail2.log) · [铁料](qa-results/stage9/flight/client/trail2-iron.png) · [工作台附近](qa-results/stage9/flight/client/trail2-bench1.png) · [熔炉入包](qa-results/stage9/flight/client/trail2-stove.png) · [回岸](qa-results/stage9/flight/client/trail2-safety.png) |
| 炼铁和采铜 | 在 `(4,69,-10)` 放熔炉，消耗 1 云杉木板熔炼 1 粗铁，取到铁锭 1。沿矿道取得另一份粗铁。向上开采 `(-4,72,-6)` 和 `(-4,73,-6)`，第 4715 刻菜单记录粗铜 7。到 `(2,69,-13)` 上方开采煤矿，拾取煤炭 2 | [熔炼](qa-results/stage9/flight/client/trail2-smelt.png) · [铁锭](qa-results/stage9/flight/client/trail2-ingot.png) · [铜矿现场](qa-results/stage9/flight/client/trail2-haul.png) · [采煤](qa-results/stage9/flight/client/trail2-fuel.png) |
| 炼铜和修炼 | 熔炉投入粗铜 7、煤炭 1。在矿道潜行修炼。第 7732 刻出料槽有铜锭 7，第 8055 刻确认入包，另有煤炭 1、铁锭 1、粗铁 1、木棍 2。此时筑基初期，修为 315，灵气 50，任务仍为 M04 | [点火](qa-results/stage9/flight/client/trail2-refining.png) · [出料](qa-results/stage9/flight/client/trail2-output.png) · [修为与背包](qa-results/stage9/flight/client/trail2-stock.png) |
| 返梦采石 | 等待天亮期间在矿道潜行，修为升至 1515。再次翻牌入梦，步行到云海矿坡。用钻石镐清掉凝灰岩，开采 `(-101,90,57)`、`(-101,91,56)`、`(-101,90,56)` 的 3 块灵石。第 15594 刻醒来，主世界背包内有 3 块原石 | [采前](qa-results/stage9/flight/client/trail2-newface.png) · [采后](qa-results/stage9/flight/client/trail2-deep.png) · [返岸](qa-results/stage9/flight/client/trail2-refuge.png) |
| 制作飞剑和纳物戒 | 再入梦，步行到工作台 `(-41,99,3)`。用 1 原石、1 铁锭、1 木棍合成飞剑。再用 1 原石和 4 铜锭合成纳物戒。第 16556 刻背包中飞剑、纳物戒、留舱戒各 1，余 1 原石、3 铜锭、1 木棍 | [材料](qa-results/stage9/flight/client/trail2-craft.png) · [飞剑配方](qa-results/stage9/flight/client/trail2-sword.png) · [纳物戒配方](qa-results/stage9/flight/client/trail2-ring.png) · [成品](qa-results/stage9/flight/client/trail2-equipped.png) |

## B 档续测 · 纳物戒、御剑与拜师

| 环节 | 当次实测 | 证据 |
|---|---|---|
| 纳物戒存取 | 第一次走通用容器点击，`trail2` 第 16854 刻铜锭仍在玩家槽 20，未存入。检查[戒指界面](src/main/java/com/example/examplemod/storage/RingScreen.java)后改用界面鼠标点击。`trail3` 第 95 → 120 刻，3 铜锭由玩家槽 20 移到戒内槽 0。关闭界面并正常退出。`trail4` 重登第 93 刻槽 0 仍为 3，取回后第 115 刻槽 0 空、槽 20 有 3，光标为空。该次交互未观察到增减 | [首次记录](qa-results/stage9/flight/trail2.log) · [存入日志](qa-results/stage9/flight/trail3.log) · [存入](qa-results/stage9/flight/client/trail3-deposit.png) · [重登日志](qa-results/stage9/flight/trail4.log) · [重开](qa-results/stage9/flight/client/trail4-reopen.png) · [取回](qa-results/stage9/flight/client/trail4-retrieved.png) |
| 实飞 | `trail4` 第 155 刻站在 `(-39,99,9)`，灵气 50。持飞剑仰视并右击，第 195 刻 `(-39,107,13)`，灵气 45。第 252 刻 `(-39,109,30)`，灵气 39。转向东，第 304 刻 `(-26,109,32)`，灵气 35。三个空中采样均为 `SwordFlight` 载具 341，跨越 X 和 Z 区块边界。执行普通玩家降落动作 `/cultivation land`，第 421 刻落在 `(-26,107,32)` 树冠，已离开载具，灵气恢复到 45，生命仍为 17。G 键映射未单独验证 | [起点](qa-results/stage9/flight/client/trail4-runway.png) · [升空](qa-results/stage9/flight/client/trail4-rising.png) · [平飞](qa-results/stage9/flight/client/trail4-cruise.png) · [转向](qa-results/stage9/flight/client/trail4-turn.png) · [落地](qa-results/stage9/flight/client/trail4-landed.png) |
| 交班台和 M04 | 树冠再次起飞时横向受阻，仍消耗灵气。降落后清理树叶，先向上飞，再向东南飞行，在 `(23,89,104)` 落地。步行至 `(82,93,192)`，交班台出现晏衡的问题，选择“两页同出一份底稿”。23:53:12 确认 M04 完成，获得同墨账页与渡工试资格。站上交班台试学后进入 M05 第 2 步。查询灵脉提示此处未感应到，六域行录均未得印 | [阻挡](qa-results/stage9/flight/client/trail4-leg1.png) · [树冠](qa-results/stage9/flight/client/trail4-canopy.png) · [航程](qa-results/stage9/flight/client/trail4-cloud.png) · [交班题](qa-results/stage9/flight/client/trail4-question.png) · [M04 结算](qa-results/stage9/flight/client/trail4-m04.png) · [六域](qa-results/stage9/flight/client/trail4-local.png) |
| 试学、拜师和 M05 | 同一位置重登确认 M05 第 2 步。选择太虚路线，试学时依次操作主缆与支索，取得“渡客稳稳抵台”反馈。向顾照川拜师，正式救援再操作两步，23:54:50 收到 M05 完成提示。`/sect` 显示太虚剑宗为本门，声望 0，主线更新至 M06 第 1 步。没有测试其余师承或驻地委托 | [日志](qa-results/stage9/flight/trial.log) · [试学](qa-results/stage9/flight/client/trial-lesson.png) · [拜师](qa-results/stage9/flight/client/trial-mentor.png) · [救援](qa-results/stage9/flight/client/trial-rescue.png) · [第二步](qa-results/stage9/flight/client/trial-rope.png) · [结算](qa-results/stage9/flight/client/trial-finish.png) · [本门](qa-results/stage9/flight/client/trial-roster.png) |

## B 档续测 · 功法和西悬桥途中遇险

在[同档续玩目录](qa-results/stage9/journey/client/saves/survival)从拜师后继续。日志跨过午夜，以下最后两次拾回发生在 12 月 13 日。没有恢复到死亡前的副本。

| 环节 | 当次实测 | 证据 |
|---|---|---|
| 本门功法 | 重登仍为太虚剑宗、M06 第 1 步。交班台装备听隙剑诀，画面提示已装备。向空中施展，画面提示“听隙剑诀未产生效果”，采样灵气仍 50。未验证命中和多功法组合 | [日志](qa-results/stage9/journey/west.log) · [重登](qa-results/stage9/journey/client/west-records.png) · [装备](qa-results/stage9/journey/client/west-equip.png) · [对空施展](qa-results/stage9/journey/client/west-spell.png) |
| 第二次死亡 | 向西悬桥方向分段御剑，落到 `(-34,140,204)` 附近。23:58:12 在梦境 `(-40,138,205)` 被僵尸杀死。生命归零时客户端仍显示旧背包，须以重生后读数确认损失。尚未到达西悬桥 | [降落处](qa-results/stage9/journey/client/west-rest1161.png) · [死亡现场](qa-results/stage9/journey/client/west-stop.png) |
| 重生与首次拾回 | 点击重生回到主世界 `(1,78,-3)`。背包为空，筑基初期、1515 修为、太虚师承及 M06 保留。再入梦从渡口步行返回，经过 `(-39,138,204)`。醒来时已有纳物戒、原石、紫水晶碎片 5、粗铁、煤、铜锭 3、云杉木板和圆石 33 | [日志](qa-results/stage9/journey/rebirth.log) · [宗门](qa-results/stage9/journey/client/rebirth-record.png) · [空背包](qa-results/stage9/journey/client/rebirth-bag.png) · [主线](qa-results/stage9/journey/client/rebirth-book.png) · [首次回岸](qa-results/stage9/journey/client/rebirth-shore.png) |
| 第二次拾回 | 再次步行返梦，用加载区块的掉落实体定位，经过 `(-36,131,193)`、`(-42,133,198)`、`(-46,137,206)`，补回飞剑、留舱戒和钻石镐。生命下降时使用调息与正常醒来。最终背包中仍缺佛珠精华 2、附魔之瓶 12、木棍 1、泥土 12 和凝灰岩 1。未确认这些掉落是否还会保留 | [日志](qa-results/stage9/journey/search.log) · [飞剑附近](qa-results/stage9/journey/client/search-sword.png) · [留舱戒](qa-results/stage9/journey/client/search-ring.png) · [钻石镐](qa-results/stage9/journey/client/search-pick.png) · [最后画面](qa-results/stage9/journey/client/search-end.png) |

## B 档续测 · 分潮针

从第二次回收后存档继续，进入[主世界矿道](qa-results/stage9/relic/client/saves/survival)，站在 `(4,69,-9)`。本段保留[全程日志](qa-results/stage9/relic/needle.log)和[输入记录](qa-results/stage9/relic/needle.java)。

1. 在 `(4,69,-10)` 使用先前放置的熔炉，将 1 份粗铁用 1 块煤熔成铁锭，拆出 9 铁粒。使用背包合成栏，按[分潮针配方](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/relic/tide_needle.json)投入铁粒、铜锭、灵石原石各 1 份。第 1257 刻结果槽出现法宝器物，取出后留下 8 铁粒、2 铜锭、0 原石。见[熔炼](qa-results/stage9/relic/client/needle-melted.png)、[合成](qa-results/stage9/relic/client/needle-recipe.png)及[主手器物](qa-results/stage9/relic/client/needle-vessel.png)。
2. 主手右击后提示“炼化成功，可在法宝图鉴中装备”。使用玩家装备动作后显示“本命法宝已装备”。尝试培养时提示“背包内的灵石原石不足”。[炼化](qa-results/stage9/relic/client/needle-bound.png) · [装备](qa-results/stage9/relic/client/needle-equip.png) · [缺料提示](qa-results/stage9/relic/client/needle-training.png)。实际培养增长、催动和重登后的法宝状态均 UNVERIFIED。
3. 第 1604 刻后脚本队列已空，随后记录到选中飞剑、位置移动和熔炉与背包界面变化，输入来源不明。这段移动不算作测试进度。最后一次采样为第 5390 刻，客户端已正常保存退出。为避免与其他输入冲突，停止自动操作，人工续玩时应先确认游戏窗口由单一操作者控制。见[退出画面](qa-results/stage9/relic/client/needle-end.png)。

## 分项判定

各编号对应本次验收清单。PASS 只覆盖该行的具体观察。PARTIAL 有实际游玩记录但覆盖不足。UNVERIFIED 缺少所要求的实玩结果。后文所有导航坐标和掉落预期都不能补作实测证据。

| 部分 | 状态 | 已有证据与缺口 |
|---|---|---|
| 一 · 主世界探索 | PARTIAL | 1.1 关帝庙只获方位，1.3 清净寺、1.4 草庵未到，三项均 UNVERIFIED。1.2 开元寺探索 PASS。1.5 四处奖励 PARTIAL，只验证开元寺隐藏箱和委托。1.6 问渡前拦截、完成 M01 后入梦、M02 前后醒来条件 PASS。四处全部完成后再入梦的指定顺序 UNVERIFIED |
| 二 · 初期修炼 | PASS | 2.1 云海仙境到场、2.2 采集雾铃花和灵石原石、2.3 凝气两次小期突破、2.4 留舱戒和纳物戒存取及重登、2.5 筑基突破和重登、2.6 飞剑合成及起飞、跨区块转向、降落均有实测。范围限于 B 档单人流程 |
| 三 · 中期探索 | PARTIAL | 3.5 加入太虚剑宗并重登 PASS。3.6 功法 PARTIAL，已装备听隙剑诀，未验证有效命中和组合。3.8 中期剧情 PARTIAL，M04、M05 完成，M06 未敲铃。3.1 幽竹、3.2 寒霄、3.3 两地专属采集、3.4 找到天然灵脉均 UNVERIFIED。3.7 法宝 PARTIAL，分潮针制作、炼化和装备成功，培养因原石不足未完成 |
| 四 · 后期修炼 | UNVERIFIED | 4.1 幽墟、4.2 幽墟玄铁与空冥石、4.3 纯度与加工、4.4 洞府和聚灵阵、4.5 化神与婴变、4.6 九霄与归墟均未实玩 |
| 五 · 终局试炼 | UNVERIFIED | 5.1 羽化、5.2 羽化献核、5.3 守阵轮值、5.4 最终主线、5.5 奖励与后续探索均未实玩 |

第四、五部分没有相应境界存档、实际任务、物品、实测坐标、截图或日志。第三部分未到场的地点亦无实玩证据。当前无法证明按指定顺序从新世界走到羽化终局。B 档两次死亡及飞行受阻有证据，尚无证据将其归因于主线程序缺陷。

## 留档与下一步

A 档 9 次会话、48 张截图、190 条状态采样。B 档从建档至回岸 28 次、182 张、262 条，至筑基后新增 13 次、78 张、136 条，至拜师后新增 5 次、84 张、165 条，西行及两次回收新增 3 次、25 张、42 条，法宝测试新增 1 次、10 张、27 条。两档共 **59 次会话、427 张截图、822 条状态采样**。截图包含途中和受阻画面。使用[核验脚本](tools/stage9-qa/verify.py)检查清单哈希、PNG 数据块、存档与备份逐文件一致性、角色和生存模式、退出保存及报告链接。在项目根目录执行 `python tools/stage9-qa/verify.py` 即可复核。

- [A 档备份](qa-results/stage9/A-survival.zip)保留死亡待重生现场。[B 档中途备份](qa-results/stage9/B-survival.zip)保留回岸现场。[B 档筑基备份](qa-results/stage9/B-foundation.zip)保留重生、拾回、筑基及疗伤后的进度。[拜师后备份](qa-results/stage9/B-flight.zip)及[第二次回收备份](qa-results/stage9/B-journey.zip)分别保留 M05 结算和第二次死亡回收后的状态。[当前续玩备份](qa-results/stage9/B-relic.zip)保留分潮针装备后的进度。六份备份各自保存完整 `survival` 目录，排除运行时锁文件。从项目根目录按[校验清单](qa-results/stage9/SHA256SUMS.txt)核对原始日志、截图、各次输入脚本快照和存档包。日志里的时分秒按原文记录。部分脚本标准输出的中文按钮名编码异常，结算以游戏聊天、截图和库存为准。
- B 档中途备份的[原版统计](qa-results/stage9/B/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)显示游戏时间 19890 刻、步行 1067.55 米、退出 28 次、采挖灵石 3 块、拾取原石 2 块。两个仪式各耗 1 块。当时背包有留舱戒 1、雾铃花 1、佛珠精华 2、附魔书 1、附魔之瓶 12、钻石镐 1、紫水晶碎片 5、云杉木板 2、木棍 2、石砖台阶 4。雾铃花可食用，当时无剩余原石。
- B 档[筑基时统计](qa-results/stage9/continuation/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)为 29559 刻、步行 1384.88 米、退出 41 次、死亡 1 次。共开采 4 块灵石，原石拾取计数为 4，其中包括死亡后重新捡起的 1 块。实际三次开坛各用 1 块，当时背包中没有原石。另有云杉木板 2、附魔之瓶 12、钻石镐 1、紫水晶碎片 5、木棍 2、泥土 9、圆石 1、佛珠精华 2。
- 测试使用独立客户端脚本，按键、视角、快捷栏选择、容器点击和普通玩家任务动作均经游戏处理。脚本读取已加载区块的方块、实体、掉落和配方，包含对地表下方方块的检查。实测能说明这些交互在本档中发生，无法据此评价盲玩难度、多人隔离或可选依赖。未在正式 JAR 内加入测试程序。每个客户端日志旁的同名 `.java` 是当次操作记录。人工续玩默认停用自动操作。
- 在项目根目录使用 JDK 21，运行 `python tools/stage9-qa/resume.py B`。它沿用离线角色与本机 Gradle 缓存，在独立目录首次解压 B 档分潮针装备后备份，后续只打开同一续玩副本。A 档可将参数改为 `A`。不要在原始证据目录直接续玩。使用其他账号打开可能读到不同玩家数据。续玩启动器已通过 A 档和 B 档最终备份完整性、模组哈希及离线编译检查，未将手动游玩计入结果。
- B 档[拜师后统计](qa-results/stage9/flight/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)记录合成 1 飞剑、1 纳物戒、1 熔炉、1 铁锭、7 铜锭。[回收时统计](qa-results/stage9/journey/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)记录 60261 刻，步行 2198.66 米，退出 49 次，死亡 2 次。回收后采样在主世界 `(1,78,-3)`，筑基初期，修为 1515，灵气 0/50，生命约 13.17，饱食度 15。背包包括两次拾回的 11 种物品，详见 `search.log` 第 2045 刻。
- [最新统计](qa-results/stage9/relic/client/saves/survival/stats/cbb742cf-f623-3abf-becf-74c4b0ee719d.json)记录 65656 刻、步行 2269.07 米、退出 50 次、死亡 2 次、合成法宝器物 1 次。最后位置为主世界 `(4,69,-9)`，筑基初期、修为 1515、灵气 50/50、生命约 15.17、饱食度 15。背包有飞剑、两种戒指、钻石镐、8 铁粒、2 铜锭、1 云杉木板、5 紫水晶碎片和 33 圆石。最后确认的任务为 M06 第 1 步。
- B 档下一步先备足食物和防护，核对法宝图鉴。矿道可用圆石逐层垫高脱出。再次开坛提示需 2 原石、480 修为和 25 灵气，另备 1 原石供法宝培养，需再采至少 3 块。矿坡 `(-101,90,57)` 附近已部分挖空。梦境工作台 `(-41,99,3)`、祭坛 `(-42,99,4)` 及主世界祭坛 `(16,77,3)` 均已实测。M06 需到西悬桥 `X -416 Z 245` 敲铃，北潮坝 `X 96 Z -330` 辨铃，最后返回交班台。驻地与任务地点坐标有差异。B 档可补访其余古迹。若要验收四处古迹依次完成后再首次入梦，需从 A 档重生或新建普通生存世界，全程用同一角色完成。

## 人工续测清单

以下为操作步骤和通过标准，表内的坐标均为导航参考。到场后用 F3 再取实值，记录人物境界、前后库存与时间，保留现场截图和当次 `logs/latest.log`。在游戏正常退出后复制同一个世界目录备份。不要在副本中挑选有利结果拼接进度。

### 第一部分 · 主世界探索

优先备齐食物、床、火把、工具和护甲。按 `/mengxu` 的「步行方位」确认当前目标，使用普通交通工具或步行。以下坐标只适用于 A 档种子 `61027`，不适用于 B 档。取自[同种子旧测参考点](build/heritage-qa/first-pass.txt)。每处走近地标直到出现探索提示，找到讲述者，接受委托，开隐藏箱和专属箱，预留主背包空间。交回后核对委托奖励，重开箱和重登检查唯一遗珍没有再次领取。

| 古迹与讲述者 | 参考 XYZ | 委托及预期物资 | 专属箱预期 |
|---|---|---|---|
| 关帝庙 · 守祠武师 | 2712,74,3136 | 崇德堂后查箱，回报获 3 钻石 | 青龙偃月刀 |
| 开元寺 · 知客僧 | -1148,67,-2032 | 功德堂查箱，回报获佛珠精华 | 开元佛珠 |
| 清净寺 · 古商旅后裔 | 2231,97,752 | 查古井货箱，交 4 蓝色染料，获头巾精华 | 清净头巾 |
| 草庵 · 古迹守望者 | 3105,83,-10561 | 西侧石台查箱，交 2 本书，获火炬精华 | 摩尼火炬 |

在讲述者对话中点「问渡」，完成 M01 的翻牌和辨认尾缆。在干燥地面站稳，点任务簿「翻牌入梦」，核对客户端维度和落脚点。主线允许任一古迹作为首锚，四处探索分别验收。参考[古迹说明](HERITAGE.md)和[任务说明](docs/梦墟问道/任务系统游玩说明.md)。

### 第二部分 · 初期修炼

1. 在栖潮渡核对梦境维度和云海区域，按湿脚印系两根缆，再去亭背拉第三根。确认 M02 已结，实际验证醒来与再入梦。完成 M03 借戒、取线、缝袖和听答。截图区分剧情留舱戒与独立储物戒指。
2. 备钻石镐采灵石，覆盖灵土处另备钻石铲，或找露出的岩壁。实采灵石原石、铜、铁和木材，记录第一个资源点。按[纳物戒配方](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/holding_ring.json)用 4 铜锭与 1 灵石原石制作。存入有明确计数的物品，关闭界面、退出再开并取回，核对总数。
3. 落地潜行，查看 `/cultivation`。每小期站上雕纹石砖，持足量灵石原石执行正常仪式 `/cultivation breakthrough`，仰望约两秒，收到提示后潜行约两秒。依次记录凝气中期、后期、筑基初期，逐次核对修为、灵气、祭材和境界。参考[突破说明](docs/realm-combat.md)。
4. 按[飞剑配方](src/main/resources/data/dreamingofvisitingcoraltrees/recipe/jade_flying_sword.json)沿左下至右上放木棍、铁锭、灵石原石。持剑右键起飞，跨区块转向、升降，按 G 落地，录下消耗和最终位置。

### 第三部分 · 中期探索

1. 先完成云海试炼，筑基后进入幽竹，金丹后进入寒霄。用 `/expeditions` 核实最近祭坛，分别采集七叶药苗、青木灵晶矿料、霜衣苔与寒霜系矿料，记录矿脉与首通掉落的不同来源。按下表逐印验收。
2. 找到天然核心与相邻脉纹，使用 `/lingmai` 查看属性、半径和储量。潜行持紫水晶碎片瞄准核心执行 `/lingmai collect`，对照余额减少 12 和所得矿料。重进再查同一坐标。
3. 依据 `/sect` 到驻地，在弟子处接委托、藏书阁查旧录、交 4 份物资。检查声望和师承。走完 M04–M06 核账、四门试学、选择师父及渡工试。核对[门派记录](docs/五大宗门.md)与故事师承一致。
4. 以书和小麦种子、书和铜锭分别制作青元调息诀和紫霆指秘籍，正常学习并按 K 装备。对比搭配前后灵气、熟练度、冷却。用灵石原石、铜锭、铁粒制作分潮针，右键炼化，按 J 装备并使用，投入实采原石培养，检查重登后的等级记录。参考[功法](docs/techniques.md)与[法宝](docs/relics.md)。
5. 随剧情推进清净寺货签、沉城原簿和草庵自述，返回渡口唤名。沉城相关步骤跨到幽墟后据实补记 M07–M09，避免提前结算中期剧情。

### 第四部分 · 后期修炼

1. 逐小期突破至元婴，进入幽墟，分别实采幽墟玄铁与空冥石。主手拿矿、副手纸，潜行右击制图台鉴定。用空出料槽熔炼，核对精材保留纯度和鉴定状态。用同矿同档已鉴定精材 3 份及副手下界石英潜行右击锻造台，检查升档与消耗。参考[纯度说明](ORE_QUALITY_REPORT.md)。
2. 在适合的灵脉范围内放磁石，站上去持青木灵晶执行 `/dongfu claim`，用 `/dongfu store` 存取物品。站在磁石上持镇潮阵盘执行 `/zhen gather`，比较布阵前后同一时长的潜行修为、灵气和储量。
3. 正常完成元婴后期至化神、化神至婴变各小期。游历九霄，完成 M10–M12 的质证、复核灯位与实演换手。婴变后期到归墟，确认前五印，完成六印镇潮坛试炼。每处持对应植物右键祭坛磁石，按现场规则完成挑战。

| 区域 | 最低境界 | 首组磁石参考 XYZ | 祭物 |
|---|---|---|---|
| 云海仙境 | 凝气初期 | -56,99,8 | 雾铃花 |
| 幽竹灵谷 | 筑基初期 | 256,100,992 | 七叶药苗 |
| 寒霄雪域 | 金丹初期 | -872,204,-1192 | 霜衣苔 |
| 幽墟遗境 | 元婴初期 | 1512,74,248 | 凝露石耳 |
| 九霄天宫 | 化神初期 | 1528,229,-760 | 星纹莎草 |
| 归墟禁地 | 婴变后期且前五印齐 | 2328,41,1032 | 潮灯草 |

以上来自[试炼区域定义](src/main/java/com/example/examplemod/exploration/Sanctuary.java)及[祭坛交互](src/main/java/com/example/examplemod/exploration/Expeditions.java)。实际选择的周期祭坛坐标须单独记录。

### 第五部分 · 终局试炼

当前版本中，婴变后期升羽化初期以守阵见证、羽化印记和献核记录为前置。按[特殊任务说明](SPECIAL_QUEST_REPORT.md)调整执行先后，保留全部验收项。

1. 核对归墟首通的两枚晶核、六印回潮阵秘籍、云鹤仙冠器物和六印归潮戒。拍摄 `/expeditions` 六印与 `/specialquest status`。再次挑战时区分首通和重复奖励。
2. 在归墟坛持镇潮阵盘右击磁石接班。按东、西检查阵脚，回阵心确认消耗两枚玄阴石。潜行持潮灯草按顺序交互 `(2408,48,907)`、`(2417,48,907)`、`(2440,48,907)`，核对仅末站耗一株。
3. 在原坛磁石上持阵盘启动 `/zhen guard`。有效守潮每满 600 刻，依次点北、东、南阵脚。中途退出再登核对进度。三项完成回原坛确认合领一核，重复点击不得多得，验证可再次接班。
4. 以实得两核按配方制作归墟羽化宝印，催动留印。接取羽化献核，在原坛主手持剩下的一枚精制晶核，潜行右击磁石并确认。核对扣一核、修为增加 1200、灵气恢复最多 12，重登后再次提交不得重复支付。完成正常开坛仪式并截图羽化初期读数。
5. 完成 M13 牵回两名渡客、M14 架桥和三次报标、M15 草签及最终署名。保存结局、奖励、回访对话和已完成任务簿。正常退出，重进后核对署名、境界、戒库和任务，再返梦探索一处新地点。只记录本角色实际选择的结局。

### 每次补录格式

| 流程编号与时间 | 世界备份和角色 UUID | 境界、修为、灵气前后值 | 任务节点前后值 | 物品来源、消耗与余额 | 维度、群系、XYZ | 截图或视频、日志行 | 问题及复测结果 |
|---|---|---|---|---|---|---|---|
| 待实测 | — | — | — | — | — | — | UNVERIFIED |
