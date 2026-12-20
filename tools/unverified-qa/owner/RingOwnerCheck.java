package com.example.examplemod.storage;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid=MODID,value=Dist.CLIENT)
public class RingOwnerCheck {
    static volatile boolean armed,done;
    static int ticks,state;
    static void check(boolean ok,String why) {if(!ok)throw new AssertionError(why);}
    @SubscribeEvent public static void save(PlayerEvent.SaveToFile event) {
        if(armed && Files.isRegularFile(Path.of("owner-crash"))) {
            System.out.println("OWNER_QA INTERRUPT owner file replaced");System.out.flush();Runtime.getRuntime().halt(74);
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws Exception {
        var mc=Minecraft.getInstance();
        if(!Files.isRegularFile(Path.of("owner-mode")))return;
        if(done || ++ticks>2400){if(!done)LOGGER.error("OWNER_QA FAIL timeout {} {}",state,mc.screen);mc.stop();return;}
        if(mc.screen instanceof BackupConfirmScreen confirm)for(var w:confirm.children())
            if(w instanceof Button b && b.getMessage().equals(Component.translatable("selectWorld.backupJoinSkipButton"))){b.onPress();return;}
        var server=mc.getSingleplayerServer();
        if(mc.player==null || server==null || mc.level==null)return;
        var id=mc.player.getUUID();
        var mode=Files.readString(Path.of("owner-mode"));
        if(state==0 && mc.screen==null){
            state=1;
            server.execute(()->{
                try {
                    var p=server.getPlayerList().getPlayer(id);
                    check(server.isSingleplayerOwner(p.getGameProfile()),"wrong owner");
                    if(mode.equals("init")){
                        p.setGameMode(GameType.SURVIVAL);
                        p.getInventory().setItem(9,StorageRings.TIDE_RING.toStack());
                        check(RingItem.open(p,9),"initial open");
                        p.containerMenu.getSlot(3).set(new ItemStack(Items.EMERALD,23));
                        p.closeContainer();
                        server.saveEverything(false,true,true);
                        server.saveEverything(false,true,true);
                    }
                    check(RingItem.open(p,9),"open");
                    var uuid=p.getInventory().getItem(9).get(StorageRings.KEY.get()).id();
                    if(mode.equals("init"))Files.writeString(Path.of("key.txt"),uuid.toString());
                    check(Files.readString(Path.of("key.txt")).equals(uuid.toString()),"uuid");
                    LOGGER.info("OWNER_QA owner={} key={} mode={}",id,uuid,mode);
                } catch(Throwable t){LOGGER.error("OWNER_QA FAIL",t);done=true;}
            });
        } else if(state==1 && mc.screen instanceof RingScreen screen) {
            var menu=screen.getMenu();
            boolean read=mode.startsWith("read");
            if(menu.getSlot(3).getItem().getCount()!=(read?11:23))return;
            if(mc.player.getInventory().countItem(Items.EMERALD)!=(read?12:0))return;
            if(mode.equals("crash") || mode.equals("write-failure")){
                screen.slotClicked(menu.getSlot(3),3,1,net.minecraft.world.inventory.ClickType.PICKUP);
                state=2;
            }else{
                state=3;
                server.execute(()->{
                    try {
                        var p=server.getPlayerList().getPlayer(id);
                        check(p.getInventory().countItem(StorageRings.TIDE_RING.get())==1,"ring");
                        var cargo=p.containerMenu.getSlot(3).getItem();
                        check(cargo.is(Items.EMERALD) && cargo.getCount()==(read?11:23) && p.getInventory().countItem(Items.EMERALD)==(read?12:0),"balance");
                        p.closeContainer();server.saveEverything(false,true,true);
                        LOGGER.info("OWNER_QA PASS {} client+server bag={} vault={}",mode,read?12:0,read?11:23);
                    }catch(Throwable t){LOGGER.error("OWNER_QA FAIL",t);}finally{done=true;}
                });
            }
        } else if(state==2 && mc.player.containerMenu.getCarried().getCount()==12){
            state=3;
            server.execute(()->{
                try {
                    var p=server.getPlayerList().getPlayer(id);
                    check(p.containerMenu.getCarried().getCount()==12 && p.containerMenu.getSlot(3).getItem().getCount()==11,"server split");
                    LOGGER.info("OWNER_QA split cursor=12 vault=11");
                    var root=server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
                    if(mode.equals("write-failure")) {
                        var pending=root.resolve("data/"+RingVaults.NAME+".pending");
                        Files.createDirectory(pending);
                        try { server.saveEverything(false,true,true); } finally { Files.delete(pending); }
                        check(RingTransactions.frozen(server,id) && server.getPlayerList().getSingleplayerData()==null,"owner not protected");
                        LOGGER.info("OWNER_QA PASS write-failure frozen=true");
                        done=true;
                        return;
                    }
                    Files.copy(root.resolve("level.dat"),Path.of("before-click-level.dat"));
                    armed=true;server.saveEverything(false,true,true);throw new AssertionError("not interrupted");
                }catch(Throwable t){LOGGER.error("OWNER_QA FAIL",t);done=true;}
            });
        }
    }
}
