package com.example.examplemod.storage;

import com.example.examplemod.ui.DaoStyle;
import net.minecraft.client.gui.GuiGraphics;
import java.util.ArrayList;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;

public final class RingScreen extends AbstractContainerScreen<RingMenu> {
    public RingScreen(RingMenu menu, Inventory inv, Component title) {
        super(menu,inv,title);
        imageWidth=176;
        imageHeight=128+18*menu.rows;
        inventoryLabelY=23+18*menu.rows;
    }

    @Override public boolean keyPressed(int key, int scan, int modifiers) {
        var slot = getSlotUnderMouse();
        if (key == GLFW.GLFW_KEY_B && slot != null && slot.index < menu.capacity && menu.getCarried().isEmpty()) {
            PacketDistributor.sendToServer(menu.pocketCommand(slot.index, RingClick.Mode.TOGGLE));
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        var slot = getSlotUnderMouse();
        if (vertical != 0 && slot != null && menu.view(slot.index) != null && menu.view(slot.index).mixed()) {
            var mode = vertical < 0 ? RingClick.Mode.NEXT : RingClick.Mode.PREVIOUS;
            PacketDistributor.sendToServer(menu.pocketCommand(slot.index, mode));
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    @Override protected void slotClicked(Slot slot, int index, int button, ClickType action) {
        int target = slot == null ? index : slot.index;
        var click = menu.nextClick(target, button, action);
        menu.clicked(target, button, action, minecraft.player);
        PacketDistributor.sendToServer(click);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        var slot = getSlotUnderMouse();
        var view = slot == null ? null : menu.view(slot.index);
        if (view == null) renderTooltip(graphics, mouseX, mouseY);
        else {
            var lines = new ArrayList<Component>();
            if (view.mixed()) {
                lines.add(Component.translatable("ring.pocket.name"));
                lines.add(Component.translatable("ring.pocket.types", view.types(), RingPocket.MAX_TYPES));
            }
            if (view.types() > 0) {
                lines.add(Component.translatable("ring.pocket.entry", view.item().getHoverName(), view.quantity().toString()));
                if (view.mixed()) lines.add(Component.translatable("ring.pocket.selection", view.selected() + 1, view.types()));
            }
            lines.add(Component.translatable(view.mixed() && menu.excessPocket(slot.index)
                    ? "ring.pocket.withdraw_only" : "ring.pocket.use"));
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my) {
        int x=leftPos,y=topPos;
        DaoStyle.panel(g, x, y, imageWidth, imageHeight);
        for (var slot:menu.slots) {
            int sx=x+slot.x-1,sy=y+slot.y-1;
            boolean overflow=slot.index>=menu.capacity && slot.index<menu.visible;
            g.fill(sx,sy,sx+18,sy+18,overflow?0xff604b35:slot.index < menu.visible ? 0xff222e29 : 0xff1b2420);
            g.renderOutline(sx,sy,18,18,overflow?0xffc19462:slot.index < menu.visible ? DaoStyle.RULE : 0xff4a554c);
            var view = menu.view(slot.index);
            if (view != null) {
                if (view.mixed()) g.renderOutline(sx, sy, 18, 18, menu.excessPocket(slot.index) ? 0xffae7869 : 0xffd9b85d);
                if (view.item().isEmpty()) {
                    g.drawString(font, "+", sx+6, sy+5, 0xffd9b85d, false);
                } else {
                    g.renderItem(view.item(), sx+1, sy+1);
                    String count = view.quantity().toString();
                    g.renderItemDecorations(font, view.item(), sx+1, sy+1, count.length() > 3 ? "…" : count);
                }
            }
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my) {
        g.drawString(font,title,8,6,0xfff4dfb5,false);
        g.drawString(font,playerInventoryTitle,8,inventoryLabelY,0xffe6dbbd,false);
        var count=Component.translatable("ring.capacity",menu.capacity);
        g.drawString(font,count,imageWidth-8-font.width(count),6,DaoStyle.MUTED,false);
        g.drawString(font,Component.translatable("ring.pocket.hint", menu.designatedBefore(menu.capacity), menu.pocketLimit),
                8,imageHeight-13,DaoStyle.MUTED,false);
    }
}
