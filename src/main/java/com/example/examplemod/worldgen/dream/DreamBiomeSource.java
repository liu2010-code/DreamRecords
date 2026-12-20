package com.example.examplemod.worldgen.dream;

import com.example.examplemod.DreamRecords;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DreamBiomeSource extends BiomeSource {
    public static final MapCodec<DreamBiomeSource> MAP_CODEC = Codec.unboundedMap(Codec.STRING, Biome.CODEC)
            .validate(map -> map.keySet().equals(DreamAtlas.BIOMES) ? DataResult.success(map)
                    : DataResult.error(() -> "Expected all fifteen dream landscapes: " + DreamAtlas.BIOMES))
            .fieldOf("landscapes").xmap(DreamBiomeSource::new, source -> source.landscapes);
    private final Map<String, Holder<Biome>> landscapes;

    private DreamBiomeSource(Map<String, Holder<Biome>> landscapes) {
        this.landscapes = Map.copyOf(landscapes);
    }

    public static void register(IEventBus bus) {
        SpiritVein.register(bus);
        DeferredRegister<MapCodec<? extends BiomeSource>> sources = DeferredRegister.create(Registries.BIOME_SOURCE, DreamRecords.MODID);
        DeferredRegister<MapCodec<? extends ChunkGenerator>> generators = DeferredRegister.create(Registries.CHUNK_GENERATOR, DreamRecords.MODID);
        sources.register("dream_atlas", () -> MAP_CODEC);
        generators.register("dream_basin", () -> DreamChunkGenerator.MAP_CODEC);
        sources.register(bus);
        generators.register(bus);
    }

    @Override protected MapCodec<? extends BiomeSource> codec() { return MAP_CODEC; }
    @Override protected Stream<Holder<Biome>> collectPossibleBiomes() {
        // Decoration seeds include feature indices, which depend on this traversal order.
        return landscapes.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(Map.Entry::getValue);
    }

    @Override public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        DreamAtlas site = DreamAtlas.at(QuartPos.toBlock(x), QuartPos.toBlock(z));
        return resolve(site, y);
    }

    Holder<Biome> resolve(DreamAtlas column, int quartY) {
        return landscapes.get(column.biome(QuartPos.toBlock(quartY)));
    }
}
