package com.example.examplemod.mixin;

import com.example.examplemod.QinglongBladePose;
import com.example.examplemod.GateAxePose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class QinglongBladePoseMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void qinglong$pose(LivingEntity entity, float limbSwing, float stride, float age, float yaw, float pitch, CallbackInfo ci) {
        if (entity instanceof Player player) {
            var model = (HumanoidModel<?>)(Object)this;
            if (!GateAxePose.posePlayer(model, player, age - player.tickCount)) {
                QinglongBladePose.posePlayer(model, player, limbSwing, stride, age);
            }
        }
    }
}
