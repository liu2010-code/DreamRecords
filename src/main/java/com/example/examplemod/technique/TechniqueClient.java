package com.example.examplemod.technique;

import com.mojang.blaze3d.platform.InputConstants;
import com.example.examplemod.cultivation.RealmCombat;
import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

public final class TechniqueClient {
    private static final String GROUP = "key.categories.technique";
    private static final KeyMapping DASH = new KeyMapping("key.flight.dash", GLFW.GLFW_KEY_V, GROUP);
    private static final KeyMapping LAND = new KeyMapping("key.flight.land", GLFW.GLFW_KEY_G, GROUP);
    private static final KeyMapping JOURNAL = new KeyMapping("key.dao.journal", GLFW.GLFW_KEY_U, GROUP);
    private static final KeyMapping CATALOG = new KeyMapping("key.technique.catalog", GLFW.GLFW_KEY_K, GROUP);
    private static final Technique.Category[] CATEGORIES = Technique.Category.values();
    private static final KeyMapping[] SLOTS = Arrays.stream(CATEGORIES)
            .map(category -> new KeyMapping("key.technique.cast." + category.id, InputConstants.UNKNOWN.getValue(), GROUP))
            .toArray(KeyMapping[]::new);

    private TechniqueClient() {}

    public static void register(IEventBus bus) {
        bus.addListener(TechniqueClient::keys);
        bus.addListener(TechniqueClient::particles);
        NeoForge.EVENT_BUS.addListener(TechniqueClient::tick);
        NeoForge.EVENT_BUS.addListener(TechniqueClient::ritualHud);
    }

    private static void ritualHud(net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        long remaining = com.example.examplemod.cultivation.BreakthroughRitual.remaining(mc.player);
        if (remaining == 0) return;
        var g = event.getGuiGraphics();
        int x = (g.guiWidth() - 152) / 2, y = 12;
        com.example.examplemod.ui.DaoStyle.panel(g, x, y, 152, 26);
        g.drawCenteredString(mc.font, net.minecraft.network.chat.Component.translatable(
                remaining > 40 ? "dao.trial.look" : "dao.trial.sneak", (remaining + 19) / 20),
                x + 76, y + 5, com.example.examplemod.ui.DaoStyle.INK);
        g.fill(x + 6, y + 18, x + 146, y + 21, 0xff354944);
        g.fill(x + 6, y + 18, x + 6 + (int)((80 - remaining) * 140 / 80), y + 21, com.example.examplemod.ui.DaoStyle.JADE);
    }

    private static void keys(RegisterKeyMappingsEvent event) {
        event.register(CATALOG);
        event.register(JOURNAL);
        event.register(DASH);
        event.register(LAND);
        for (var slot : SLOTS) event.register(slot);
    }

    private static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (LAND.consumeClick() && mc.player.getVehicle() instanceof com.example.examplemod.cultivation.SwordFlight)
            mc.player.connection.sendCommand("cultivation land");
        if (DASH.consumeClick() && mc.player.getVehicle() instanceof com.example.examplemod.cultivation.SwordFlight)
            mc.player.connection.sendCommand("cultivation dash");
        if (JOURNAL.consumeClick()) {
            mc.setScreen(new com.example.examplemod.ui.DaoScreen());
            return;
        }
        if (CATALOG.consumeClick()) {
            mc.setScreen(new TechniqueScreen());
            return;
        }
        for (int slot = 0; slot < SLOTS.length; slot++) {
            if (SLOTS[slot].consumeClick()) {
                var id = Techniques.data(mc.player).equipped().get(CATEGORIES[slot]);
                if (id != null) mc.player.connection.sendCommand("technique cast " + id);
            }
        }
    }

    private static void particles(RegisterParticleProvidersEvent event) {
        for (var entry : com.example.examplemod.relic.RelicAssets.PARTICLES.getEntries()) {
            if (entry.get() instanceof net.minecraft.core.particles.SimpleParticleType particle)
                event.registerSpriteSet(particle, sprites ->
                        (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, false));
        }
        event.registerSpriteSet(com.example.examplemod.storage.StorageRings.SPARK.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, false));
        event.registerSpriteSet(RealmCombat.RITUAL_SPARK.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, false));
        event.registerSpriteSet(RealmCombat.WARD_SPARK.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, true));
        event.registerSpriteSet(TechniqueVisuals.JADE.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, false));
        event.registerSpriteSet(TechniqueVisuals.THUNDER.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Glyph(level, x, y, z, sprites, true));
    }

    private static final class Glyph extends TextureSheetParticle {
        Glyph(ClientLevel level, double x, double y, double z, SpriteSet sprites, boolean thunder) {
            super(level, x, y, z);
            pickSprite(sprites);
            lifetime = thunder ? 9 : 21;
            quadSize = thunder ? .18F : .13F;
            yd = thunder ? 0 : .023;
            hasPhysics = false;
            roll = random.nextFloat() * (float) (Math.PI * 2);
            oRoll = roll;
        }

        @Override public void tick() {
            super.tick();
            setAlpha(1F - (float) age / lifetime);
        }

        @Override public int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }
}
