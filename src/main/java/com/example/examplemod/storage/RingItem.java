package com.example.examplemod.storage;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class RingItem extends Item {
    final int tier;
    RingItem(int tier) { super(new Properties().stacksTo(1)); this.tier=tier; }
    @Override public boolean canFitInsideContainerItems() { return false; }
    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack,ctx,lines,flag);
        if (StorageRings.SPEC.isLoaded()) lines.add(Component.translatable("ring.capacity",StorageRings.capacity(tier)));
    }
    @Override public void onCraftedBy(ItemStack stack,Level world,Player player) {
        super.onCraftedBy(stack,world,player);
        if (tier>0 && world instanceof ServerLevel server)
            server.sendParticles(StorageRings.SPARK.get(),player.getX(),player.getY()+1,player.getZ(),20,.35,.28,.35,.02);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack=player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.fail(stack);
        int anchor = hand == InteractionHand.MAIN_HAND ? p.getInventory().selected : 40;
        return open(p, anchor) ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
    }

    public static boolean open(ServerPlayer p, int anchor) {
        if (!p.isAlive() || p.isSpectator() || anchor < 0 || anchor > 35 && anchor != 40) return false;
        var stack = p.getInventory().getItem(anchor);
        if (!(stack.getItem() instanceof RingItem ring) || stack.getCount() != 1) return false;
        if (p.containerMenu != p.inventoryMenu) p.closeContainer();
        if (!RingTransactions.returnCursor(p)) {
            p.displayClientMessage(Component.translatable("ring.cursor_waiting"), true);
            return false;
        }
        var store = RingVaults.get(p.server);
        var vault = store.resolve(stack);
        if (vault == null) {
            p.displayClientMessage(Component.translatable("ring.inconsistent"), true);
            return false;
        }
        if (vault.viewer!=null && vault.viewer.live()) {
            p.displayClientMessage(Component.translatable("ring.unavailable"),true);
            return false;
        }
        vault.claim(p, stack);
        int capacity=StorageRings.capacity(ring.tier);
        int visible=vault.visible(capacity);
        int pocketLimit = StorageRings.pocketLimit(ring.tier);
        var session = java.util.UUID.randomUUID();
        p.openMenu(new SimpleMenuProvider((id,inv,user) -> new RingMenu(id,inv,anchor,capacity,visible,pocketLimit,session,vault,stack),
                stack.getHoverName()), buf -> {
                    buf.writeVarInt(anchor);
                    buf.writeVarInt(capacity);
                    buf.writeVarInt(visible);
                    buf.writeVarInt(pocketLimit);
                    buf.writeUUID(session);
                });
        if (!(p.containerMenu instanceof RingMenu menu)) return false;
        menu.syncPockets();
        return true;
    }
}
