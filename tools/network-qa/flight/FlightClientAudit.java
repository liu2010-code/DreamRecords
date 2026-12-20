package com.example.examplemod.gametest;

import com.example.examplemod.cultivation.RealmCombat;
import com.example.examplemod.cultivation.SwordFlight;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="dreamingofvisitingcoraltrees",value=Dist.CLIENT)
public final class FlightClientAudit {
    private static boolean observed, landSent, connected;
    private static int ticks;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) throws Exception {
        var mc=Minecraft.getInstance();
        if (++ticks>6000 || (connected && mc.player==null)) { mc.stop(); return; }
        if (mc.player==null) return;
        connected=true;
        boolean rider=mc.player.getGameProfile().getName().equals("LanA");
        if (rider && !landSent && !mc.player.isPassenger() && mc.player.onGround() && ticks%20==0
                && mc.player.getMainHandItem().is(RealmCombat.FLYING_SWORD.get())) {
            mc.player.setYRot(0);
            mc.player.setXRot(0);
            mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);
        }
        var pilot=mc.level.players().stream().filter(p->p.getGameProfile().getName().equals("LanA")).findFirst().orElse(null);
        if (pilot==null || !(pilot.getVehicle() instanceof SwordFlight) || pilot.getZ()<13032) return;
        if (!observed) {
            Files.writeString(Path.of("flight-result.txt"), "PASS synchronized mounted rider across chunks at " + pilot.blockPosition());
            observed=true;
        }
        if (rider && !landSent && pilot.getZ()>13036) {
            mc.player.connection.sendCommand("cultivation land");
            landSent=true;
        }
    }
}
