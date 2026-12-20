package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.*;

/**
 * The server thread serializes claims. Persist the owner before touching inventory; the receipt and
 * the received stack share the same atomic player save.
 */
@EventBusSubscriber(modid = MODID)
public final class RelicClaims {
    static Item relic(Landmark s) {
        return switch (s) {
            case GUANDI -> QINGLONG_YANYUEDAO.get();
            case KAIYUAN -> KAIYUAN_PRAYER_BEAD.get();
            case QINGJING -> TEAL_HIJAB.get();
            case CAOAN -> WISP_TORCH.get();
        };
    }

    private static Path file(ServerPlayer p, Landmark s) {
        return p.serverLevel()
                .getServer()
                .getWorldPath(LevelResource.ROOT)
                .resolve("data")
                .resolve(MODID + "_claims")
                .resolve(s.site().path + ".dat");
    }

    static void claim(ServerPlayer p, Landmark s) {
        deliver(p, s, true);
    }

    @SubscribeEvent
    public static void resume(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p)
            for (var s : Landmark.values()) deliver(p, s, false);
    }

    private static void deliver(ServerPlayer p, Landmark s, boolean opening) {
        Path path = file(p, s);
        try {
            String owner = p.getStringUUID();
            if (!Files.notExists(path)) {
                String record = Files.readString(path);
                if (record.startsWith("issued ")) return;
                if (!record.equals("reserved " + owner)) return;
            } else {
                if (!opening) return;
                if (p.getInventory().getFreeSlot() < 0) {
                    p.displayClientMessage(Component.translatable("heritage.space"), true);
                    return;
                }
                write(path, "reserved " + owner);
            }
            if (!Journal.has(p, s, "relic")) {
                int slot = p.getInventory().getFreeSlot();
                if (slot < 0) {
                    p.displayClientMessage(Component.translatable("heritage.space"), true);
                    return;
                }
                p.getInventory().setItem(slot, new ItemStack(relic(s)));
                Journal.mark(p, s, "relic");
            }
            // The integrated server can load its host from level.dat in preference to playerdata.
            var server = p.serverLevel().getServer();
            server.saveEverything(true, true, true);
            var playerFile =
                    server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(owner + ".dat");
            if (!receipt(NbtIo.readCompressed(playerFile, NbtAccounter.unlimitedHeap()), s))
                throw new IOException("Player receipt missing");
            if (server.isSingleplayerOwner(p.getGameProfile())) {
                var world =
                        NbtIo.readCompressed(
                                server.getWorldPath(LevelResource.ROOT).resolve("level.dat"),
                                NbtAccounter.unlimitedHeap());
                if (!receipt(world.getCompound("Data").getCompound("Player"), s))
                    throw new IOException("Host receipt missing");
            }
            write(path, "issued " + owner);
            p.displayClientMessage(
                    Component.translatable(
                            "heritage.relic", new ItemStack(relic(s)).getHoverName()),
                    false);
            p.playNotifySound(
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS,
                    .8f,
                    1f);
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Unable to commit {} claim for {}", s, p.getUUID(), e);
            p.displayClientMessage(Component.translatable("heritage.retry"), false);
        }
    }

    private static boolean receipt(CompoundTag data, Landmark s) {
        return data.getCompound("NeoForgeData")
                .getCompound(Player.PERSISTED_NBT_TAG)
                .getCompound(MODID)
                .getBoolean(s.site().path + ".relic");
    }

    private static void write(Path path, String text) throws IOException {
        Files.createDirectories(path.getParent());
        Path tmp = Files.createTempFile(path.getParent(), "claim-", ".tmp");
        try {
            Files.writeString(tmp, text);
            try (var channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) {
                channel.force(true);
            }
            Files.move(
                    tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
