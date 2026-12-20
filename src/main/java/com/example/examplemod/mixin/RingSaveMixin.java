package com.example.examplemod.mixin;

import com.example.examplemod.storage.RingTransactions;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerDataStorage.class)
abstract class RingSaveMixin {
    @WrapMethod(method = "save")
    private void saveWithRingCheckpoint(Player player, Operation<Void> original) {
        if (player instanceof ServerPlayer p && p.server.overworld() != null) {
            RingTransactions.save(p, other -> original.call(other));
        } else original.call(player);
    }
}
