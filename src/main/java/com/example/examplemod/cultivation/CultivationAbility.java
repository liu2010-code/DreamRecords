package com.example.examplemod.cultivation;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public enum CultivationAbility {
    MEND("mend", CultivationConfig.MEND_RANK, CultivationConfig.MEND_COST) {
        @Override boolean apply(ServerPlayer player) {
            if (player.getHealth() >= player.getMaxHealth() || CultivationConfig.MEND_HEALTH.get() == 0) return false;
            float before = player.getHealth();
            player.heal(RealmPower.power(player, CultivationConfig.MEND_HEALTH.get()));
            return player.getHealth() > before;
        }
    },
    SIGHT("sight", CultivationConfig.SIGHT_RANK, CultivationConfig.SIGHT_COST) {
        @Override boolean apply(ServerPlayer player) {
            return player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, CultivationConfig.SIGHT_TICKS.get()));
        }
    };

    final String id;
    private final Supplier<String> minimumRank;
    private final Supplier<Integer> qiCost;

    CultivationAbility(String id, Supplier<String> minimumRank, Supplier<Integer> qiCost) {
        this.id = id;
        this.minimumRank = minimumRank;
        this.qiCost = qiCost;
    }

    public Rank unlockRank() { return Rank.BY_ID.get(minimumRank.get()); }
    public boolean unlocked(Rank rank) { return rank.index() >= unlockRank().index(); }
    public int cost() { return qiCost.get(); }
    public Component nameComponent() { return Component.translatable("cultivation.ability." + id); }
    abstract boolean apply(ServerPlayer player);
}
