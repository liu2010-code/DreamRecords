package com.example.examplemod.mixin;

import com.example.examplemod.WispLightField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightEngine.class)
public abstract class WispLightEngineMixin implements WispLightField.Access {
    @Unique private final WispLightField wispTorch$field = new WispLightField();

    @Override
    public WispLightField wispTorch$field() {
        return wispTorch$field;
    }

    @Inject(method = "getDataLayerData", at = @At("RETURN"), cancellable = true)
    private void wispTorch$addSectionLight(SectionPos pos, CallbackInfoReturnable<DataLayer> result) {
        DataLayer vanilla = result.getReturnValue();
        DataLayer merged = wispTorch$field.renderSection(pos, vanilla);
        if (merged != vanilla) result.setReturnValue(merged);
    }

    @Inject(method = "getLightValue", at = @At("RETURN"), cancellable = true)
    private void wispTorch$addHeldLight(BlockPos pos, CallbackInfoReturnable<Integer> result) {
        int light = wispTorch$field.brightness(pos);
        if (light > result.getReturnValueI()) result.setReturnValue(light);
    }
}
