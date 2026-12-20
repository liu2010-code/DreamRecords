package com.example.examplemod.storage;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Only compiled into a separate QA run. Interrupt only the marked, disposable server JVM. */
@EventBusSubscriber(modid=MODID)
public final class VaultCheck {
    private static boolean armed;
    private static final UUID A = UUID.nameUUIDFromBytes("stage7-player-A".getBytes());
    private static final UUID B = UUID.nameUUIDFromBytes("stage7-player-B".getBytes());
    private static UUID stopAfter = A;
    static void check(boolean ok,String why) { if (!ok) throw new AssertionError(why); }
    @SubscribeEvent public static void saved(PlayerEvent.SaveToFile e) {
        if (!armed || !e.getEntity().getUUID().equals(stopAfter)) return;
        armed=false;
        System.out.println("STAGE7 INTERRUPT after player "+(stopAfter.equals(A)?"A":"B")+" file replacement inside saveEverything");
        System.out.flush();
        Runtime.getRuntime().halt(74);
    }
    private static void interrupt(net.minecraft.server.MinecraftServer server) {
        check(Files.isRegularFile(Path.of("isolated-stage7-crash")),"no crash marker");
        armed=true;
        server.saveEverything(false,true,true);
        throw new AssertionError("did not stop");
    }
    @SubscribeEvent public static void test(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if (!Files.exists(flag)) return;
        var mode=Files.readString(flag);
        if (!mode.startsWith("ring-")) return;
        var server=e.getServer();
        try {
            var a=GameTestPlayers.join(server.overworld(),new GameProfile(A,"VerifyA"));
            var b=GameTestPlayers.join(server.overworld(),new GameProfile(B,"VerifyB"));
            a.setGameMode(GameType.SURVIVAL); b.setGameMode(GameType.SURVIVAL);
            if (mode.equals("ring-dual-crash") || mode.equals("ring-dual-read")) {
                if (mode.equals("ring-dual-crash")) {
                    b.getInventory().setItem(9,StorageRings.TIDE_RING.toStack());
                    check(RingItem.open(a,9) && RingItem.open(b,9),"two menus");
                    b.containerMenu.getSlot(3).set(new ItemStack(Items.DIAMOND,19));
                    a.getInventory().placeItemBackInInventory(a.containerMenu.getSlot(3).remove(7));
                    b.getInventory().placeItemBackInInventory(b.containerMenu.getSlot(3).remove(4));
                    LOGGER.info("STAGE7 SECOND {}",b.getInventory().getItem(9).get(StorageRings.KEY.get()).id());
                    interrupt(server);
                }
                check(RingItem.open(a,9) && RingItem.open(b,9),"reopen two menus");
                var first=a.getInventory().getItem(9).get(StorageRings.KEY.get()).id();
                var second=b.getInventory().getItem(9).get(StorageRings.KEY.get()).id();
                check(!first.equals(second),"shared key");
                for (ServerPlayer p : new ServerPlayer[]{a,b}) {
                    var cargo=p.containerMenu.getSlot(3).getItem();
                    check(p.getInventory().countItem(StorageRings.TIDE_RING.get())==1,"ring count");
                    check(cargo.is(p==a ? Items.EMERALD : Items.DIAMOND) && cargo.getCount()==(p==a?16:15),"dual vault");
                    check(p.getInventory().countItem(Items.EMERALD)==(p==a?7:0) && p.getInventory().countItem(Items.DIAMOND)==(p==a?0:4),"dual bag");
                    p.closeContainer();
                }
                LOGGER.info("STAGE7 DUAL PASS {} emeralds=7+16 {} diamonds=4+15",first,second);
                return;
            }
            if (mode.equals("ring-init")) {
                a.getInventory().setItem(9,StorageRings.TIDE_RING.toStack());
                check(RingItem.open(a,9),"initial open");
                a.containerMenu.getSlot(3).set(new ItemStack(Items.EMERALD,23));
                a.closeContainer();
            } else if (mode.equals("ring-cursor-crash")) {
                check(RingItem.open(a,9),"cursor open");
                var menu=(RingMenu)a.containerMenu;
                menu.receive(new RingClick(menu.session,0,3,1,net.minecraft.world.inventory.ClickType.PICKUP),a);
                check(menu.getCarried().getCount()==12 && menu.getSlot(3).getItem().getCount()==11,"split");
                LOGGER.info("STAGE7 SPLIT cursor=12 stored=11");
                interrupt(server);
            } else if (mode.equals("ring-deposit-crash")) {
                check(RingItem.open(a,9),"deposit open");
                var slot=a.containerMenu.getSlot(3);
                check(slot.getItem().getCount()==16 && a.getInventory().countItem(Items.EMERALD)==7,"deposit start");
                int index=a.getInventory().findSlotMatchingItem(Items.EMERALD.getDefaultInstance());
                var amount=a.getInventory().removeItem(index,7);
                check(slot.safeInsert(amount).isEmpty() && slot.getItem().getCount()==23,"deposit");
                a.closeContainer();
                interrupt(server);
            } else if (mode.equals("ring-crash") || mode.equals("ring-transfer") || mode.startsWith("ring-handoff-")) {
                check(RingItem.open(a,9),"checkpoint open");
                check(a.containerMenu.getSlot(3).getItem().getCount()==23,"initial balance");
                a.getInventory().placeItemBackInInventory(a.containerMenu.getSlot(3).remove(7));
                a.closeContainer();
                check(a.getInventory().countItem(Items.EMERALD)==7,"withdraw");
                if (mode.equals("ring-crash")) interrupt(server);
                b.getInventory().setItem(9,a.getInventory().removeItemNoUpdate(9));
                check(!RingItem.open(a,9),"old holder still has ring");
                if (mode.equals("ring-handoff-both")) stopAfter=B;
                if (mode.startsWith("ring-handoff-")) interrupt(server);
            }
            check(a.getInventory().countItem(StorageRings.TIDE_RING.get())+b.getInventory().countItem(StorageRings.TIDE_RING.get())==1,"ring count");
            int bags=0, holders=0, stored=-1;
            for (ServerPlayer p : new ServerPlayer[]{a,b}) {
                int balance=p.getInventory().countItem(Items.EMERALD);
                bags+=balance;
                var ring=p.getInventory().getItem(9);
                if (!ring.is(StorageRings.TIDE_RING.get())) continue;
                holders++;
                var key=ring.get(StorageRings.KEY.get());
                boolean opened=RingItem.open(p,9);
                if (opened) {
                    var cargo=p.containerMenu.getSlot(3).getItem();
                    check(cargo.is(Items.EMERALD),"wrong cargo");
                    stored=cargo.getCount();p.closeContainer();
                } else check(!RingItem.open(p,9) && key.equals(ring.get(StorageRings.KEY.get())),"reopened or rebound");
                LOGGER.info("STAGE7 HOLDER {} uuid={} bound={} opened={}",p.getScoreboardName(),key.id(),key.authoritative(),opened);
            }
            LOGGER.info("STAGE7 BALANCE {} holders={} bagA={} bagB={} stored={} total={}",mode,holders,a.getInventory().countItem(Items.EMERALD),b.getInventory().countItem(Items.EMERALD),stored,stored<0?-1:bags+stored);
        } catch(Throwable t) {LOGGER.error("STAGE7 ERROR",t);} finally {server.halt(false);}
    }
}
