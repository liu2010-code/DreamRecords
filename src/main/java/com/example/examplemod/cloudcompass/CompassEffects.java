package com.example.examplemod.cloudcompass;

import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3f;

final class CompassEffects {
    private static final DustParticleOptions JADE =
            new DustParticleOptions(new Vector3f(.08f, .93f, .81f), .9f);
    private static final DustParticleOptions GOLD =
            new DustParticleOptions(new Vector3f(1f, .73f, .27f), .8f);

    static void rings(ServerLevel level, Vec3 feet, int layers) {
        for (int ring = 0; ring < layers; ring++)
            for (int i = 0; i < 20; i++) {
                double a = i * Math.PI / 10 + ring * .45, r = .64 + ring * .14;
                double y = feet.y + .12 + ring * .34 + (layers > 2 ? .22 * i / 20 : 0);
                level.sendParticles(
                        (i + ring) % 4 == 0 ? GOLD : JADE,
                        feet.x + r * Math.cos(a),
                        y,
                        feet.z + r * Math.sin(a),
                        1,
                        0,
                        0,
                        0,
                        0);
            }
        if (layers > 1)
            level.sendParticles(
                    ParticleTypes.REVERSE_PORTAL,
                    feet.x,
                    feet.y + 1,
                    feet.z,
                    12 * layers,
                    .45,
                    .7,
                    .45,
                    .08);
        level.playSound(
                null,
                feet.x,
                feet.y,
                feet.z,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS,
                .8f,
                layers > 2 ? .75f : 1.2f);
    }
}
