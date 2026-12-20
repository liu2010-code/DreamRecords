package com.example.examplemod.storage;

import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class RingMenu extends AbstractContainerMenu {
    final int capacity,visible,rows;
    final int pocketLimit;
    private final int anchor;
    private final boolean openedInMainHand;
    private final Inventory inventory;
    private final RingVaults.Vault vault;
    private final ItemStack held;
    private RingKey key;
    final UUID session;
    private long nextSequence;
    private final Map<Integer, PocketView> pocketViews = new HashMap<>();

    static RingMenu client(int id,Inventory inv,RegistryFriendlyByteBuf buf) {
        return new RingMenu(id,inv,buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readUUID(),null,ItemStack.EMPTY);
    }

    RingMenu(int id,Inventory inv,int anchor,int capacity,int visible,int pocketLimit,UUID session,RingVaults.Vault vault,ItemStack held) {
        super(StorageRings.MENU.get(),id);
        if (capacity<1 || visible<capacity || visible>54 || (anchor!=40 && (anchor<0 || anchor>35)))
            throw new IllegalArgumentException("Invalid storage ring layout");
        this.capacity=capacity;
        this.pocketLimit=pocketLimit;
        this.visible=visible;
        this.rows=(visible+8)/9;
        this.anchor=anchor;
        this.openedInMainHand = anchor == inv.selected;
        this.inventory=inv;
        this.vault=vault;
        this.held=held;
        this.session=session;
        this.key=held.get(StorageRings.KEY.get());
        // Only the client uses a menu mirror. Every server slot points into world SavedData.
        Container storage=vault==null ? new SimpleContainer(visible) : vault;
        for (int i=0;i<visible;i++) addSlot(new Slot(storage,i,8+i%9*18,20+i/9*18) {
            @Override public boolean mayPlace(ItemStack stack) {
                return getContainerSlot()<capacity && !hasCountedStorage(getContainerSlot()) && !(stack.getItem() instanceof RingItem);
            }
        });
        for (int i=0;i<27;i++) playerSlot(inv,i+9,8+i%9*18,34+rows*18+i/9*18);
        for (int i=0;i<9;i++) playerSlot(inv,i,8+i*18,92+rows*18);
        if (vault!=null) vault.viewer=this;
    }

    private void playerSlot(Inventory inv,int index,int x,int y) {
        addSlot(new Slot(inv,index,x,y) {
            @Override public boolean mayPickup(Player player) { return index!=anchor; }
            @Override public boolean mayPlace(ItemStack stack) { return index!=anchor; }
        });
    }

    void changed() {
        if (inventory.player instanceof ServerPlayer p && key.equals(held.get(StorageRings.KEY.get()))) {
            vault.touch(p, held);
            key = held.get(StorageRings.KEY.get());
        }
    }

    boolean live() { return inventory.player.containerMenu==this && stillValid(inventory.player); }
    @Override public boolean stillValid(Player p) {
        if (p!=inventory.player || !p.isAlive() || p.isSpectator()) return false;
        if (vault==null) return p.level().isClientSide();
        return vault.available() && vault.viewer==this && inventory.getItem(anchor)==held && held.getCount()==1
                && (!openedInMainHand || inventory.selected==anchor) && key!=null && key.equals(held.get(StorageRings.KEY.get()))
                && capacity==StorageRings.capacity(((RingItem)held.getItem()).tier)
                && pocketLimit==StorageRings.pocketLimit(((RingItem)held.getItem()).tier);
    }

    RingClick nextClick(int index, int button, ClickType action) {
        return new RingClick(session, nextSequence++, index, button, action);
    }

    RingClick pocketCommand(int slot, RingClick.Mode mode) {
        return new RingClick(session, nextSequence++, slot, 0, ClickType.PICKUP, mode);
    }

    PocketView view(int slot) { return pocketViews.get(slot); }
    boolean hasCountedStorage(int slot) {
        return vault == null ? pocketViews.containsKey(slot) : vault.pockets.containsKey(slot);
    }

    // For an older ring with excess pockets, keep the lowest numbered pockets writable.
    int designatedBefore(int end) {
        int count = 0;
        for (int i = 0; i < Math.min(capacity, end); i++) {
            if (vault == null ? pocketViews.containsKey(i) && pocketViews.get(i).mixed()
                    : vault.pockets.containsKey(i) && vault.pockets.get(i).mixed) count++;
        }
        return count;
    }

    boolean excessPocket(int slot) {
        return slot >= capacity || designatedBefore(slot) >= pocketLimit;
    }

    void updateView(PocketView view) {
        if (!session.equals(view.session()) || view.slot() < 0 || view.slot() >= visible) return;
        if (view.enabled()) pocketViews.put(view.slot(), view);
        else pocketViews.remove(view.slot());
    }

    void syncPockets() {
        vault.pockets.keySet().stream().filter(slot -> slot < visible).forEach(this::syncPocket);
    }

    private void syncPocket(int slot) {
        PacketDistributor.sendToPlayer((ServerPlayer) inventory.player, PocketView.of(session, slot, vault.pockets.get(slot)));
    }

    private void changePocket(int slot, RingClick.Mode mode) {
        if (slot < 0 || slot >= visible) return;
        var pocket = vault.pockets.get(slot);
        if (mode == RingClick.Mode.TOGGLE) {
            if (!getCarried().isEmpty() || slot >= capacity) return;
            if ((pocket == null || !pocket.mixed) && designatedBefore(capacity) >= pocketLimit) {
                inventory.player.displayClientMessage(Component.translatable("ring.pocket.quota_full", pocketLimit), true);
                return;
            }
            if (pocket == null) pocket = promote(slot);
            if (pocket.mixed && pocket.types() > 1) {
                inventory.player.displayClientMessage(Component.translatable("ring.pocket.empty_first"), true);
                return;
            }
            pocket.mixed = !pocket.mixed;
        } else if (pocket != null && pocket.mixed) {
            pocket.cycle(mode == RingClick.Mode.NEXT ? 1 : -1);
        } else return;
        pocketChanged(slot);
    }

    private RingPocket promote(int slot) {
        var pocket = new RingPocket();
        var existing = vault.removeItemNoUpdate(slot);
        if (!existing.isEmpty()) pocket.add(existing, existing.getCount());
        vault.pockets.put(slot, pocket);
        return pocket;
    }

    private void pocketChanged(int slot) {
        var pocket = vault.pockets.get(slot);
        if (!pocket.mixed && (pocket.types() == 0 ||
                pocket.count().compareTo(java.math.BigInteger.valueOf(pocket.item().getMaxStackSize())) <= 0)) {
            vault.setItem(slot, pocket.batch());
            vault.pockets.remove(slot);
        }
        vault.setChanged();
        syncPocket(slot);
    }

    void receive(RingClick click, Player player) {
        if (player != inventory.player || !session.equals(click.session()) || !live()) return;
        if (click.sequence() != nextSequence) return;
        nextSequence++;
        if (click.mode() == RingClick.Mode.CLICK) clicked(click.slot(), click.button(), click.action(), player);
        else changePocket(click.slot(), click.mode());
        // Refresh the client's prediction once each click or drag gesture finishes.
        if (click.action() != ClickType.QUICK_CRAFT || getQuickcraftHeader(click.button()) == 2) {
            broadcastFullState();
        }
    }

    @Override public void clicked(int index,int button,ClickType action,Player p) {
        if (p!=inventory.player || !live() || index>=slots.size() || index<0 && index!=SLOT_CLICKED_OUTSIDE) return;
        if (index<0 && action!=ClickType.PICKUP && !(action==ClickType.QUICK_CRAFT && getQuickcraftHeader(button)!=1)) return;
        if (action==ClickType.CLONE || action==ClickType.QUICK_CRAFT && getQuickcraftType(button)==2) return;
        if (action==ClickType.SWAP && (button==anchor || button!=40 && (button<0 || button>8))) return;
        if (index>=0 && slots.get(index).container==inventory && slots.get(index).getContainerSlot()==anchor) return;
        if (vault != null && index >= 0 && index < capacity && action == ClickType.PICKUP && !hasCountedStorage(index)
                && (button == 0 || button == 1) && needsLargerStack(index, getCarried(), button == 1 ? 1 : getCarried().getCount())) {
            promote(index);
        }
        if (index>=0 && index<visible && hasCountedStorage(index)) {
            if (vault != null && action == ClickType.PICKUP && (button == 0 || button == 1)) clickPocket(index, button);
            else if (vault != null && action == ClickType.QUICK_MOVE) quickMoveStack(p,index);
            return;
        }
        super.clicked(index,button,action,p);
    }

    private boolean needsLargerStack(int slot, ItemStack stack, int amount) {
        var current = vault.getItem(slot);
        return !stack.isEmpty() && !(stack.getItem() instanceof RingItem) && !current.isEmpty()
                && ItemStack.isSameItemSameComponents(current, stack)
                && (!current.isStackable() || (long) current.getCount() + amount > current.getMaxStackSize());
    }

    private void clickPocket(int slot, int button) {
        var pocket = vault.pockets.get(slot);
        var carried = getCarried();
        if (!carried.isEmpty()) {
            if (slot >= capacity || carried.getItem() instanceof RingItem) return;
            if (pocket.mixed && excessPocket(slot)) {
                inventory.player.displayClientMessage(Component.translatable("ring.pocket.withdraw_only"), true);
                return;
            }
            int amount = !pocket.mixed && button == 1 ? 1 : carried.getCount();
            if (!pocket.add(carried, amount)) {
                if (pocket.mixed) inventory.player.displayClientMessage(Component.translatable("ring.pocket.types_full", RingPocket.MAX_TYPES), true);
                return;
            }
            carried.shrink(amount);
            if (carried.isEmpty()) setCarried(ItemStack.EMPTY);
        } else {
            var batch = pocket.batch();
            if (batch.isEmpty()) return;
            pocket.remove(batch.getCount());
            setCarried(batch);
        }
        pocketChanged(slot);
    }

    @Override public ItemStack quickMoveStack(Player p,int index) {
        if (p!=inventory.player || !live() || index<0 || index>=slots.size()) return ItemStack.EMPTY;
        if (index < visible && hasCountedStorage(index)) {
            if (vault == null) return ItemStack.EMPTY;
            var pocket = vault.pockets.get(index);
            var batch = pocket.batch();
            if (batch.isEmpty()) return ItemStack.EMPTY;
            int before = batch.getCount();
            if (!moveItemStackTo(batch,visible,slots.size(),true)) return ItemStack.EMPTY;
            var moved = pocket.item().copyWithCount(before - batch.getCount());
            pocket.remove(moved.getCount());
            pocketChanged(index);
            return moved;
        }
        Slot source=slots.get(index);
        if (!source.hasItem() || !source.mayPickup(p)) return ItemStack.EMPTY;
        var stack=source.getItem();
        var before=stack.copy();
        if (index<visible) {
            if (!moveItemStackTo(stack,visible,slots.size(),true)) return ItemStack.EMPTY;
        } else {
            if (stack.getItem() instanceof RingItem) return ItemStack.EMPTY;
            int target = -1;
            if (vault != null) {
                for (int i=0; i<capacity; i++) {
                    var pocket = vault.pockets.get(i);
                    if (pocket != null) {
                        if (pocket.mixed && excessPocket(i)) continue;
                        if (pocket.contains(stack)) { target = i; break; }
                        if (pocket.mixed && pocket.types() < RingPocket.MAX_TYPES && target < 0) target = i;
                    } else if (ItemStack.isSameItemSameComponents(vault.getItem(i), stack)) {
                        target = i;
                        break;
                    }
                }
            }
            if (target >= 0) {
                var pocket = vault.pockets.get(target);
                if (pocket == null) pocket = promote(target);
                if (!pocket.add(stack, stack.getCount())) return ItemStack.EMPTY;
                stack.setCount(0);
                pocketChanged(target);
            } else if (!moveItemStackTo(stack,0,capacity,false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) source.setByPlayer(ItemStack.EMPTY);
        else source.setChanged();
        source.onTake(p,stack);
        return before;
    }

    @Override public void removed(Player player) {
        super.removed(player);
        if (vault!=null && vault.viewer==this) vault.viewer=null;
    }
}
