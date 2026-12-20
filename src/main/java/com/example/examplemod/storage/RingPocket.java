package com.example.examplemod.storage;

import java.math.BigInteger;
import java.util.ArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

/** Counts stay separate from the one-item prototype so all item components survive a round trip. */
final class RingPocket {
    static final int MAX_TYPES = 64;
    boolean mixed;
    private record Entry(ItemStack item, BigInteger count) {}
    private final ArrayList<Entry> entries = new ArrayList<>();
    private int selected;

    int types() { return entries.size(); }
    int selected() { return selected; }
    BigInteger count() { return entries.isEmpty() ? BigInteger.ZERO : entries.get(selected).count(); }
    ItemStack item() { return entries.isEmpty() ? ItemStack.EMPTY : entries.get(selected).item(); }

    private int find(ItemStack stack) {
        for (int i = 0; i < entries.size(); i++) {
            if (ItemStack.isSameItemSameComponents(entries.get(i).item(), stack)) return i;
        }
        return -1;
    }

    boolean contains(ItemStack stack) { return find(stack) >= 0; }

    boolean add(ItemStack stack, int amount) {
        int index = find(stack);
        if (index < 0 && types() >= (mixed ? MAX_TYPES : 1)) return false;
        BigInteger quantity = BigInteger.valueOf(amount);
        if (index >= 0) {
            entries.set(index, new Entry(entries.get(index).item(), entries.get(index).count().add(quantity)));
            selected = index;
        } else {
            selected = entries.size();
            entries.add(new Entry(stack.copyWithCount(1), quantity));
        }
        return true;
    }

    ItemStack batch() {
        if (entries.isEmpty()) return ItemStack.EMPTY;
        int size = count().min(BigInteger.valueOf(item().getMaxStackSize())).intValueExact();
        return item().copyWithCount(size);
    }

    void remove(int amount) {
        BigInteger remaining = count().subtract(BigInteger.valueOf(amount));
        if (remaining.signum() > 0) {
            entries.set(selected, new Entry(item(), remaining));
        } else {
            entries.remove(selected);
            selected = Math.max(0, Math.min(selected, entries.size() - 1));
        }
    }

    void cycle(int direction) {
        if (!entries.isEmpty()) selected = Math.floorMod((long) selected + direction, entries.size());
    }

    CompoundTag save(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        var items = new ListTag();
        for (var entry : entries) {
            var saved = new CompoundTag();
            saved.put("Item", entry.item().save(registries));
            saved.putByteArray("Quantity", entry.count().toByteArray());
            items.add(saved);
        }
        tag.put("Entries", items);
        tag.putBoolean("Mixed", mixed);
        tag.putInt("Selected", selected);
        return tag;
    }

    static RingPocket load(CompoundTag tag, HolderLookup.Provider registries) {
        var pocket = new RingPocket();
        pocket.mixed = tag.getBoolean("Mixed");
        for (var value : tag.getList("Entries", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) value;
            var item = ItemStack.parse(registries, entry.getCompound("Item")).orElseThrow();
            var count = new BigInteger(entry.getByteArray("Quantity"));
            if (count.signum() <= 0) throw new IllegalArgumentException("Invalid ring pocket count");
            pocket.entries.add(new Entry(item.copyWithCount(1), count));
        }
        pocket.selected = Math.clamp(tag.getInt("Selected"), 0, Math.max(0, pocket.types() - 1));
        return pocket;
    }
}
