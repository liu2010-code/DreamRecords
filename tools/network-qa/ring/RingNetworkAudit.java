package com.example.examplemod.storage;

import com.example.examplemod.DreamGate;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID)
public final class RingNetworkAudit {
    private static int stage, ticks, travelTicks, joinedAt, arrivals;
    private static ItemStack ring;
    private static final long[] samples = new long[600];
    private static void check(boolean ok, String msg) { if (!ok) throw new AssertionError(msg); }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        var server=e.getServer();
        if (stage==4) { if (server.getPlayerCount()==0 || ++ticks>joinedAt+400) server.halt(false); return; }
        var a=server.getPlayerList().getPlayerByName("LanA");
        var b=server.getPlayerList().getPlayerByName("LanB");
        try {
            check(++ticks<12000, "client timeout");
            if (a==null || b==null) return;
            if (stage==0) {
                for (var player : new ServerPlayer[]{a,b}) {
                    player.getInventory().clearContent();
                    player.setGameMode(GameType.SURVIVAL);
                }
                ring=StorageRings.item(0).getDefaultInstance();
                a.getInventory().setItem(0,ring);
                a.getInventory().setItem(9,new ItemStack(Items.EMERALD,37));
                check(RingItem.open(a,0), "sender menu");
                stage=1;
            } else if (stage==1 && a.getInventory().countItem(Items.EMERALD)==0) {
                check(a.containerMenu.getSlot(0).getItem().getCount()==37, "sender deposit");
                a.closeContainer();
                var dropped=new ItemEntity(b.level(),b.getX(),b.getY(),b.getZ(),a.getInventory().removeItemNoUpdate(0));
                dropped.setNoPickUpDelay();
                b.level().addFreshEntity(dropped);
                dropped.playerTouch(b);
                check(dropped.isRemoved() && RingItem.open(b,0), "pickup and receiver menu");
                stage=2;
            } else if (stage==2 && b.getInventory().countItem(Items.EMERALD)==37) {
                check(b.containerMenu.getSlot(0).getItem().isEmpty() && a.getInventory().countItem(Items.EMERALD)==0, "transfer total");
                b.closeContainer();
                LOGGER.info("RING_NETWORK_QA transferred 37 emeralds, one ring, two clients");
                stage=3;
            } else if (stage==3) {
                var level=server.getLevel(DreamGate.DREAM);
                if (travelTicks%100==0) {
                    for (var player : new ServerPlayer[]{a,b}) {
                        var pos=new BlockPos(16000+travelTicks/100*32,280,player==a?12000:12400);
                        level.getChunk(pos);
                        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
                        player.teleportTo(level,pos.getX()+.5,pos.getY(),pos.getZ()+.5,Set.of(),0,0);
                        check(player.serverLevel()==level && player.blockPosition().equals(pos),"travel");
                        arrivals++;
                    }
                }
                samples[travelTicks%600]=server.getTickTimesNanos()[Math.floorMod(server.getTickCount()-1,100)];
                if (++travelTicks%600==0) {
                    var sorted=samples.clone();
                    Arrays.sort(sorted);
                    LOGGER.info("NETWORK_TRAVEL_QA ticks={} arrivals={} p95_ms={} max_ms={} heap_used_MiB={}",travelTicks,arrivals,
                        sorted[569]/1e6,sorted[599]/1e6,ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()>>20);
                }
                if (travelTicks==2400) {
                    check(arrivals==48 && b.getInventory().countItem(Items.EMERALD)==37, "final travel inventory");
                    check(RingItem.open(b,0) && b.containerMenu.getSlot(0).getItem().isEmpty(),"final vault");
                    b.closeContainer();
                    LOGGER.info("RING_NETWORK_QA PASS");
                    for (var p:new ServerPlayer[]{a,b}) p.sendSystemMessage(Component.literal("RING_NETWORK_QA PASS"));
                    joinedAt=ticks;
                    stage=4;
                }
            }
        } catch(Throwable t) { LOGGER.error("RING_NETWORK_QA FAIL",t); server.halt(false); }
    }
}
