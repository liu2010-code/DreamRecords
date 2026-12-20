package com.example.examplemod.cloudcompass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

/** One file per dimension. Candidate/start identity is (dimension, registry path, start chunk). */
public final class CompassData extends SavedData {
    private final CompoundTag people, places;
    final Set<UUID> pendingTravel = new HashSet<>();
    final CompassSearch search = new CompassSearch();

    private CompassData() {
        this(new CompoundTag(), new CompoundTag());
    }

    private CompassData(CompoundTag people, CompoundTag places) {
        this.people = people;
        this.places = places;
    }

    public static CompassData get(ServerLevel level) {
        return level.getDataStorage()
                .computeIfAbsent(
                        new Factory<>(CompassData::new, CompassData::load),
                        "dreamrecords_cloud_compass");
    }

    public static CompassData load(CompoundTag tag, HolderLookup.Provider lookup) {
        return new CompassData(tag.getCompound("People"), tag.getCompound("Places"));
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.put("People", people.copy());
        tag.put("Places", places.copy());
        return tag;
    }

    private static CompoundTag child(CompoundTag parent, String key) {
        if (!parent.contains(key, Tag.TAG_COMPOUND)) parent.put(key, new CompoundTag());
        return parent.getCompound(key);
    }

    CompoundTag person(UUID id) {
        return child(people, id.toString());
    }

    CompassSite selected(UUID id) {
        String path = person(id).getString("Selected");
        for (var site : CompassSite.ALL) if (site.path.equals(path)) return site;
        return CompassSite.ALL[0];
    }

    void select(UUID id, CompassSite site) {
        person(id).putString("Selected", site.path);
        setDirty();
    }

    ChunkPos target(UUID id, CompassSite site) {
        var targets = person(id).getCompound("Targets");
        return targets.contains(site.path, Tag.TAG_LONG)
                ? new ChunkPos(targets.getLong(site.path))
                : null;
    }

    void target(UUID id, CompassSite site, ChunkPos pos) {
        var targets = child(person(id), "Targets");
        if (pos == null) targets.remove(site.path);
        else targets.putLong(site.path, pos.toLong());
        setDirty();
    }

    boolean visited(UUID id, CompassSite site, ChunkPos pos) {
        return visits(id, site).contains(Long.toString(pos.toLong()));
    }

    private CompoundTag visits(UUID id, CompassSite site) {
        return person(id).getCompound("Visits").getCompound(site.path);
    }

    BlockPos nearestAnchor(UUID id, CompassSite site, BlockPos from) {
        BlockPos best = null;
        var shared = places.getCompound(site.path);
        for (String key : visits(id, site).getAllKeys()) {
            if (!shared.contains(key, Tag.TAG_LONG)) continue;
            var p = BlockPos.of(shared.getLong(key));
            if (best == null || p.distSqr(from) < best.distSqr(from)) best = p;
        }
        return best;
    }

    void visit(UUID id, CompassSite site, ChunkPos start, BlockPos foot) {
        String key = Long.toString(start.toLong());
        var shared = child(places, site.path);
        if (!shared.contains(key)) shared.putLong(key, foot.asLong());
        child(child(person(id), "Visits"), site.path).putBoolean(key, true);
        setDirty();
    }

    int seconds(UUID id, String action, long time) {
        return (int) Math.max(0, (person(id).getLong(action) - time + 19) / 20);
    }

    void cooldown(UUID id, String action, long time, int seconds) {
        person(id).putLong(action, time + 20L * seconds);
        setDirty();
    }
}
