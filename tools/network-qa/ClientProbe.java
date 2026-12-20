package com.example.examplemod.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="dreamingofvisitingcoraltrees", value=Dist.CLIENT)
public final class ClientProbe {
    private static boolean requested, acknowledged;
    private static int ticks;

    @SubscribeEvent public static void message(ClientChatReceivedEvent.System event) {
        if (requested && event.getMessage().getString().contains("证词与任务")) acknowledged = true;
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        var client = Minecraft.getInstance();
        if (++ticks > 3600) {
            Files.writeString(Path.of("result.txt"), "FAIL timeout");
            client.stop();
            return;
        }
        if (client.player == null || client.getSingleplayerServer() != null) return;
        var connection = client.player.connection;
        if (!requested && connection.getOnlinePlayers().size() == 2) {
            requested = true;
            connection.sendCommand("mengxu");
        }
        if (!acknowledged) return;
        var result = Path.of("result.txt");
        if (!Files.exists(result)) Files.writeString(result, "PASS two clients and personal journal reply");
        if (Files.exists(Path.of(System.getProperty("qa.peerResult")))) client.stop();
    }
}
