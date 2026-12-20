package com.example.examplemod.exploration;

import com.example.examplemod.DreamGate;
import com.example.examplemod.gametest.GameTestPlayers;
import com.mojang.authlib.GameProfile;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID)
public final class FinalFightAudit {
    private static ServerPlayer p;
    private static Mob boss;
    private static int ticks, started, swings, phase;
    private static float low;
    private static final Sanctuary SITE = Sanctuary.ABYSS;
    private static final BlockPos ALTAR = new BlockPos(SITE.x + 11200,SITE.floor + 1,SITE.z);
    private static final BlockPos HERB = ALTAR.offset(-8,0,6);
    private static void check(boolean ok,String message) { if (!ok) throw new AssertionError(message); }
    private static void use(BlockPos pos) {
        p.gameMode.useItemOn(p,p.serverLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,
                new BlockHitResult(pos.getCenter(),Direction.UP,pos,false));
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post event) {
        var server=event.getServer();
        var level=server.getLevel(DreamGate.DREAM);
        try {
            check(++ticks<1600,"timed out in phase "+phase);
            if (p==null) {
                p=GameTestPlayers.join(server.overworld(),new GameProfile(UUID.fromString("fbe42770-a0de-3d04-ab43-02eb5d64ffb7"),"VoyageC"));
                p.setGameMode(GameType.SURVIVAL);
                check(Expeditions.eligible(p,SITE),"ineligible fixture");
                p.setItemSlot(EquipmentSlot.HEAD,Items.DIAMOND_HELMET.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.CHEST,Items.DIAMOND_CHESTPLATE.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.LEGS,Items.DIAMOND_LEGGINGS.getDefaultInstance());
                p.setItemSlot(EquipmentSlot.FEET,Items.DIAMOND_BOOTS.getDefaultInstance());
                level.getChunk(HERB);
                var center=new net.minecraft.world.level.ChunkPos(ALTAR);
                level.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.FORCED,center,3,center);
                p.teleportTo(level,HERB.getX()+1.5,HERB.getY(),HERB.getZ()+.5,Set.of(),90,0);
                p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                return;
            }
            if (phase==0 && level.isPositionEntityTicking(HERB)) {
                check(level.getBlockState(HERB).is(ExpeditionItems.plant(SITE)), "missing natural tide bloom");
                use(HERB);
                phase=1;
            }
            if (phase==1) {
                for (var drop:level.getEntitiesOfClass(ItemEntity.class,new AABB(HERB).inflate(2))) drop.playerTouch(p);
                var herb=ExpeditionItems.plant(SITE).asItem();
                if (p.getInventory().countItem(herb)==0) return;
                int slot=p.getInventory().findSlotMatchingItem(herb.getDefaultInstance());
                var offering=p.getInventory().removeItemNoUpdate(slot);
                p.setItemInHand(InteractionHand.MAIN_HAND,offering);
                p.teleportTo(level,ALTAR.getX()+.5,ALTAR.getY(),ALTAR.getZ()-1.5,Set.of(),180,0);
                use(ALTAR);
                boss=level.getEntitiesOfClass(Mob.class,new AABB(ALTAR).inflate(8),
                        m->m.getPersistentData().contains("ExpeditionAltar")).getFirst();
                check(boss.getHealth()==180,"guardian starting health");
                p.setItemInHand(InteractionHand.MAIN_HAND,Items.DIAMOND_SWORD.getDefaultInstance());
                started=ticks;
                low=p.getHealth();
                LOGGER.info("FINAL_FIGHT_QA begin hp={} difficulty={} natural offering, diamond gear",low,level.getDifficulty());
                phase=2;
            }
            if (phase!=2) return;
            low=Math.min(low,p.getHealth());
            if (p.isAlive() && boss.isAlive() && p.getAttackStrengthScale(0)>=.99 && p.hasLineOfSight(boss)
                    && p.canInteractWithEntity(boss,0)) {
                p.attack(boss);
                swings++;
            }
            if (p.isAlive() && boss.isAlive()) return;
            LOGGER.info("FINAL_FIGHT_QA result={} guardian_hp={} player_hp={} min_hp={} ticks={} swings={}",
                    p.isAlive() && !boss.isAlive() ? "win" : "loss",boss.getHealth(),p.getHealth(),low,ticks-started,swings);
            server.halt(false);
        } catch(Throwable t) { LOGGER.error("FINAL_FIGHT_QA FAIL",t); server.halt(false); }
    }
}
