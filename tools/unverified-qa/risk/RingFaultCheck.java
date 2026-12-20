package com.example.examplemod.storage;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.nio.channels.FileChannel;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import static com.example.examplemod.storage.RingLoadCheck.check;

@EventBusSubscriber(modid=MODID)
public class RingFaultCheck {
    static boolean armed;
    @SubscribeEvent public static void saved(PlayerEvent.SaveToFile e){
        if(armed && Files.isRegularFile(Path.of("isolated-stage7-crash"))){
            System.out.println("STAGE7 INTERRUPT full cursor=12");System.out.flush();Runtime.getRuntime().halt(74);
        }
    }
    @SubscribeEvent public static void test(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if(!Files.exists(flag) || !Files.readString(flag).startsWith("fault-"))return;
        var mode=Files.readString(flag).substring(6);
        var server=e.getServer();
        try {
            var id=UUID.nameUUIDFromBytes("stage7-player-A".getBytes());
            var p=GameTestPlayers.join(server.overworld(),new GameProfile(id,"VerifyA"));
            var inv=p.getInventory();
            var store=RingVaults.get(server);
            var vault=Path.of("world/data/"+RingVaults.NAME+".dat");
            var pending=vault.resolveSibling(RingVaults.NAME+".pending");
            var file=Path.of("world/playerdata/"+id+".dat");
            if(mode.equals("blocked")){
                check(store.transactions.blocked && !RingItem.open(p,9),"must block");
            } else if(mode.equals("full-crash")){
                check(RingItem.open(p,9),"initial open");
                for(int i=0;i<36;i++)if(i!=9)inv.setItem(i,new ItemStack(Items.STONE,64));
                var menu=(RingMenu)p.containerMenu;
                menu.receive(new RingClick(menu.session,0,3,1,ClickType.PICKUP),p);
                check(menu.getCarried().getCount()==12 && menu.getSlot(3).getItem().getCount()==11,"split");
                armed=true;server.saveEverything(false,true,true);throw new AssertionError("no crash");
            } else if(mode.startsWith("full-")){
                if(!mode.equals("full-final")){
                    check(inv.getFreeSlot()<0 && inv.countItem(Items.EMERALD)==0 && !RingItem.open(p,9),"not held");
                    if(mode.equals("full-free"))inv.setItem(0,ItemStack.EMPTY);
                }
                if(!mode.equals("full-wait")){
                    check(RingItem.open(p,9) && inv.countItem(Items.EMERALD)==12 && p.containerMenu.getSlot(3).getItem().getCount()==11,"recovery");
                    p.closeContainer();
                }
                for(var entity:server.overworld().getAllEntities())if(entity instanceof ItemEntity drop)check(!drop.getItem().is(Items.EMERALD),"dropped");
            } else if(mode.equals("pre") || mode.equals("vault") || mode.equals("player")){
                var before=Files.readAllBytes(file);var old=Files.readAllBytes(vault);
                check(RingItem.open(p,9),"open");
                inv.placeItemBackInInventory(p.containerMenu.getSlot(3).remove(7));p.closeContainer();
                boolean pre=mode.equals("pre");
                if(pre)Files.createDirectory(pending);
                try(var lock=pre?null:FileChannel.open(mode.equals("player")?file:vault,StandardOpenOption.READ,com.sun.nio.file.ExtendedOpenOption.NOSHARE_DELETE)){
                    server.getPlayerList().saveAll();
                    check(store.transactions.blocked && RingTransactions.frozen(server,id) && !RingItem.open(p,9),"failed write not blocked");
                }finally{if(pre)Files.delete(pending);}
                check(Files.isRegularFile(pending)!=pre && Arrays.equals(old,Files.readAllBytes(vault)),"lost journal or changed vault");
                var after=Files.readAllBytes(file);
                check(Arrays.equals(before,after)!=mode.equals("vault"),"player file");
                inv.setItem(1,new ItemStack(Items.GOLD_INGOT,5));
                server.getPlayerList().saveAll();
                check(Arrays.equals(after,Files.readAllBytes(file)),"save overwrote evidence");
            } else {
                int bag=mode.equals("old")?0:7;
                check(RingItem.open(p,9) && inv.countItem(Items.EMERALD)==bag && p.containerMenu.getSlot(3).getItem().getCount()==23-bag && inv.countItem(Items.GOLD_INGOT)==0,"readback");
                p.closeContainer();
            }
            LOGGER.info("RISK_QA PASS {} bag={} blocked={} pending={}",mode,inv.countItem(Items.EMERALD),store.transactions.blocked,Files.exists(pending));
        }catch(Throwable err){LOGGER.error("RISK_QA FAIL",err);}finally{server.halt(false);}
    }
}
