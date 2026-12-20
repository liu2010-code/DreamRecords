package com.example.examplemod.cultivation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Persistent, owner-synced values. Derived stats are read from the synced server config. */
public record CultivationData(Rank rank, long experience, int qi) {
    private static final Codec<Long> EXPERIENCE = Codec.LONG.validate(value -> value >= 0
            ? DataResult.success(value) : DataResult.error(() -> "Negative cultivation experience"));
    static final Codec<CultivationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Rank.CODEC.fieldOf("rank").forGetter(CultivationData::rank),
            EXPERIENCE.fieldOf("experience").forGetter(CultivationData::experience),
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf("qi").forGetter(CultivationData::qi)
    ).apply(instance, CultivationData::new));

    static CultivationData initial() {
        return new CultivationData(Rank.FIRST, CultivationConfig.START_XP.get(),
                Math.min(CultivationConfig.START_QI.get(), CultivationConfig.stats(Rank.FIRST).maxQi()));
    }

    public CultivationConfig.Stats stats() { return CultivationConfig.stats(rank); }

    CultivationData gain(long xp, int recoveredQi) {
        long available = Long.MAX_VALUE - experience;
        int cappedQi = (int) Math.min(stats().maxQi(), (long) qi + recoveredQi);
        return new CultivationData(rank, experience + Math.min(xp, available), cappedQi);
    }
}
