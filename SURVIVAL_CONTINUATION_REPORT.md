# 阶段九续验与风险复测

2026 年 12 月 13 日 · Minecraft 1.21.1 · NeoForge 21.1.267 · Zulu 21 · Windows

## 验收范围

本轮延续 [B 档原包](qa-results/stage9/B-relic.zip)。[原始验收](SURVIVAL_PLAYTHROUGH_REPORT.md)与[前轮修复](SURVIVAL_RISK_FIX_REPORT.md)保留原判定。角色 survivalOwner，UUID 为 `cbb742cf-f623-3abf-becf-74c4b0ee719d`。单人客户端用[独立输入工具](tools/stage9-next/src/main/java/survivalqa/Walk.java)操作按键、视角、背包和玩家指令，读取已加载方块辅助寻路。未用创造模式、发物、传送指令、修改境界、跳任务或回滚。专服模拟玩家与 GameTest 均不计入生存成长。

- 筑基中期前使用前轮包 `a5f22532bd44a4ce9dd23bf2bc959d9b479765c8779b5216c2763b1b04d8eaa7`。B 实例关服后保存为 [B-middle.zip](qa-results/stage9-next/B-middle.zip)。
- 修复后四个客户端各自从 B-middle 解压，只有 `final-none` 继续推进主线。各组的材料、经验与任务进度互不合并。最终包 SHA-256 为 `6fcd97d0db1f95623eb1219e7c9933186ec8c2fbfc42759b87c593edb4915699`。
- `.route` 仅为计划。以同名日志内 `action=`、`S9 tick=`、`NOTICE` 和截图判定实际执行。`NOTICE` 最后一列为 UTF-8 消息的 Base64。早期路线中的 `press 5 left` 没有执行挖掘，实际挖掘由 `dig` 完成。首轮四组的 `specialquest status` 未进入白名单，已在最终四组补测。当前工具对未授权指令记录拒绝并停机。

## 同一角色的生存记录

| 测项 | 实际结果与判定 | 证据 |
|---|---|---|
| 采矿、工具与培养 | 从渡亭 `(17,94,1)` 步行回到 `(-102,91,57)`。钻石镐敲灵土仅收到一次钻石铲提示。换到 `(-102,92…90,56)` 实采三块灵石，三块原石入包。培养分潮针消耗一块，重登仍为 2 级、0/8、24/24，剩两块。铁粒敲灵石收到钻石镐提示。实采、两种提示与首次培养持久化 PASS。未单独测第 60 刻边界 | [返矿](qa-results/stage9-next/mining.log) · [实采](qa-results/stage9-next/stones.log) · [入包](qa-results/stage9-next/B/stones-chips.png) · [培养](qa-results/stage9-next/B/stones-trained.png) · [重登](qa-results/stage9-next/B/second-persisted.png) |
| 遇险与脱困 | 二次采集时生命降到约 6.17，保护停机。重登用调息疗伤四次，正常醒来至主世界 `(4,69,-9)`，生命约 22.17。首次步行出矿失败，竖井壁挡住去路。检查上方净空后跳起垫 9 块圆石，圆石 33 → 24，到达 Y 78。未增加死亡次数 | [遇险](qa-results/stage9-next/second.log) · [撤离](qa-results/stage9-next/rescue.log) · [卡住](qa-results/stage9-next/rise.log) · [竖井](qa-results/stage9-next/terrain.log) · [出井](qa-results/stage9-next/B/shaft-exit.png) |
| 御剑受阻 | 矿井石壁前起飞，灵气 48 → 45。第 100、102 刻先后收到阻挡提示。第 103 至 143 刻的五刻采样坐标相同，灵气 47 → 49 → 50。第 141 刻收到自动降落提示，149 刻已解除乘坐，175 刻确认着地。受阻恢复与自动降落 PASS。提示短时间重复可见，未测实体键 G、原树冠原位持续碰撞及 60 刻内多次切换障碍 | [飞行记录](qa-results/stage9-next/shaft.log) · [受阻](qa-results/stage9-next/B/shaft-stalled.png) · [下降](qa-results/stage9-next/B/shaft-landing.png) · [落地](qa-results/stage9-next/B/shaft-ground.png) |
| 正常突破与重登 | 在 `(16,77,3)` 雕纹石砖上，筑基初期、1515 修为、50/50 灵气，持两块原石。第 190 刻开坛，229 刻收势，269 刻突破成功。原石清零，潜行修炼及消耗后为 1048 修为，灵气上限 60。重登仍为筑基中期、M06 第 1 步。PASS | [仪式](qa-results/stage9-next/altar.log) · [前](qa-results/stage9-next/B/altar-before.png) · [后](qa-results/stage9-next/B/altar-after.png) · [重登](qa-results/stage9-next/confirmed.log) |

## 专服重连缺陷与寻址边界

