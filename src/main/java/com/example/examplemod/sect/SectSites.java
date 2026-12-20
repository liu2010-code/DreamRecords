package com.example.examplemod.sect;

import com.example.examplemod.DreamGate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.WorldGenLevel;

public final class SectSites {
    // Half-open, aligned to chunk boundaries. Only the surrounding slope uses the margin.
    public static final int HALF = 160, MARGIN = 40;
    private static final Sect[] SITES = Sect.values();

    public static Sect nearby(int x, int z) {
        for (Sect sect : SITES)
            if (distance(sect, x, z) <= MARGIN) return sect;
        return null;
    }

    public static int distance(Sect sect, int x, int z) {
        int dx = x - sect.x, dz = z - sect.z;
        return Math.max(Math.max(-dx, dx + 1), Math.max(-dz, dz + 1)) - HALF;
    }

    record Destination(String id, int x, int z) {}
    static final java.util.List<Destination> DESTINATIONS = java.util.List.of(
            new Destination("lecture", 0, 24), new Destination("infirmary", -80, 105),
            new Destination("observatory", 80, 105), new Destination("retreat", 40, -126),
            new Destination("lodging", -134, 15));

    public static boolean meditating(net.minecraft.server.level.ServerPlayer player) {
        if (player.level().dimension() != DreamGate.DREAM) return false;
        var pos = player.blockPosition();
        var sect = nearby(pos.getX(), pos.getZ());
        if (sect == null || pos.getY() != sect.floor + 1 || Math.abs(pos.getZ()-sect.z+126)>2) return false;
        int x = Math.abs(pos.getX()-sect.x);
        return x >= 38 && x <= 122 && Math.abs(x - 40 * Math.round(x/40f)) <= 2
                && player.level().getBlockState(pos).is(Blocks.PURPLE_CARPET);
    }

    public static double walkX(int z) {
        return 10 * Math.sin(Math.PI * (-z - 8) / 72.0);
    }

    public static double walkY(int z) {
        double t = Math.clamp((-z - 8) / 72.0, 0, 1);
        return 93 + (Sect.TAIXU.floor - 93) * t * t * (3 - 2 * t);
    }

