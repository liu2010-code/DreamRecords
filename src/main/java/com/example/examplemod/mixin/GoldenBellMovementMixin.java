package com.example.examplemod.mixin;

import com.example.examplemod.GoldenBell;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
abstract class GoldenBellMovementMixin {
    @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
    private Vec3 goldenBell$clipMovement(Vec3 movement) {
        return (Object) this instanceof Mob mob ? GoldenBell.clipMobMovement(mob, movement) : movement;
    }
}
