package com.example.examplemod;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;

final class LingGrassColors {
    private static final ResourceLocation TOP = ResourceLocation.fromNamespaceAndPath(
            DreamRecords.MODID, "block/ling_grass_top");
    private static volatile int tint = 0xFF20F0FF;

    // Sample once per resource reload. Chunk builders only need the resulting RGB.
    static void sampleTurf(TextureAtlasStitchedEvent event) {
        var atlas = event.getAtlas();
        if (!InventoryMenu.BLOCK_ATLAS.equals(atlas.location())) return;
        var sprite = atlas.getSprite(TOP).contents();
        if (!TOP.equals(sprite.name())) return;
        var image = sprite.getOriginalImage();
        long red = 0, green = 0, blue = 0;
        for (int y = 0; y < sprite.height(); y++) {
            for (int x = 0; x < sprite.width(); x++) {
                int abgr = image.getPixelRGBA(x, y);
                if ((abgr >>> 24) == 0) continue;
                red += abgr & 255;
                green += (abgr >>> 8) & 255;
                blue += (abgr >>> 16) & 255;
            }
        }
        // Grass blades already carry their own grayscale shading.
        long peak = Math.max(1, Math.max(red, Math.max(green, blue)));
        tint = 0xFF000000 | (int) (red * 255 / peak) << 16
                | (int) (green * 255 / peak) << 8 | (int) (blue * 255 / peak);
    }

    static void register(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, index) -> {
            if (level == null || pos == null) return GrassColor.getDefaultColor();
            var base = state.is(Blocks.TALL_GRASS) && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER
                    ? pos.below() : pos;
            return level.getBlockState(base.below()).is(DreamRecords.LING_GRASS_BLOCK.get())
                    ? tint : BiomeColors.getAverageGrassColor(level, base);
        }, Blocks.SHORT_GRASS, Blocks.TALL_GRASS);
    }
}
