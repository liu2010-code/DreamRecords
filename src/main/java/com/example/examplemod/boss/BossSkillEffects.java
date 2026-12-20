package com.example.examplemod.boss;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Shared telegraphs for boss skills. The effects are server-authored so every client sees the same cue. */
final class BossSkillEffects {
    private static final DustParticleOptions AZURE = dust(.25f, .85f, .95f, 1.1f);
    private static final DustParticleOptions LOTUS = dust(1f, .35f, .55f, 1.0f);
    private static final DustParticleOptions MIRROR = dust(.55f, .9f, 1f, .9f);
    private static final DustParticleOptions EMBER = dust(1f, .25f, .05f, 1.15f);

    private BossSkillEffects() {}

    static void azureCrescent(ServerLevel level, Vec3 center) {
        ring(level, AZURE, center, 4.2, 24, .75);
    }

    static void lotusBloom(ServerLevel level, Vec3 center, double radius) {
        ring(level, LOTUS, center, radius, 28, .25);
        ring(level, dust(1f, .8f, .25f, .8f), center.add(0, .4, 0), radius * .55, 16, .15);
    }

    static void mirrorWind(ServerLevel level, Vec3 center) {
        ring(level, MIRROR, center.add(0, 1, 0), 3.2, 20, .55);
    }

    static void silentFlame(ServerLevel level, Vec3 center) {
        ring(level, EMBER, center.add(0, .2, 0), 3.6, 22, .85);
    }

    static void sound(ServerLevel level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    private static void ring(ServerLevel level, DustParticleOptions particle, Vec3 center, double radius, int count, double y) {
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            level.sendParticles(particle, center.x + Math.cos(angle) * radius, center.y + y,
                    center.z + Math.sin(angle) * radius, 1, 0, .08, 0, 0);
        }
    }

    private static DustParticleOptions dust(float r, float g, float b, float scale) {
        return new DustParticleOptions(new Vector3f(r, g, b), scale);
    }
}
