package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 注册模组的世界生成特征
 */
public class ModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
        DeferredRegister.create(Registries.FEATURE, DreamRecords.MODID);

    public static final DeferredHolder<Feature<?>, com.example.examplemod.worldgen.dream.UndergroundFixtures> UNDERGROUND_FIXTURES =
            FEATURES.register("underground_fixtures", com.example.examplemod.worldgen.dream.UndergroundFixtures::new);

    /**
     * 古代圣人石雕像特征
     */
    public static final DeferredHolder<Feature<?>, AncientSageStatueFeature> ANCIENT_SAGE_STATUE =
        FEATURES.register("ancient_sage_statue",
            () -> new AncientSageStatueFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, LingTreeFeature> LING_TREE = FEATURES.register("ling_tree",
        () -> new LingTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, QingyuanLingTreeFeature> QINGYUAN_LING_TREE =
        FEATURES.register("qingyuan_ling_tree", () -> new QingyuanLingTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, QingyuanTerrainReplaceFeature> QINGYUAN_TERRAIN_REPLACE =
        FEATURES.register("qingyuan_terrain_replace", () -> new QingyuanTerrainReplaceFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, QingyuanLaojunyanFeature> QINGYUAN_LAOJUNYAN =
        FEATURES.register("qingyuan_laojunyan", () -> new QingyuanLaojunyanFeature(NoneFeatureConfiguration.CODEC));
}
