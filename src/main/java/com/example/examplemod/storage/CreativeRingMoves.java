package com.example.examplemod.storage;

import java.util.LinkedHashMap;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Creative inventory sends separate slot replacements. Preserve server-issued credentials
 * through those moves without accepting a storage address from the network. Per connection. */
public final class CreativeRingMoves {
    private final LinkedHashMap<UUID,ItemStack> displaced=new LinkedHashMap<>();

    public ItemStack receive(ServerPlayer p,ItemStack request,Slot destination) {
        RingKey view=request.get(StorageRings.KEY.get());
        if (!(request.getItem() instanceof RingItem) || view==null) return request;
        UUID label=view.displayId();
        if (destination!=null && matches(destination.getItem(),request,label)) return destination.getItem();
        var pending=displaced.get(label);
        if (pending!=null && matches(pending,request,label)) {
            displaced.remove(label);
            return pending;
        }
        for (var slot:p.inventoryMenu.slots) {
            if (slot.container==p.getInventory() && matches(slot.getItem(),request,label)) {
                var original=slot.getItem();
                slot.setByPlayer(ItemStack.EMPTY);
                return original;
            }
        }
        // Creative creation or a stale client view produces an independent empty ring.
        var fresh=request.copyWithCount(1);
        fresh.remove(StorageRings.KEY.get());
        return fresh;
    }

    private static boolean matches(ItemStack candidate,ItemStack request,UUID label) {
        RingKey key=candidate.get(StorageRings.KEY.get());
        return candidate.is(request.getItem()) && key!=null && key.authoritative() && key.displayId().equals(label);
    }

    public void replace(ServerPlayer p,Slot slot,ItemStack request) {
        var previous=slot.getItem();
        var next=receive(p,request,slot);
        if (previous==next) return;
        RingKey key=previous.get(StorageRings.KEY.get());
        if (previous.getItem() instanceof RingItem && key!=null && key.authoritative()) {
            displaced.put(key.displayId(),previous);
            if (displaced.size()>46) displaced.remove(displaced.keySet().iterator().next());
        }
        slot.setByPlayer(next);
    }
}
