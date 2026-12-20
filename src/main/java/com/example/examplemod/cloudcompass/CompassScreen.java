package com.example.examplemod.cloudcompass;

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
    private static final int GOLD = 0xffffdc9f, JADE = 0xff94e7d9, INK = 0xffe2ebe6;
    private static final ResourceLocation ICON =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/item/bafang_cloud_compass.png");
    private final Button[] sites = new Button[CompassSite.ALL.length], tabs = new Button[3];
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
                            b -> {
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
                            b -> send(i));
        }
        confirm =
                button(10, 189, 272, text("act0"), b -> send((tab + 1) * sites.length + get(SITE)));
        update();
    }

    private Button button(int x, int y, int w, Component label, Button.OnPress press) {
        return addRenderableWidget(
                new Button(
                        leftPos + x,
                        topPos + y,
                        w,
                        18,
                        label,
                        press,
                        java.util.function.Supplier::get) {
                    @Override
                    protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                        boolean action = y == 189, hover = active && isHoveredOrFocused();
                        int fill =
                                action && active
                                        ? (hover ? 0xff378477 : 0xff25695e)
                                        : hover
                                                ? 0xff275155
                                                : !active && !action ? 0xff285555 : 0xff102e35;
                        int edge =
                                hover || action && active
                                        ? 0xffdfbb7c
                                        : !active && !action ? 0xff9b8759 : 0xff396064;
                        g.fill(getX(), getY(), getX() + width, getY() + height, fill);
                        g.renderOutline(getX(), getY(), width, height, edge);
                        if (!active && !action)
                            g.fill(
                                    getX() + 1,
                                    getY() + 2,
                                    getX() + 3,
                                    getY() + height - 2,
                                    0xffd8b67b);
                        g.drawCenteredString(
                                font,
                                getMessage(),
                                getX() + width / 2,
                                getY() + 5,
                                action && !active ? 0xff9eafa8 : !active ? GOLD : INK);
                    }
                });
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
        for (int i = 0; i < tabs.length; i++) tabs[i].active = i != tab;
        for (var site : CompassSite.ALL) {
            int i = site.ordinal();
            var b = sites[i];
            b.active = i != get(SITE) && get(BUSY) == 0;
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
        g.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xff173c40, 0xff081b25);
        g.renderOutline(x, y, imageWidth, imageHeight, 0xffbd985a);
        g.renderOutline(x + 3, y + 3, imageWidth - 6, imageHeight - 6, 0xff355653);
        g.blit(ICON, x + 10, y + 6, 0, 0, 26, 26, 26, 26);
        g.fill(x + 10, y + 103, x + 282, y + 104, 0xff466661);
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
        line(g, 171, text("terms", cost(), cd()), JADE);
        int status = get(STATUS);
        if (status > 0 && status < MESSAGES.length && !(status == 1 && get(BUSY) == 0))
            line(g, 188, text(MESSAGES[status]), INK);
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
