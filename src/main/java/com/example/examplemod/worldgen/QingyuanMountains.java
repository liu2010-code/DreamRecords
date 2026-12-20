package com.example.examplemod.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;

/** One continuous height field shared by surface generation and structure height queries. */
public final class QingyuanMountains {
    private QingyuanMountains() {}

    public record Column(int ground, int water) {
        public int top(boolean includeWater) {
            return includeWater ? Math.max(ground, water) : ground;
        }
    }

    private static final int ABSENT = Integer.MIN_VALUE;
    private static final Column OUTSIDE = new Column(ABSENT, ABSENT);

    // Interpolate the foothill mask across chunk corners so neighboring chunks share their edge.
    public record Patch(int x, int z, double nw, double ne, double sw, double se, int phaseX, int phaseZ, boolean pond) {
        public boolean outside() { return nw == 0 && ne == 0 && sw == 0 && se == 0; }

        public Column column(int blockX, int blockZ) {
            double weight = Mth.lerp2((blockX - x) / 16.0, (blockZ - z) / 16.0, nw, ne, sw, se);
            if (weight <= 0) return OUTSIDE;
            int u = blockX + phaseX, v = blockZ + phaseZ;
            double ground = ridge(u, v);
            int water = ABSENT;
            // Each little tarn has its own level, a solid bowl and a raised, closed rim.
            int dx = Math.floorMod(u, 192) - 96, dz = Math.floorMod(v, 192) - 96;
            double radius = Math.hypot(dx, dz * 1.24);
            if (pond && radius < 20) {
                int shore = (int) Math.floor(ridge(u - dx, v - dz));
                double bowl = shore - 4 + 7 * Math.min(1, radius * radius / 110);
                ground = Mth.lerp(smooth((radius - 11) / 9), bowl, ground);
                if (ground < shore && radius < 10) water = shore;
            }
            return new Column((int) Math.floor(Mth.lerp(weight, 42, ground)), water);
        }
    }

    public static Patch patch(BiomeSource source, RandomState random, int x, int z) {
        x = x & ~15;
        z = z & ~15;
        long seed = QingyuanWorldgen.seed();
        int phaseX = (int) (seed & 65535);
        int phaseZ = (int) (((seed ^ (seed >>> 32)) >>> 8) & 65535);
        double nw = weight(source, random, x, z);
        double ne = weight(source, random, x + 16, z);
        double sw = weight(source, random, x, z + 16);
        double se = weight(source, random, x + 16, z + 16);
        int pondX = x + 96 - Math.floorMod(x + phaseX, 192);
        int pondZ = z + 96 - Math.floorMod(z + phaseZ, 192);
        boolean pond = nw == 1 && ne == 1 && sw == 1 && se == 1
                && pondX >= x - 20 && pondX <= x + 35 && pondZ >= z - 20 && pondZ <= z + 35
                && hasFullRim(source, random, pondX, pondZ);
        return new Patch(x, z, nw, ne, sw, se, phaseX, phaseZ, pond);
    }

    // Every intersecting chunk checks the same footprint. A coastal transition cannot slice a pond in half.
    private static boolean hasFullRim(BiomeSource source, RandomState random, int x, int z) {
        for (int i = (x - 20) & ~15; i <= ((x + 20) & ~15) + 16; i += 16) {
            for (int j = (z - 20) & ~15; j <= ((z + 20) & ~15) + 16; j += 16) {
                if (weight(source, random, i, j) < 1) return false;
            }
        }
        return true;
    }

    private static double weight(BiomeSource source, RandomState random, int x, int z) {
        int qx = QuartPos.fromBlock(x), qz = QuartPos.fromBlock(z);
        double region = QingyuanWorldgen.regionWeight(qx, qz);
        // Keep the vanilla MultiNoise biome lookup untouched.  Replacing the
        // returned biome here changes the generator's feature index list and
        // makes otherwise identical worlds sensitive to decoration scheduling.
        // Qingyuan's terrain is selected by the deterministic region mask and
        // inland noise, while the decoration mixin places its own features in
        // the same mask.
        if (region == 0) return 0;
        var point = new net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext(x, 0, z);
        double inland = (random.router().continents().compute(point) + 0.18) / 0.12;
        return smooth(region) * smooth(inland);
    }

    private static double smooth(double t) {
        t = Math.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static double ridge(int x, int z) {
        double bend = x + 0.36 * z + 30 * Math.sin(z / 81.0) + 13 * Math.sin((x - z) / 57.0);
        double spine = 1 - Math.abs(Math.sin(bend / 58.0));
        double spur = 1 - Math.abs(Math.sin((z - 0.43 * x) / 49.0 + 0.8 * Math.sin(x / 72.0)));
        return 149 + 74 * spine + 22 * spur + 12 * Math.sin((x + z) / 102.0) + 4 * Math.cos(bend / 17.0);
    }

    public static void raiseSurface(ChunkAccess chunk, Patch patch) {
        if (patch.outside()) return;
        var pos = new BlockPos.MutableBlockPos();
        int ceiling = chunk.getMaxBuildHeight() - 1;
        for (int x = patch.x; x < patch.x + 16; x++) {
            for (int z = patch.z; z < patch.z + 16; z++) {
                Column column = patch.column(x, z);
                int ground = Math.min(column.ground, ceiling);
                int oldFloor = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
                if (ground <= oldFloor) continue;
                // Cap the raised rock with soil before carvers, ores, shrines and vegetation run.
                for (int y = oldFloor + 1; y <= ground; y++) {
                    var material = y < ground - 3 ? Blocks.STONE : y < ground || column.water > ground ? Blocks.DIRT : Blocks.GRASS_BLOCK;
                    chunk.setBlockState(pos.set(x, y, z), material.defaultBlockState(), false);
                }
                for (int y = ground + 1; y <= Math.min(column.water, ceiling); y++) {
                    chunk.setBlockState(pos.set(x, y, z), Blocks.WATER.defaultBlockState(), false);
                }
            }
        }
    }
}
