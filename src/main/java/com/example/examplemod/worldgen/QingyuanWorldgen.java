package com.example.examplemod.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import javax.annotation.Nullable;

/** Server registry state used by the biome-source mixin. */
public final class QingyuanWorldgen {
    public static final ResourceKey<Biome> BIOME_KEY = ResourceKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath("dreamrecords", "qingyuan_shan"));

    @Nullable
    private static volatile Holder<Biome> biomeHolder;
    private static volatile long worldSeed;

    private QingyuanWorldgen() {}

    public static void onDatapackReload(AddReloadListenerEvent event) {
        biomeHolder = event.getRegistryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(BIOME_KEY);
    }

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        var biomeRegistry = event.getServer().registryAccess().registryOrThrow(Registries.BIOME);
        biomeHolder = biomeRegistry.getHolderOrThrow(BIOME_KEY);
        worldSeed = event.getServer().getWorldData().worldGenOptions().seed();
    }

    public static void clear() {
        biomeHolder = null;
    }

    @Nullable
    public static Holder<Biome> biomeHolder() {
        return biomeHolder;
    }

    static long seed() { return worldSeed; }

    public static boolean isSelectedRegion(int quartX, int quartZ) {
        return regionWeight(quartX, quartZ) > 0;
    }

    static double regionWeight(int quartX, int quartZ) {
        // Jittered 1,024-block Voronoi regions keep Qingyuan from appearing as noisy 4-block speckles.
        final int cellWidth = 256; // quart coordinates = 1,024 blocks
        int gridX = Math.floorDiv(quartX, cellWidth);
        int gridZ = Math.floorDiv(quartZ, cellWidth);
        double sampleX = quartX + 0.5;
        double sampleZ = quartZ + 0.5;
        double nearestMountain = Double.POSITIVE_INFINITY;
        double nearestOther = Double.POSITIVE_INFINITY;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cellX = gridX + dx;
                int cellZ = gridZ + dz;
                long siteHash = hash(worldSeed ^ 0x6A09E667F3BCC909L, cellX, cellZ);
                double siteX = cellX * (double)cellWidth + 32 + unsignedMod(siteHash, 192);
                double siteZ = cellZ * (double)cellWidth + 32 + unsignedMod(Long.rotateLeft(siteHash, 29), 192);
                double distance = (siteX - sampleX) * (siteX - sampleX) + (siteZ - sampleZ) * (siteZ - sampleZ);
                if (Math.floorMod(hash(worldSeed ^ 0xBB67AE8584CAA73BL, cellX, cellZ), 8) == 0) {
                    nearestMountain = Math.min(nearestMountain, distance);
                } else {
                    nearestOther = Math.min(nearestOther, distance);
                }
            }
        }
        // Distances are in quart units. Fade the foothills inside the selected region.
        return Math.clamp((Math.sqrt(nearestOther) - Math.sqrt(nearestMountain)) / 48.0, 0, 1);
    }

    private static int unsignedMod(long value, int modulus) {
        return (int)Long.remainderUnsigned(value, modulus);
    }

    private static long hash(long seed, int x, int z) {
        long value = seed ^ ((long)x * 0x9E3779B97F4A7C15L) ^ ((long)z * 0xC2B2AE3D27D4EB4FL);
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
