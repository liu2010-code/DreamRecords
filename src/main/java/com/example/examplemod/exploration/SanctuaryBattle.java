package com.example.examplemod.exploration;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.DreamGate;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = MODID)
public final class SanctuaryBattle {
    private static final String ALTAR = "ExpeditionAltar", HIT = "ExpeditionChallengers";
    private static final java.util.Map<Mob, ServerBossEvent> BARS = new java.util.WeakHashMap<>();

    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || !(event.getEntity() instanceof Mob mob)) return;
        var bar = BARS.remove(mob);
        if (bar != null) bar.removeAllPlayers();
    }

    static boolean start(ServerPlayer player, Sanctuary site, BlockPos altar) {
        var level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            player.sendSystemMessage(Component.translatable("expedition.peaceful"));
            return false;
        }
        var uuid = UUID.nameUUIDFromBytes(("citong-expedition/" + altar.asLong()).getBytes(StandardCharsets.UTF_8));
        if (level.getEntity(uuid) != null) {
            player.sendSystemMessage(Component.translatable("expedition.active"));
            return false;
        }
        var mob = site.guardian.create(level);
        if (mob == null) return false;
        mob.setUUID(uuid);
        var pos = altar.offset(0, 0, -3);
        mob.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
        if (!level.noCollision(mob)) {
            player.sendSystemMessage(Component.translatable("expedition.blocked"));
            return false;
        }
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
        mob.setPersistenceRequired();
        mob.setCustomName(site.label("guardian"));
        mob.setCustomNameVisible(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(site.health);
        mob.setHealth(site.health);
        mob.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(site.damage);
        mob.restrictTo(altar, 12);
        mob.setItemSlot(EquipmentSlot.HEAD, Items.CHAINMAIL_HELMET.getDefaultInstance());
        mob.setDropChance(EquipmentSlot.HEAD, 0);
        if (site == Sanctuary.ABYSS) mob.setItemSlot(EquipmentSlot.MAINHAND, Items.TRIDENT.getDefaultInstance());
        if (site == Sanctuary.RUINS) mob.setItemSlot(EquipmentSlot.MAINHAND, Items.IRON_SWORD.getDefaultInstance());
        mob.setDropChance(EquipmentSlot.MAINHAND, 0);
        mob.getPersistentData().putLong(ALTAR, altar.asLong());
        mob.setTarget(player);
        return level.addFreshEntity(mob);
    }

    private static Sanctuary site(Mob mob) {
        if (!mob.getPersistentData().contains(ALTAR) || mob.level().dimension() != DreamGate.DREAM) return null;
        var altar = BlockPos.of(mob.getPersistentData().getLong(ALTAR));
        return Sanctuary.nearby(altar.getX(), altar.getZ(), 0);
    }

    @SubscribeEvent public static void hit(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        var site = site(mob);
        if (site == null || !Expeditions.eligible(p, site) || event.getNewDamage() <= 0) return;
        var data = mob.getPersistentData();
        var hits = data.getCompound(HIT);
        hits.putBoolean(p.getStringUUID(), true);
        data.put(HIT, hits);
    }

    @SubscribeEvent public static void defeated(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        var site = site(mob);
        if (site == null) return;
        var hits = mob.getPersistentData().getCompound(HIT);
        for (var p : level.players()) {
            if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(mob) <= 24 * 24
                    && (hits.getBoolean(p.getStringUUID()) || p == event.getSource().getEntity()))
                Expeditions.reward(p, site);
        }
    }

    @SubscribeEvent public static void pulse(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 5 != 0 || !(mob.level() instanceof ServerLevel world)) return;
        var site = site(mob);
        if (site == null || !mob.isAlive()) return;
        var tag = mob.getPersistentData();
        var altar = BlockPos.of(tag.getLong(ALTAR));
        var players = world.getPlayers(p -> p.isAlive() && !p.isSpectator() && altar.closerToCenterThan(p.position(), 24));
        if (players.isEmpty() || !altar.closerToCenterThan(mob.position(), 23)) {
            mob.discard();
            return;
        }
        if (site.rank < 6) return;
        var bar = BARS.computeIfAbsent(mob, m -> new ServerBossEvent(site.label("guardian"),
                site == Sanctuary.ABYSS ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.BLUE,
                BossEvent.BossBarOverlay.PROGRESS));
        for (var viewer : java.util.List.copyOf(bar.getPlayers())) if (!players.contains(viewer)) bar.removePlayer(viewer);
        players.forEach(bar::addPlayer);
        bar.setProgress(mob.getHealth() / mob.getMaxHealth());
        // Hold the center of each telegraph still so a moving boss cannot drag a pulse across a dodging player.
        int tick = mob.tickCount % 100;
        if (tick < 65) return;
        if (tick == 65) {
            tag.putLong("PulseCenter", mob.blockPosition().asLong());
            boolean enraged = site == Sanctuary.ABYSS && mob.getHealth() <= mob.getMaxHealth() * .5;
            tag.putBoolean("OuterPulse", enraged && !tag.getBoolean("OuterPulse"));
            for (var p : players) p.displayClientMessage(Component.translatable(tag.getBoolean("OuterPulse")
                    ? "expedition.inward" : "expedition.outward"), true);
        }
        if (!tag.contains("PulseCenter")) return;
        var center = BlockPos.of(tag.getLong("PulseCenter")).getBottomCenter();
        boolean outer = tag.getBoolean("OuterPulse");
        double radius = outer ? 7 : 4;
        for (int i = 0; i < 32; i++) {
            double angle = i * Math.PI / 16;
            world.sendParticles(outer ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD,
                    center.x + radius * Math.cos(angle), center.y + .3, center.z + radius * Math.sin(angle), 1, 0, 0, 0, 0);
        }
        if (tick != 95) return;
        for (var p : players) {
            var offset = p.position().subtract(center);
            double r = offset.horizontalDistance();
            if (r > radius || outer && r < 3 || Math.abs(offset.y) > 2 || !mob.hasLineOfSight(p)) continue;
            if (p.hurt(mob.damageSources().mobAttack(mob), site.damage)) {
                var effect = switch (site) {
                    case SNOW -> MobEffects.MOVEMENT_SLOWDOWN;
                    case RUINS -> MobEffects.WEAKNESS;
                    case SKY -> MobEffects.LEVITATION;
                    default -> MobEffects.DARKNESS;
                };
                p.addEffect(new MobEffectInstance(effect, site == Sanctuary.SKY ? 24 : 60));
            }
        }
    }
}