[测试服](tools/stage9-next/src/main/java/survivalqa/Expedition.java)使用种子 61027 的独立世界副本、和平难度与五个模拟连接。四人查不同古迹，第五人先查关帝庙，重复提交应拒绝。第 6 刻断开，再以相同 UUID 查询开元寺。验证结构起点、请求归属、回复数量以及 M01 和 firstAnchor 保持未写入。未测公网延迟或真人并发。

| 场景 | 实测 |
|---|---|
| 修复前等待至第 22 刻重连 | [默认 12 环](qa-results/stage9-next/survey.log)找到三处，草庵无结果。[24 环](qa-results/stage9-next/surveyWide.log)五个有效请求全部成功 |
| 修复前第 6 刻立即重连 | [FAIL](qa-results/stage9-next/fastBefore.log)。旧请求只按 UUID 判断占用，队列尚未轮询，重连请求被拒。虽然进程正常退出，业务断言失败 |
| 修复后同刻重连 | [默认 12 环](qa-results/stage9-next/fastDefault.log)重连 PASS，全部古迹覆盖 PARTIAL，草庵范围外。[24 环](qa-results/stage9-next/fastAfter.log)五人各收到一次正确结果，旧连接零回复，无首遇或主线推进，PASS。2048 刻，记录的最大刻间隔 148 ms，包含登录开销 |

[CompassSearch](src/main/java/com/example/examplemod/cloudcompass/CompassSearch.java)与[CompassMenu](src/main/java/com/example/examplemod/cloudcompass/CompassMenu.java)共同按 UUID 与连接判断占用，轮询丢弃旧连接任务，保留同连接去重。没有改变结构分布、存档格式、五章主线、奖励或生产搜索半径。

本测试世界的关帝庙、开元寺、清净寺、草庵起点区块中心分别为 `(2728,3128)`、`(-1096,-1992)`、`(1576,-1016)`、`(3112,-10552)`。这些是独立测试世界的 X/Z，无法用于 B 档定位 NPC。生产环境可远行后再查。若需复现扩大范围的测试，仅在测试副本的 `config/dreamingofvisitingcoraltrees-server.toml` 将 `scanPlacementRings` 调至 24，注意候选数增加。

## 正式构建与兼容性

[正式构建日志](qa-results/stage9-next/build.log)记录了 `gradlew.bat --offline --no-configuration-cache --no-build-cache --console=plain --warning-mode all build`。编译、打包和 `jarChecksum` 已执行，资源处理为 UP-TO-DATE。编译有过时 API 提示，普通测试任务 NO-SOURCE。本轮未重跑数据生成。旧校验文件仍指向 `cc774849…`，与实测前轮包 `a5f22532…` 不符。[构建脚本](build.gradle)已将校验值生成接入 assemble，按实际 JAR 生成[同名校验文件](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar.sha256)。以下均为修复后的成品测试。

| 依赖 | 成品 GameTest | 全新客户端实例载入 B-middle、入梦、查询、醒来、保存 |
|---|---|---|
| 均无 | [70/70](qa-results/stage9-next/final-packed/none-test.log) | [PASS](qa-results/stage9-next/final-none.log) · [图鉴](qa-results/stage9-next/final-none/final-none-relic.png) |
| Curios 9.6.1 | [70/70](qa-results/stage9-next/final-packed/curios-test.log) | [PASS](qa-results/stage9-next/final-curios.log) · [渡亭](qa-results/stage9-next/final-curios/final-curios-dock.png) |
| Jade 15.10.6 | [70/70](qa-results/stage9-next/final-packed/jade-test.log) | [PASS](qa-results/stage9-next/final-jade.log) · [醒来](qa-results/stage9-next/final-jade/final-jade-returned.png) |
| 两者同时 | [70/70](qa-results/stage9-next/final-packed/both-test.log) | [PASS](qa-results/stage9-next/final-both.log) · [任务](qa-results/stage9-next/final-both/final-both-quests.png) |

各组独立加载同一成品。客户端在主世界 `(16,78,3)` 与梦境 `(17,94,1)` 往返，首尾背包与境界一致。`/mengxu death` 查得历史死亡位置 `(-40,138,205)`。`/specialquest status` 说明仍缺守阵见证、羽化印记及献核记录。测试范围为启动与上述交互，未穷举可选模组全部界面。客户端有原版声音、渲染及开发环境映射警告。GameTest 的储物戒检查点不匹配错误来自损坏数据拒绝测试。前轮包亦跑过[四组测试](qa-results/stage9-next/packed/exits.txt)，不与本轮相加。

## 新包接续主线

