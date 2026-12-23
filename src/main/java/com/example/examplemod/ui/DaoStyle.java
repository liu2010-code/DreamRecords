package com.example.examplemod.ui;

import com.example.examplemod.technique.Techniques;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class DaoStyle {
    public static final int INK = 0xfff2e9d5, MUTED = 0xffbebfb2, GOLD = 0xffdec596, JADE = 0xffa8cbb5;
    private static final ResourceLocation MOUNTAINS = Techniques.id("textures/gui/dao/mountains.png");
    private static final ResourceLocation SEALS = Techniques.id("textures/gui/dao/seals.png");
    private DaoStyle() {}

    public static final int RULE = 0xff66675a;

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.blit(MOUNTAINS, x, y, w, h, 0, 0, 512, 336, 512, 336);
        g.fill(x, y, x + w, y + h, 0xdd1b211f);
        g.renderOutline(x, y, w, h, 0xff918365);
    }

    public static void paper(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xffede0c4);
    }

    public static void vista(GuiGraphics g, int x, int y, int w, int h) {
        g.blit(MOUNTAINS, x, y, w, h, 0, 46, 512, 174, 512, 336);
        g.fillGradient(x, y, x + w, y + h, 0x38282c25, 0xe3151e1b);
    }

    public static SealButton button(Component label, int x, int y, int w, int h, Runnable press) {
        return new SealButton(label, x, y, w, h, false, press);
    }

    public static SealButton tab(Component label, int x, int y, int w, Runnable press) {
        return new SealButton(label, x, y, w, 22, true, press);
    }

    public static void meter(GuiGraphics g, int x, int y, int width, int filled, int color) {
        g.fill(x, y, x + width, y + 3, 0xff404941);
        g.fill(x, y, x + Math.clamp(filled, 0, width), y + 3, color);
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
    public static final class SealButton extends Button {
        private final boolean tab;
        private boolean selected;

        public void setSelected(boolean selected) {
            this.selected = selected;
            active = !selected;
        }

        private SealButton(Component label, int x, int y, int w, int h, boolean tab, Runnable press) {
            super(x, y, w, h, label, b -> press.run(), DEFAULT_NARRATION);
            this.tab = tab;
        }
        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float delta) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean hover = isHoveredOrFocused() && active;
            if (!tab || selected || hover) {
                int fill = selected ? 0xff41483c : hover ? 0xff394840 : active ? 0xff2a3530 : 0xff212724;
                g.fill(x, y, x + w, y + h, fill);
            }
            if (!tab) g.renderOutline(x, y, w, h, hover ? GOLD : active || selected ? RULE : 0xff383e38);
            if (selected) g.fill(x + 1, y + 3, x + 3, y + h - 3, GOLD);
            var font = Minecraft.getInstance().font;
            int available = w - 8;
            int offset = (w - Math.min(available, font.width(getMessage()))) / 2;
            fit(g, font, getMessage(), x + offset, y + (h - 8) / 2, available,
                    selected ? GOLD : active ? INK : 0xff999e94);
        }
    }
}
