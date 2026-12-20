package com.example.examplemod.gametest;

import com.example.examplemod.worldgen.QingyuanWorldgen;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Registry smoke tests for Qingyuan Ridge worldgen data. */
@GameTestHolder("dreamrecords")
@PrefixGameTestTemplate(false)
public final class QingyuanWorldgenGameTests {
    private static final ResourceKey<PlacedFeature> LAOJUNYAN = placedFeature("qingyuan_laojunyan");
    private static final ResourceKey<PlacedFeature> LING_TREE = placedFeature("qingyuan_ling_tree");
    private static final ResourceKey<PlacedFeature> TERRAIN_REPLACE = placedFeature("qingyuan_terrain_replace");

    private QingyuanWorldgenGameTests() {}

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void qingyuanWorldgenRegistriesLoad(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var biome = registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(QingyuanWorldgen.BIOME_KEY);
        var statue = registries.registryOrThrow(Registries.PLACED_FEATURE).getHolderOrThrow(LAOJUNYAN);
        var surfaceStructures = biome.value().getGenerationSettings().features().get(GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal());
        helper.assertTrue(surfaceStructures.contains(statue), "Qingyuan summits must generate Laojunyan during surface decoration");
        helper.assertTrue(
                registries.registryOrThrow(Registries.PLACED_FEATURE).getHolder(LING_TREE).isPresent(),
                "Qingyuan Ling Tree placed feature must load");
        helper.assertTrue(
                registries.registryOrThrow(Registries.PLACED_FEATURE).getHolder(TERRAIN_REPLACE).isPresent(),
                "Qingyuan terrain replacement placed feature must load");
        helper.succeed();
    }

    private static ResourceKey<PlacedFeature> placedFeature(String path) {
        return ResourceKey.create(
                Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath("dreamrecords", path));
    }
}
