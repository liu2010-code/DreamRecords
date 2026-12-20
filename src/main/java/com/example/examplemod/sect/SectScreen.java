package com.example.examplemod.sect;

import com.example.examplemod.ui.DaoStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.Locale;

public final class SectScreen extends AbstractContainerScreen<SectMenu> {
    private Button primary, join, buyHerb, sellHerb;

    public SectScreen(SectMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 276;
        imageHeight = 192;
    }

    private void send(SectMenu.Action action) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action.ordinal());
    }

    @Override protected void init() {
        super.init();
        primary = addRenderableWidget(DaoStyle.button(Component.empty(), leftPos + 12, topPos + 158, 126, 20,
                () -> send(menu.primary())));
        join = addRenderableWidget(DaoStyle.button(Component.translatable("sect.action.join"), leftPos + 144,
                topPos + 158, 120, 20, () -> send(SectMenu.Action.JOIN)));
        buyHerb = addRenderableWidget(DaoStyle.button(Component.empty(), leftPos + 144, topPos + 158, 58, 20,
                () -> send(SectMenu.Action.BUY_HERB)));
        sellHerb = addRenderableWidget(DaoStyle.button(Component.translatable("sect.sell_herb"), leftPos + 206, topPos + 158, 58, 20,
                () -> send(SectMenu.Action.SELL_HERB)));
        updateButtons();
    }

    private void updateButtons() {
        primary.setMessage(Component.translatable("sect.action." + menu.primary().name().toLowerCase(Locale.ROOT)));
        join.visible = menu.office() == Sect.Office.MASTER && menu.sect().joinable();
        join.active = !menu.member();
        buyHerb.visible = sellHerb.visible = menu.office() == Sect.Office.ALCHEMIST;
        buyHerb.setMessage(Component.translatable("sect.buy_herb", menu.price()));
    }
    @Override protected void containerTick() { super.containerTick(); updateButtons(); }

    @Override protected void renderBg(GuiGraphics g, float t, int mx, int my) {
        DaoStyle.panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.fill(leftPos + 8, topPos + 34, leftPos + imageWidth - 8, topPos + 128, 0xfff1e5cb);
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        var sect = menu.sect();
        g.drawString(font, title, 12, 12, 0xffffe2a2, false);
        var standing = Component.translatable("sect.standing", menu.standing());
        g.drawString(font, standing, imageWidth - 12 - font.width(standing), 12, 0xffd1ddcf, false);
        g.drawString(font, Component.translatable("sect.address", sect.nameText(), menu.office().hall()), 15, 42, 0xff53402a, false);
        var detail = Component.translatable("sect.dialog." + menu.office().id, sect.supply.getDescription(),
                sect.goods.getDescription(), menu.price(), sect.artName());
        if (menu.office() == Sect.Office.ELDER) detail = Component.translatable("sect." + sect.id + ".reading");
        g.drawWordWrap(font, detail, 15, 61, imageWidth - 30, 0xff25372f);
        g.drawWordWrap(font, Component.translatable("sect.stage." + menu.stage(), sect.supply.getDescription()), 15, 100,
                imageWidth - 30, 0xff395749);
        g.drawWordWrap(font, menu.notice(), 12, 133, imageWidth - 24, 0xfff5dba6);
    }
}
