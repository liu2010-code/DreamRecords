package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.DreamRecords.LOGGER;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** Canonical, write-through storage shared across all dimensions of one save. */
public final class RingVaults extends SavedData {
    private static final Factory<RingVaults> FACTORY = new Factory<>(RingVaults::new,RingVaults::load);
    static final String NAME = MODID + "_storage_rings";
    final RingTransactions transactions = new RingTransactions(this);
    UUID epoch = RingKey.LEGACY;
    UUID hostEpoch;
    final Map<UUID,Vault> vaults = new HashMap<>();
    // Keep unreadable records verbatim so saving healthy rings cannot erase recoverable cargo.
    private final ListTag unreadable = new ListTag();

    static RingVaults get(MinecraftServer server) {
        var storage = server.overworld().getDataStorage();
        var store = storage.get(FACTORY, NAME);
        if (store == null) {
            store = new RingVaults();
            storage.set(NAME, store);
            store.setDirty(false);
            store.transactions.checkMissing(server);
        }
        return store;
    }

    final class Vault extends SimpleContainer {
        RingMenu viewer;
        UUID checkpoint = RingKey.LEGACY;
        UUID holder;
        final Set<UUID> participants = new HashSet<>();
        boolean available() { return !transactions.blocked && !transactions.saving; }

        void claim(ServerPlayer p, ItemStack ring) {
            if (!p.getUUID().equals(holder) || checkpoint.equals(RingKey.LEGACY)) touch(p, ring);
        }

        // One new token per dirty interval. Keep the stable address private and unchanged.
        void touch(ServerPlayer p, ItemStack ring) {
            if (participants.isEmpty()) {
                checkpoint = UUID.randomUUID();
                var key = ring.get(StorageRings.KEY.get());
                ring.set(StorageRings.KEY.get(), new RingKey(key.id(), true, checkpoint));
            }
            if (holder != null) participants.add(holder);
            holder = p.getUUID();
            participants.add(holder);
            RingVaults.this.setDirty();
        }
        final Map<Integer, RingPocket> pockets = new HashMap<>();
        Vault() { super(54); }
        @Override public void setChanged() {
            super.setChanged();
            if (viewer != null) viewer.changed();
            RingVaults.this.setDirty();
        }
        int visible(int capacity) {
            for (int i=53;i>=capacity;i--) if (!getItem(i).isEmpty() || pockets.containsKey(i) && pockets.get(i).types()>0) return i+1;
            return capacity;
        }
    }

    Vault resolve(ItemStack ring) {
        if (transactions.blocked) return null;
        RingKey key = ring.get(StorageRings.KEY.get());
        if (key != null && key.authoritative()) {
            // A missing existing vault signals inconsistent save data. Never overwrite the key.
            var vault = vaults.get(key.id());
            if (vault == null || !vault.checkpoint.equals(key.checkpoint())) {
                LOGGER.error("Storage ring checkpoint mismatch or missing vault {}. Restore matching player and world data.", key.id());
                return null;
            }
            return vault;
        }
        UUID id = UUID.randomUUID();
        var vault = new Vault();
        vaults.put(id,vault);
        ring.set(StorageRings.KEY.get(),new RingKey(id,true));
        setDirty();
        return vault;
    }

    // PlayerDataStorage owns the commit. A standalone world save must never publish
    // an edited vault before the corresponding inventory has reached disk.
    @Override public void save(File file, HolderLookup.Provider registries) {
        if (isDirty() && !transactions.blocked && !transactions.saving &&
                vaults.values().stream().noneMatch(v -> !v.participants.isEmpty())) {
            transactions.writeStore(file.toPath(), registries);
        }
    }

    @Override public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        root.putUUID("Epoch", epoch);
        if (hostEpoch != null) root.putUUID("HostEpoch", hostEpoch);
        var entries = unreadable.copy();
        vaults.forEach((id,vault) -> {
            var entry = new CompoundTag();
            entry.putUUID("Id",id);
            entry.putUUID("Checkpoint", vault.checkpoint);
            if (vault.holder != null) entry.putUUID("Holder", vault.holder);
            ContainerHelper.saveAllItems(entry,vault.getItems(),registries);
            var pockets = new ListTag();
            vault.pockets.forEach((slot, pocket) -> {
                var saved = pocket.save(registries);
                saved.putInt("Slot", slot);
                pockets.add(saved);
            });
            entry.put("Pockets", pockets);
            entries.add(entry);
        });
        root.put("Rings",entries);
        return root;
    }

    static RingVaults load(CompoundTag root, HolderLookup.Provider registries) {
        var store = new RingVaults();
        if (!root.contains("Rings", Tag.TAG_LIST)) throw new IllegalArgumentException("Missing Rings list");
        if (root.contains("HostEpoch")) store.hostEpoch = root.getUUID("HostEpoch");
        if (root.contains("Epoch")) store.epoch = root.getUUID("Epoch");
        for (Tag value : root.getList("Rings",Tag.TAG_COMPOUND)) {
            var entry=(CompoundTag)value;
            try {
                var id = entry.getUUID("Id");
                var vault = store.new Vault();
                if (entry.contains("Checkpoint")) vault.checkpoint = entry.getUUID("Checkpoint");
                if (entry.contains("Holder")) vault.holder = entry.getUUID("Holder");
                ContainerHelper.loadAllItems(entry, vault.getItems(), registries);
                if (entry.contains("Pockets") && !entry.contains("Pockets", Tag.TAG_LIST))
                    throw new IllegalArgumentException("Invalid Pockets list");
                for (var pocketTag : entry.getList("Pockets", Tag.TAG_COMPOUND)) {
                    var saved = (CompoundTag) pocketTag;
                    int slot = saved.getInt("Slot");
                    if (!saved.contains("Slot", Tag.TAG_ANY_NUMERIC) || slot < 0
                            || slot >= vault.getContainerSize() || vault.pockets.containsKey(slot))
                        throw new IllegalArgumentException("Invalid pocket slot " + slot);
                    vault.pockets.put(slot, RingPocket.load(saved, registries));
                }
                store.vaults.put(id, vault);
            } catch (RuntimeException ex) {
                store.unreadable.add(entry.copy());
                com.example.examplemod.DreamRecords.LOGGER.warn(
                        "Preserving unreadable storage ring {}. Restore from a consistent world backup if needed.",
                        entry.hasUUID("Id") ? entry.getUUID("Id") : "(missing ID)", ex);
            }
        }
        return store;
    }
}
