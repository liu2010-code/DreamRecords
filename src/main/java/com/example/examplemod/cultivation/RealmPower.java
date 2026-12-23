package com.example.examplemod.cultivation;

import net.minecraft.world.entity.player.Player;

/** Major realms compound from the same phase. Equipment stays additive. */
public final class RealmPower {
    private RealmPower() {}

    public static double scale(Rank rank) {
        return Math.pow(1.78, rank.realm().ordinal()) * Math.pow(1.12, rank.phase().ordinal());
    }

    public static double health(Rank rank) { return 20 * scale(rank); }
    public static double attack(Rank rank) { return 3 * scale(rank); }
    public static double armor(Rank rank) { return 1 + .45 * scale(rank); }
    public static double toughness(Rank rank) { return .25 * scale(rank); }

    // Flat spell and relic values grow more slowly than life to limit burst and sustain.
    public static float power(Player caster, double base) {
        return (float) (base * Math.pow(scale(Cultivation.get(caster).rank()), .80));
    }
}
