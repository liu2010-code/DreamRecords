package com.example.examplemod.cultivation;

import java.util.HashMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class CultivationConfig {
    public record Stats(int maxQi, int regenPerSecond, int practicePerSecond, long breakthroughXp,
                        int breakthroughQi, double bonusHealth, double bonusDamage) {}

    private record Entry(ModConfigSpec.IntValue capacity, ModConfigSpec.IntValue regen, ModConfigSpec.IntValue practice,
                         ModConfigSpec.LongValue xp, ModConfigSpec.DoubleValue qiFraction,
                         ModConfigSpec.DoubleValue health, ModConfigSpec.DoubleValue damage) {
        Stats read(Rank rank) {
            int max = capacity.get();
            // Treat existing per-rank adjustments as offsets from the legacy linear defaults.
            int i = rank.index();
            return new Stats(max, regen.get(), practice.get(), xp.get(), (int) Math.ceil(max * qiFraction.get()),
                    RealmPower.health(rank) - 20 + health.get() - i,
                    RealmPower.attack(rank) - 1 + damage.get() - .5 * i);
        }
    }

    private static final Map<Rank, Entry> RANKS = new HashMap<>();
    static final ModConfigSpec.IntValue START_QI;
    static final ModConfigSpec.LongValue START_XP;
    static final ModConfigSpec.ConfigValue<String> MEND_RANK, SIGHT_RANK;
    static final ModConfigSpec.IntValue MEND_COST, SIGHT_COST, SIGHT_TICKS;
    static final ModConfigSpec.DoubleValue MEND_HEALTH;
    public static final ModConfigSpec SPEC;

    static {
        var b = new ModConfigSpec.Builder();
        START_QI = b.defineInRange("initialQi", 20, 0, Integer.MAX_VALUE);
        START_XP = b.defineInRange("initialExperience", 0L, 0L, Long.MAX_VALUE);
        b.push("abilities").push("mend");
        MEND_RANK = unlock(b, new Rank(Rank.Realm.FOUNDATION, Rank.Phase.EARLY));
        MEND_COST = b.defineInRange("qiCost", 12, 0, Integer.MAX_VALUE);
        MEND_HEALTH = b.defineInRange("healthRestored", 4.0, 0.0, 1024.0);
        b.pop().push("sight");
        SIGHT_RANK = unlock(b, new Rank(Rank.Realm.GOLDEN_CORE, Rank.Phase.EARLY));
        SIGHT_COST = b.defineInRange("qiCost", 18, 0, Integer.MAX_VALUE);
        SIGHT_TICKS = b.defineInRange("durationTicks", 1200, 1, Integer.MAX_VALUE);
        b.pop(2).push("ranks");
        for (Rank rank : Rank.ORDER) {
            int i = rank.index();
            b.push(rank.id());
            RANKS.put(rank, new Entry(b.defineInRange("maxQi", 20 + 10 * i, 1, Integer.MAX_VALUE),
                    b.defineInRange("qiPerSecond", 1 + i / 3, 0, Integer.MAX_VALUE),
                    b.defineInRange("practicePerSecond", 1 + i, 0, Integer.MAX_VALUE),
                    b.defineInRange("breakthroughExperience", 30L * (i + 1) * (i + 1), 0L, Long.MAX_VALUE),
                    b.comment("Fraction of current rank capacity consumed on breakthrough, rounded up.")
                            .defineInRange("breakthroughQiFraction", 0.5, 0.0, 1.0),
                    b.defineInRange("bonusMaxHealth", (double) i, 0.0, 1024.0),
                    b.defineInRange("bonusAttackDamage", i * 0.5, 0.0, 2048.0)));
            b.pop();
        }
        b.pop();
        SPEC = b.build();
    }

    private static ModConfigSpec.ConfigValue<String> unlock(ModConfigSpec.Builder b, Rank rank) {
        return b.comment("First rank granting this ability. Use a key from the ranks section.")
                .define("unlockRank", rank.id(), value -> value instanceof String id && Rank.BY_ID.containsKey(id));
    }

    public static Stats stats(Rank rank) {
        return RANKS.get(rank).read(rank);
    }
    private CultivationConfig() {}
}
