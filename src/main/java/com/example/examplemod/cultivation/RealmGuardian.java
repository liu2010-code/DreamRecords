package com.example.examplemod.cultivation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class RealmGuardian extends Vindicator {
    private final ServerBossEvent bar = new ServerBossEvent(Component.translatable("guardian.phase.1"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
    private int delay = 70;
    private int cast;
    private int recovery;
    private int castingPhase;
    private Vec3 center = Vec3.ZERO;

    public RealmGuardian(EntityType<? extends RealmGuardian> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setCanJoinRaid(false);
        setItemSlot(EquipmentSlot.MAINHAND, RealmCombat.WARD_SWORD.toStack());
        setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    public int phase() {
        float ratio = getHealth() / getMaxHealth();
        return ratio > .66F ? 1 : ratio > .33F ? 2 : 3;
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    @Override public boolean hurt(DamageSource damage, float amount) {
        if (phase() >= 2 && recovery == 0 && damage.getEntity() != null) {
            Vec3 direction = damage.getEntity().position().subtract(position()).multiply(1,0,1).normalize();
            if (direction.dot(getLookAngle()) > .3) amount *= .35F;
        }
        return super.hurt(damage, amount);
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        var world = (ServerLevel) level();
        int phase = phase();
        bar.setProgress(getHealth() / getMaxHealth());
        bar.setName(Component.translatable("guardian.phase." + phase));
        if (recovery > 0) { recovery--; getNavigation().stop(); return; }
        if (cast == 0) {
            if (getTarget() == null || --delay > 0) return;
            castingPhase = phase;
            center = position();
            cast = phase == 3 ? 48 : 32;
            for (var p : world.getPlayers(p -> p.distanceToSqr(this) < 400))
                p.displayClientMessage(Component.translatable("guardian.warn." + phase), true);
        }
        getNavigation().stop();
        cast--;
        boolean inner = castingPhase == 1 || castingPhase == 3 && cast >= 16;
        double radius = inner ? 3 : 6;
        if (cast % 4 == 0) {
            RealmCombat.ring(world, center, radius, RealmCombat.WARD_SPARK.get());
            if (!inner) RealmCombat.ring(world, center, 3, RealmCombat.WARD_SPARK.get());
        }
        if (cast == 0 || castingPhase == 3 && cast == 16) {
            for (var p : world.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && hasLineOfSight(p))) {
                Vec3 offset = p.position().subtract(center);
                double r = offset.horizontalDistance();
                if (Math.abs(offset.y) < 1 && (inner ? r <= 3 : r >= 3 && r <= 6))
                    p.hurt(damageSources().mobAttack(this), 7 + castingPhase * 3);
            }
        }
        if (cast == 0) { recovery = 30; delay = 55; }
    }

    @Override public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        return cast == 0 && recovery == 0 && super.doHurtTarget(target);
    }

    @Override public void die(DamageSource source) {
        if (!level().isClientSide() && !dead && source.getEntity() instanceof ServerPlayer player) {
            spawnAtLocation(RealmCombat.WARD_SWORD.get());
            Cultivation.awardExperience(player, 120);
        }
        super.die(source);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PulseDelay", delay);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        delay = Math.max(30, tag.getInt("PulseDelay"));
    }
}
