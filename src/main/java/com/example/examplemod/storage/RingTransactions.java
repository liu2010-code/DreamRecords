package com.example.examplemod.storage;

import static com.example.examplemod.DreamRecords.LOGGER;
import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.storage.RingVaults.NAME;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

/** One short-lived redo record per world. Only the server thread publishes checkpoints. */
@EventBusSubscriber(modid = MODID)
public final class RingTransactions {
    private static final String STAMP = MODID + ":ring_save";
    private static final String CURSOR = MODID + ":ring_cursor";
    private final RingVaults store;
    boolean saving, blocked;
    private Set<ServerPlayer> batch;
    private final Set<ServerPlayer> written = new HashSet<>();
    private final Set<UUID> frozen = new HashSet<>();

    RingTransactions(RingVaults store) { this.store = store; }

    // The carried stack is not in Inventory. Include it in both the player's file and
    // the integrated owner's level.dat snapshot, without changing the live cursor.
    public static void saveCursor(ServerPlayer player, CompoundTag tag) {
        if (player.hasDisconnected() || !(player.containerMenu instanceof RingMenu menu)
                || menu.getCarried().isEmpty()) return;
        var data = tag.getCompound("NeoForgeData");
        data.put(CURSOR, menu.getCarried().save(player.registryAccess()));
        tag.put("NeoForgeData", data);
    }

    public static boolean frozen(MinecraftServer server, UUID id) {
        return server.overworld() != null && RingVaults.get(server).transactions.frozen.contains(id);
    }