    // Three lantern chambers share one masonry spine. Each roof rests on the chamber ring.
    private static void beacon(WorldGenLevel level, ChunkPos chunk) {
        var main = Sect.TAIXU;
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            var pos = new BlockPos(main.x + x, main.floor, main.z - 126 + z);
            if (pos.getX() >> 4 != chunk.x || pos.getZ() >> 4 != chunk.z) continue;
            int edge = Math.max(Math.abs(x), Math.abs(z));
            int cross = Math.min(Math.abs(x), Math.abs(z));
            if (edge + cross > 12) continue;
            if (edge <= 6) {
                level.setBlock(pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
                level.setBlock(pos.above(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            }
            for (int floor = 0; floor < 3; floor++) {
                int wall = 4 - floor;
                int base = 2 + 7 * floor;
                if (edge <= wall) {
                    for (int row = 0; row <= 4; row++) {
                        var block = edge == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.AIR;
                        if (edge == wall) {
                            if (cross == wall || cross == 0) block = Blocks.STRIPPED_MANGROVE_LOG;
                            else if (row == 0 || row == 4) block = Blocks.DARK_OAK_PLANKS;
                            else block = row == 2 ? Blocks.SHROOMLIGHT : Blocks.YELLOW_STAINED_GLASS;
                        }
                        level.setBlock(pos.above(base + row), block.defaultBlockState(), 2);
                    }
                }
                if (edge <= wall + 2) {
                    int lift = edge > wall && cross > wall ? 1 : 0;
                    int roof = base + (edge > wall ? 5 : 6) + lift;
                    level.setBlock(pos.above(roof), (edge == wall + 2 ? Blocks.DARK_PRISMARINE
                            : Blocks.DEEPSLATE_TILES).defaultBlockState(), 2);
                    if (edge == wall + 1 && cross <= wall)
                        level.setBlock(pos.above(base + 4), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 2);
                    if (edge == wall + 1 && cross == wall)
                        level.setBlock(pos.above(base + 3), Blocks.LANTERN.defaultBlockState()
                                .setValue(BlockStateProperties.HANGING, true), 2);
                }
            }
            if (edge <= 1) level.setBlock(pos.above(23), Blocks.DARK_PRISMARINE.defaultBlockState(), 2);
            if (edge == 0) {
                level.setBlock(pos.above(24), Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), 2);
                level.setBlock(pos.above(25), Blocks.END_ROD.defaultBlockState(), 2);
            }
        }
    }

    // The moon gate and pairs of lanterns are clipped to the owning chunk, like the halls.
    private static void moonWalk(WorldGenLevel level, ChunkPos chunk) {
        for (int z = -80; z <= -6; z++) {
            if ((z >> 4) != chunk.z) continue;
            int center = (int)Math.round(walkX(z));
            int y = (int)Math.round(walkY(z));
            for (int dx = -6; dx <= 6; dx++) {
                int x = center + dx;
                if ((x >> 4) != chunk.x) continue;
                var pos = new BlockPos(x, y, z);
                int side = Math.abs(dx);
                if (side <= 5) {
                    for (int i = 1; i <= 13; i++) {
                        var above = pos.above(i);
                        var state = level.getBlockState(above);
                        if (state.is(net.minecraft.tags.BlockTags.LOGS) || state.is(net.minecraft.tags.BlockTags.LEAVES))
                            level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
                if (side <= 2) {
                    level.setBlock(pos, Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
                    for (int i = 1; i <= 4; i++) level.setBlock(pos.above(i), Blocks.AIR.defaultBlockState(), 2);
                }
                if (side == 3 && (z + 18) % 12 == 0) {
                    level.setBlock(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
                    level.setBlock(pos.above(), Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState(), 2);
                    level.setBlock(pos.above(2), Blocks.SOUL_LANTERN.defaultBlockState(), 2);
                }
                if (z != -44) continue;
                for (int dy = 0; dy <= 12; dy++) {
                    int radius = dx * dx + (dy - 5) * (dy - 5);
                    if (radius >= 25 && radius <= 39 && (dy > 1 || side >= 3)) {
                        var material = (dy == 5 || dy == 11) ? Blocks.PEARLESCENT_FROGLIGHT
                                : radius > 33 ? Blocks.DARK_PRISMARINE : Blocks.CALCITE;
                        level.setBlock(pos.above(dy), material.defaultBlockState(), 2);
                    }
                }
                if (side == 4 || side == 5) {
                    for (int n = -1; n <= 2; n++) level.setBlock(pos.above(n), Blocks.DARK_PRISMARINE.defaultBlockState(), 2);
                }
                if (side == 0) level.setBlock(pos.above(9), Blocks.LANTERN.defaultBlockState()
                        .setValue(BlockStateProperties.HANGING, true), 2);
            }
        }
    }

    public static void decorate(WorldGenLevel level, ChunkPos chunk) {
        if (!level.getLevel().dimension().equals(DreamGate.DREAM)) return;
        if (chunk.x >= -1 && chunk.x <= 1 && chunk.z >= -5 && chunk.z <= -1) moonWalk(level, chunk);
        int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
        var sect = nearby(x, z);
        if (sect == null || distance(sect, x, z) > 0) return;
        new SectCampus(level, chunk, sect).build();
        if (sect.headquarters() && Math.abs(z - sect.z + 126) <= 15 && Math.abs(x - sect.x) <= 15)
            beacon(level, chunk);
        for (var office : Sect.Office.values()) {
            var pos = sect.position(office);
            if (chunk.equals(new ChunkPos(pos))) level.addFreshEntity(SectResident.atPost(level.getLevel(), sect, office));
        }
    }
}
