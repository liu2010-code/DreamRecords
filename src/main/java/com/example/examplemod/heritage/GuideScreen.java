package com.example.examplemod.heritage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GuideScreen extends AbstractContainerScreen<GuideMenu> {
    private Button confirm;

    public GuideScreen(GuideMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 272;
        imageHeight = 194;
    }

    private Component text(String key) {
        return Component.translatable("heritage." + key);
    }

    private Button button(int x, int y, int width, Component text, Runnable action) {
        return addRenderableWidget(com.example.examplemod.ui.DaoStyle.button(
                text, leftPos + x, topPos + y, width, 19, action));
    }

    private void send(int action) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
    }

    @Override
    protected void init() {
        super.init();
        String[] keys = {"history", "hint", "task", "trade"};
        for (int i = 0; i < keys.length; i++) {
            int index = i;
            button(10 + i * 50, 126, 48, text(keys[i]), () -> send(index));
        }
        button(210, 126, 52, Component.literal("问渡"), () -> send(6));
        confirm = button(10, 161, 160, text("accept"), () -> send(menu.tradePage() ? 5 : 4));
        button(178, 161, 84, text("close"), this::onClose);
        update();
    }

    private void update() {
        confirm.visible = menu.tradePage() || menu.taskPage();
        confirm.active = menu.tradePage() || menu.quest() < 2;
        confirm.setMessage(
                text(
                        menu.tradePage()
                                ? "exchange"
                                : menu.quest() == 0
                                        ? "accept"
                                        : menu.quest() == 1 ? "submit" : "done"));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        update();
    }

    @Override
    protected void renderBg(GuiGraphics g, float t, int mx, int my) {
        com.example.examplemod.ui.DaoStyle.panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.fill(leftPos + 7, topPos + 31, leftPos + imageWidth - 7, topPos + 120, 0xfff1e5cb);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 12, 12, 0xffffe2a2, false);
        Component status = text("quest." + menu.quest());
        g.drawString(font, status, imageWidth - 12 - font.width(status), 13, 0xffd1ddcf, false);
        g.drawWordWrap(font, menu.dialogue(), 14, 40, imageWidth - 28, 0xff2f3832);
        g.drawString(font, menu.notice(), 11, 149, 0xffebd3a1, false);
    }
}
