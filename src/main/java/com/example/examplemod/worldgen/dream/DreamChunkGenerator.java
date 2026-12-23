package com.example.examplemod.worldgen.dream;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;

/** Used exclusively by the citong_dream level stem. Biome decoration uses the normal FEATURES stage. */
public final class DreamChunkGenerator extends ChunkGenerator {
    public static final MapCodec<DreamChunkGenerator> MAP_CODEC = DreamBiomeSource.MAP_CODEC.codec().fieldOf("atlas")
            .xmap(DreamChunkGenerator::new, generator -> (DreamBiomeSource) generator.getBiomeSource());
    private DreamChunkGenerator(DreamBiomeSource source) { super(source); }
    @Override protected MapCodec<? extends ChunkGenerator> codec() { return MAP_CODEC; }
    @Override public int getMinY() { return -64; }
    @Override public int getGenDepth() { return 384; }
    @Override public int getSeaLevel() { return 63; }

    @Override public CompletableFuture<ChunkAccess> createBiomes(RandomState random, Blender blender, StructureManager structures, ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(() -> {
            int originX = QuartPos.fromBlock(chunk.getPos().getMinBlockX());
            int originZ = QuartPos.fromBlock(chunk.getPos().getMinBlockZ());
            var columns = new DreamAtlas[16];
            var source = (DreamBiomeSource) getBiomeSource();
            for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) {
                columns[4 * x + z] = DreamAtlas.at(QuartPos.toBlock(originX + x), QuartPos.toBlock(originZ + z));
            }
            chunk.fillBiomesFromNoise((x, y, z, sampler) -> source.resolve(columns[(x - originX) * 4 + z - originZ], y), random.sampler());
            return chunk;
        }, Util.backgroundExecutor());
    }

    @Override public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk) {
        // Create both maps even for empty chunks. ProtoChunk updates them as each block is placed.
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            int worldX = chunk.getPos().getBlockX(x), worldZ = chunk.getPos().getBlockZ(z);
            DreamColumn column = new DreamColumn(worldX, worldZ, random);
            int top = Math.min(chunk.getMaxBuildHeight() - 1, column.top());
            for (int y = top; y >= chunk.getMinBuildHeight(); y--) {
                BlockState state = column.at(y);
                if (state.isAir()) continue;
                chunk.setBlockState(pos.set(worldX,y,worldZ), state, false);
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        DreamColumn column = new DreamColumn(x,z,random);
        BlockState[] states = new BlockState[level.getHeight()];
        for (int i = 0; i < states.length; i++) states[i] = column.at(level.getMinBuildHeight() + i);
        return new NoiseColumn(level.getMinBuildHeight(), states);
    }

    @Override public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        DreamColumn column = new DreamColumn(x,z,random);
        for (int y = Math.min(level.getMaxBuildHeight() - 1, column.top()); y >= level.getMinBuildHeight(); y--)
            if (type.isOpaque().test(column.at(y))) return y + 1;
        return level.getMinBuildHeight();
    }
    // Surface strata and connected cavern profiles are calculated together with the rock column.
    @Override public void buildSurface(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk) {}
    @Override public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager manager, StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {}
    @Override public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel level, ChunkAccess chunk, StructureManager structures) {
        super.applyBiomeDecoration(level, chunk, structures);
        DaoRuins.decorate(level, chunk.getPos());
        com.example.examplemod.arts.SpiritHerbs.scatter(level,chunk.getPos());
        com.example.examplemod.sect.SectSites.decorate(level, chunk.getPos());
        com.example.examplemod.quest.VoyageSites.decorate(level, chunk.getPos());
        com.example.examplemod.exploration.ExpeditionSites.decorate(level, chunk.getPos());
    }

    @Override public void spawnOriginalMobs(WorldGenRegion level) {
        NaturalSpiritVeins.finishChunk(level);
        var chunk = level.getCenter();
        var rng = new WorldgenRandom(new LegacyRandomSource(0));
        rng.setDecorationSeed(level.getSeed(),chunk.getMinBlockX(),chunk.getMinBlockZ());
        net.minecraft.world.level.NaturalSpawner.spawnMobsForChunkGeneration(level,level.getBiome(chunk.getWorldPosition().atY(90)),chunk,rng);
    }
    @Override public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("Dream basin: " + DreamAtlas.at(pos.getX(),pos.getZ()).biome(pos.getY()));
    }
}
