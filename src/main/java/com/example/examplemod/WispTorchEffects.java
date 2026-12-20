package com.example.examplemod;

import com.example.examplemod.cultivation.RealmRules;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class WispTorchEffects {
    private static final int BURN_RADIUS = 10;

    private WispTorchEffects() {}

    public static void onLevelTick(LevelTickEvent.Post event) {
        update(event.getLevel(), event.getLevel().players());
    }

    public static void update(Level level, Iterable<? extends Player> players) {
        Set<BlockPos> sources = Set.of();
        Set<WispLightField.Shield> shields = Set.of();
        for (Player player : players) {
            if (GoldenBell.active(player)) {
                if (shields.isEmpty()) shields = new HashSet<>();
                shields.add(new WispLightField.Shield(BlockPos.containing(player.getEyePosition()), (int) Math.round(GoldenBell.radius(player))));
            }
            if (!player.isAlive() || player.isSpectator() 
                    || !(player.isHolding(DreamRecords.WISP_TORCH.get()) || WeaponCrystal.RED.heldBy(player))) {
                continue;
            }
            if (sources.isEmpty()) sources = new HashSet<>();
            sources.add(BlockPos.containing(player.getEyePosition()));
            if (!level.isClientSide && level.getGameTime() % 5 == 0) {
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(BURN_RADIUS), target -> target != player && RealmRules.tier(target) == 0 && target.isAlive()
                                && !target.isSpectator() && !target.fireImmune() && player.distanceToSqr(target) <= BURN_RADIUS * BURN_RADIUS)) {
                    target.igniteForSeconds(2);
                }
            }
        }
        if (level.getLightEngine().getLayerListener(LightLayer.BLOCK) instanceof WispLightField.Access access) {
            access.wispTorch$field().update(level, sources, shields);
        }
    }
}
