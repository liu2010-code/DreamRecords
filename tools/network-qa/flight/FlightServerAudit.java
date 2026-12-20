package com.example.examplemod.gametest;

import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.cultivation.RealmCombat;
import com.example.examplemod.cultivation.SwordFlight;
import com.example.examplemod.storage.RingItem;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID)
public final class FlightServerAudit {
    private static int ticks, stage;
    private static void check(boolean ok,String what) { if (!ok) throw new AssertionError(what); }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        var server=e.getServer();
        try {
            check(++ticks<3600,"flight timeout, stage "+stage);
            var a=server.getPlayerList().getPlayerByName("LanA");
            var b=server.getPlayerList().getPlayerByName("LanB");
            if (a==null || b==null) return;
            var level=server.getLevel(DreamGate.DREAM);
            if (stage==0) {
                check(a.level()==level && b.level()==level && b.getInventory().countItem(Items.EMERALD)==37
                        && a.getInventory().countItem(Items.EMERALD)==0 && RingItem.open(b,0)
                        && b.containerMenu.getSlot(0).getItem().isEmpty(),"reconnected inventories");
                b.closeContainer();
                for (int z=0; z<60; z++) for (int x=0; x<4; x++)
                    level.setBlockAndUpdate(new BlockPos(18000+x,279,13000+z),Blocks.STONE.defaultBlockState());
                a.teleportTo(level,18001.5,280,13001.5,Set.of(),0,0);
                b.teleportTo(level,18003.5,280,13018.5,Set.of(),180,0);
                while (Cultivation.get(a).rank().index()<6) {
                    Cultivation.awardExperience(a,100000);
                    Cultivation.restoreQi(a,10000);
                    check(Cultivation.breakthrough(a)==Cultivation.Result.SUCCESS,"setup rank");
                }
                Cultivation.restoreQi(a,10000);
                a.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
                LOGGER.info("FLIGHT_NETWORK_QA verified reconnected inventory and vault");
                stage=1;
            } else if (stage==1 && a.getVehicle() instanceof SwordFlight && a.getZ()>13032) {
                stage=2;
            } else if (stage==2 && !a.isPassenger() && a.onGround()) {
                check(a.getZ()>13032 && a.getY()>=279,"safe landing");
                LOGGER.info("FLIGHT_NETWORK_QA PASS landing at {}",a.blockPosition());
                // Exercise a normal dedicated stop on the same tick as a cross-dimensional teleport.
                var spawn=server.overworld().getSharedSpawnPos();
                a.teleportTo(server.overworld(),spawn.getX()+.5,spawn.getY()+1,spawn.getZ()+.5,Set.of(),0,0);
                stage=3;
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),"stop");
            }
        } catch (Throwable t) { LOGGER.error("FLIGHT_NETWORK_QA FAIL",t); server.halt(false); }
    }
}
