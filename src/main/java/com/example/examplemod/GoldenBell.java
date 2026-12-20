package com.example.examplemod;

import com.example.examplemod.cultivation.RealmRules;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3f;

@EventBusSubscriber(modid = DreamRecords.MODID)
public final class GoldenBell {
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DreamRecords.MODID);
    static final Supplier<AttachmentType<Boolean>> ACTIVE = ATTACHMENTS.register("golden_bell", () ->
            AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().sync(ByteBufCodecs.BOOL).build());
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1f, .75f, .19f), 1f);

    private static final Supplier<AttachmentType<Long>> BROKEN_UNTIL = ATTACHMENTS.register("bell_broken_until",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).sync(ByteBufCodecs.VAR_LONG).build());

    private GoldenBell() {}

    public static boolean broken(Player p) {
        return p.hasData(BROKEN_UNTIL) && p.level().getGameTime() < p.getData(BROKEN_UNTIL);
    }

    public static boolean active(Player player) {
        return player.isAlive() && !player.isSpectator() && !broken(player) && ((player.hasData(ACTIVE) && player.getData(ACTIVE)) || WeaponCrystal.GOLD.heldBy(player));
    }

    public static double radius(Player player) {
        // Leave room to aim at the surface with the vanilla eye-to-hitbox reach check.
        double reach = player.entityInteractionRange();
        return reach - Math.min(.25, reach * .1);
    }

    @SubscribeEvent
    public static void tickPlayer(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide && active(player)) {
            if (!player.getActiveEffects().isEmpty() && WeaponCrystal.GOLD.heldBy(player)) clearHarmfulEffects(player);
            repel(player);
        }
    }

    static void repel(Player player) {
        Vec3 center = player.getEyePosition();
        double radius = radius(player);
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius), Mob::isAlive)) {
            if (RealmRules.tier(mob) > 0) continue;
            var box = mob.getBoundingBox();
            if (box.distanceToSqr(center) >= radius * radius) continue;
            // Moving along the nearest face or corner stops even wide mobs exactly at the shell.
            Vec3 offset = new Vec3(Mth.clamp(center.x, box.minX, box.maxX),
                    Mth.clamp(center.y, box.minY, box.maxY), Mth.clamp(center.z, box.minZ, box.maxZ)).subtract(center);
            Vec3 normal = offset.lengthSqr() < 1e-12 ? new Vec3(1, 0, 0) : offset.normalize();
            Vec3 move = outwardMove(mob, center, offset, radius, normal);
            // A wall or floor may block the shortest exit. Try the open sides before moving.
            if (box.move(move).distanceToSqr(center) < radius * radius) {
                for (Direction side : Direction.values()) {
                    Vec3 candidate = outwardMove(mob, center, offset, radius, Vec3.atLowerCornerOf(side.getNormal()));
                    if (box.move(candidate).distanceToSqr(center) > box.move(move).distanceToSqr(center)) move = candidate;
                    if (box.move(move).distanceToSqr(center) >= radius * radius) break;
                }
            }
            mob.setPos(mob.position().add(move));
            Vec3 outward = mob.getBoundingBox().getCenter().subtract(center).normalize();
            Vec3 velocity = mob.getDeltaMovement();
            mob.setDeltaMovement(velocity.add(outward.scale(-Math.min(0, velocity.dot(outward)))));
            mob.hasImpulse = true;
        }
    }

    private static Vec3 outwardMove(Mob mob, Vec3 center, Vec3 offset, double radius, Vec3 normal) {
        var box = mob.getBoundingBox();
        double extent = (Math.abs(normal.x) * box.getXsize() + Math.abs(normal.y) * box.getYsize()
                + Math.abs(normal.z) * box.getZsize()) / 2;
        // A fallback axis can already be offset sideways from the eye.
        Vec3 sideways = offset.subtract(normal.scale(offset.dot(normal)));
        double boundary = radius + Math.min(.001, radius * .001);
        double distance = Math.sqrt(Math.max(0, boundary * boundary - sideways.lengthSqr()))
                + extent - box.getCenter().subtract(center).dot(normal);
        return Entity.collideBoundingBox(mob, normal.scale(distance), box, mob.level(), List.of());
    }

    /** Sweep the moving mob box up to the sphere and allow the remaining tangential motion. */
    public static Vec3 clipMobMovement(Mob mob, Vec3 movement) {
        if (RealmRules.tier(mob) > 0 || movement.lengthSqr() < 1e-12) return movement;
        var box = mob.getBoundingBox();
        for (Player player : mob.level().players()) {
            if (!active(player)) continue;
            Vec3 center = player.getEyePosition();
            double radius = radius(player);
            if (box.expandTowards(movement).distanceToSqr(center) >= radius * radius) continue;
            // Penetration caused by spawning or a moving shield is resolved by repel().
            if (box.distanceToSqr(center) < radius * radius - 1e-6) continue;
            double t = 0;
            for (int step = 0; step < 12; step++) {
                var at = box.move(movement.scale(t));
                Vec3 nearest = new Vec3(Mth.clamp(center.x, at.minX, at.maxX),
                        Mth.clamp(center.y, at.minY, at.maxY), Mth.clamp(center.z, at.minZ, at.maxZ));
                Vec3 radial = nearest.subtract(center);
                double gap = radial.length() - radius;
                Vec3 normal = radial.normalize();
                double approach = -movement.dot(normal);
                if (approach <= 1e-9) break;
                if (gap < .001 || step == 11) {
                    movement = movement.add(normal.scale((1 - t) * approach));
                    break;
                }
                t += gap / approach;
                if (t >= 1) break;
            }
        }
        return movement;
    }

    @SubscribeEvent
    public static void blockEnderTeleport(EntityTeleportEvent.EnderEntity event) {
        var entity = event.getEntity();
        var destination = entity.getBoundingBox().move(event.getTarget().subtract(entity.position()));
        for (Player player : entity.level().players()) {
            if (RealmRules.tier(entity) == 0 && active(player) && destination.distanceToSqr(player.getEyePosition()) < Mth.square(radius(player))) {
                event.setCanceled(true);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void blockExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level) || RealmRules.tier(event.getExplosion().getIndirectSourceEntity()) > 0 || !fromMob(event.getExplosion().getIndirectSourceEntity())) return;
        event.getAffectedEntities().removeIf(entity -> {
            if (!(entity instanceof Player player) || !active(player)) return false;
            impactFrom(level, player, event.getExplosion().center());
            return true;
        });
    }

    private static boolean fromMob(Entity entity) {
        return entity instanceof Mob || entity instanceof Projectile shot && shot.getOwner() instanceof Mob
                || entity instanceof AreaEffectCloud cloud && cloud.getOwner() instanceof Mob;
    }

    @SubscribeEvent
    public static void blockDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level) || !active(player)) return;
        if (event.getAmount() > 0 && RealmRules.tier(event.getSource().getEntity()) > 0) {
            player.setData(ACTIVE, false);
            player.setData(BROKEN_UNTIL, level.getGameTime() + 100L);
            for (var hand : net.minecraft.world.InteractionHand.values()) {
                var stack = player.getItemInHand(hand);
                if (stack.is(DreamRecords.KAITIAN_AXE.get())) stack.set(WeaponCrystal.AXE_SHIELD.get(), false);
            }
            impactFrom(level, player, event.getSource().getSourcePosition());
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("dreamrecords.bell_broken"), true);
            return;
        }
        if (!fromMob(event.getSource().getEntity()) && !fromMob(event.getSource().getDirectEntity())) return;
        event.setCanceled(true);
        impactFrom(level, player, event.getSource().getSourcePosition());
    }

    private static void impactFrom(ServerLevel level, Player player, Vec3 source) {
        Vec3 center = player.getEyePosition();
        Vec3 direction = source == null ? player.getLookAngle() : source.subtract(center).normalize();
        impact(level, center.add(direction.scale(radius(player))));
    }

    public static boolean blocksEffect(LivingEntity target, MobEffect effect) {
        return effect.getCategory() == MobEffectCategory.HARMFUL && target instanceof Player player && active(player);
    }

    static void clearHarmfulEffects(Player player) {
        for (var effect : List.copyOf(player.getActiveEffectsMap().keySet())) {
            if (blocksEffect(player, effect.value())) player.removeEffect(effect);
        }
    }

    @SubscribeEvent
    public static void onPlayerJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Player player && active(player)) {
            clearHarmfulEffects(player);
        }
    }

    @SubscribeEvent
    public static void blockHarmfulEffect(MobEffectEvent.Applicable event) {
        if (blocksEffect(event.getEntity(), event.getEffectInstance().getEffect().value())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void interceptProjectile(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Projectile shot) || !(shot.level() instanceof ServerLevel level)
                || RealmRules.tier(shot) > 0 || !(shot.getOwner() instanceof Mob)) return;
        Vec3 start = shot.position();
        Vec3 velocity = shot.getDeltaMovement();
        double speedSquared = velocity.lengthSqr();
        double nearest = Double.POSITIVE_INFINITY;
        for (Player player : level.players()) {
            if (!active(player)) continue;
            Vec3 offset = start.subtract(player.getEyePosition());
            double gap = offset.lengthSqr() - Mth.square(radius(player));
            if (gap <= 0) { nearest = 0; break; }
            double dot = offset.dot(velocity);
            double discriminant = dot * dot - speedSquared * gap;
            if (dot >= 0 || discriminant < 0) continue;
            double t = gap / (-dot + Math.sqrt(discriminant));
            if (t <= 1) nearest = Math.min(nearest, t);
        }
        if (!Double.isFinite(nearest)) return;
        Vec3 hit = start.add(velocity.scale(nearest));
        if (nearest > 0 && level.clip(new ClipContext(start, hit, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, shot)).getType() == HitResult.Type.BLOCK) return;
        impact(level, hit);
        shot.discard();
        event.setCanceled(true);
    }

    private static void impact(ServerLevel level, Vec3 point) {
        level.sendParticles(GOLD, point.x, point.y, point.z, 10, .13, .13, .13, 0);
        level.playSound(null, point.x, point.y, point.z, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, .55f, 1.3f);
    }
}
