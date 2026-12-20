package com.example.examplemod.technique;

import static com.example.examplemod.DreamRecords.MODID;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class TechniqueVisuals {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> JADE =
            PARTICLES.register("technique_jade", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> THUNDER =
            PARTICLES.register("technique_thunder", () -> new SimpleParticleType(false));

    private TechniqueVisuals() {}

    static void ring(ServerPlayer player, double radius) {
        for (int i = 0; i < 20; i++) {
            double angle = i * Math.PI / 10;
            player.serverLevel().sendParticles(JADE.get(), player.getX() + Math.cos(angle) * radius,
                    player.getY() + .18, player.getZ() + Math.sin(angle) * radius, 1, 0, 0, 0, 0);
        }
    }

    static void bolt(ServerPlayer player, Vec3 start, Vec3 end) {
        int steps = Math.max(1, (int) (start.distanceTo(end) * 3));
        for (int i = 1; i <= steps; i++) {
            Vec3 point = start.lerp(end, (double) i / steps);
            player.serverLevel().sendParticles(THUNDER.get(), point.x, point.y, point.z, 1, 0, 0, 0, 0);
        }
    }
}
