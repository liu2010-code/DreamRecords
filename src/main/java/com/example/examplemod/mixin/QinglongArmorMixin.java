package com.example.examplemod.mixin;

import com.example.examplemod.QinglongBladeItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class QinglongArmorMixin {
    // This stage is shared by mobs and players, after shield and invulnerability checks.
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"))
    private void qinglong$rendBeforeArmor(DamageSource source, float amount, CallbackInfoReturnable<Float> callback) {
        QinglongBladeItem.rendBeforeArmor((LivingEntity)(Object)this, source, amount);
    }
}
