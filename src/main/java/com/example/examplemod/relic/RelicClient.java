package com.example.examplemod.relic;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class RelicClient {
    private static final KeyMapping CATALOG = new KeyMapping("key.relic.catalog", GLFW.GLFW_KEY_J, "key.categories.technique");
    private static final KeyMapping CAST = new KeyMapping("key.relic.cast", GLFW.GLFW_KEY_UNKNOWN, "key.categories.technique");
    private RelicClient() {}
    public static void register(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> { e.register(CATALOG); e.register(CAST); });
        NeoForge.EVENT_BUS.addListener(RelicClient::tick);
    }
    private static void tick(ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (CATALOG.consumeClick()) mc.setScreen(new RelicScreen());
        else if (CAST.consumeClick()) Relics.data(mc.player).equipped().ifPresent(id ->
                mc.player.connection.sendCommand("relic cast " + id));
    }
}
