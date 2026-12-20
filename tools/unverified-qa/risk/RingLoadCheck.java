package com.example.examplemod.storage;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@EventBusSubscriber(modid=MODID)
public final class RingLoadCheck {
    private static int writes;
    @SubscribeEvent public static void saved(PlayerEvent.SaveToFile e) { writes++; }
    static void check(boolean ok,String message) { if(!ok)throw new AssertionError(message); }
    @SubscribeEvent public static void run(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if(!Files.exists(flag) || !Files.readString(flag).startsWith("load-"))return;
        var server=e.getServer();
        try {
            var players=new ArrayList<ServerPlayer>();
            boolean restart=Files.readString(flag).equals("load-read");
            for(int i=0;i<64;i++) {
                String name="RingQA"+i;
                var p=GameTestPlayers.join(server.overworld(),new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()),name));
                p.setGameMode(GameType.SURVIVAL);
                players.add(p);
                if(!restart) {
                    p.getInventory().setItem(9,StorageRings.TIDE_RING.toStack());
                    check(RingItem.open(p,9),"initial open");
                    p.containerMenu.getSlot(3).set(new ItemStack(Items.EMERALD,23));
                    p.closeContainer();
                }
            }
            var store=RingVaults.get(server);
            if(!restart){
                while(store.vaults.size()<1024){
                    var vault=store.new Vault();
                    for(int j=0;j<12;j++)vault.setItem(j,new ItemStack(Items.STONE,j+1));
                    store.vaults.put(UUID.randomUUID(),vault);
                }
                server.getPlayerList().saveAll();
                for(int dirty:new int[]{0,1,64})measure(server,players,dirty);
            }
            check(store.vaults.size()==1024 && !store.transactions.blocked,"store");
            Set<UUID> ids=new HashSet<>();
            for(var p:players){
                check(RingItem.open(p,9),"read");
                check(ids.add(p.getInventory().getItem(9).get(StorageRings.KEY.get()).id()),"shared");
                var item=p.containerMenu.getSlot(3).getItem();
                check(item.is(Items.EMERALD) && item.getCount()==23 && p.getInventory().countItem(Items.EMERALD)==0,"balance");
                p.closeContainer();
            }
            LOGGER.info("RISK_QA PASS load restart={} rings={} players={} emeralds={}",restart,store.vaults.size(),ids.size(),23*ids.size());
        }catch(Throwable err){LOGGER.error("RISK_QA FAIL",err);}finally{server.halt(false);}
    }
    static void measure(MinecraftServer server,List<ServerPlayer> players,int dirty){
        var times=new long[20];
        int total=0;
        for(int k=-4;k<times.length;k++) {
            for(int j=0;j<dirty;j++) {
                var p=players.get(j);
                check(RingItem.open(p,9),"edit");
                var slot=p.containerMenu.getSlot(3);
                if(k%2==0)p.getInventory().placeItemBackInInventory(slot.remove(7));
                else check(slot.safeInsert(p.getInventory().removeItem(p.getInventory().findSlotMatchingItem(Items.EMERALD.getDefaultInstance()),7)).isEmpty(),"deposit");
                p.closeContainer();
            }
            writes=0;
            long before=System.nanoTime();
            server.getPlayerList().saveAll();
            long elapsed=System.nanoTime()-before;
            check(!RingVaults.get(server).transactions.blocked,"write blocked");
            check(writes==players.size(),"duplicate player save");
            if(k>=0){ times[k]=elapsed/1000;total+=writes; }
        }
        Arrays.sort(times);
        LOGGER.info("RISK_QA PERF dirty={} writes={} p50us={} p95us={} maxus={} samples={}",dirty,total/20,times[9],times[18],times[19],Arrays.toString(times));
    }
}
