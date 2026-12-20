package com.example.examplemod.storage;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid="dreamingofvisitingcoraltrees", value=Dist.CLIENT)
public final class RingClientAudit {
    private static int ticks;
    private static boolean clicked;
    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System e) throws Exception {
        if (e.getMessage().getString().equals("RING_NETWORK_QA PASS") && clicked) {
            Files.writeString(Path.of("result.txt"), "PASS ring click, server reconciliation and two-player travel");
            Minecraft.getInstance().stop();
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws Exception {
        var mc = Minecraft.getInstance();
        if (++ticks > 12000) {
            Files.writeString(Path.of("result.txt"), "FAIL timeout");
            mc.stop();
        }
        if (clicked || mc.player == null || !(mc.player.containerMenu instanceof RingMenu menu)) return;
        int index = mc.player.getGameProfile().getName().equals("LanA") ? menu.visible : 0;
        if (!menu.getSlot(index).getItem().is(Items.EMERALD)) return;
        var click = menu.nextClick(index, 0, ClickType.QUICK_MOVE);
        menu.clicked(index, 0, ClickType.QUICK_MOVE, mc.player);
        PacketDistributor.sendToServer(click);
        clicked = true;
    }
}
