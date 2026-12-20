package com.example.examplemod.arts;

import com.example.examplemod.DreamGate;
import com.example.examplemod.worldgen.dream.SpiritVein.Node;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.CRC32C;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;

import static com.example.examplemod.DreamRecords.*;

/** One atomic record per used core. The directory is a permanent first-use marker, even at zero. */
final class VeinReserves {
    static int capacity(Node node) {
        return switch (node.grade()) {
            case COMMON -> 120;
            case MEDIUM -> 360;
            case LARGE -> 900;
            case SUPREME -> 2000;
        };
    }

    private static String encode(Node node, int remaining) {
        String body = "v1 " + node.center().asLong() + " " + node.grade() + " " + node.element() + " " + remaining;
        var crc = new CRC32C();
        crc.update(body.getBytes(StandardCharsets.UTF_8));
        return body + " " + crc.getValue();
    }

    /** Read and commit on the server thread before issuing any reward. Negative results never pay out. */
    static int transact(ServerLevel level, Node node, int cost) {
        if (!level.dimension().equals(DreamGate.DREAM) || !level.getServer().isSameThread() || cost < 0) throw new IllegalStateException("Invalid reserve transaction");
        Path dir = level.getServer().getWorldPath(LevelResource.ROOT).resolve("data").resolve(MODID + "_veins")
                .resolve(Long.toString(node.center().asLong()));
        Path file = dir.resolve("reserve.dat");
        try {
            int remaining = capacity(node);
            if (!Files.notExists(dir)) {
                if (Files.size(file) > 128) throw new IOException("Oversized record");
                String record = Files.readString(file);
                String[] fields = record.split(" ");
                if (fields.length != 6) throw new IOException("Malformed record");
                remaining = Integer.parseInt(fields[4]);
                if (remaining < 0 || remaining > capacity(node) || !encode(node, remaining).equals(record))
                    throw new IOException("Invalid balance, core identity or checksum");
            }
            if (cost == 0) return remaining;
            if (remaining < cost) return -1;
            Files.createDirectories(dir);
            Path temp = Files.createTempFile(dir, "reserve-", ".tmp");
            try {
                Files.writeString(temp, encode(node, remaining - cost));
                try (var channel = FileChannel.open(temp, StandardOpenOption.WRITE)) { channel.force(true); }
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
            return remaining - cost;
        } catch (IOException | IllegalArgumentException | SecurityException ex) {
            LOGGER.error("Spirit vein transaction blocked at {}. Check {} before restoring from backup: {}",
                    node.center(), file, ex.toString());
            return -2;
        }
    }
}
