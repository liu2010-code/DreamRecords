package com.example.examplemod.mixin;

import com.example.examplemod.storage.CreativeRingMoves;
import com.example.examplemod.storage.RingMenu;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class CreativeRingMixin {
    @Shadow public ServerPlayer player;
    @Unique private final CreativeRingMoves storageRingMoves=new CreativeRingMoves();

    @Inject(method="handleContainerClick",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;resetLastActionTime()V"),cancellable=true)
    private void ringRequireSequencedClick(ServerboundContainerClickPacket click, CallbackInfo ci) {
        if (!(player.containerMenu instanceof RingMenu menu) || click.getContainerId()!=menu.containerId) return;
        if (!menu.stillValid(player)) player.closeContainer();
        else menu.sendAllDataToRemote();
        ci.cancel();
    }

    @WrapOperation(method="handleSetCreativeModeSlot",at=@At(value="INVOKE",target="Lnet/minecraft/world/inventory/Slot;setByPlayer(Lnet/minecraft/world/item/ItemStack;)V"))
    private void ringMove(Slot slot,ItemStack stack,Operation<Void> original) {
        if (player.containerMenu instanceof RingMenu) return;
        if (slot.getItem().getItem() instanceof com.example.examplemod.storage.RingItem
                || stack.getItem() instanceof com.example.examplemod.storage.RingItem)
            storageRingMoves.replace(player,slot,stack);
        else original.call(slot,stack);
    }

    @WrapOperation(method="handleSetCreativeModeSlot",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private ItemEntity ringDrop(ServerPlayer p,ItemStack stack,boolean random,Operation<ItemEntity> original) {
        if (p.containerMenu instanceof RingMenu) return null;
        return original.call(p,storageRingMoves.receive(p,stack,null),random);
    }
}
