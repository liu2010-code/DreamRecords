package com.example.examplemod.gametest;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid="dreamingofvisitingcoraltrees")
public final class ServerProbe {
    private static boolean bothConnected;
    private static int ticks;

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var server = event.getServer();
        bothConnected |= server.getPlayerCount() == 2;
        if ((bothConnected && server.getPlayerCount() == 0) || ++ticks > 6000) server.halt(false);
    }
}
