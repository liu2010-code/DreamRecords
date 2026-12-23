package com.example.examplemod.cloudcompass;

import com.example.examplemod.ui.DaoStyle;
import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.cloudcompass.CloudCompassItem.text;
import static com.example.examplemod.cloudcompass.CompassMenu.*;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CompassScreen extends AbstractContainerScreen<CompassMenu> {
    private static final int GOLD = DaoStyle.GOLD, JADE = DaoStyle.JADE, INK = DaoStyle.INK;
    private static final ResourceLocation ICON =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/item/bafang_cloud_compass.png");
    private final DaoStyle.SealButton[] sites = new DaoStyle.SealButton[CompassSite.ALL.length], tabs = new DaoStyle.SealButton[3];
    private Button confirm;
    private int tab;

    private int get(int field) {
        return menu.fields.get(field);
    }

    public CompassScreen(CompassMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 292;
        imageHeight = 218;
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            tabs[i] =
                    button(
                            10 + 91 * i,
                            36,
                            89,
                            text("tab" + i),
                            () -> {
                                tab = index;
                                update();
                            });
        }
        for (var site : CompassSite.ALL) {
            int i = site.ordinal();
            sites[i] =
                    button(
                            10 + (i % 2) * 137,
                            61 + (i / 2) * 20,
                            134,
                            text(site.path),
                            () -> send(i));
        }
        confirm =
                button(10, 189, 272, text("act0"), () -> send((tab + 1) * sites.length + get(SITE)));
        update();
    }

    private DaoStyle.SealButton button(int x, int y, int w, Component label, Runnable press) {
        return addRenderableWidget(DaoStyle.button(label, leftPos + x, topPos + y, w, 18, press));
    }

    private void send(int id) {
        if (minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        update();
    }

    private int cd() {
        return get(new int[] {SCAN_CD, LEAP_CD, RECALL_CD}[tab]);
    }

    private int cost() {
        return tab == 0 ? 0 : get(tab == 1 ? LEAP_COST : RECALL_COST);
    }

    private String unavailable() {
        if (get(DIMENSION) == 0) return "dimension";
        if (get(BUSY) == 2) return "loading";
        if (tab == 0 && get(BUSY) == 1) return "searching";
        if (cd() > 0) return "cooling";
        if (tab == 1 && get(TARGET) == 0) return "unscanned";
        if (tab == 1 && cost() == 0) return "walk";
        if (tab == 2 && cost() == 0) return "locked";
        if (cost() > get(ENERGY)) return "poor";
        return "";
    }

    private void update() {
        for (int i = 0; i < tabs.length; i++) tabs[i].setSelected(i == tab);
        for (var site : CompassSite.ALL) {
            int i = site.ordinal();
            var b = sites[i];
            b.setSelected(i == get(SITE));
            if (get(BUSY) != 0) b.active = false;
            String mark =
                    tab == 2
                            ? ((get(UNLOCKS) & (1 << i)) != 0 ? "open_site" : "locked_site")
                            : "site";
            b.setMessage(text(mark, text(site.path)));
        }
        String reason = unavailable();
        confirm.active = reason.isEmpty();
        confirm.setMessage(
                reason.equals("cooling")
                        ? text("seconds", cd())
                        : text(reason.isEmpty() ? "act" + tab : reason));
    }

    @Override
    protected void renderBg(GuiGraphics g, float tick, int mx, int my) {
        int x = leftPos, y = topPos;
        DaoStyle.panel(g, x, y, imageWidth, imageHeight);
        g.blit(ICON, x + 10, y + 6, 0, 0, 26, 26, 26, 26);
        g.fill(x + 10, y + 103, x + 282, y + 104, DaoStyle.RULE);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawString(font, title, 42, 14, GOLD);
        Component energy = text("energy", get(ENERGY));
        g.drawString(font, energy, imageWidth - 11 - font.width(energy), 14, JADE);
        int target = get(TARGET), lower = get(LOWER), width = get(WIDTH);
        var site = CompassSite.ALL[get(SITE)];
        Component state =
                tab == 2
                        ? text(cost() > 0 ? "unlocked_short" : "locked")
                        : text(
                                target == 0
                                        ? "unscanned"
                                        : get(VISITED) != 0 ? "visited" : "candidate");
        line(g, 110, text("heading", text(site.path), state), GOLD);
        if (tab != 2 && target != 0) {
            line(g, 125, text("range", text("dir" + get(DIRECTION)), get(HEADING), lower, lower + width), INK);
            line(g, 139, text("target", text(site.path), get(TARGET_X), get(TARGET_Z), text("dir" + get(DIRECTION))), JADE);
        }
        if (tab == 1 && target != 0)
            line(g, 153, text("estimate", get(STEP), get(REMAIN), get(REMAIN) + width), JADE);
        if (tab == 0 && target == 0) line(g, 125, text("scan_hint"), INK);
        if (tab == 2) line(g, 125, text(cost() > 0 ? "anchor_hint" : "visit_hint"), INK);
        line(g, 165, text("terms", cost(), cd()), JADE);
        int status = get(STATUS);
        if (status > 0 && status < MESSAGES.length && !(status == 1 && get(BUSY) == 0))
            line(g, 177, text(MESSAGES[status]), INK);
    }

    private void line(GuiGraphics g, int y, Component line, int color) {
        float scale = Math.min(1f, 270f / Math.max(1, font.width(line)));
        g.pose().pushPose();
        g.pose().translate(11, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, line, 0, 0, color);
        g.pose().popPose();
    }
}
