package com.example.examplemod.mixin;

import com.example.examplemod.storage.RingTransactions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class RingCursorMixin {
    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void saveRingCursor(CompoundTag tag, CallbackInfo ci) {
        RingTransactions.saveCursor((ServerPlayer)(Object)this, tag);
    }
}
