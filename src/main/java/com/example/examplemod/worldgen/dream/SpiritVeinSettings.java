package com.example.examplemod.worldgen.dream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import static com.example.examplemod.DreamRecords.MODID;

/** Server data pack settings. Arm length bounds the path prefix read from neighboring chunks. */
public record SpiritVeinSettings(boolean enabled, int spacing, int attempts, int cover, int lightningChance,
                                 int fireChance, List<Tier> tiers) {
    private static final ResourceKey<Registry<SpiritVeinSettings>> REGISTRY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(MODID, "spirit_vein"));
    private static final ResourceKey<SpiritVeinSettings> DEFAULT = ResourceKey.create(REGISTRY,
            ResourceLocation.fromNamespaceAndPath(MODID, "natural"));

    public record Tier(int weight, int radius, int length, int arms) {
        private static final Codec<Tier> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, 10000).fieldOf("weight").forGetter(Tier::weight),
                Codec.intRange(1, 256).fieldOf("radius").forGetter(Tier::radius),
                Codec.intRange(2, 15).fieldOf("length").forGetter(Tier::length),
                Codec.intRange(2, 4).fieldOf("arms").forGetter(Tier::arms)
        ).apply(i, Tier::new));
    }

    private static final Codec<SpiritVeinSettings> CODEC = RecordCodecBuilder.<SpiritVeinSettings>create(i -> i.group(
            Codec.BOOL.fieldOf("enabled").forGetter(SpiritVeinSettings::enabled),
            Codec.intRange(4, 64).fieldOf("spacing_chunks").forGetter(SpiritVeinSettings::spacing),
            Codec.intRange(1, 16).fieldOf("attempts").forGetter(SpiritVeinSettings::attempts),
            Codec.intRange(5, 48).fieldOf("min_cover").forGetter(SpiritVeinSettings::cover),
            Codec.intRange(0, 100).fieldOf("lightning_percent").forGetter(SpiritVeinSettings::lightningChance),
            Codec.intRange(0, 100).fieldOf("fire_percent").forGetter(SpiritVeinSettings::fireChance),
            Tier.CODEC.listOf().fieldOf("tiers").forGetter(SpiritVeinSettings::tiers)
    ).apply(i, SpiritVeinSettings::new)).validate(s -> {
        if (s.tiers.size() != 4 || s.totalWeight() == 0)
            return DataResult.error(() -> "Expected four spirit vein tiers with positive total weight");
        int radius = 0, size = 0;
        for (Tier tier : s.tiers) {
            if (tier.radius <= radius || tier.radius < tier.length || tier.length * tier.arms <= size)
                return DataResult.error(() -> "Spirit vein radii and sizes must increase and contain the arms");
            radius = tier.radius;
            size = tier.length * tier.arms;
        }
        return DataResult.success(s);
    });

    static void register(IEventBus bus) {
        bus.addListener((DataPackRegistryEvent.NewRegistry event) -> event.dataPackRegistry(REGISTRY, CODEC));
    }

    public static SpiritVeinSettings get(RegistryAccess access) {
        return access.registryOrThrow(REGISTRY).getOrThrow(DEFAULT);
    }

    int totalWeight() { return tiers.stream().mapToInt(Tier::weight).sum(); }

    int grade(int roll) {
        for (int i = 0; i < tiers.size(); i++) if ((roll -= tiers.get(i).weight) < 0) return i;
        throw new IllegalArgumentException("Invalid spirit vein roll");
    }
}