    // Disconnect outside the save loop. Removing a player inside PlayerList.saveAll
    // would advance the list index past the next player's save.
    @SubscribeEvent public static void checkFailedSave(PlayerTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer p && !p.hasDisconnected() && frozen(p.server, p.getUUID()))
            p.connection.disconnect(Component.translatable("ring.save_failed"));
    }

    // Logout fires before PlayerList saves the player and before vanilla drops a disconnected
    // menu's carried stack. Move custody once, into the same player record used by crash recovery.
    @SubscribeEvent public static void keepCursor(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || !(player.containerMenu instanceof RingMenu menu) || menu.getCarried().isEmpty()
                || frozen(player.server, player.getUUID())) return;
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        // RingItem.open blocks another session until an older recovery has been delivered.
        if (data.contains(CURSOR) || persisted.contains(CURSOR)) {
            LOGGER.error("Pending cursor already exists for {} on ring logout",player.getUUID());
            return;
        }
        persisted.put(CURSOR, menu.getCarried().save(player.registryAccess()));
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        menu.setCarried(ItemStack.EMPTY);
    }

    @SubscribeEvent public static void restoreCursor(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (frozen(player.server, player.getUUID())) {
            player.connection.disconnect(Component.translatable("ring.save_failed"));
            return;
        }
        var data = player.getPersistentData();
        if (data.contains(CURSOR)) {
            // Move the saved cursor into death-persistent player data until there is room.
            var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
            persisted.put(CURSOR, data.get(CURSOR));
            data.put(Player.PERSISTED_NBT_TAG, persisted);
            data.remove(CURSOR);
        }
        if (!returnCursor(player)) player.displayClientMessage(Component.translatable("ring.cursor_waiting"), false);
    }

    @SubscribeEvent public static void retryCursor(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0
                && player.isAlive() && !player.hasDisconnected()) returnCursor(player);
    }

    static boolean returnCursor(ServerPlayer player) {
        var data = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!data.contains(CURSOR)) return true;
        if (RingVaults.get(player.server).transactions.blocked) return false;
        var inventory = player.getInventory();
        var saved = ItemStack.parse(player.registryAccess(), data.get(CURSOR));
        if (saved.isEmpty()) return false;
        var stack = saved.get();
        int startingCount = stack.getCount();
        // Never drop recovered items into a separately saved chunk, including in creative mode.
        while (!stack.isEmpty()) {
            int slot = inventory.getSlotWithRemainingSpace(stack);
            if (slot < 0) slot = inventory.getFreeSlot();
            if (slot < 0 || !inventory.add(slot, stack)) break;
        }
        if (stack.isEmpty()) data.remove(CURSOR);
        else if (stack.getCount() != startingCount) data.put(CURSOR, stack.save(player.registryAccess()));
        if (stack.getCount() != startingCount) {
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
        }
        return stack.isEmpty();
    }

    private static Path data(MinecraftServer server, String suffix) {
        return server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(NAME + suffix);
    }

    private static Path playerFile(MinecraftServer server, UUID id) {
        return server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(id + ".dat");
    }

    private static CompoundTag read(Path path) throws IOException {
        return NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());
    }

    private static byte[] digest(Path file) throws IOException {
        if (Files.notExists(file)) return new byte[0];
        try {
            return MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file));
        } catch (NoSuchAlgorithmException e) { throw new AssertionError(e); }
    }

    private static void publish(Path file, CompoundTag tag) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), NAME, ".tmp");
        try {
            NbtIo.writeCompressed(tag, temp);
            try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            syncDirectory(file.getParent());
        } finally { Files.deleteIfExists(temp); }
    }

    // Java cannot open directory handles on Windows. NbtIo writes files with SYNC there too.
    private static void syncDirectory(Path dir) throws IOException {
        if (java.io.File.separatorChar == '/') {
            try (var channel = FileChannel.open(dir, StandardOpenOption.READ)) { channel.force(true); }
        }
    }

    private CompoundTag snapshot(HolderLookup.Provider registries, UUID epoch) {
        var root = new CompoundTag();
        var payload = store.save(new CompoundTag(), registries);
        payload.putUUID("Epoch", epoch);
        root.put("data", payload);
        NbtUtils.addCurrentDataVersion(root);
        return root;
    }

    void writeStore(Path file, HolderLookup.Provider registries) {
        try {
            publish(file, snapshot(registries, store.epoch));
            store.setDirty(false);
        } catch (IOException ex) { LOGGER.error("Cannot save storage rings", ex); }
    }

    void checkMissing(MinecraftServer server) {
        if (Files.exists(data(server, ".dat"))) {
            blocked = true;
            LOGGER.error("Could not decode storage rings. Preserving original file, access suspended.");
        }
    }

    // Check custody even if the recipient has not opened the ring yet.
    private Set<ServerPlayer> participants(MinecraftServer server) {
        var online = server.getPlayerList().getPlayers();
        for (var p : online) {
            var inventory = p.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var stack = inventory.getItem(i);
                if (!(stack.getItem() instanceof RingItem)) continue;
                var key = stack.get(StorageRings.KEY.get());
                if (key == null || !key.authoritative()) continue;
                var vault = store.vaults.get(key.id());
                if (vault != null && vault.checkpoint.equals(key.checkpoint())) vault.claim(p, stack);
            }
        }
        var players = new LinkedHashSet<ServerPlayer>();
        for (var vault : store.vaults.values()) {
            for (UUID id : vault.participants) {
                var player = server.getPlayerList().getPlayer(id);
                if (player != null) players.add(player);
            }
        }
        return players;
    }

    // PlayerList still saves stats/advancements for every player. Only the NBT write
    // already performed by a successful group commit is skipped in this exact saveAll.
    public static void saveAll(MinecraftServer server, Runnable vanilla) {
        if (server.overworld() == null) { vanilla.run(); return; }
        var tx = RingVaults.get(server).transactions;
        if (tx.batch != null || tx.blocked || tx.store.vaults.isEmpty()) { vanilla.run(); return; }
        tx.batch = tx.participants(server);
        try { vanilla.run(); }
        finally { tx.batch = null; tx.written.clear(); }
    }

    public static void save(ServerPlayer player, Consumer<ServerPlayer> vanilla) {
        var tx = RingVaults.get(player.server).transactions;
        if (tx.frozen.contains(player.getUUID()) || tx.written.remove(player)) return;
        if (tx.blocked || tx.saving || tx.store.vaults.isEmpty()) {
            vanilla.accept(player);
            return;
        }
        var group = tx.batch != null ? tx.batch : tx.participants(player.server);
        if (!group.contains(player)) {
            vanilla.accept(player);
            return;
        }
        group.remove(player);
        var ordered = new ArrayList<ServerPlayer>();
        ordered.add(player);
        ordered.addAll(group);
        tx.commit(player.server, ordered, vanilla);
        if (tx.batch != null) {
            if (!tx.blocked) tx.written.addAll(group);
            group.clear();
        }
    }

    private void commit(MinecraftServer server, List<ServerPlayer> players, Consumer<ServerPlayer> vanilla) {
        saving = true;
        Path pending = data(server, ".pending");
        try {
            if (!Files.notExists(pending)) throw new IOException("Unresolved ring transaction");
            UUID next = UUID.randomUUID();
            var record = new CompoundTag();
            record.putUUID("From", store.epoch);
            record.putByteArray("PreviousStore", digest(data(server, ".dat")));
            record.putUUID("To", next);
            var images = new ListTag();
            for (var p : players) {
                var entry = new CompoundTag();
                entry.putUUID("Player", p.getUUID());
                entry.putByteArray("Before", digest(playerFile(server, p.getUUID())));
                var playerData = p.getPersistentData();
                if (!playerData.contains(Player.PERSISTED_NBT_TAG)) playerData.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
                playerData.getCompound(Player.PERSISTED_NBT_TAG).putUUID(STAMP, next);
                if (server.isSingleplayerOwner(p.getGameProfile())) store.hostEpoch = next;
                entry.put("After", p.saveWithoutId(new CompoundTag()));
                images.add(entry);
            }
            record.put("Players", images);
            var vaults = snapshot(server.registryAccess(), next);
            record.put("Store", vaults);
            publish(pending, record);
            for (var p : players) vanilla.accept(p);
            // Vanilla logs I/O failures internally. Never assume that returning means the file was replaced.
            for (var value : images) {
                var entry = (CompoundTag)value;
                if (!matches(read(playerFile(server, entry.getUUID("Player"))), entry, next))
                    throw new IOException("Player checkpoint did not reach disk");
            }
            syncDirectory(server.getWorldPath(LevelResource.PLAYER_DATA_DIR));
            publish(data(server, ".dat"), vaults);
            store.epoch = next;
            store.vaults.values().forEach(v -> v.participants.clear());
            store.setDirty(false);
            Files.delete(pending);
        } catch (IOException | RuntimeException ex) {
            blocked = true;
            // A later saveAll or logout must not overwrite the files needed for recovery.
            for (var p : players) {
                frozen.add(p.getUUID());
                // The saved cursor is either in the journal or in the previous checkpoint.
                // Closing a failed session must not additionally spawn it as a drop.
                if (p.containerMenu instanceof RingMenu menu) menu.setCarried(ItemStack.EMPTY);
                p.displayClientMessage(Component.translatable("ring.save_failed"), false);
            }
            LOGGER.error("Ring checkpoint failed. Access suspended. Preserve the world and pending record for recovery.", ex);
        } finally { saving = false; }
    }

    private static boolean matches(CompoundTag tag, CompoundTag entry, UUID next) {
        var stamp = tag.getCompound("NeoForgeData").getCompound(Player.PERSISTED_NBT_TAG);
        var after = entry.getCompound("After");
        return tag.contains("Inventory", Tag.TAG_LIST) && stamp.hasUUID(STAMP) && next.equals(stamp.getUUID(STAMP))
                && tag.hasUUID("UUID") && tag.getUUID("UUID").equals(entry.getUUID("Player"))
                && Objects.equals(tag.get("Inventory"), after.get("Inventory"))
                && Objects.equals(stamp.get(CURSOR), after.getCompound("NeoForgeData").getCompound(Player.PERSISTED_NBT_TAG).get(CURSOR))
                && Objects.equals(tag.getCompound("NeoForgeData").get(CURSOR), after.getCompound("NeoForgeData").get(CURSOR));
    }

    // Run before the first login and before the SavedData cache reads the old vaults.
    @SubscribeEvent public static void recover(ServerStartingEvent event) {
        var server = event.getServer();
        recoverPending(server);
        // IntegratedPlayerList snapshots level.dat before PlayerDataStorage runs. Its
        // embedded owner copy can predate a committed player file after a crash.
        var profile = server.getSingleplayerProfile();
        var embedded = server.getWorldData().getLoadedPlayerTag();
        if (profile == null || embedded == null) return;
        var store = RingVaults.get(server);
        if (store.hostEpoch == null || store.transactions.blocked) return;
        try {
            var player = read(playerFile(server, profile.getId()));
            var stamp = player.getCompound("NeoForgeData").getCompound(Player.PERSISTED_NBT_TAG);
            if (!embedded.hasUUID("UUID") || !profile.getId().equals(embedded.getUUID("UUID"))
                    || !player.getUUID("UUID").equals(profile.getId()) || !store.hostEpoch.equals(stamp.getUUID(STAMP)))
                throw new IOException("Owner checkpoint mismatch");
            var old = embedded.getCompound("NeoForgeData").getCompound(Player.PERSISTED_NBT_TAG);
            if (!old.hasUUID(STAMP) || !store.hostEpoch.equals(old.getUUID(STAMP))) {
                for (String k : Set.copyOf(embedded.getAllKeys())) embedded.remove(k);
                embedded.merge(player);
                LOGGER.info("Restored integrated player from verified ring checkpoint");
            }
        } catch (IOException | RuntimeException ex) {
            store.transactions.blocked = true;
            LOGGER.error("Cannot verify integrated player checkpoint. Ring access suspended.", ex);
        }
    }

    private static void recoverPending(MinecraftServer server) {
        Path pending = data(server, ".pending");
        if (Files.notExists(pending)) return;
        try {
            var record = read(pending);
            UUID from = record.getUUID("From"), next = record.getUUID("To");
            Path target = data(server, ".dat");
            var current = Files.notExists(target) ? new CompoundTag() : read(target).getCompound("data");
            UUID actual = current.contains("Epoch") ? current.getUUID("Epoch") : RingKey.LEGACY;
            var snapshot = record.getCompound("Store");
            var payload = snapshot.getCompound("data");
            var images = record.getList("Players", Tag.TAG_COMPOUND);
            if (images.isEmpty() || !next.equals(payload.getUUID("Epoch")) || !payload.contains("Rings", Tag.TAG_LIST)
                    || !(actual.equals(from) || actual.equals(next))) throw new IOException("Unrelated storage ring checkpoint");
            if (actual.equals(next) && !current.equals(payload))
                throw new IOException("Committed storage ring file differs from journal");
            if (actual.equals(from) && (!record.contains("PreviousStore", Tag.TAG_BYTE_ARRAY)
                    || !Arrays.equals(record.getByteArray("PreviousStore"), digest(target))))
                throw new IOException("Previous storage ring file differs from journal");
            var redo = new LinkedHashMap<Path,CompoundTag>();
            var seen = new HashSet<UUID>();
            for (var tag : images) {
                var entry = (CompoundTag)tag;
                if (!seen.add(entry.getUUID("Player"))) throw new IOException("Duplicate player image");
                Path file = playerFile(server, entry.getUUID("Player"));
                var after = entry.getCompound("After");
                if (!matches(after, entry, next) || !entry.contains("Before", Tag.TAG_BYTE_ARRAY))
                    throw new IOException("Invalid player image");
                if (Files.exists(file) && matches(read(file), entry, next)) continue;
                byte[] before = entry.getByteArray("Before");
                // safeReplaceFile can be interrupted between renaming the old file and installing its successor.
                Path prior = Files.notExists(file) && before.length != 0 ? file.resolveSibling(file.getFileName()+"_old") : file;
                if (actual.equals(next) || !Arrays.equals(before, digest(prior)))
                    throw new IOException("Unrelated player checkpoint " + entry.getUUID("Player"));
                redo.put(file, after);
            }
            for (var entry : redo.entrySet()) publish(entry.getKey(), entry.getValue());
            if (!actual.equals(next)) publish(target, snapshot);
            Files.delete(pending);
            LOGGER.info("Recovered ring checkpoint {} ({} player files replayed)", next, redo.size());
        } catch (IOException | RuntimeException ex) {
            RingVaults.get(server).transactions.blocked = true;
            LOGGER.error("Inconsistent pending ring checkpoint. Access suspended. Restore a consistent world backup.", ex);
        }
    }
}
