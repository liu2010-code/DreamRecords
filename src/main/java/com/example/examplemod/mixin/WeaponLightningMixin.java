package com.example.examplemod.mixin;

import com.example.examplemod.WeaponLightning;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
abstract class WeaponLightningMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private BakedModel heldWeaponModel(BakedModel original, ItemStack item, ItemDisplayContext context) {
        return WeaponLightning.heldModel(original, item, context);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void renderLightning(ItemStack item, ItemDisplayContext context, boolean left, PoseStack pose, MultiBufferSource buffers,
                                int light, int overlay, BakedModel model, CallbackInfo ci) {
        WeaponLightning.render(item, context, pose, buffers);
    }
}
