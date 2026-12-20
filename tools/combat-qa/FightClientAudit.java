package com.example.examplemod.exploration;

import com.example.examplemod.DreamGate;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import static com.example.examplemod.Dreamingofvisitingcoraltrees.*;

@EventBusSubscriber(modid=MODID,value=Dist.CLIENT)
public final class FightClientAudit {
    private static int ticks, swings;
    private static boolean connected;
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        var mc=Minecraft.getInstance();
        if (++ticks>5000 || (connected && mc.player==null)) { mc.stop();return; }
        var p=mc.player;
        if (p==null) return;
        connected=true;
        if (!p.isAlive() || mc.level.dimension()!=DreamGate.DREAM) return;
        var site=Sanctuary.ABYSS;
        var altar=new BlockPos(site.x,site.floor+1,site.z);
        var herb=altar.offset(-8,0,6);
        if (p.getMainHandItem().is(Items.DIAMOND_SWORD)) {
            var bosses=mc.level.getEntitiesOfClass(Mob.class,new AABB(altar).inflate(20),m->m.getType()==site.guardian && m.isAlive());
            if (bosses.isEmpty()) return;
            var target=bosses.getFirst();
            p.lookAt(EntityAnchorArgument.Anchor.EYES,target.getEyePosition());
            boolean close=p.canInteractWithEntity(target,0);
            mc.options.keyUp.setDown(!close);
            if (close && p.hasLineOfSight(target) && p.getAttackStrengthScale(0)>=.99) {
                mc.gameMode.attack(p,target);
                p.swing(InteractionHand.MAIN_HAND);
                LOGGER.info("CLIENT_FIGHT_QA swing={} target_hp={}",++swings,target.getHealth());
            }
        } else if (ticks%12==0) {
            var pos=p.getMainHandItem().is(ExpeditionItems.plant(site).asItem())?altar:herb;
            if (!p.canInteractWithBlock(pos,0)) return;
            p.lookAt(EntityAnchorArgument.Anchor.EYES,pos.getCenter());
            mc.gameMode.useItemOn(p,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
        }
    }
}
