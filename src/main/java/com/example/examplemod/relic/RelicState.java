package com.example.examplemod.relic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

record RelicState(Map<ResourceLocation, Bond> collection, Set<ResourceLocation> favorites, Optional<ResourceLocation> equipped) {
    static final RelicState EMPTY = new RelicState(Map.of(), Set.of(), Optional.empty());
    static final Codec<RelicState> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Bond.CODEC).optionalFieldOf("collection", Map.of()).forGetter(RelicState::collection),
            ResourceLocation.CODEC.listOf().xmap(Set::copyOf, List::copyOf).optionalFieldOf("favorites", Set.of()).forGetter(RelicState::favorites),
            ResourceLocation.CODEC.optionalFieldOf("equipped").forGetter(RelicState::equipped)
    ).apply(i, RelicState::new));

    RelicState {
        collection = Map.copyOf(collection);
        favorites = Set.copyOf(favorites);
    }

    RelicState put(ResourceLocation id, Bond bond) {
        var updated = new HashMap<>(collection);
        updated.put(id, bond);
        return new RelicState(updated, favorites, equipped);
    }

    RelicState toggle(ResourceLocation id) {
        var updated = new HashSet<>(favorites);
        if (!updated.add(id)) updated.remove(id);
        return new RelicState(collection, updated, equipped);
    }

    RelicState equip(Optional<ResourceLocation> id) { return new RelicState(collection, favorites, id); }

    record Bond(int level, int growth, int promotions, int wear, long readyAt, int inscriptions, int orePurity, int capacityBonus) {
        Bond(int level, int growth, int promotions, int wear, long readyAt) {
            this(level, growth, promotions, wear, readyAt, 0, 0, 0);
        }
        static final int MAX_LEVEL = 5;
        static final Bond NEW = new Bond(1, 0, 0, 0, 0);
        static final Codec<Bond> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(1, MAX_LEVEL).fieldOf("level").forGetter(Bond::level),
                Codec.intRange(0, 20).fieldOf("growth").forGetter(Bond::growth),
                Codec.intRange(0, 6).fieldOf("promotions").forGetter(Bond::promotions),
                Codec.intRange(0, 12548).fieldOf("wear").forGetter(Bond::wear),
                Codec.LONG.fieldOf("ready_at").forGetter(Bond::readyAt),
                Codec.intRange(0, 6).optionalFieldOf("inscriptions", 0).forGetter(Bond::inscriptions),
                Codec.intRange(0, 3).optionalFieldOf("ore_purity", 0).forGetter(Bond::orePurity),
                Codec.intRange(0, 2500).optionalFieldOf("capacity_bonus", 0).forGetter(Bond::capacityBonus)
        ).apply(i, Bond::new));

        int threshold() { return level * 4; }
        Bond grow(int points) {
            if (level == MAX_LEVEL) return this;
            int total = growth + points;
            int next = level;
            while (next < MAX_LEVEL && total >= next * 4) {
                total -= next * 4;
                next++;
            }
            return new Bond(next, next == MAX_LEVEL ? 0 : total, promotions, wear, readyAt, inscriptions, orePurity, capacityBonus);
        }

        Bond cast(long deadline) { return new Bond(level, growth, promotions, wear + 1, deadline, inscriptions, orePurity, capacityBonus).grow(1); }
        Bond advance() { return advance(false); }
        Bond advance(boolean inscribe) { return new Bond(1, 0, promotions + 1, 0, readyAt, inscriptions + (inscribe ? 1 : 0), orePurity, capacityBonus); }
        Bond repair() { return new Bond(level, growth, promotions, 0, readyAt, inscriptions, orePurity, capacityBonus); }
    }
}
