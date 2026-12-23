package com.example.examplemod.technique;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public record TechniqueData(Map<ResourceLocation, Integer> learned, Set<ResourceLocation> favorites,
                            Map<Technique.Category, ResourceLocation> equipped, Map<ResourceLocation, Long> cooldowns) {
    public static final int MAX_MASTERY = 100;
    static final TechniqueData EMPTY = new TechniqueData(Map.of(), Set.of(), Map.of(), Map.of());
    static final Codec<TechniqueData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.intRange(0, MAX_MASTERY))
                    .optionalFieldOf("learned", Map.of()).forGetter(TechniqueData::learned),
            ResourceLocation.CODEC.listOf().xmap(Set::copyOf, java.util.List::copyOf)
                    .optionalFieldOf("favorites", Set.of()).forGetter(TechniqueData::favorites),
            Codec.unboundedMap(StringRepresentable.fromEnum(Technique.Category::values), ResourceLocation.CODEC)
                    .optionalFieldOf("equipped", Map.of()).forGetter(TechniqueData::equipped),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.LONG)
                    .optionalFieldOf("cooldowns", Map.of()).forGetter(TechniqueData::cooldowns)
    ).apply(i, TechniqueData::new));

    public TechniqueData {
        learned = Map.copyOf(learned);
        favorites = Set.copyOf(favorites);
        equipped = Map.copyOf(equipped);
        cooldowns = Map.copyOf(cooldowns);
    }

    TechniqueData learn(ResourceLocation id) {
        var updated = new HashMap<>(learned);
        updated.put(id, 0);
        return new TechniqueData(updated, favorites, equipped, cooldowns);
    }

    TechniqueData favorite(ResourceLocation id) {
        var updated = new HashSet<>(favorites);
        if (!updated.add(id)) updated.remove(id);
        return new TechniqueData(learned, updated, equipped, cooldowns);
    }

    TechniqueData equip(Technique.Category category, ResourceLocation id, boolean remove) {
        var updated = new HashMap<>(equipped);
        if (remove) updated.remove(category, id);
        else updated.put(category, id);
        return new TechniqueData(learned, favorites, updated, cooldowns);
    }

    TechniqueData cast(ResourceLocation id, long now, int cooldown, boolean practice) {
        var mastery = new HashMap<>(learned);
        if (practice) mastery.computeIfPresent(id, (key, previous) -> Math.min(MAX_MASTERY, previous + 5));
        var times = new HashMap<>(cooldowns);
        times.values().removeIf(end -> end <= now);
        times.put(id, now + cooldown);
        return new TechniqueData(mastery, favorites, equipped, times);
    }

    public long remaining(ResourceLocation id, long now) {
        return Math.max(0, cooldowns.getOrDefault(id, 0L) - now);
    }
}
