package com.example.examplemod.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class GameTestPlayers {
    private GameTestPlayers() {}

    /** For unrelated late-game fixtures only. The expedition audit earns all three records in play. */
    public static void ascensionRecords(ServerPlayer player) {
        var pages = com.example.examplemod.heritage.Journal.pages(player);
        pages.putBoolean("special.guard.witness", true);
        pages.putBoolean("FirstAscension", true);
        pages.putBoolean("special.yuhua.claimed", true);
    }

    // The vanilla GameTest launcher does not load the dream dimension.
    private static final java.util.Set<ServerPlayer> DREAM_FIXTURES =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public static ServerPlayer dreamFixture(GameTestHelper helper) {
        var player = join(helper);
        DREAM_FIXTURES.add(player);
        return player;
    }

    public static boolean simulatedDream(ServerPlayer player) {
        return player.server instanceof net.minecraft.gametest.framework.GameTestServer
                && player.server.getLevel(com.example.examplemod.DreamGate.DREAM) == null
                && DREAM_FIXTURES.contains(player);
    }

    public static ServerPlayer join(GameTestHelper helper) {
        return join(helper, new GameProfile(UUID.randomUUID(), "test-mock-player"));
    }

    public static ServerPlayer join(GameTestHelper helper, GameProfile profile) {
        return join(helper.getLevel(), profile);
    }

    public static ServerPlayer join(net.minecraft.server.level.ServerLevel level, GameProfile profile) {
        var cookie = CommonListenerCookie.createInitial(profile, false);
        var player = new ServerPlayer(level.getServer(), level, profile, cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        // Curios sends its initial inventory during login, before placeNewPlayer returns.
        NetworkRegistry.configureMockConnection(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }
}
