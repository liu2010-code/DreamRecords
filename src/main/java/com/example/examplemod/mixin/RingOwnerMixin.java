package com.example.examplemod.mixin;

import com.example.examplemod.storage.RingTransactions;
import net.minecraft.client.server.IntegratedPlayerList;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedPlayerList.class)
abstract class RingOwnerMixin {
    // A failed owner transaction must not leak through the separate level.dat save.
    // Returning null makes PrimaryLevelData retain the previously loaded owner image.
    @Inject(method = "getSingleplayerData", at = @At("HEAD"), cancellable = true)
    private void keepPreviousOwner(CallbackInfoReturnable<CompoundTag> ci) {
        var server = ((IntegratedPlayerList)(Object)this).getServer();
        var owner = server.getSingleplayerProfile();
        if (owner != null && RingTransactions.frozen(server, owner.getId())) ci.setReturnValue(null);
    }
}
