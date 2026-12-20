package com.example.examplemod;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LightEngine;
import javax.annotation.Nullable;

/** Transient light, shared by local block-light queries and terrain rendering. */
public final class WispLightField {
    record Shield(BlockPos center, int radius) {}

    public interface Access {
        WispLightField wispTorch$field();
    }

    private static final int STRENGTH = 20;
    private static final Direction[] DIRECTIONS = Direction.values();
    private Set<BlockPos> previousSources = Set.of();
    private Set<Shield> previousShields = Set.of();
    private static final int BELL_LIGHT = 7;
    // Only the level thread builds fields. Render workers read the published snapshot.
    private volatile Long2ByteOpenHashMap field;

    // Section-based terrain renderers take a light snapshot when building their mesh.
    private volatile Long2ObjectOpenHashMap<DataLayer> clientSections;

    @Nullable
    public DataLayer renderSection(SectionPos pos, @Nullable DataLayer vanilla) {
        var sections = clientSections;
        var dynamic = sections == null ? null : sections.get(pos.asLong());
        if (dynamic == null) return vanilla;
        if (vanilla == null || vanilla.isEmpty()) return dynamic.copy();
        var merged = vanilla.copy();
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int light = dynamic.get(x, y, z);
                    if (light > merged.get(x, y, z)) merged.set(x, y, z, light);
                }
            }
        }
        return merged;
    }

    private static Long2ObjectOpenHashMap<DataLayer> buildSections(Long2ByteOpenHashMap field) {
        var sections = new Long2ObjectOpenHashMap<DataLayer>();
        for (var it = field.long2ByteEntrySet().fastIterator(); it.hasNext();) {
            var entry = it.next();
            long pos = entry.getLongKey();
            var layer = sections.computeIfAbsent(SectionPos.blockToSection(pos), key -> new DataLayer());
            layer.set(BlockPos.getX(pos) & 15, BlockPos.getY(pos) & 15, BlockPos.getZ(pos) & 15,
                    Math.min(LightEngine.MAX_LEVEL, entry.getByteValue()));
        }
        return sections;
    }

    public int brightness(BlockPos pos) {
        var snapshot = field;
        return snapshot == null ? 0 : Math.min(LightEngine.MAX_LEVEL, snapshot.get(pos.asLong()));
    }

    public void update(Level level, Set<BlockPos> sources, Set<Shield> shields) {
        // Periodically account for changes to nearby walls and loaded chunks even while stationary.
        boolean empty = sources.isEmpty() && shields.isEmpty();
        if (sources.equals(previousSources) && shields.equals(previousShields) && (empty || level.getGameTime() % 20 != 0)) return;
        var next = empty ? null : propagate(level, sources, shields);
        var old = field;
        field = next;
        if (level.isClientSide && (next == null || !next.equals(old))) {
            clientSections = next == null ? null : buildSections(next);
            Set<SectionPos> dirty = new HashSet<>();
            for (BlockPos pos : previousSources) collectSections(pos, STRENGTH, dirty);
            for (BlockPos pos : sources) collectSections(pos, STRENGTH, dirty);
            for (Shield shield : previousShields) collectSections(shield.center(), shield.radius() + BELL_LIGHT, dirty);
            for (Shield shield : shields) collectSections(shield.center(), shield.radius() + BELL_LIGHT, dirty);
            for (SectionPos section : dirty) level.getChunkSource().onLightUpdate(LightLayer.BLOCK, section);
        }
        previousSources = sources;
        previousShields = shields;
    }

    private static void collectSections(BlockPos center, int range, Set<SectionPos> sections) {
        SectionPos low = SectionPos.of(center.offset(-range, -range, -range));
        SectionPos high = SectionPos.of(center.offset(range, range, range));
        SectionPos.betweenClosedStream(low.x(), low.y(), low.z(), high.x(), high.y(), high.z()).forEach(sections::add);
    }

    private static Long2ByteOpenHashMap propagate(Level level, Set<BlockPos> sources, Set<Shield> shields) {
        var light = new Long2ByteOpenHashMap();
        var queue = new LongArrayFIFOQueue();
        for (BlockPos source : sources) {
            if (!level.hasChunkAt(source) || level.isOutsideBuildHeight(source)) continue;
            light.put(source.asLong(), (byte) STRENGTH);
            queue.enqueue(source.asLong());
        }
        // Seed only the one-block-thick spherical surface. Overlapping sources keep the brighter value.
        for (Shield shield : shields) {
            int radius = shield.radius();
            BlockPos center = shield.center();
            for (BlockPos shell : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
                double distance = center.distSqr(shell);
                if ((radius > 0 && distance < (radius - .5) * (radius - .5)) || distance >= (radius + .5) * (radius + .5)) continue;
                if (level.isOutsideBuildHeight(shell) || !level.hasChunkAt(shell) || level.getBlockState(shell).getLightBlock(level, shell) >= 15) continue;
                long key = shell.asLong();
                if (light.get(key) >= BELL_LIGHT) continue;
                light.put(key, (byte) BELL_LIGHT);
                queue.enqueue(key);
            }
        }
        var pos = new BlockPos.MutableBlockPos();
        var neighbor = new BlockPos.MutableBlockPos();
        while (!queue.isEmpty()) {
            long key = queue.dequeueLong();
            int strength = light.get(key);
            if (strength <= 1) continue;
            pos.set(key);
            BlockState state = level.getBlockState(pos);
            for (Direction direction : DIRECTIONS) {
                neighbor.setWithOffset(pos, direction);
                long nextKey = neighbor.asLong();
                int existing = light.get(nextKey);
                if (existing >= strength - 1 || level.isOutsideBuildHeight(neighbor) || !level.hasChunkAt(neighbor)) continue;
                BlockState next = level.getBlockState(neighbor);
                int opacity = next.getLightBlock(level, neighbor);
                if (opacity >= LightEngine.MAX_LEVEL) continue;
                int cost = LightEngine.getLightBlockInto(level, state, pos, next, neighbor, direction, Math.max(1, opacity));
                if (cost >= LightEngine.MAX_LEVEL || strength - cost <= existing) continue;
                light.put(nextKey, (byte) (strength - cost));
                queue.enqueue(nextKey);
            }
        }
        return light;
    }
}
