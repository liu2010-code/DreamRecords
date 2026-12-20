package com.example.examplemod.storage;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.cultivation.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** In-process connection callbacks only, without transport emulation. */
@EventBusSubscriber(modid=MODID)
public final class RelogCheck {
    private static void check(boolean ok,String why) {if(!ok)throw new AssertionError(why);}
    @SubscribeEvent public static void start(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if(!Files.exists(flag)||!Files.readString(flag).equals("relog"))return;
        test(e.getServer());
    }
    @SubscribeEvent public static void loaded(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) throws Exception {
        if(e.getServer().getTickCount()!=40)return;
        var flag=Path.of("stage7-mode");
        if(!Files.exists(flag)||!Files.readString(flag).equals("relog-restart"))return;
        test(e.getServer());
    }
    private static void test(net.minecraft.server.MinecraftServer server) throws Exception {
        var flag=Path.of("stage7-mode");
        if(!Files.exists(flag)||!Files.readString(flag).startsWith("relog"))return;
        var level=server.overworld(); var players=server.getPlayerList();
        try {
            var pa=new GameProfile(UUID.nameUUIDFromBytes("qa7-store".getBytes()),"QaStore");
            var pb=new GameProfile(UUID.nameUUIDFromBytes("qa7-fly".getBytes()),"QaFly");
            var a=GameTestPlayers.join(level,pa);var b=GameTestPlayers.join(level,pb);
            if (Files.readString(flag).equals("relog")) {
                a.setGameMode(GameType.SURVIVAL);b.setGameMode(GameType.SURVIVAL);
                a.getInventory().setItem(9,StorageRings.TIDE_RING.toStack());
                check(RingItem.open(a,9),"open");
                var menu=(RingMenu)a.containerMenu;
                menu.getSlot(3).set(new ItemStack(Items.EMERALD,23));
                menu.receive(new RingClick(menu.session,0,3,1,ClickType.PICKUP),a);
                check(menu.getCarried().getCount()==12 && menu.getSlot(3).getItem().getCount()==11,"cursor split");
                LOGGER.info("STAGE7 SPLIT cursor=12 stored=11");
                Cultivation.awardExperience(b,1000);
                for(int i=0;i<3;i++) {Cultivation.restoreQi(b,999);check(Cultivation.breakthrough(b)==Cultivation.Result.SUCCESS,"rank");}
                var floor=level.getSharedSpawnPos().atY(239);level.setBlockAndUpdate(floor,Blocks.STONE.defaultBlockState());
                b.moveTo(floor.getX()+.5,240,floor.getZ()+.5,0,0);b.setOnGround(true);
                b.setItemInHand(InteractionHand.MAIN_HAND,RealmCombat.FLYING_SWORD.toStack());
                Cultivation.restoreQi(b,999);check(SwordFlight.toggle(b),"takeoff");
                var flight=(SwordFlight)b.getVehicle();
                for(int i=0;i<5;i++) {flight.tickCount++;flight.tick();}
                check(flight.getY()>240.12 && b.isPassenger(),"flying");
                var reason=new net.minecraft.network.DisconnectionDetails(net.minecraft.network.chat.Component.literal("QA"));
                for(int i=0;i<36;i++) if(i!=9)a.getInventory().setItem(i,new ItemStack(Items.STONE,64));
                server.saveEverything(false,true,true);
                check(menu.getCarried().getCount()==12,"autosave changed cursor");
                a.connection.onDisconnect(reason);b.connection.onDisconnect(reason);
                LOGGER.info("STAGE7 AFTER cursor={} bag={}",menu.getCarried().getCount(),a.getInventory().countItem(Items.EMERALD));
                if(!flight.isRemoved())flight.tick();
                LOGGER.info("STAGE7 LOGOUT flightRemoved={} menuLive={}",flight.isRemoved(),menu.live());
                check(flight.isRemoved()&&!menu.live(),"cleanup");
                a=GameTestPlayers.join(level,pa);b=GameTestPlayers.join(level,pb);
                check(a.getInventory().countItem(Items.EMERALD)==0 && !RingItem.open(a,9),"full inventory must defer delivery");
                a.connection.onDisconnect(reason);
                a=GameTestPlayers.join(level,pa);
                check(!RingTransactions.returnCursor(a),"second logout must retain pending cursor");
                a.getInventory().setItem(2,new ItemStack(Items.EMERALD,60));
                check(!RingTransactions.returnCursor(a) && a.getInventory().countItem(Items.EMERALD)==64,"partial delivery");
                a.getInventory().getItem(2).shrink(60);
                check(RingTransactions.returnCursor(a) && RingTransactions.returnCursor(a) && a.getInventory().countItem(Items.EMERALD)==12,"deliver remainder exactly once");
                LOGGER.info("STAGE7 FULL rejected open, second disconnect, partial 4 + remainder 8, repeated delivery ignored");
            }
            check(RingItem.open(a,9),"reopen");
            int stored=a.containerMenu.getSlot(3).getItem().getCount();int bag=a.getInventory().countItem(Items.EMERALD);
            int swords=b.getInventory().countItem(RealmCombat.FLYING_SWORD.get());
            LOGGER.info("STAGE7 REJOIN {} stored={} bag={} otherBag={} swords={} mounted={}",Files.readString(flag),stored,bag,b.getInventory().countItem(Items.EMERALD),swords,b.isPassenger());
            int drops=0;
            for (var entity:level.getAllEntities()) if(entity instanceof net.minecraft.world.entity.item.ItemEntity drop && drop.getItem().is(Items.EMERALD)) drops+=drop.getItem().getCount();
            LOGGER.info("STAGE7 RECOUNT drops={} total={}",drops,drops+stored+bag);
            check(stored==11 && bag==12 && drops==0 && b.getInventory().countItem(Items.EMERALD)==0 && swords==1 && !b.isPassenger(),"balance");
            a.closeContainer();players.remove(a);players.remove(b);
            LOGGER.info("STAGE7 RELOG PASS");
        }catch(Throwable t){LOGGER.error("STAGE7 ERROR",t);}finally{server.halt(false);}
    }
}
