package com.example.examplemod.relic;

import com.example.examplemod.cultivation.RealmPower;

import com.example.examplemod.cultivation.RealmRules;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

final class RelicSkills {
    private RelicSkills() {}

    static boolean cast(ServerPlayer p, Relic r, int power, int tier) {
        int duration = 60 + 12 * power;
        boolean changed = switch (r.skill()) {
            case NEEDLE -> needle(p, r, power, tier);
            case WARD -> RealmRules.guard(p, duration, tier);
            case BLOOM -> {
                boolean healed = false;
                for (var ally : p.serverLevel().getPlayers(a -> a.isAlive() && !a.isSpectator()
                        && (a == p || p.isAlliedTo(a)) && a.distanceToSqr(p) <= 36 && p.hasLineOfSight(a))) {
                    if (ally.getHealth() < ally.getMaxHealth()) {
                        ally.heal(RealmPower.power(p, power));
                        particles(p, r, ally.position().add(0, 1, 0), 7);
                        healed = true;
                    }
                }
                yield healed;
            }
            case TOLL, STORM -> {
                boolean hit = false;
                for (var target : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(7),
                        e -> hostile(p, e) && RealmRules.tier(e) <= tier && p.distanceToSqr(e) <= 49 && p.hasLineOfSight(e))) {
                    if (r.skill() == Relic.Skill.TOLL) {
                        hit |= target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 2));
                    } else if (p.getLookAngle().dot(target.getEyePosition().subtract(p.getEyePosition()).normalize()) >= .5
                            && target.hurt(p.damageSources().indirectMagic(p, p), RealmPower.power(p, power))) {
                        trail(p, r, target.getEyePosition());
                        hit = true;
                    }
                }
                yield hit;
            }
            case DAWN -> {
                boolean changedAlly = false;
                for (var ally : p.serverLevel().getPlayers(a -> a.isAlive() && !a.isSpectator() && (a == p || p.isAlliedTo(a))
                        && a.distanceToSqr(p) <= 49 && p.hasLineOfSight(a))) {
                    changedAlly |= ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, 0));
                    changedAlly |= ally.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, 0));
                }
                yield changedAlly;
            }
            case SOAR -> {
                boolean lift = p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 25 + power, 1));
                yield p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration + 120, 0)) || lift;
            }
        };
        if (changed) {
            if (r.skill() != Relic.Skill.NEEDLE && r.skill() != Relic.Skill.STORM) {
                double radius = switch (r.skill()) {
                    case TOLL, DAWN -> 4;
                    case BLOOM -> 2;
                    default -> .85;
                };
                for (int i = 0; i < 16; i++) {
                    double a = i * Math.PI / 8;
                    particles(p, r, p.position().add(radius * Math.cos(a), .7, radius * Math.sin(a)), 1);
                }
            }
            BuiltInRegistries.SOUND_EVENT.getOptional(r.sound()).ifPresent(s ->
                    p.serverLevel().playSound(null, p.blockPosition(), s, SoundSource.PLAYERS, .8F, 1F));
        }
        return changed;
    }

    private static boolean hostile(ServerPlayer p, net.minecraft.world.entity.Entity target) {
        return target instanceof Enemy && target.isAlive() && !p.isAlliedTo(target);
    }

    private static boolean needle(ServerPlayer p, Relic r, int power, int tier) {
        var start = p.getEyePosition();
        var end = p.level().clip(new ClipContext(start, start.add(p.getLookAngle().scale(14)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(p, start, end, p.getBoundingBox().expandTowards(end.subtract(start)).inflate(1),
                e -> hostile(p, e), start.distanceToSqr(end));
        if (hit == null || RealmRules.tier(hit.getEntity()) > tier || !hit.getEntity().hurt(p.damageSources().indirectMagic(p, p), RealmPower.power(p, power))) return false;
        trail(p, r, hit.getLocation());
        return true;
    }

    private static void trail(ServerPlayer p, Relic r, Vec3 end) {
        var start = p.getEyePosition();
        int steps = Math.max(1, (int) (start.distanceTo(end) * 2));
        for (int i = 1; i <= steps; i++) particles(p, r, start.lerp(end, (double) i / steps), 1);
    }

    private static void particles(ServerPlayer p, Relic r, Vec3 pos, int count) {
        if (BuiltInRegistries.PARTICLE_TYPE.get(r.particle()) instanceof SimpleParticleType type)
            p.serverLevel().sendParticles(type, pos.x, pos.y, pos.z, count, .06, .06, .06, .01);
    }
}
