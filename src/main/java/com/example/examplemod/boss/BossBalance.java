package com.example.examplemod.boss;

import com.example.examplemod.relic.Relics;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Keeps encounters within an exploration-era power band when relic ownership differs between players. */
final class BossBalance {
    private static final String APPLIED = "BossBalanceApplied";

    private BossBalance() {}

    static float skill(net.minecraft.world.entity.player.Player target, float base) {
        double scale = com.example.examplemod.cultivation.RealmPower.scale(
                com.example.examplemod.cultivation.Cultivation.get(target).rank());
        return (float) (base * Math.min(8, Math.pow(scale, .70)));
    }

    static void tick(Mob boss, ServerLevel level, double baseHealth) {
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class,
                boss.getBoundingBox().inflate(32), p -> p.isAlive() && !p.isSpectator());
        if (players.isEmpty()) return;
        if (!boss.getPersistentData().getBoolean(APPLIED)) {
            double average = players.stream().mapToInt(Relics::combatRating).average().orElse(6);
            double normalized = Math.max(0, Math.min(1, average / 12.0));
            // Low-relic parties get 15% less health to preserve a reasonable expedition length.
            // Fully attuned parties get at most 15% more health, so a single relic cannot dominate scaling.
            // Lock scaling at first contact. Late cultivators keep an advantage in old-world ruins.
            double party = players.stream().mapToDouble(p -> com.example.examplemod.cultivation.RealmPower.scale(
                    com.example.examplemod.cultivation.Cultivation.get(p).rank())).average().orElse(1);
            double multiplier = (.85 + normalized * .30) * Math.min(2.45, Math.sqrt(party));
            var attack = boss.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) attack.setBaseValue(attack.getBaseValue() * Math.min(4, Math.sqrt(party)));
            var attribute = boss.getAttribute(Attributes.MAX_HEALTH);
            if (attribute != null) {
                // Preserve the encounter's current health ratio when applying the
                // party scaling. Resetting to the new maximum can skip a phase
                // immediately after a scripted or player damage event.
                float previousMax = boss.getMaxHealth();
                float previousHealth = boss.getHealth();
                attribute.setBaseValue(baseHealth * multiplier);
                float scaledMax = (float) attribute.getValue();
                float ratio = previousMax > 0 ? Math.max(0.0f, Math.min(1.0f, previousHealth / previousMax)) : 1.0f;
                boss.setHealth(scaledMax * ratio);
            }
            boss.getPersistentData().putBoolean(APPLIED, true);
            boss.getPersistentData().putDouble("BossBalanceAverage", average);
        }
        for (ServerPlayer player : players) {
            int rating = Relics.combatRating(player);
            if (rating < 6) {
                // Exploration resonance is deliberately small and only renewed inside the encounter radius.
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, true, false, true));
            }
        }
    }
}
