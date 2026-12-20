package com.example.examplemod.mixin;

import com.example.examplemod.storage.RingTransactions;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerList.class)
abstract class RingBatchMixin {
    @WrapMethod(method = "saveAll")
    private void saveRingBatch(Operation<Void> original) {
        RingTransactions.saveAll(((PlayerList)(Object)this).getServer(), () -> original.call());
    }
}
