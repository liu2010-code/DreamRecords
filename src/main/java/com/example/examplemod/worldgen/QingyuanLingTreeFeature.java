package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.LingTreeLogBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Ling Tree placement for Qingyuan; it can root only in the converted Ling Grass Block. */
public class QingyuanLingTreeFeature extends Feature<NoneFeatureConfiguration> {
    private static final int HEIGHT = 22;

    public QingyuanLingTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin();
        RandomSource random = context.random();
        // WORLD_SURFACE_WG includes nearby crowns. Descend through foliage to find the slope.
        int lowest = Math.max(level.getMinBuildHeight(), base.getY() - HEIGHT - 6);
        while (base.getY() > lowest && canGrowInto(level.getBlockState(base.below()))) base = base.below();
        if (!level.getBlockState(base.below()).is(DreamRecords.LING_GRASS_BLOCK.get())) return false;
        if (base.getY() + HEIGHT + 1 >= level.getMaxBuildHeight()) return false;
        for (int y = 0; y < HEIGHT; y++) {
            if (!canGrowInto(level.getBlockState(base.above(y)))) return false;
        }

        BlockState log = DreamRecords.LING_TREE_LOG.get().defaultBlockState();
        BlockState leaves = DreamRecords.LING_TREE_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 7);
        for (int y = 0; y < HEIGHT - 3; y++) {
            int trunkRadius = y < 5 ? 1 : 0;
            for (int x = -trunkRadius; x <= trunkRadius; x++) for (int z = -trunkRadius; z <= trunkRadius; z++) {
                placeWood(level, base.offset(x, y, z), log);
            }
        }
        for (int direction = 0; direction < 4; direction++) {
            double angle = direction * Math.PI / 2.0 + 0.25;
            int length = 4 + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                int x = (int)Math.round(Math.cos(angle) * i);
                int z = (int)Math.round(Math.sin(angle) * i);
                placeWood(level, base.offset(x, 14 + i / 3, z), log);
            }
        }
        addCanopy(level, base, leaves, 14, 6, random);
        addCanopy(level, base, leaves, 18, 6, random);
        addCanopy(level, base, leaves, 21, 4, random);
        for (int y = 17; y < HEIGHT; y++) setBlock(level, base.above(y), log);
        level.scheduleTick(base, log.getBlock(), LingTreeLogBlock.AURA_INTERVAL_TICKS);
        return true;
    }

    private static boolean canGrowInto(BlockState state) {
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced()
                || state.is(DreamRecords.LING_TREE_LEAVES.get()));
    }

    private void placeWood(WorldGenLevel level, BlockPos pos, BlockState log) {
        if (canGrowInto(level.getBlockState(pos))) setBlock(level, pos, log);
    }

    private static void addCanopy(WorldGenLevel level, BlockPos base, BlockState leaves, int centerY, int radius, RandomSource random) {
        for (int y = -2; y <= 2; y++) {
            double layer = radius * Math.sqrt(Math.max(0.0, 1.0 - (y * y) / 6.0));
            int r = (int)Math.ceil(layer);
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                double d = (x * x + z * z) / (layer * layer + 0.5);
                if (d > 1.25 || (d > 0.92 && random.nextFloat() < 0.18f)) continue;
                BlockPos p = base.offset(x, centerY + y, z);
                BlockState existing = level.getBlockState(p);
                if (!existing.is(leaves.getBlock()) && canGrowInto(existing)) level.setBlock(p, leaves, 2);
            }
        }
    }
}
