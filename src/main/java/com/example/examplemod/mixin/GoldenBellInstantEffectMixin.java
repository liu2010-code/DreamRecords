package com.example.examplemod.mixin;

import com.example.examplemod.GoldenBell;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({PotionItem.class, ThrownPotion.class, AreaEffectCloud.class})
abstract class GoldenBellInstantEffectMixin {
    // Drinking, splashing and lingering clouds invoke instant effects directly, outside MobEffectEvent.Applicable.
    @WrapWithCondition(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/effect/MobEffect;applyInstantenousEffect(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private static boolean goldenBell$allowInstantEffect(MobEffect effect, Entity source, Entity owner, LivingEntity target, int amplifier, double strength) {
        return !GoldenBell.blocksEffect(target, effect);
    }
}
