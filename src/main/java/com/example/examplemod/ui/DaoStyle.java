package com.example.examplemod.ui;

import com.example.examplemod.technique.Techniques;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class DaoStyle {
    public static final int INK = 0xfff2e9d5, MUTED = 0xffaec6bc, GOLD = 0xffe2c383, JADE = 0xff8ad8ba;
    private static final ResourceLocation MOUNTAINS = Techniques.id("textures/gui/dao/mountains.png");
    private static final ResourceLocation SEALS = Techniques.id("textures/gui/dao/seals.png");
    private DaoStyle() {}

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.blit(MOUNTAINS, x, y, w, h, 0, 0, 512, 336, 512, 336);
        g.fill(x, y, x + w, y + h, 0xc009191d);
        g.renderOutline(x, y, w, h, 0xff947c54);
        g.fill(x + 3, y, x + 22, y + 2, GOLD);
        g.fill(x + w - 22, y + h - 2, x + w - 3, y + h, GOLD);
    }
    public static void vista(GuiGraphics g, int x, int y, int w, int h) {
        g.blit(MOUNTAINS, x, y, w, h, 0, 46, 512, 174, 512, 336);
        g.fillGradient(x, y, x + w, y + h, 0x1704131a, 0xa309191d);
    }
    public static void seal(GuiGraphics g, int x, int y, int index, int size) {
        g.blit(SEALS, x, y, size, size, index % 4 * 48, index / 4 * 48, 48, 48, 192, 96);
    }
    public static void fit(GuiGraphics g, Font font, Component label, int x, int y, int width, int color) {
        float scale = Math.min(1f, (float)width / Math.max(1, font.width(label)));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, label, 0, 0, color, false);
        g.pose().popPose();
    }
    public static Button button(Component label, int x, int y, int w, int h, Runnable press) {
        return new SealButton(label, x, y, w, h, -1, press);
    }
    public static Button tab(Component label, int x, int y, int w, int icon, Runnable press) {
        return new SealButton(label, x, y, w, 22, icon, press);
    }
    private static final class SealButton extends Button {
        private final int icon;
        private long hoverStart;
        SealButton(Component label, int x, int y, int w, int h, int icon, Runnable press) {
            super(x, y, w, h, label, b -> press.run(), DEFAULT_NARRATION);
            this.icon = icon;
        }
        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = isHoveredOrFocused() && active;
            g.fill(x, y, x + w, y + h, hover ? 0xff304c48 : active ? 0xef183337 : 0xe51b292b);
            g.renderOutline(x, y, w, h, hover ? GOLD : active ? 0xff48625b : 0xff344641);
            if (!hover) hoverStart = 0;
            else {
                long now = Util.getMillis();
                if (hoverStart == 0) hoverStart = now;
                int extent = (int)(w * Math.min(1f, (now - hoverStart) / 160f));
                g.fill(x, y + h - 1, x + extent, y + h, GOLD);
            }
            var font = Minecraft.getInstance().font;
            int inset = icon < 0 ? 4 : 24;
            if (icon >= 0) {
                seal(g, x + 3, y + 2, icon, 18);
                if (!active) g.fill(x, y + 2, x + 2, y + h - 2, GOLD);
            }
            int available = w - inset - 3;
            int offset = icon >= 0 ? inset : Math.max(inset, (w - Math.min(available, font.width(getMessage()))) / 2);
            fit(g, font, getMessage(), x + offset, y + (h - 8) / 2, available,
                    active ? INK : icon >= 0 ? GOLD : MUTED);
        }
    }
}
