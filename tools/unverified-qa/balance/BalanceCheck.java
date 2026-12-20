package com.example.examplemod.relic;

import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;
import com.example.examplemod.cultivation.*;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.technique.Techniques;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Accelerated cultivation and isolated hits. No world ticks or crafting time are simulated. */
@EventBusSubscriber(modid=MODID)
public final class BalanceCheck {
    private static void check(boolean ok,String detail) {if (!ok) throw new AssertionError(detail);}
    @SubscribeEvent public static void test(ServerStartedEvent e) throws Exception {
        var flag=Path.of("stage7-mode");
        if (!Files.exists(flag) || !Files.readString(flag).equals("balance")) return;
        var server=e.getServer();
        try {
            var level=server.overworld();
            var p=GameTestPlayers.join(level,new GameProfile(UUID.randomUUID(),"VerifyCult"));
            p.setGameMode(GameType.SURVIVAL);
            GameTestPlayers.ascensionRecords(p);
            var spawn=level.getSharedSpawnPos();
            p.moveTo(spawn.getX()+.5,240,spawn.getZ()+.5,0,0);
            p.setOnGround(true); p.setShiftKeyDown(true); p.tickCount=0;
            int seconds=0,materials=0;
            for(int i=0;i<20;i++) {
                var d=Cultivation.get(p); var s=d.stats();
                int cost=BreakthroughRitual.materials(d.rank());
                int n=0;
                while(Cultivation.get(p).experience()<s.breakthroughXp() || Cultivation.get(p).qi()<s.breakthroughQi()) {
                    check(++n<10000,"no progress "+i);
                    p.tickCount+=20;
                    Cultivation.tick(new PlayerTickEvent.Post(p));
                }
                check(Cultivation.breakthrough(p)==Cultivation.Result.SUCCESS && Cultivation.get(p).rank().index()==i+1,"rank "+i);
                seconds+=n; materials+=cost;
                LOGGER.info("STAGE7 RANK from={} xp={} rate={} qi={} count={} seconds={} cumulative={} materials={}",d.rank().id(),s.breakthroughXp(),s.practicePerSecond(),s.breakthroughQi(),cost,n,seconds,materials);
            }
            check(Cultivation.breakthrough(p)==Cultivation.Result.FINAL_RANK,"rank cap");
            p.setShiftKeyDown(false);
            var target=EntityType.ZOMBIE.create(level);
            target.setNoAi(true);target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
            target.moveTo(p.getX(),p.getY(),p.getZ()+3,0,0);
            check(level.addFreshEntity(target),"target");
            for (int stage=0;stage<=2;stage++) {
                if (stage==2) {
                    var t=Techniques.id("thunder_finger");
                    Techniques.learn(p,t); Techniques.equip(p,t,false);
                }
                for (var id:Relics.catalog(p)) {
                    var r=Relics.find(p,id);
                    int n=6-r.rank().realm().ordinal();
                    var bond=stage==0?RelicState.Bond.NEW:new RelicState.Bond(5,0,n,0,0,n,0,0);
                    var stats=Relics.stats(p,r,bond);
                    LOGGER.info("STAGE7 STATS {} {} {}",stage,id.getPath(),stats);
                    if (!id.getPath().equals("tide_needle")&&!id.getPath().equals("storm_fan")) continue;
                    if(stage==0) check(Relics.bind(p,id)==Relics.Result.BOUND,"bind");
                    check(stats.linked()==(stage==2),"link");
                    for(int trial=1;trial<=3;trial++) {
                        p.setData(Relics.DATA,Relics.data(p).put(id,bond));
                        check(Relics.act(p,id,Relics.Action.EQUIP)==Relics.Result.EQUIPPED,"equip");
                        Cultivation.restoreQi(p,Integer.MAX_VALUE);
                        target.invulnerableTime=0;target.setHealth(200);p.setXRot(0);p.setYRot(0);
                        int before=Cultivation.get(p).qi();
                        var result=Relics.act(p,id,Relics.Action.CAST);
                        var again=Relics.act(p,id,Relics.Action.CAST);
                        var damage=200-target.getHealth();int paid=before-Cultivation.get(p).qi();
                        LOGGER.info("STAGE7 HIT {} {} trial={} damage={} paid={} result={} retry={}",stage,id.getPath(),trial,damage,paid,result,again);
                        check(result==Relics.Result.CAST && damage>0 && paid==stats.qi() && again==Relics.Result.COOLDOWN,"hit "+id);
                    }
                }
            }
            target.discard();server.getPlayerList().remove(p);
            LOGGER.info("STAGE7 CULT PASS");
        } catch(Throwable t) {LOGGER.error("STAGE7 ERROR",t);} finally {server.halt(false);}
    }
}
