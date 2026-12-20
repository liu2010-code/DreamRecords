package com.example.examplemod.mixin;

import com.example.examplemod.worldgen.LingTreeFeature;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TreeGrower.class, remap = false)
public abstract class TreeGrowerMixin {
    // Select the single-sapling path even for dark oak. TreeGrower still fires the
    // NeoForge growth event and restores the original sapling when placement fails.
    @ModifyExpressionValue(method = "growTree", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/grower/TreeGrower;getConfiguredMegaFeature(Lnet/minecraft/util/RandomSource;)Lnet/minecraft/resources/ResourceKey;"))
    private ResourceKey<ConfiguredFeature<?, ?>> dreamrecords$selectMegaTree(
            ResourceKey<ConfiguredFeature<?, ?>> original, @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) BlockPos pos) {
        return level.getBlockState(pos.below()).is(LingTreeFeature.SOILS) ? null : original;
    }

    @ModifyExpressionValue(method = "growTree", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/grower/TreeGrower;getConfiguredFeature(Lnet/minecraft/util/RandomSource;Z)Lnet/minecraft/resources/ResourceKey;"))
    private ResourceKey<ConfiguredFeature<?, ?>> dreamrecords$selectTree(
            ResourceKey<ConfiguredFeature<?, ?>> original, @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) BlockPos pos) {
        return level.getBlockState(pos.below()).is(LingTreeFeature.SOILS) ? LingTreeFeature.KEY : original;
    }
}
