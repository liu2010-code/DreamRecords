package com.example.examplemod.exploration;

import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.heritage.Journal;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID)
public final class FightServerAudit {
    static final BlockPos ALTAR=new BlockPos(Sanctuary.ABYSS.x,Sanctuary.ABYSS.floor+1,Sanctuary.ABYSS.z);
    private static int ticks, stage, started;
    private static Mob boss;
    private static float low;
    private static void check(boolean ok,String msg) { if (!ok) throw new AssertionError(msg); }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var server=event.getServer();
        var p=server.getPlayerList().getPlayerByName("LanA");
        try {
            check(++ticks<4000,"timeout at stage "+stage);
            if (p==null) return;
            var level=server.getLevel(DreamGate.DREAM);
            if (stage==0) {
                p.setGameMode(GameType.SURVIVAL);
                com.example.examplemod.gametest.GameTestPlayers.ascensionRecords(p);
                while (Cultivation.get(p).rank().index()<18) {
                    Cultivation.awardExperience(p,1000000);
                    Cultivation.restoreQi(p,10000);
                    check(Cultivation.breakthrough(p)==Cultivation.Result.SUCCESS,"prepare ascension");
                }
                for (var s:Sanctuary.values()) if(s!=Sanctuary.ABYSS) Journal.pages(p).putBoolean("expedition.seal."+s.id,true);
                p.setItemSlot(EquipmentSlot.HEAD,Items.DIAMOND_HELMET.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.CHEST,Items.DIAMOND_CHESTPLATE.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.LEGS,Items.DIAMOND_LEGGINGS.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.FEET,Items.DIAMOND_BOOTS.getDefaultInstance());
                p.setHealth(p.getMaxHealth());
                var herb=ALTAR.offset(-8,0,6);
                p.teleportTo(level,herb.getX()+.5,herb.getY(),herb.getZ()+.5,Set.of(),0,45);
                stage=1;
            } else if (stage==1 && p.getInventory().countItem(ExpeditionItems.plant(Sanctuary.ABYSS).asItem())>0) {
                p.teleportTo(level,ALTAR.getX()+.5,ALTAR.getY(),ALTAR.getZ()-1.5,Set.of(),0,20);
                stage=2;
            } else if (stage==2) {
                var found=level.getEntitiesOfClass(Mob.class,new AABB(ALTAR).inflate(12),m->m.getPersistentData().contains("ExpeditionAltar"));
                if (found.isEmpty()) return;
                boss=found.getFirst();
                check(boss.getHealth()==180,"initial guardian hp");
                p.setItemInHand(InteractionHand.MAIN_HAND,Items.DIAMOND_SWORD.getDefaultInstance());
                low=p.getHealth();
                started=ticks;
                stage=3;
                LOGGER.info("CLIENT_FIGHT_QA begin player_hp={} guardian_hp={} difficulty={}",low,boss.getHealth(),level.getDifficulty());
            } else if (stage==3) {
                low=Math.min(low,p.getHealth());
                if (p.isAlive() && boss.isAlive()) return;
                LOGGER.info("CLIENT_FIGHT_QA result={} guardian_hp={} player_hp={} min_hp={} ticks={} final_seal={}",
                       p.isAlive() && !boss.isAlive() ? "win":"loss",boss.getHealth(),p.getHealth(),low,ticks-started,Expeditions.cleared(p,Sanctuary.ABYSS));
                server.halt(false);
            }
        } catch(Throwable t) { LOGGER.error("CLIENT_FIGHT_QA FAIL",t);server.halt(false); }
    }
}
