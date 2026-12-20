package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.LingTreeLogBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** 约 22 格高、宽阔多层树冠的灵树。 */
public class LingTreeFeature extends Feature<NoneFeatureConfiguration> {
    public static final TagKey<Block> SOILS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "ling_tree_soils"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> KEY = ResourceKey.create(Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "ling_tree"));
    private static final int HEIGHT = 22;

    public LingTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos base = context.origin();
        RandomSource random = context.random();
        BlockState soil = level.getBlockState(base.below());
        boolean lingSoil = soil.is(SOILS);
        if (!lingSoil && !soil.is(Blocks.GRASS_BLOCK) && !soil.is(Blocks.DIRT) && !soil.is(Blocks.COARSE_DIRT)
                && !soil.is(Blocks.ROOTED_DIRT) && !soil.is(Blocks.PODZOL)) return false;
        if (base.getY() < level.getMinBuildHeight() || base.getY() + HEIGHT + 2 >= level.getMaxBuildHeight()) return false;
        for (int y = 0; y <= HEIGHT; y++) {
            int radius = canopyRadius(y);
            if (y < 15) radius = Math.max(radius, y < 4 ? 1 : 2);
            for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
                BlockPos pos = base.offset(x, y, z);
                BlockState existing = level.getBlockState(pos);
                if (existing.isAir() || existing.canBeReplaced()) continue;
                // A group of saplings on Ling soil may share the 3x3 trunk footprint.
                if (lingSoil && y == 0 && existing.is(BlockTags.SAPLINGS) && level.getBlockState(pos.below()).is(SOILS)) continue;
                if (!lingSoil && x == 0 && z == 0 && y < 17) continue;
                return false;
            }
        }

        BlockState log = DreamRecords.LING_TREE_LOG.get().defaultBlockState();
        BlockState leaves = DreamRecords.LING_TREE_LEAVES.get().defaultBlockState()
                .setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true)
                .setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, 7);
        // Thick, gently tapering central trunk.
        for (int y = 0; y < HEIGHT - 3; y++) {
            int trunkRadius = y < 5 ? 1 : 0;
            for (int x = -trunkRadius; x <= trunkRadius; x++) for (int z = -trunkRadius; z <= trunkRadius; z++) {
                setBlock(level, base.offset(x, y, z), log);
            }
        }
        // Four large lateral limbs create the broad canopy silhouette.
        for (int direction = 0; direction < 4; direction++) {
            double angle = direction * Math.PI / 2.0 + 0.25;
            int length = 4 + random.nextInt(2);
            for (int i = 1; i <= length; i++) {
                int x = (int)Math.round(Math.cos(angle) * i);
                int z = (int)Math.round(Math.sin(angle) * i);
                setBlock(level, base.offset(x, 14 + i / 3, z), log);
            }
        }
        // Three overlapping rounded tiers, approx. 13 blocks across at the widest point.
        addCanopy(level, base, leaves, 14, 6, random);
        addCanopy(level, base, leaves, 18, 6, random);
        addCanopy(level, base, leaves, 21, 4, random);
        // Upper trunk visible through the crown.
        for (int y = 17; y < HEIGHT; y++) setBlock(level, base.above(y), log);
        level.scheduleTick(base, log.getBlock(), LingTreeLogBlock.AURA_INTERVAL_TICKS);
        return true;
    }

    private static int canopyRadius(int y) {
        if (y >= 12 && y <= 23) return 6;
        return y < 5 ? 1 : (y < 12 ? 2 : 0);
    }

    private static void addCanopy(WorldGenLevel level, BlockPos base, BlockState leaves, int centerY, int radius, RandomSource random) {
        for (int y = -2; y <= 2; y++) {
            double layer = radius * Math.sqrt(Math.max(0.0, 1.0 - (y * y) / 6.0));
            int r = (int)Math.ceil(layer);
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                double d = (x * x + z * z) / (layer * layer + 0.5);
                if (d > 1.25 || (d > 0.92 && random.nextFloat() < 0.18f)) continue;
                BlockPos p = base.offset(x, centerY + y, z);
                if (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced()) level.setBlock(p, leaves, 2);
            }
        }
    }
}
