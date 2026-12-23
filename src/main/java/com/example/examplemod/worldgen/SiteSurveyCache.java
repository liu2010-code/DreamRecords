package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.Optional;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/** Neighboring sites frequently query the same village. Retain bounds only, never pieces or chunks. */
@EventBusSubscriber(modid = DreamRecords.MODID)
public final class SiteSurveyCache {
    private record Key(long seed, Structure structure, ChunkPos chunk) {}
    private static final Cache<RandomState, Cache<Key, Optional<BoundingBox>>> WORLDS =
            CacheBuilder.newBuilder().weakKeys().build();

    private SiteSurveyCache() {}

    @SubscribeEvent
    public static void reload(AddReloadListenerEvent event) {
        WORLDS.invalidateAll();
    }

    static Optional<BoundingBox> bounds(Structure.GenerationContext c, Structure other, ChunkPos chunk) {
        // Only cache terminal jigsaw predictions. Custom structures can themselves query other starts.
        if (!(other instanceof JigsawStructure)) return predict(c, other, chunk);
        var cache = WORLDS.asMap().computeIfAbsent(c.randomState(),
                ignored -> CacheBuilder.newBuilder().maximumSize(2048).build());
        return cache.asMap().computeIfAbsent(new Key(c.seed(), other, chunk),
                ignored -> predict(c, other, chunk));
    }

    private static Optional<BoundingBox> predict(Structure.GenerationContext c, Structure other, ChunkPos chunk) {
        var start = other.generate(c.registryAccess(), c.chunkGenerator(), c.biomeSource(), c.randomState(),
                c.structureTemplateManager(), c.seed(), chunk, 0, c.heightAccessor(), other.biomes()::contains);
        return start.isValid() ? Optional.of(start.getBoundingBox()) : Optional.empty();
    }
}
