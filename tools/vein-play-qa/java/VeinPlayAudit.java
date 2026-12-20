package com.example.examplemod.arts;

import com.example.examplemod.DreamGate;
import com.example.examplemod.exploration.ExpeditionItems;
import com.example.examplemod.exploration.MedicinePatch;
import com.example.examplemod.exploration.Sanctuary;
import com.example.examplemod.sect.Sect;
import com.example.examplemod.sect.SectRecords;
import net.minecraft.util.RandomSource;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.worldgen.dream.SpiritVein;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

/** Server-only integration harness, compiled only via tools/vein-play-qa/init.gradle. */
@EventBusSubscriber(modid = MODID)
public final class VeinPlayAudit {
    private static final BlockPos A = new BlockPos(-55,48,-83), B = new BlockPos(-30,26,17),
            LARGE = new BlockPos(233,26,1110), TOP = new BlockPos(1302,204,-863);
    private static final BlockPos[] SITES = {A, LARGE, new BlockPos(-920,154,-1184), new BlockPos(1513,-25,24),
            new BlockPos(-790,208,-1253),new BlockPos(1365,189,-658),new BlockPos(2355,-3,1058)};
    private static final String[] ORES = {"cloudstone","wood_jade","frost_marrow","ember_crystal","thunderstone","star_sand","yin_stone"};
    private static ServerLevel level;
    private static ServerPlayer first,second;
    private static boolean waiting, unloaded;
    private static int ticks, shutdownDelay;
    private static void check(boolean ok,String why) { if (!ok) throw new AssertionError(why); }
    private static void log(String msg) { LOGGER.info("PLAY_QA {}",msg); }
    private static SpiritVein.Node node(BlockPos c) {
        level.getChunkAt(c);
        for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) level.getChunkAt(c.relative(dir));
        var n = VeinFields.at(level,c);
        check(n!=null,"missing field " + c + " " + level.getBlockState(c));
        return n;
    }
    private static int left(BlockPos c) { return VeinReserves.transact(level,node(c),0); }
    private static ServerPlayer join(String name) {
        var profile = new GameProfile(UUID.nameUUIDFromBytes(name.getBytes(java.nio.charset.StandardCharsets.UTF_8)), name);
        var p = GameTestPlayers.join(level.getServer().overworld(),profile);
        p.setGameMode(GameType.SURVIVAL);
        return p;
    }
    private static void stand(ServerPlayer p,BlockPos c) {
        level.setBlockAndUpdate(c.above(),Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(c.above(2),Blocks.AIR.defaultBlockState());
        p.teleportTo(level,c.getX()+.5,c.getY()+1,c.getZ()+.5,0,90);
        p.setShiftKeyDown(true); p.setOnGround(true);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.AMETHYST_SHARD));
    }
    private static void range(BlockPos c, int radius, int strength, int capacity) {
        var n=node(c);
        check(n.radius()==radius && VeinReserves.capacity(n)==capacity,"wrong tier");
        check(VeinFields.strongest(level,c,null).strength()==strength*10000,"center");
        check(VeinFields.strongest(level,c.above(radius/2),null).strength()==strength*5000,"vertical falloff");
        check(VeinFields.strongest(level,c.east(radius/2),null).strength()==strength*5000,"horizontal falloff");
        check(VeinFields.strongest(level,c.above(radius),null)==null && VeinFields.strongest(level,c.above(radius+1),null)==null,"boundary");
        check(VeinFields.strongest(level,c,c.above(radius+1))==null,"anchor outside");
        log(n.grade()+" radius="+radius+" concentration="+strength+"/"+strength*.5+"/0 capacity="+capacity);
    }
    private static long practice(ServerPlayer p,int count) {
        long before=Cultivation.get(p).experience();
        p.tickCount=20;
        for (int i=0;i<count;i++) Cultivation.tick(new PlayerTickEvent.Post(p));
        return Cultivation.get(p).experience()-before;
    }
    private static void residence(ServerPlayer p,BlockPos c) {
        var anchor=c.above();
        level.setBlockAndUpdate(anchor,Blocks.LODESTONE.defaultBlockState());
        stand(p,anchor);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arts.mineral("wood_jade")));
        check(Abodes.claim(p),"claim");
        int base=Abodes.practice(p);
        Journal.pages(p).remove("VeinFraction");
        long gain=practice(p,1000);
        long net=gain-1000L*(base+1);
        int field=VeinFields.strongest(level,p.blockPosition(),anchor).strength();
        check(net==field/100,"residence: "+net+" field="+field);
        stand(second,anchor);
        check(Abodes.practice(second)==0 && Abodes.activeAnchor(second)==null,"guest bonus");
        level.setBlockAndUpdate(anchor,Blocks.AIR.defaultBlockState());
        check(Abodes.activeAnchor(p)==null,"removed anchor");
        log("abode "+node(c).grade()+" 1000 samples base="+(base+1)*1000+" resonance="+net);
    }
    private static void array(ServerPlayer p,BlockPos anchor) {
        level.setBlockAndUpdate(anchor,Blocks.LODESTONE.defaultBlockState());
        stand(p,anchor);
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arts.mineral("ward_array")));
        Cultivation.restoreQi(p,100);
        check(Formations.activate(p,Formations.Mode.GATHER),"deploy");
    }
    private static void pulse(ServerPlayer p,int xp,int qi) {
        var before=Cultivation.get(p);
        Formations.pulse(p);
        var after=Cultivation.get(p);
        check(after.experience()-before.experience()==xp && after.qi()-before.qi()==qi,"pulse "+before+" -> "+after+" expected "+xp+"/"+qi);
    }
    private static void draw(ServerPlayer p,int i) {
        var c=SITES[i];stand(p,c);
        var raw=Arts.mineral("raw_"+ORES[i]);int old=p.getInventory().countItem(raw), initial=left(c);
        check(VeinPractice.collect(p) && !VeinPractice.collect(p),"duplicate or missing draw "+i+" hit="+p.pick(4.5,1,false));
        check(left(c)==initial-12 && p.getInventory().countItem(raw)==old+1,"draw count");
        log("draw "+p.getScoreboardName()+" "+node(c).element()+" "+ORES[i]+" "+initial+" -> "+left(c));
    }
    private static void invalidSources() throws Exception {
        stand(first,A);
        var inv=first.getInventory();
        for (int i=1;i<36;i++) inv.setItem(i,new ItemStack(Items.STONE,64));
        check(!VeinPractice.collect(first) && left(A)==120,"full inventory");
        for (int i=1;i<36;i++) inv.setItem(i,ItemStack.EMPTY);
        first.setXRot(-90);
        check(!VeinPractice.collect(first) && left(A)==120,"no sight");
        first.setXRot(90);
        int result=level.getServer().getCommands().getDispatcher().execute("lingmai",first.createCommandSourceStack());
        check(result==1 && left(A)==120,"inspect");
        var saved=new HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            var neighbor=A.relative(dir);
            saved.put(neighbor,level.getBlockState(neighbor));
            level.setBlockAndUpdate(neighbor,Blocks.STONE.defaultBlockState());
        }
        check(VeinFields.at(level,A)==null && !VeinPractice.collect(first),"isolated core");
        saved.forEach(level::setBlockAndUpdate);
        var core=level.getBlockState(A);
        level.setBlockAndUpdate(A,Blocks.STONE.defaultBlockState());
        check(VeinFields.strongest(level,A,null)==null,"destroyed core");
        level.setBlockAndUpdate(A,core);
        check(left(A)==120,"invalid harvest charged");
        log("inspect, full inventory, missing sight, isolated / removed core verified");
    }
    private static void failures() throws Exception {
        var dir=Path.of("world/data/"+MODID+"_veins/"+B.asLong());
        var file=dir.resolve("reserve.dat");
        check(VeinReserves.transact(level,node(B),12)==108,"initial read");
        String valid=Files.readString(file);
        stand(first,B);
        Files.writeString(file,"bad");
        check(!VeinPractice.collect(first) && first.getInventory().countItem(Arts.mineral("raw_cloudstone"))==0,"corrupt balance paid");
        log("corrupt harvest denied, inventory unchanged");
        for (String bad : List.of("bad",valid.replace(" 108 "," -1 "),valid.replace(" 108 "," 999 "),valid.replace(" 108 "," 109 "))) {
            Files.writeString(file,bad);
            check(VeinReserves.transact(level,node(B),1)==-2 && Files.readString(file).equals(bad),"bad record reset");
        }
        Files.delete(file);
        check(left(B)==-2,"missing record reset");
        Files.writeString(file,valid);
        if (Files.getFileStore(file).supportsFileAttributeView("dos")) {
            Files.setAttribute(file,"dos:readonly",true);
            try { check(VeinReserves.transact(level,node(B),1)==-2,"write failure accepted"); }
            finally { Files.setAttribute(file,"dos:readonly",false); }
            check(left(B)==108,"write error changed balance");
            log("read-only write refused; confirmed 108");
        }
        check(VeinReserves.transact(level,node(B),96)==12,"prepare last draw");
        log("malformed, negative, oversized balance, bad CRC, missing record blocked");
    }
    private static void herbs(BlockPos c, Sanctuary site, int percent) {
        node(c);
        var plot = c.above();
        var crop = ExpeditionItems.plant(site);
        var other = ExpeditionItems.plant(site == Sanctuary.CLOUD ? Sanctuary.GROVE : Sanctuary.CLOUD);
        int before = left(c);
        check(VeinFields.growthPercent(level, plot, crop) == percent, "herb strength");
        check(VeinFields.growthPercent(level, plot, other) == 0, "wrong plant");
        check(VeinFields.growthPercent(level, c.above(node(c).radius()), crop) == 0, "edge plant");
        var original = level.getBlockState(plot);
        var rng = RandomSource.create(717L);
        var reference = RandomSource.create(717L);
        int extra = 0;
        for (int i=0; i<200; i++) {
            level.setBlock(plot, crop.defaultBlockState(), 2);
            boolean ordinary = reference.nextInt(4) == 0;
            boolean matched = !ordinary && reference.nextInt(100) < percent;
            if (matched) extra++;
            level.getBlockState(plot).randomTick(level, plot, rng);
            check(level.getBlockState(plot).getValue(MedicinePatch.RIPE) == (ordinary || matched), "herb tick");
        }
        level.setBlock(plot, original, 2);
        check(extra > 0 && left(c) == before, "herb debited reserve");
        log("herbs " + site + " percent=" + percent + " extra=" + extra + " balance=" + before);
    }

    private static void school() {
        var anchor = A.above();
        level.setBlockAndUpdate(anchor, Blocks.LODESTONE.defaultBlockState());
        stand(first,anchor);
        stand(second,anchor);
        first.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Arts.mineral("ward_array")));
        int qi=Cultivation.get(first).qi();
        check(!Formations.activate(first,Formations.Mode.SCHOOL) && Cultivation.get(first).qi()==qi,"unaffiliated");
        check(SectRecords.confirmMentor(first,Sect.TAIXU),"mentor");
        check(SectRecords.confirmMentor(second,Sect.DANXIA),"different mentor");
        check(Formations.activate(first,Formations.Mode.SCHOOL),"school deploy");
        var id=first.getUUID();
        level.getServer().getPlayerList().remove(first);
        first=join("VeinOne"); stand(first,anchor);
        var record=Journal.pages(first).getCompound("FieldArray");
        check(id.equals(first.getUUID()) && id.equals(record.getUUID("builder"))
                && record.getString("mode").equals("SCHOOL") && record.getLong("center")==anchor.asLong(),"school rejoin");
        var third=join("VeinThree");
        try {
            stand(third,anchor);
            check(SectRecords.confirmMentor(third,Sect.TAIXU),"same mentor");
            long xp=Cultivation.get(third).experience(), other=Cultivation.get(second).experience();
            Formations.pulse(first);
            Formations.pulse(first);
            check(Cultivation.get(third).experience()==xp+2 && Cultivation.get(second).experience()==other
                    && left(A)==118,"school debit or duplicate");
            // Model the next settlement without changing the shared level clock.
            Journal.pages(third).remove("VeinPulse");
            array(third,anchor);
            check(Cultivation.get(third).experience()==xp+14,"first formation commission +12");
            long deployed=Cultivation.get(third).experience();
            Formations.pulse(first);
            check(left(A)==118 && Cultivation.get(third).experience()==deployed,"personal priority");
            Formations.pulse(third);
            check(left(A)==117 && Cultivation.get(third).experience()==deployed+3,"personal gain");
            check(VeinReserves.transact(level,node(A),117)==0,"drain");
            Journal.pages(first).remove("VeinPulse");
            long owner=Cultivation.get(first).experience();
            Formations.pulse(first);
            check(left(A)==0 && Cultivation.get(first).experience()==owner,"depleted school");
            level.setBlockAndUpdate(anchor,Blocks.AIR.defaultBlockState());
            Formations.pulse(first);
            check(!Journal.pages(first).contains("FieldArray"),"stale array");
            log("school relog builder+member=2 outsider=0 duplicate=0 private=1 balance=117 drained=0 removed");
        } finally { level.getServer().getPlayerList().remove(third); }
    }

    @SubscribeEvent public static void start(ServerStartedEvent event) {
        var server=event.getServer();level=server.getLevel(DreamGate.DREAM);
        try {
            String phase=Files.readString(Path.of("phase.txt"));
            if (phase.equals("restart")) {
                check(left(A)==94 && left(B)==0 && left(LARGE)==888 && left(SITES[6])==0,"restart balances");
                first=join("VeinOne"); second=join("VeinTwo");
                check(first.getInventory().countItem(Arts.mineral("raw_cloudstone"))==2 && second.getInventory().countItem(Arts.mineral("raw_cloudstone"))==1,"inventory persistence");
                stand(first,B);
                check(practice(first,20)>20,"passive after exhaustion");
                log("restart partial=94 depleted=0 wood=888 chaos=0 inventories=2+1");
                log("PASS restart"); return;
            }
            first=join("VeinOne");second=join("VeinTwo");
            check(VeinFields.strongest(server.overworld(),A,null)==null,"main");
            if (phase.equals("herbs")) {
                node(A);
                check(VeinFields.nearestSignal(level,A.above(96)).center().equals(A),"signal inclusive");
                check(VeinFields.nearestSignal(level,A.above(97))==null,"signal range");
                check(VeinFields.nearestSignal(server.overworld(),A)==null,"signal dimension");
                check(left(A)==120,"signal drain");
                log("signal distance=96 yes 97 no overworld no reserve=120");
                herbs(A,Sanctuary.CLOUD,5);
                herbs(SITES[4],Sanctuary.SKY,10);
                herbs(LARGE,Sanctuary.GROVE,15);
                school();log("PASS herbs");return;
            }
            if (phase.equals("supreme")) {
                herbs(TOP,Sanctuary.SKY,20);
                range(TOP,64,4,2000);residence(first,TOP);
                array(first,TOP.above());pulse(first,6,6);
                check(left(TOP)==1999,"supreme debit");
                log("supreme gather +6/+6 balance=1999");log("PASS supreme");return;
            }
            range(A,16,1,120);range(SITES[4],28,2,360);range(LARGE,44,3,900);
            stand(first,A);first.setShiftKeyDown(false);check(practice(first,100)==0,"standing");
            first.setShiftKeyDown(true);check(practice(first,200)==215,"fractional gain");
            log("standing=0; 200 samples over common core=215");
            residence(first,A);residence(first,LARGE);
            check(left(A)==120 && left(LARGE)==900,"passive drain");
            invalidSources();failures();
            draw(first,0);draw(second,0);
            array(first,A.above());array(second,A.above());
            first.setShiftKeyDown(false);pulse(first,0,0);first.setShiftKeyDown(true);
            pulse(first,3,3);pulse(first,0,0);pulse(second,3,3);
            check(left(A)==94,"multiplayer debits");
            log("two gather pulses +3/+3 each, duplicate and standing calls +0/+0, balance=94");
            for (var p:List.of(first,second)) Journal.pages(p).remove("FieldArray");
            level.setBlockAndUpdate(A.above(),Blocks.AIR.defaultBlockState());
            waiting=true;
        } catch(Throwable failure) { LOGGER.error("PLAY_QA FAIL",failure); }
        finally { if (!waiting) finish(); }
    }
    private static void finish() {
        var server=level.getServer();
        if (first!=null) server.getPlayerList().remove(first);
        if (second!=null) server.getPlayerList().remove(second);
        first=second=null;
        // Let teleport tickets and reloaded chunks settle before requesting a clean shutdown.
        shutdownDelay=160;
    }
    @SubscribeEvent public static void unloaded(ChunkEvent.Unload e) {
        if (waiting && e.getLevel()==level && e.getChunk().getPos().equals(new net.minecraft.world.level.ChunkPos(A))) unloaded=true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e) {
        if (shutdownDelay > 0 && --shutdownDelay == 0) level.getServer().halt(false);
        if (!waiting) return;
        try {
            ticks++;
            if (ticks<=6) {
                draw(first,ticks);
                if (ticks==2 || ticks==3 || ticks==4) {
                    BlockPos site=SITES[ticks];
                    array(second,site.above());
                    int xp=ticks==2?2:ticks==3?4:5, qi=ticks==2?4:ticks==3?2:3;
                    int before=left(site);
                    pulse(second,xp,qi);
                    check(left(site)==before-1,"element debit");
                    log(node(site).element()+" gather +"+xp+"/+"+qi+" balance="+left(site));
                    Journal.pages(second).remove("FieldArray");
                    level.setBlockAndUpdate(site.above(),Blocks.AIR.defaultBlockState());
                }
                if (ticks==6) {
                    var site=SITES[ticks];
                    check(VeinReserves.transact(level,node(site),107)==1,"prepare last pulse");
                    array(first,site.above());array(second,site.above());
                    pulse(second,3,3);pulse(first,1,1);
                    check(left(site)==0,"last pulse double spend");
                    for (var p:List.of(first,second)) Journal.pages(p).remove("FieldArray");
                    level.setBlockAndUpdate(site.above(),Blocks.AIR.defaultBlockState());
                    log("last 1 unit: two arrays +3/+3 and +1/+1 balance=0");
                }
                return;
            }
            if (ticks==7) {
                stand(first,B);stand(second,B);
                check(VeinPractice.collect(first) && !VeinPractice.collect(second) && left(B)==0,"last draw");
                check(VeinReserves.transact(level,node(B),1)==-1 && left(B)==0,"underflow");
                log("last 12 units, one success and one refusal, balance=0");
                array(first,B.above());pulse(first,1,1);
                log("depleted gather +1/+1");
                level.setBlockAndUpdate(B.above(),Blocks.AIR.defaultBlockState());
                stand(first,B);
                check(practice(first,200)>=215,"natural practice lost");
                var list=level.getServer().getPlayerList();list.remove(first);list.remove(second);first=second=null;
                return;
            }
            if (ticks>600) throw new AssertionError("unload timeout");
            if (!unloaded || level.hasChunkAt(A)) return;
            check(VeinFields.strongest(level,A,null)==null && VeinFields.nearestSignal(level,A)==null && !level.hasChunkAt(A),"stale field or forced load");
            check(left(A)==94 && left(B)==0,"reloaded balances");
            log("actual unload + reload after "+ticks+" ticks, balance=94, exhausted=0");log("PASS play");
        } catch(Throwable failure) { LOGGER.error("PLAY_QA FAIL",failure); }
        waiting=false;finish();
    }
}
