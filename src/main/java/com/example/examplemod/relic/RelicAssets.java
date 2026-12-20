package com.example.examplemod.relic;

import static com.example.examplemod.DreamRecords.MODID;

import java.util.List;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RelicAssets {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);

    private RelicAssets() {}
    public static void register(IEventBus bus) {
        for (String path : List.of("tide_needle", "tortoise_mirror", "lotus_lamp", "tide_bell", "storm_fan", "sun_dial", "crane_crown")) {
            String key = "relic_" + path;
            PARTICLES.register(key, () -> new SimpleParticleType(false));
            SOUNDS.register(key, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, key)));
        }
        PARTICLES.register(bus);
        SOUNDS.register(bus);
    }
}
