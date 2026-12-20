package com.example.examplemod.boss;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.heritage.Landmark;
import java.util.HashMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Server-authoritative encounter index. It is kept in the overworld data store so one server has one index. */
public final class BossChallengeData extends SavedData {
    private static final Factory<BossChallengeData> FACTORY =
            new Factory<>(BossChallengeData::new, BossChallengeData::load);

    public record Instance(String key, String dimension, long origin, Landmark site, UUID boss) {}

    private final Map<String, Instance> active = new HashMap<>();
    /** Challenge keys whose one-shot boss reward chest has already been created. */
    private final Map<String, Long> rewardChests = new HashMap<>();
    /** Pending unique rewards, keyed by player and site so one offline player can queue all sites. */
    private final Map<UUID, EnumSet<Landmark>> pending = new HashMap<>();

    private BossChallengeData() {}

    public static BossChallengeData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(FACTORY, MODID + "_boss_challenges");
    }

    public boolean active(String key) {
        return active.containsKey(key);
    }

    public java.util.Collection<Instance> instances() {
        return java.util.List.copyOf(active.values());
    }

    public void start(String key, String dimension, long origin, Landmark site, UUID boss) {
        active.put(key, new Instance(key, dimension, origin, site, boss));
        setDirty();
    }

    public void finish(String key) {
        if (active.remove(key) != null) setDirty();
    }

    public boolean rewardChestCreated(String key) {
        return rewardChests.containsKey(key);
    }

    public void recordRewardChest(String key, long pos) {
        if (rewardChests.putIfAbsent(key, pos) == null) setDirty();
    }

    public void pending(UUID player, Landmark site) {
        pending.computeIfAbsent(player, ignored -> EnumSet.noneOf(Landmark.class)).add(site);
        setDirty();
    }

    public Set<Landmark> pending(UUID player) {
        EnumSet<Landmark> sites = pending.get(player);
        return sites == null ? Set.of() : EnumSet.copyOf(sites);
    }

    public void clearPending(UUID player, Landmark site) {
        EnumSet<Landmark> sites = pending.get(player);
        if (sites == null) return;
        sites.remove(site);
        if (sites.isEmpty()) pending.remove(player);
        setDirty();
    }

    /** Compatibility helper for callers that only need one queued site. */
    public Landmark takePending(UUID player) {
        Set<Landmark> sites = pending(player);
        if (sites.isEmpty()) return null;
        Landmark site = sites.iterator().next();
        clearPending(player, site);
        return site;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
        CompoundTag encounters = new CompoundTag();
        active.forEach((key, value) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("dimension", value.dimension());
            entry.putLong("origin", value.origin());
            entry.putString("site", value.site().name());
            entry.putUUID("boss", value.boss());
            encounters.put(key, entry);
        });
        tag.put("active", encounters);
        CompoundTag chests = new CompoundTag();
        rewardChests.forEach(chests::putLong);
        tag.put("rewardChests", chests);
        CompoundTag rewards = new CompoundTag();
        pending.forEach((player, sites) -> sites.forEach(site ->
                rewards.putBoolean(player + "|" + site.name(), true)));
        tag.put("pending", rewards);
        return tag;
    }

    private static BossChallengeData load(CompoundTag tag, HolderLookup.Provider lookup) {
        BossChallengeData data = new BossChallengeData();
        CompoundTag encounters = tag.getCompound("active");
        for (String key : encounters.getAllKeys()) {
            CompoundTag entry = encounters.getCompound(key);
            try {
                data.active.put(key, new Instance(
                        key,
                        entry.getString("dimension"),
                        entry.getLong("origin"),
                        Landmark.valueOf(entry.getString("site")),
                        entry.getUUID("boss")));
            } catch (RuntimeException ignored) {
                // A malformed entry must not prevent the server from loading other challenges.
            }
        }
        CompoundTag chests = tag.getCompound("rewardChests");
        for (String key : chests.getAllKeys()) data.rewardChests.put(key, chests.getLong(key));
        CompoundTag rewards = tag.getCompound("pending");
        for (String key : rewards.getAllKeys()) {
            String[] parts = key.split("\\|", 2);
            try {
                if (parts.length == 2) {
                    Landmark site = Landmark.valueOf(parts[1]);
                    data.pending(UUID.fromString(parts[0]), site);
                } else {
                    // Read the short-lived format used by the first framework build.
                    Landmark site = Landmark.valueOf(rewards.getString(key));
                    data.pending(UUID.fromString(key), site);
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore a damaged player UUID or site and retain the rest of the queue.
            }
        }
        return data;
    }
}
