# 梦录 · Dream Records

梦录是一款受泉州历史遗迹启发的 Minecraft 修仙冒险模组。玩家可以循罗盘寻访遗迹，经老君岩进入梦境仙域，探索五宗、修炼功法、炼制法宝，并挑战四大器灵。

## 安装 0.5 测试版

1. 使用 **Minecraft 1.21.1**、**NeoForge 21.1.267 或更新的 21.1.x 版本**和 **Java 21**。
2. 从 [GitHub Releases](https://github.com/liu2010-code/DreamRecords/releases) 下载 `dreamrecords-0.5.0-beta.jar`，放进实例的 `mods` 目录。
3. 可选安装兼容 Minecraft 1.21.1 的 Patchouli，以在游戏内阅读《梦呓》。可选安装 Curios 9.x，以使用对应的饰品栏功能。

测试版建议使用新存档，或先备份旧档。曾使用 `dreamingofvisitingcoraltrees` 命名空间的存档需要单独迁移。

## 从源码构建

在项目根目录使用 Java 21 运行 Gradle Wrapper。Windows 上用 `gradlew.bat` 替换 `./gradlew`。

```sh
./gradlew build jarChecksum
./gradlew --no-configuration-cache runGameTestServer
```

JAR 和 SHA-256 校验文件位于 `build/libs/`。GameTest 在开发环境启动专用测试服务器。

## 许可

模组采用 All Rights Reserved。仓库中的[泉州开元寺建筑包](泉州开元寺建筑包/README.txt)另行标注为 CC BY-NC-SA 4.0。
