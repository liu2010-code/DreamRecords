# 阶段 9 生存风险修复与回归记录

2026 年 12 月 13 日 · Minecraft 1.21.1 · NeoForge 21.1.267 · Java 21 · 梦探刺桐 1.0.0

**正式构建 PASS，工程 GameTest 70/70。** 最终 JAR 在两个独立图形客户端实例中完成新档寻址和 B 档副本回读。阶段 9 全流程仍为 **UNVERIFIED**。原角色最远进度为筑基初期、M06 第 1 步，本轮没有推进剧情或替代真实生存成长。见[原验收报告](SURVIVAL_PLAYTHROUGH_REPORT.md)。

[本次 JAR](build/libs/dreamingofvisitingcoraltrees-1.0.0.jar) · [完整构建日志](qa-results/stage9-fixes/final-build.log) · [GameTest 日志](qa-results/stage9-fixes/final-gametest.log) · [自动核对结果](qa-results/stage9-fixes/verification.txt) · [源码及语言文件差异](qa-results/stage9-fixes/source.diff)

SHA-256 `a5f22532bd44a4ce9dd23bf2bc959d9b479765c8779b5216c2763b1b04d8eaa7`。两个实例的安装包与构建产物逐字节哈希相符。构建有过时 API 提示，Gradle 普通 test 为 NO-SOURCE。70 项由独立的 GameTestServer 执行。两条戒库校验错误来自[故意损坏数据的测试](src/main/java/com/example/examplemod/storage/StorageRingGameTests.java#L342)，两个最终客户端日志均无 ERROR。未重跑数据生成或阶段 8 的四组可选依赖矩阵。

## 古迹查询与服务器耗时

[原会话](qa-results/stage9/surface.log)在 22:00:43 受理查找，22:03:17 返回，期间有 113898 毫秒落后警告。当时还在长距离行走和生成区块，缺少逐刻对照，无法把全部延迟归给寻址。

[CompassSearch](src/main/java/com/example/examplemod/cloudcompass/CompassSearch.java) 原先每次只推进一个候选，但结构检查可直接计算地形，1.21.1 的 `getChunkFuture` 在主线程调用时也会进入 `managedBlock`。现在最多并行预判 3 处地形，仍按距离顺序消费结果。已加载区块和已有主世界 Anvil 区域直接核验结构起点。缺失区域先在工作线程按原世界生成规则筛选，不在后台操作玩家、任务簿或读写区块内容。每次实际确认用原版区块执行器和临时结构起点票，最多同时保留 2 个请求，完成后释放。单次异步操作超时 30 秒，整次查询可能更久。成功结果和未命中缓存留在本世界，查询按 UUID 排队。

[任务簿](src/main/java/com/example/examplemod/quest/StoryJournal.java)在 M01「翻面」阶段可分别点选四处古迹。`/mengxu locate` 沿用当前目标，`/mengxu locate guandi_temple` 等指定查询不写首遇地点。仍须在现场与讲述者交互。没有更改地形、古迹密度、五章节点、奖励或传送条件。

| 试验 | 首次与复查 | 结果与处理 |
|---|---|---|
| [初版异步](qa-results/stage9-fixes/pilot.log) | 未取得坐标 | FAIL。输入或状态保护触发，释放前进键并正常存盘退出。没有足够记录区分输入、生命或物品栏变化，也无法确定查询未返回的唯一原因。随后增加临时区块票、超时、进度和更详细的退出记录。 |
| [临时票版本](qa-results/stage9-fixes/tickets.log) | 102.212 秒 / 607 毫秒 | 返回正确，退出后主世界有 207 个非空区域文件。继续削减未命中候选写入。 |
| [预筛版本](qa-results/stage9-fixes/release.log) | 97.860 秒 / 605 毫秒 | 结果正确，但原版扫描仍留下 203 个空区域文件。 |
| [最终成品](qa-results/stage9-fixes/final.log) | **76.120 秒 / 581 毫秒** | PASS。两次均为关帝庙 X 2728、Z 3128。退出后主世界只有 5 个区域文件，均非空。原始副本有 4 个，本次新增目标区域 `r.5.6.mca`，大小 12288 字节。 |

[首次返回截图](qa-results/stage9-fixes/final/cold.png) · [指定关帝庙复查截图](qa-results/stage9-fixes/final/cached.png) · [逐刻计时实现](tools/stage9-fixes/src/main/java/survivalqa/Timings.java)

每次从种子 61027 的无人新档独立复制启动。最终查询位置约 `(40.5,70,36.7)`。客户端发出命令到收到坐标以单调时钟计时。下表单位为毫秒，工作时间取内置服 ServerTickEvent.Pre 至 Post，间隔取相邻 Pre，包含调度等待。查询窗口包含返回后短暂截图等待。日志中部分探针中文标准输出编码不一致，坐标以游戏 CHAT 行及截图核对。

| 窗口 | 采样刻 | 工作 P95 | 最大工作时间 | 最大间隔 |
|---|---:|---:|---:|---:|
| 站立及查看任务簿 | 49 | 25.074 | 30.543 | 64.793 |
| 短距离前行 | 26 | 21.409 | 23.757 | 58.419 |
| 首次查询 | 1537 | 9.708 | 36.910 | 66.444 |
| 同位置复查 | 27 | 4.683 | 22.282 | 51.535 |

本次查询窗口无工作时间超过 50 毫秒的样本，未出现 `Can't keep up!`。首次仍需等待约 76 秒。出生偏移、步行距离、同时运行的测试负载与历史会话不同，不能据此推断所有种子或专服负载下的改善比例。已验证关帝庙坐标，其他三处只确认任务簿出现入口。自定义区块存储后端、并发压力、断线重连查询和远距离连续跑图尚待复测。

## 角色、资源与交互

[旧档日志](qa-results/stage9-fixes/legacy.log)使用 [B-relic.zip](qa-results/stage9/B-relic.zip) 的解压副本。`survivalOwner`，UUID `cbb742cf-f623-3abf-becf-74c4b0ee719d`，主世界 `(4,69,-9)`。前后读数均为筑基初期、修为 1515、灵气 50。任务簿显示 M06 第二声铃 1/3。客户端只进行正常步行、查询、查看界面与截图。测试用角色、设境界和物品夹具均限定于独立 GameTest，不计入生存进度。

| 项目 | 修复与实测范围 | 判定 |
|---|---|---|
| [御剑](src/main/java/com/example/examplemod/cultivation/SwordFlight.java) | 保留起飞 3 灵气与原境界费率。每累计 10 个实际移动刻扣费，暂停期间保留累计值。受阻可转向，连续 40 刻静止后自动降落。降落不收持续费用。突进前检查第一小段净空。[飞行测试](src/main/java/com/example/examplemod/cultivation/RealmGameTests.java)覆盖树叶受阻、反向恢复后扣费、持续受阻、手动与低灵气降落。 | 机制 PASS，原树冠实飞待复测 |
| [灵土和灵石](src/main/java/com/example/examplemod/ToolGatedBlock.java) | 错误工具首次敲击时提示所需工具和替代路线，同一玩家 60 刻内限一次。保留钻石级铲和镐门槛。[工具测试](src/main/java/com/example/examplemod/SurvivalGameTests.java)核对 4 种方块与 4 种工具组合。 | 挖掘门槛 PASS，提示显示与节流待目测 |
| [死亡回收](src/main/java/com/example/examplemod/quest/StoryJournal.java) | 重生提示、任务簿及 `/mengxu death` 使用本人原版最近死亡位置，同维度附水平距离，返回对应维度提供查询入口。无补偿、传送或新存档字段。双角色测试覆盖死亡、重生、重登和他人无记录。旧档显示梦境 `(-40,138,205)`，与历史相符。[截图](qa-results/stage9-fixes/legacy/journal.png) | 查询与隔离 PASS，未实测新死亡后返梦拾取 |
| [分潮针](src/main/java/com/example/examplemod/relic/RelicScreen.java) | 培养提示与[服务端扣料](src/main/java/com/example/examplemod/relic/Relics.java)共用背包计数，仅统计主背包及快捷栏。旧档画面为 1 级、0/4、原石 0、缺 1。[截图](qa-results/stage9-fixes/legacy/relic.png)和[测试](src/main/java/com/example/examplemod/relic/RelicGameTests.java)确认缺料拒绝，副手不计，12 块消耗至 11 块，首次培养升至 2 级。 | 界面及机制 PASS，生存实采培养仍 UNVERIFIED |
| [功法](src/main/java/com/example/examplemod/technique/TechniqueScreen.java) | 关联提示与[结算](src/main/java/com/example/examplemod/technique/Techniques.java)共用判断。弹射类技能提示 12 格、可见敌对目标，失败有[具体反馈](src/main/java/com/example/examplemod/technique/TechniqueCommands.java)。[旧档截图](qa-results/stage9-fixes/legacy/technique.png)显示紫霆指可搭配青元调息诀。[测试](src/main/java/com/example/examplemod/technique/TechniqueGameTests.java)确认听隙剑诀对空不损失灵气或熟练度、不产生冷却，搭配后紫霆指命中耗 7、熟练度加 5，立即重施受冷却限制。 | 机制 PASS，真实生存双功法组合仍 UNVERIFIED |
| [测试输入](tools/stage9-fixes/src/main/java/survivalqa/Walk.java) | 仅在独立实例有临时标记时执行，固定流程，无空闲指令队列和自动疗伤。短时前进后主动松键，异常退出只释放本工具持有的前进键。两次最终运行均记录 `complete forward=false`、全维度保存及构建成功。正式包不含 `survivalqa`。 | 本轮流程 PASS，原历史异常根因 UNVERIFIED |

## 复现及后续验收

项目根目录使用已配置的 Java 21。测试实例名称必须全新，以保留现有证据。[运行脚本](tools/stage9-fixes/run.py)调用独立 NeoForge 工程加载构建产物。[校验脚本](tools/stage9-fixes/verify.py)默认检查本报告的 `final` 和 `legacy` 实例与当前 JAR。

```powershell
.\gradlew.bat --offline --console=plain --no-configuration-cache --no-build-cache --warning-mode all build
.\gradlew.bat --offline --console=plain --no-configuration-cache --no-build-cache --warning-mode all runGameTestServer
python tools/stage9-fixes/run.py repeatA
python tools/stage9-fixes/run.py repeatB legacy
python tools/stage9-qa/verify.py
```

[历史证据校验](qa-results/stage9-fixes/history.log)通过 572 项 SHA-256、六份存档包逐文件对照和 284 处链接。原始实例与续玩脚本仍绑定旧包。人工验收使用新包和独立副本，勿覆盖原证据。

1. 在新生存档分别查询开元寺、清净寺、草庵。双人同时查询不同地点，断开其中一人并重连，核实各自结果、主线首遇和未拜访目标。沿路持续走动，记录耗时及服务端警告。
2. 在 B 档副本返梦，持铁镐或错误工具敲击灵土与岩壁，核对提示及 3 秒限频。用正确工具实采。到树冠边朝障碍起飞，记录扣费、转向、持续阻挡降落和 G 键落地。避免在深渊上方测试。
3. 用实采原石培养分潮针，记录消耗、等级与重登结果。按原验收配方学习青元调息诀和紫霆指，比较组合前后灵气、伤害与冷却。死亡后测试任务簿、返梦与原地拾回，不以补领剧情戒代替掉落回收。
4. 按[原生存路线](SURVIVAL_PLAYTHROUGH_REPORT.md#人工续测清单)从 M06 接续。后期、羽化、两项特殊任务与最终试炼仍需同角色的实际游玩证据。
