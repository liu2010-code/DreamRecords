# 启动崩溃与风险修复记录

## 启动崩溃

错误报告中的直接原因是 `QingyuanDecorationMixin` 注入了
`NoiseBasedChunkGenerator.applyBiomeDecoration`。NeoForge 1.21.1 中该方法定义在
`ChunkGenerator`，子类只继承它，因此 Mixin 在 Bootstrap 阶段找不到目标并抛出
`InvalidInjectionException`。

已将 Mixin 目标改为 `ChunkGenerator`，并使用 `compileJava` 与完整 `build` 验证。

## P0 修复

- 清源山不再通过 `MultiNoiseBiomeSource.getNoiseBiome` 改写原版群系返回值。
- 清源山地形和装饰改用同一确定性区域掩码。这样不会改变原版特征索引顺序，降低默认并发生成时的原版地形差异。
- 完整生存流程仍由用户在真实存档中验收，本文件不把自动化编译当作通关证据。

## P0/P1 关闭稳定性修复

云罗盘寻址在关服事件中会取消未完成的异步探针，移除结构起始区块票并清空队列、缓存和延伸状态，避免关服阶段继续使用已关闭的连接或区块源。

## 构建产物

- `build/libs/dreamingofvisitingcoraltrees-1.0.0.jar`
- SHA-256 `EAA41F2BEC2F665D75F13F10F6B5996425964A5C15E7D6B5AA1E4356CF60826B`

## 仍需真实游戏验证的项目

完整羽化、五章和终局试炼、弱网多人长时运行、历史整服联合迁移、区域交易与资源平衡，以及第三方功法在线重载仍需要按原验收矩阵在游戏内复测。代码构建成功不能替代这些验证。
