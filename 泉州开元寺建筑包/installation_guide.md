# 泉州开元寺建筑包 - 安装与使用指南

## 📦 包含内容
```
泉州开元寺建筑包/
├── worldedit_scripts/         # WorldEdit命令脚本
│   ├── 00_完整建造流程.txt
│   ├── 01_大雄宝殿主体.txt
│   ├── 02_东塔_镇国塔.txt
│   ├── 03_西塔_仁寿塔.txt
│   ├── 04_天王殿.txt
│   ├── 05_回廊系统.txt
│   ├── 06_庭院绿化.txt
│   ├── 07_外围结构.txt
│   └── 08_斗拱装饰系统.txt
├── materials_list.txt         # 完整材料清单
├── installation_guide.md      # 本文件
└── README.txt                 # 项目说明
```

---

## 🔧 前置需求

### 必需组件
1. **Minecraft Java版 1.21.0** 或更高版本
2. **WorldEdit 插件** (推荐版本: 7.3.0+)
   - Bukkit/Spigot服务器: [WorldEdit for Bukkit](https://dev.bukkit.org/projects/worldedit)
   - Fabric客户端: [WorldEdit Fabric Mod](https://www.curseforge.com/minecraft/mc-mods/worldedit)
   - Forge客户端: [WorldEdit Forge Mod](https://www.curseforge.com/minecraft/mc-mods/worldedit)

### 推荐组件
- **Litematica** (用于预览和对照)
- **Schematica** (替代方案)
- **MiniHUD** (坐标显示)

---

## 📥 安装步骤

### 方法1: 使用WorldEdit命令脚本 (推荐)

#### 第一步: 安装WorldEdit
**服务器安装:**
```bash
1. 下载 WorldEdit.jar
2. 放入服务器的 plugins/ 目录
3. 重启服务器
4. 执行 /version WorldEdit 确认安装成功
```

**单人游戏 (Fabric):**
```bash
1. 安装 Fabric Loader
2. 下载 WorldEdit Fabric Mod
3. 放入 .minecraft/mods/ 目录
4. 启动游戏
```

#### 第二步: 准备建造区域
1. 进入创造模式: `/gamemode creative`
2. 给自己OP权限(服务器): `/op 你的用户名`
3. 选择平坦开阔的地形(至少 150x150 格空间)
4. 飞行到合适高度(建议Y=70): `/tp ~ 70 ~`

#### 第三步: 执行建造脚本
```bash
# 打开脚本文件夹中的 .txt 文件
# 按照 00_完整建造流程.txt 中的说明
# 依次复制粘贴每条命令到游戏聊天栏执行

# 例如建造东塔:
//pos1       # 标记起点
//cyl smooth_stone 12 3
//expand 0 3 0
...
```

**建议建造顺序:**
1. 04_天王殿.txt (入口,15分钟)
2. 01_大雄宝殿主体.txt (主殿,25分钟)
3. 02_东塔_镇国塔.txt (15分钟)
4. 03_西塔_仁寿塔.txt (15分钟)
5. 05_回廊系统.txt (15分钟)
6. 06_庭院绿化.txt (10分钟)
7. 07_外围结构.txt (10分钟)
8. 08_斗拱装饰系统.txt (15分钟)

**总计用时: 约2-3小时**

---

### 方法2: 使用Litematica原理图 (待生成)

由于原理图文件需要在游戏内生成,目前提供WorldEdit脚本方式。

如需生成Litematica文件:
```bash
1. 使用WorldEdit建造完成后
2. 安装Litematica Mod
3. 使用 //sel 选择整个建筑
4. 执行 //schem save 泉州开元寺
5. 文件保存在 .minecraft/schematics/
```

---

## 🎨 材料准备

### 快速获取材料命令 (创造模式)
```bash
# 主要石材
/give @s smooth_red_sandstone 12000
/give @s stone_bricks 18000
/give @s polished_andesite 8000

# 主要木材
/give @s dark_oak_log 4000
/give @s dark_oak_planks 6000

# 砖块
/give @s red_nether_bricks 12000

# 装饰
/give @s gold_block 80
/give @s glowstone 200
/give @s lantern 150
```

完整材料清单见 `materials_list.txt`

---

## 🗺️ 建筑布局

```
                    北
                    ↑
        钟楼        |        鼓楼
          □         |         □
            ╲       |       ╱
              ╲     |     ╱
    东塔 ═══════大雄宝殿═══════ 西塔
   (镇国塔)    50x40m     (仁寿塔)
      ⊙          ║          ⊙
      │     回廊系统       │
      │          ║          │
      └─────天王殿─────┘
            35x25m
               ║
            山门入口
               ↓
              南
```

**关键坐标 (以 (0,70,0) 为中心):**
- 山门: (0, 70, -82)
- 天王殿: (0, 70, -60)
- 大雄宝殿: (0, 70, -10)
- 东塔: (40, 70, 0)
- 西塔: (-40, 70, 0)
- 钟楼: (47, 70, 47)
- 鼓楼: (-47, 70, 47)

---

## ⚙️ WorldEdit 常用命令

### 选区命令
```bash
//wand              # 获取选区工具(木斧)
//pos1              # 设置第一个点
//pos2              # 设置第二个点
//expand 10 up      # 向上扩展10格
//contract 5 down   # 向下收缩5格
```

### 建造命令
```bash
//set <方块>        # 填充选区
//replace A B       # 替换方块
//walls <方块>      # 只建墙
//faces <方块>      # 只建六面
//cyl <方块> <半径> <高度>  # 圆柱
```

### 实用命令
```bash
//undo              # 撤销上一步
//redo              # 重做
//copy              # 复制选区
//paste             # 粘贴
//rotate 90         # 旋转90度
//flip <方向>       # 镜像翻转
```

---

## 🐛 常见问题

### Q: 执行命令时提示权限不足
A: 确保你有OP权限或WorldEdit权限:
```bash
/op 你的用户名
或者
/lp user 你的用户名 permission set worldedit.* true
```

### Q: 建筑材质颜色不对
A: 可以使用 //replace 命令批量替换:
```bash
//sel               # 选择要修改的区域
//replace 旧方块 新方块
```

### Q: 建筑超出世界边界
A: 调整起始坐标,确保有足够空间:
```bash
//pos1 -75,70,-75
//pos2 75,140,75    # 检查是否在世界范围内
```

### Q: 命令执行太慢或卡顿
A: 分段执行,每次执行后等待服务器响应:
```bash
# 不要一次性执行所有命令
# 每执行5-10条命令后暂停一下
```

### Q: 想修改建筑配色
A: 编辑脚本文件,替换方块类型:
```bash
# 例如将红砂岩改为普通砂岩
smooth_red_sandstone → smooth_sandstone
red_sandstone → sandstone
```

---

## 📸 建造完成后

### 推荐操作
1. **保存原理图**:
   ```bash
   //sel
   //schem save 泉州开元寺_完整版
   ```

2. **截图分享**:
   - 使用F1隐藏UI
   - 使用光影Mod增强效果
   - 推荐角度: 东南方向45度俯视

3. **优化细节**:
   - 添加内部家具
   - 放置佛像和香案
   - 种植更多植物
   - 添加NPC村民

4. **制作备份**:
   ```bash
   /save-all
   # 复制整个存档文件夹
   ```

---

## 🤝 鸣谢

- **建筑原型**: 泉州开元寺 (世界文化遗产)
- **制作工具**: Blockbench, WorldEdit
- **技术支持**: Claude Code (Anthropic)
- **参考资料**: 泉州开元寺官方图片资料

---

## 📜 版权声明

本建筑包基于中国传统建筑泉州开元寺制作,仅供Minecraft游戏内学习和欣赏使用。
真实建筑受文物保护法保护,请尊重文化遗产。

**使用许可**: CC BY-NC-SA 4.0
- ✅ 可以分享和修改
- ✅ 需署名原作者
- ❌ 禁止商业用途
- ✅ 相同协议分享

---

## 📞 技术支持

如有问题或建议,请通过以下方式反馈:
- 项目作者: Claude Code
- 生成日期: 2026-11-21
- 适配版本: Minecraft 1.21.0 / NeoForge

---

**祝建造顺利! 🏯**
