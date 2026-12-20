package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.LaojunyanBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A downhill-facing terrace cut into the front half of a prominent Qingyuan summit. */
public final class QingyuanLaojunyanFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_FLOOR_Y = 201;
    private static final int SUMMIT_CUT = 8;
    private static final int PEAK_RADIUS_CHUNKS = 6;
    private static final int TERRACE_HALF_WIDTH = 9;
    private static final int TERRACE_DEPTH = 17;

    public QingyuanLaojunyanFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BiomeSource source = context.chunkGenerator().getBiomeSource();
        RandomState random = level.getLevel().getChunkSource().randomState();
        int chunkX = context.origin().getX() & ~15;
        int chunkZ = context.origin().getZ() & ~15;
        BlockPos peak = peakInChunk(source, random, chunkX, chunkZ);
        if (peak == null || !level.getBiome(peak).is(QingyuanWorldgen.BIOME_KEY)) return false;

        // Rank the unmodified terrain. Neighboring chunks can already contain trees or a terrace.
        for (int radius = 1; radius <= PEAK_RADIUS_CHUNKS; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    BlockPos other = peakInChunk(source, random, chunkX + dx * 16, chunkZ + dz * 16);
                    if (other != null && (other.getY() > peak.getY() || other.getY() == peak.getY()
                            && (dx < 0 || dx == 0 && dz < 0))) return false;
                }
            }
        }

        Direction front = downhill(source, random, peak);
        Direction side = front.getClockWise();
        BlockPos crest = peak.below(SUMMIT_CUT);
        // Part zero is the front foot. The back of the model is six blocks behind it.
        BlockPos root = crest.relative(front, 7).above();
        if (!level.getBiome(root).is(QingyuanWorldgen.BIOME_KEY) || level.isOutsideBuildHeight(peak)) return false;
        for (int width : new int[] {-TERRACE_HALF_WIDTH, TERRACE_HALF_WIDTH}) {
            for (int depth : new int[] {1, TERRACE_DEPTH}) {
                BlockPos corner = crest.relative(side, width).relative(front, depth);
                if (!level.ensureCanWrite(corner) || !level.getWorldBorder().isWithinBounds(corner)) return false;
            }
        }

        var stone = DreamRecords.LING_STONE.get().defaultBlockState();
        for (int depth = 1; depth <= TERRACE_DEPTH; depth++) {
            for (int width = -TERRACE_HALF_WIDTH; width <= TERRACE_HALF_WIDTH; width++) {
                BlockPos floor = crest.relative(front, depth).relative(side, width);
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, floor.getX(), floor.getZ()) - 1;
                for (int y = top; y > floor.getY(); y--) {
                    level.setBlock(floor.atY(y), Blocks.AIR.defaultBlockState(), 2);
                }
                for (int y = Math.min(top + 1, floor.getY()); y <= floor.getY(); y++) {
                    level.setBlock(floor.atY(y), stone, 2);
                }
            }
        }
        var statue = DreamRecords.LAOJUNYAN.get().defaultBlockState().setValue(LaojunyanBlock.FACING, front);
        int[][] pieces = LaojunyanBlock.layout(front);
        for (int i = 0; i < pieces.length; i++) {
            int[] offset = pieces[i];
            level.setBlock(root.offset(offset[0], offset[1], offset[2]), statue.setValue(LaojunyanBlock.PART, i), 2);
        }
        return true;
    }

    private static BlockPos peakInChunk(BiomeSource source, RandomState random, int x, int z) {
        var patch = QingyuanMountains.patch(source, random, x, z);
        if (patch.outside()) return null;
        BlockPos best = null;
        // Inset samples keep even the far edge of the terrace inside the writable 3x3 chunks.
        for (int i = x + 2; i < x + 16; i += 4) {
            for (int j = z + 2; j < z + 16; j += 4) {
                var column = patch.column(i, j);
                if (column.ground() >= MIN_FLOOR_Y + SUMMIT_CUT && column.ground() >= column.water()
                        && (best == null || column.ground() > best.getY())) {
                    best = new BlockPos(i, column.ground(), j);
                }
            }
        }
        return best;
    }

    private static Direction downhill(BiomeSource source, RandomState random, BlockPos peak) {
        int lowest = Integer.MAX_VALUE;
        Direction front = Direction.SOUTH;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos edge = peak.relative(direction, TERRACE_DEPTH);
            int height = QingyuanMountains.patch(source, random, edge.getX(), edge.getZ()).column(edge.getX(), edge.getZ()).ground();
            if (height < lowest) {
                lowest = height;
                front = direction;
            }
        }
        return front;
    }
}
