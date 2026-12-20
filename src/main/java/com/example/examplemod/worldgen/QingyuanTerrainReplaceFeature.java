package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Converts Qingyuan terrain after ore generation and before its vegetation is placed. */
public class QingyuanTerrainReplaceFeature extends Feature<NoneFeatureConfiguration> {
    public QingyuanTerrainReplaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;
        int minY = level.getMinBuildHeight();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState lingSoil = DreamRecords.LING_SOIL.get().defaultBlockState();
        BlockState lingGrass = DreamRecords.LING_GRASS_BLOCK.get().defaultBlockState();
        BlockState lingStone = DreamRecords.LING_STONE.get().defaultBlockState();
        BlockState rawLingStone = DreamRecords.RAW_LING_STONE.get().defaultBlockState();
        boolean changed = false;

        for (int localX = 0; localX < 16; localX++) {
            int x = (chunkX << 4) + localX;
            for (int localZ = 0; localZ < 16; localZ++) {
                int z = (chunkZ << 4) + localZ;
                int topY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                for (int y = minY; y < topY; y++) {
                    pos.set(x, y, z);
                    if (!level.getBiome(pos).is(QingyuanWorldgen.BIOME_KEY)) continue;
                    BlockState state = level.getBlockState(pos);
                    BlockState replacement = null;
                    if (state.is(Blocks.GRASS_BLOCK)) replacement = lingGrass;
                    else if (state.is(Blocks.DIRT)) replacement = lingSoil;
                    else if (state.is(Blocks.STONE)) replacement = lingStone;
                    else if (state.is(Blocks.COBBLESTONE)) replacement = rawLingStone;
                    if (replacement != null) {
                        level.setBlock(pos, replacement, 2);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }
}
