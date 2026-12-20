package com.example.examplemod.quest;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.DreamGate;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.heritage.*;
import com.example.examplemod.mineral.DreamMinerals;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Run in a dedicated disposable save; a second run verifies the same four signed player files. */
@EventBusSubscriber(modid=MODID)
public final class VoyageAudit {
    static void check(boolean ok,String why) { if (!ok) throw new AssertionError(why); }
    static ServerPlayer join(MinecraftServer server,String name) {
        return GameTestPlayers.join(server.overworld(),new GameProfile(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)),name));
    }
    static ServerPlayer relog(ServerPlayer p) {
        var server=p.server; var profile=p.getGameProfile();
        server.getPlayerList().remove(p);
        return GameTestPlayers.join(server.overworld(),profile);
    }
    static void stand(ServerPlayer p, Place place) {
        ServerLevel level = place.anchor != null ? p.server.overworld() : p.server.getLevel(DreamGate.DREAM);
        BlockPos spot;
        if (place.anchor != null) {
            // Use the already ticking spawn area so guide entities are queryable at server startup.
            var spawn = level.getSharedSpawnPos();
            spot = new BlockPos(spawn.getX() + 12 * place.anchor.ordinal(),
                    Math.min(level.getMaxBuildHeight() - 3, Math.max(177, spawn.getY() + 8)), spawn.getZ());
            level.getChunk(spot);
            level.setBlockAndUpdate(spot.below(),Blocks.STONE.defaultBlockState());
            if (level.getEntitiesOfClass(SiteGuide.class,new net.minecraft.world.phys.AABB(spot).inflate(5),g -> g.site==place.anchor).isEmpty()) {
                var guide=SiteGuide.GUIDES.get(place.anchor).get().create(level);
                guide.moveTo(spot.getX()+1.5,spot.getY(),spot.getZ()+.5);
                level.addFreshEntity(guide);
            }
        } else {
            level.getChunk(new BlockPos(place.x,70,place.z));
            spot=place.point(level);
        }
        var safe=StoryTravel.landing(p,level,spot);
        check(safe!=null,"no safe ground " + place + " " + spot);
        p.teleportTo(level,safe.x,safe.y,safe.z,Set.of(),0,0);
        p.setOnGround(true);
        check(place.near(p),"out of reach on safe ground: " + place + " " + safe + " objective " + spot);
    }
    static void act(ServerPlayer p,String id,String step,String answer) {
        String command="mengxu act "+id+" "+step+" "+answer;
        try {
            check(p.server.getCommands().getDispatcher().execute(command,p.createCommandSourceStack())==1,command);
        } catch(com.mojang.brigadier.exceptions.CommandSyntaxException ex) { throw new AssertionError(command,ex); }
    }
    static void travel(ServerPlayer p) {
        p.setOnGround(true);
        check(StoryTravel.travel(p,Ledger.of(p)),"travel");
    }
    static void input(ServerPlayer p,TrialMenu menu,int key) {
        check(menu.clickMenuButton(p,menu.buttonId(key)),"trial input " + menu.trial() + " " + key);
    }
    static void solve(ServerPlayer p, TrialMenu menu) {
        var trial=menu.trial();
        for (int n=0; n<12 && p.containerMenu==menu;n++) {
            if (trial.mode==SceneTrial.Mode.ALIGN && menu.offset()!=0)
                input(p,menu,menu.offset()>0 ? 0 : 1);
            else input(p,menu,trial.expected(menu.stage()));
        }
        check(p.containerMenu!=menu,"trial did not finish " + trial);
    }
    static void runQuest(ServerPlayer p,String id,String master,String ending) {
        var b=Ledger.of(p); var q=Story.ALL.get(id);
        while (!b.done(id)) {
            var s=b.current(q);
            check(s!=null,"locked "+id);
            stand(p,s.place());
            String r=s.replies().stream().filter(a->a.retry().isEmpty()).findFirst().orElseThrow().id();
            if (s.id().equals("master")) r=master;
            if (id.equals("M05") && s.id().equals("master")) {
                act(p,id,s.id(),"try_"+master);
                solve(p,(TrialMenu)p.containerMenu);
                check(b.current(q)==s && b.choice(id,"master").isEmpty(),"practice signed a master");
            }
            if (id.equals("M03") && s.id().equals("voices")) {
                check(!StoryActions.act(p,id,s.id(),"do"),"early eighteenth reply");
                for(int i=0;i<18;i++) StoryJournal.ferryVoice(p,b);
            }
            if (id.equals("M15") && s.id().equals("plan")) {
                if (!ending.equals("e3")) check(!StoryActions.act(p,id,s.id(),"e3"),"unearned E3");
                r=ending;
            }
            if (id.equals("M15") && s.id().equals("sign")) {
                check(!StoryActions.act(p,id,s.id(),"confirm_" + (ending.equals("e1")?"e2":"e1")),"stale signature");
                r="confirm_"+ending;
            }
            if (id.equals("M03") && s.id().equals("thread")) p.setItemInHand(InteractionHand.MAIN_HAND,
                    p.getInventory().removeItemNoUpdate(p.getInventory().findSlotMatchingItem(new ItemStack(DreamMinerals.HOLDFAST_RING.get()))));
            if (id.equals("M13") && s.id().equals("bridge") && master.equals("tianyan")) r="winch";
            act(p,id,s.id(),id.equals("M14") ? "observe" : r);
            if (p.containerMenu instanceof TrialMenu menu) {
                check(b.current(q)==s,"opening completed trial");
                if (id.equals("M03") && s.id().equals("sleeve")) {
                    input(p,menu,2);
                    check(menu.retry() && menu.stage()==0,"wrong stitch progressed");
                    int stale=menu.buttonId(0);
                    input(p,menu,0);
                    check(!menu.clickMenuButton(p,stale),"stale stitch progressed");
                    check(!menu.clickMenuButton(p.server.getPlayerList().getPlayerByName(p.getScoreboardName().equals("VoyageA")?"VoyageB":"VoyageA"),menu.buttonId(1)),"foreign needle");
                    p.closeContainer();
                    act(p,id,s.id(),r);
                    menu=(TrialMenu)p.containerMenu;
                    check(menu.stage()==1,"lost stitch on reopen");
                }
                if (id.equals("M14")) {
                    input(p,menu,0);
                    input(p,menu,1-menu.trial().expected(1));
                    check(menu.retry() && menu.stage()==1 && b.current(q)==s,"wrong wave advanced");
                }
                solve(p,menu);
                check(b.current(q)!=s,"solved trial did not advance " + id);
            }
        }
    }
    @SubscribeEvent public static void run(ServerStartedEvent e) {
        if (NaturalAnchorAudit.enabled()) return;
        var server=e.getServer();
        try {
            var a=join(server,"VoyageA"); var b=join(server,"VoyageB");
            var c=join(server,"VoyageC"); var d=join(server,"VoyageD");
            if (Ledger.of(a).done("M15")) {
                for (var p:List.of(a,b,c,d)) {
                    check(Ledger.of(p).done("M15") && !Ledger.of(p).tag.getString("signature").isEmpty(),"restart lost signature");
                    check(p.getInventory().countItem(DreamMinerals.HOLDFAST_RING.get())==1,"restart lost ring");
                }
                check(Ledger.of(c).done("H03") && !Ledger.of(a).done("H03"),"restart crossed players");
                LOGGER.info("VOYAGE_QA PASS restart");
                return;
            }
            Journal.explore(b,Landmark.GUANDI); Journal.mark(b,Landmark.GUANDI,"rewarded");
            var entrySites = List.of(Place.GUARD, Place.MONK, Place.MERCHANT, Place.WATCHER);
            var entrants = List.of(a,b,c,d);
            for (int i=0; i<entrants.size(); i++) {
                var p=entrants.get(i);
                var entry=entrySites.get(i);
                stand(p,entry);
                StoryJournal.anchor(p,entry.anchor);
                act(p,"M01","turn","do");
                check(!StoryActions.act(p,"M01","rubbing","main"),"wrong evidence");
                act(p,"M01","rubbing","tail");
                check(!StoryActions.act(p,"M01","rubbing","tail"),"double credit");
                travel(p);
            }
            var board=server.getScoreboard();
            var team=board.addPlayerTeam("voyagers");
            for(var p:List.of(a,b,c)) { board.addPlayerToTeam(p.getScoreboardName(),team); stand(p,Place.ROPE1); }
            Ledger.of(a).tag.putBoolean("together",true); Ledger.of(b).tag.putBoolean("together",true);
            act(a,"M02","first","do");
            check(Ledger.of(b).tag.getString("M02").equals("second") && Ledger.of(c).tag.getString("M02").isEmpty(),"team consent");
            for (var p:List.of(a,b,c,d)) runQuest(p,"M02","taixu","e1");
            a=relog(a);
            check(Ledger.of(a).done("M02") && !StoryJournal.borrowed(Ledger.of(a)),"relog before loan");
            stand(a,Place.LAMP); act(a,"M03","borrow","do");
            var ring=a.getInventory().removeItemNoUpdate(a.getInventory().findSlotMatchingItem(new ItemStack(DreamMinerals.HOLDFAST_RING.get())));
            a.setItemInHand(InteractionHand.MAIN_HAND,ring);
            ring.use(a.level(),a,InteractionHand.MAIN_HAND);
            a.containerMenu.getSlot(7).set(new ItemStack(Items.AMETHYST_SHARD,3));
            a.closeContainer();
            a=relog(a);
            check(StoryJournal.borrowed(Ledger.of(a)) && a.getInventory().countItem(DreamMinerals.HOLDFAST_RING.get())==1,"relog after loan");
            a=server.getPlayerList().respawn(a,false,net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            // The vanilla PERFORM_RESPAWN packet handler assigns the returned player to the connection.
            a.connection.player=a;
            check(StoryJournal.borrowed(Ledger.of(a)) && Ledger.of(a).done("M02"),"death reset personal story");
            stand(a,Place.LAMP);
            check(StoryActions.giveRing(a),"replacement");
            ring=a.getInventory().removeItemNoUpdate(a.getInventory().findSlotMatchingItem(new ItemStack(DreamMinerals.HOLDFAST_RING.get())));
            a.setItemInHand(InteractionHand.MAIN_HAND,ring);
            ring.use(a.level(),a,InteractionHand.MAIN_HAND);
            check(a.containerMenu.getSlot(7).getItem().getCount()==3,"lost personal hold");
            a.closeContainer();
            var players=List.of(a,b,c,d);
            var masters=List.of("taixu","danxia","xuanwu","tianyan");
            var endings=List.of("e1","e2","e3","e1");
            for(int i=0;i<4;i++) {
                var p=players.get(i);
                runQuest(p,"M03",masters.get(i),endings.get(i));
                stand(p,Place.LAMP); travel(p);
                check(p.level().dimension()==Level.OVERWORLD && entrySites.get(i).near(p),"wake to entry");
                travel(p); check(Place.LAMP.near(p),"return to ferry");
                for(int n=4;n<=14;n++) runQuest(p,String.format(Locale.ROOT,"M%02d",n),masters.get(i),endings.get(i));
                if(i==2) for(String id:Story.ALL.keySet()) if(!id.startsWith("M")) runQuest(p,id,masters.get(i),endings.get(i));
                stand(p,Place.SEAT); act(p,"M15","plan","e2");
                StoryActions.act(p,"M15","sign","leave");
                check(!Ledger.of(p).done("M15") && !StoryActions.act(p,"M15","sign","confirm_e2"),"withdraw");
                runQuest(p,"M15",masters.get(i),endings.get(i));
                check(!StoryActions.act(p,"M15","sign","confirm_"+endings.get(i)),"duplicate ending");
                travel(p); travel(p);
                check(p.level().dimension()==DreamGate.DREAM,"postgame travel");
            }
            check(Ledger.of(a).choice("M15","plan").equals("e1") && Ledger.of(b).choice("M15","plan").equals("e2"),"personal ending");
            LOGGER.info("VOYAGE_QA PASS four masters, three endings, two-player opt-in, old journal, re-login, continued travel");
        } catch(Throwable t) { LOGGER.error("VOYAGE_QA FAIL",t); }
        finally { server.halt(false); }
    }
}

