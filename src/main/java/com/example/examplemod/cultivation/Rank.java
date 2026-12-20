package com.example.examplemod.cultivation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;

public record Rank(Realm realm, Phase phase) {
    public enum Realm { QI_CONDENSATION, FOUNDATION, GOLDEN_CORE, NASCENT_SOUL, SPIRIT_TRANSFORMATION, INFANT_TRANSFORMATION, ASCENSION }
    public enum Phase { EARLY, MIDDLE, LATE }

    public static final List<Rank> ORDER = Arrays.stream(Realm.values())
            .flatMap(realm -> Arrays.stream(Phase.values()).map(phase -> new Rank(realm, phase))).toList();
    public static final Rank FIRST = ORDER.getFirst();
    static final Map<String, Rank> BY_ID = ORDER.stream().collect(Collectors.toUnmodifiableMap(Rank::id, Function.identity()));
    public static final Codec<Rank> CODEC = Codec.STRING.comapFlatMap(id -> BY_ID.containsKey(id)
            ? DataResult.success(BY_ID.get(id)) : DataResult.error(() -> "Unknown cultivation rank " + id), Rank::id);

    public String id() {
        return (realm.name() + "_" + phase.name()).toLowerCase(Locale.ROOT);
    }

    public Component name() {
        return Component.translatable("cultivation.rank", Component.translatable("cultivation.realm." + realm.name().toLowerCase(Locale.ROOT)),
                Component.translatable("cultivation.phase." + phase.name().toLowerCase(Locale.ROOT)));
    }

    public int index() { return ORDER.indexOf(this); }
    public boolean entersAscension() { return realm == Realm.INFANT_TRANSFORMATION && phase == Phase.LATE; }
    public boolean isLast() { return equals(ORDER.getLast()); }
}