[第一次出发](qa-results/stage9-next/west.log)在渡亭直接右击时命中 NPC，显示渡亭交互而未起飞。没有补领戒指。步行到 `(7,93,7)` 后起飞，六段御剑依次在 `(-90,96,61)`、`(-160,90,101)`、`(-224,105,137)`、`(-294,114,176)`、`(-358,123,212)` 和 `(-415,123,244)` 落地。通过玩家降落指令主动降落，等待自然回气。第 3951 刻在西悬桥敲响召集铃，M06 从 1/3 更新为 2/3。下次登入仍为 2/3。桥边 `/lingmai` 提示没有可感应灵脉，天然灵脉仍待验证。[日志](qa-results/stage9-next/bridge.log) · [御剑](qa-results/stage9-next/final-none/bridge-over2598.png) · [桥头](qa-results/stage9-next/final-none/bridge-bridge.png) · [敲铃](qa-results/stage9-next/final-none/bridge-bell.png) · [重登](qa-results/stage9-next/dam.log)

重登后经正常醒来和入梦返回渡亭，御剑四段抵达北潮坝 `(96,129,-329)`。沿绳辨认答铃后更新为 3/3，重登仍然保留。再次经渡亭御剑到交班台 `(83,93,193)`，叠听两岸号令，第 1889 刻完成 M06，任务簿记录“交班铃 · 两岸答令”。这是剧情记录，背包没有新增同名道具。[北潮坝](qa-results/stage9-next/final-none/dam-dam.png) · [答铃](qa-results/stage9-next/final-none/dam-answer.png) · [交班日志](qa-results/stage9-next/listen.log) · [交班台](qa-results/stage9-next/final-none/listen-table.png) · [结算](qa-results/stage9-next/final-none/listen-finish.png)

重登已进入“幽墟往事”M07「一包帆料」1/2。原地重试 M06 最后一步，服务端拒绝，未再次出现完成消息。正常醒来后 `/mengxu locate` 返回本档泉州清净寺 **X 1704，Z -3880**。尚未抵达或取得该处奖励。[重登及拒绝日志](qa-results/stage9-next/bellCheck.log) · [重复提交](qa-results/stage9-next/final-none/bellCheck-repeat.png) · [方位](qa-results/stage9-next/final-none/bellCheck-clue.png)

## 存档与后续验收

[最新可续玩备份](qa-results/stage9-next/B-latest.zip)在退出保存后创建，根目录为 `survival`，排除 session.lock。主世界 `(16,78,3)`，筑基中期，修为 1048，灵气 60/60，生命 24，饱食度 15。背包有钻石镐、飞剑、两种戒指、8 铁粒、2 铜锭、1 云杉木板、5 紫水晶碎片、24 圆石，无灵石原石。统计 78109 刻，累计死亡仍为 2。两份存档备份分别逐文件比对 47 和 56 个文件。

| 阶段 | 判定 | 剩余验收 |
|---|---|---|
| 一 主世界探索 | PARTIAL | B 档仅完成开元寺探索。带食物和防护前往清净寺，在外庭找到古商旅后裔，核对货签、探索奖励与 M07 存档。另补关帝庙与草庵。四处探索完毕再首次入梦的顺序须用独立新档实测 |
| 二 初期修炼 | PASS | 沿用原档单人流程证据，新增筑基中期和御剑受阻回归。实体 G 键与原树冠原位复现仍待补充 |
| 三 中期探索 | PARTIAL | 分潮针实采培养、M06 三步、结算及重登 PASS。幽竹、寒霄、专属采集、天然灵脉和双功法实战仍 UNVERIFIED。按六域行录前往据点，靠近带脉纹的核心查灵脉，分别记录单功法与组合命中、耗气和冷却 |
| 四 后期修炼 | UNVERIFIED | 继续原路线获取玄铁与空冥石，记录纯度加工、洞府聚灵阵、化神与婴变突破、天宫及归墟进度 |
| 五 终局试炼 | UNVERIFIED | 同角色完成羽化、献核、轮值、主线最终任务和奖励复查。实际核对重复提交、跨轮次重登和两名玩家各自的进度 |

未实玩的项目沿用[原报告人工测试步骤](SURVIVAL_PLAYTHROUGH_REPORT.md)。续验时从备份解压到新的独立实例，避免覆盖存档。查询死亡坐标已有记录，新死亡后的返梦拾回仍待复验。

## 复核

本轮含 22 次客户端会话，包含独立兼容性副本和提前停机，195 个生存身份采样，111 张截图。[前轮历史校验](qa-results/stage9-next/history.txt)复查 572 项哈希、六份备份与 284 处链接。项目根目录执行 `python tools/stage9-next/verify.py`，复核[证据清单](qa-results/stage9-next/SHA256SUMS.txt)、各版本依赖与日志、任务反馈、截图 CRC 和备份。分支存档和摘要校验使用归档时的文件，继续游戏请使用副本。[运行脚本](tools/stage9-next/run.py)与[成品矩阵脚本](tools/stage9-next/matrix.py)固定最终包哈希，[历史工具快照](qa-results/stage9-next/baseline)保留修复前版本。测试工具未打入正式包。
