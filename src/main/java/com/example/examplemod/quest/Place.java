package com.example.examplemod.quest;

import com.example.examplemod.DreamGate;
import com.example.examplemod.sect.Sect;
import com.example.examplemod.heritage.Landmark;
import com.example.examplemod.heritage.SiteGuide;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** World anchors resolve a living storyteller each time, including in previously visited structures. */
enum Place {
    GUARD("关帝庙 · 外庭守祠武师", Landmark.GUANDI),
    MONK("开元寺 · 客堂知客僧", Landmark.KAIYUAN),
    MERCHANT("清净寺 · 古商旅后裔", Landmark.QINGJING),
    WATCHER("草庵 · 石台古迹守望者", Landmark.CAOAN),
    LANDING("栖潮渡 · 干河口", 0, 0), ROPE1("湿脚印 · 第一根松缆", 6, 1),
    ROPE2("旧船肋 · 第二根松缆", 13, 2), ROPE3("渡亭背面 · 第十八根缆", 21, -3),
    LAMP("栖潮渡 · 灯娘", 17, 1), PASSENGER("栖潮渡 · 裂袖渡客", 11, 5),
    TABLE("四宗云壑 · 交班台", 84, 194), BRIDGE("太虚总宗 · 悬桥", Sect.TAIXU.x, Sect.TAIXU.z + 100),
    INFIRMARY("丹霞分宗 · 窑院病舍", Sect.DANXIA.x - 80, Sect.DANXIA.z + 107), DAM("玄武分宗 · 北潮坝", Sect.XUANWU.x, Sect.XUANWU.z + 87),
    TOWER("天衍分宗 · 测楼", Sect.TIANYAN.x + 80, Sect.TIANYAN.z + 107), STOCK("沉城 · 下层货栈", 1459, 159),
    ROOM("沉城 · 值房", 1450, 160),
    BENCH("九霄 · 第一证席", 1398, -650), BED_BENCH("九霄 · 第二证席",1398,-639),
    NAME_BENCH("九霄 · 第三证席",1409,-639), CALC("九霄 · 中央算席", 1409, -651),
    RELAY("九霄 · 实演台", 1423, -652), TIDE("归墟 · 候渡台", 2408, 906),
    PILE("归墟 · 系绳桩", 2417, 907), BOARD("归墟 · 绳桥", 2428, 907),
    SIGNAL("归墟 · 报标台", 2440, 907), SEAT("归墟 · 交班空席", 2451, 907);

    final String name;
    final Landmark anchor;
    final int x, z;

    Place(String name, Landmark anchor) { this.name = name; this.anchor = anchor; x = z = 0; }
    Place(String name, int x, int z) { this.name = name; this.x = x; this.z = z; anchor = null; }

    String directions() { return name + (anchor == null ? "  X " + x + "  Z " + z : ""); }

    BlockPos point(ServerLevel level) {
        if (this == STOCK || this == ROOM) return new BlockPos(x, 25, z);
        if (isDock()) {
            // Find the deck below the pavilion roof, also supporting old terrain without a pavilion.
            for (int y = 89; y <= 96; y++) {
                BlockPos floor = new BlockPos(x, y, z);
                if (level.getBlockState(floor).is(net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS))
                    return floor.above();
            }
        }
        if (this == BRIDGE) return new BlockPos(x, Sect.TAIXU.floor + 1, z);
        if (this == INFIRMARY) return new BlockPos(x, Sect.DANXIA.floor + 1, z);
        if (this == TOWER) return new BlockPos(x, Sect.TIANYAN.floor + 1, z);
        if (this == DAM) return new BlockPos(x, Sect.XUANWU.floor + 1, z);
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
    }

    boolean isDock() { return anchor == null && x >= 0 && x <= 21 && Math.abs(z) <= 5; }

    boolean atMooring(BlockPos pos) {
        return (this == ROPE1 || this == ROPE2 || this == ROPE3) && pos.getX() == x && pos.getZ() == z - 1
                && pos.getY() >= 93 && pos.getY() <= 95;
    }

    boolean near(ServerPlayer p) {
        if (anchor != null) return p.level().dimension() == Level.OVERWORLD &&
                !p.serverLevel().getEntitiesOfClass(SiteGuide.class, p.getBoundingBox().inflate(6),
                        g -> g.site == anchor && g.isAlive() && g.distanceToSqr(p) <= 36 && g.hasLineOfSight(p)).isEmpty();
        if (p.level().dimension() != DreamGate.DREAM || Math.abs(p.getX()-x-.5) > 4 || Math.abs(p.getZ()-z-.5) > 4) return false;
        return point(p.serverLevel()).distToCenterSqr(p.position()) <= 20;
    }
}

