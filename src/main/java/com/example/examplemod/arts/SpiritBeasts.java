package com.example.examplemod.arts;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.quest.ArtCommission;
import com.example.examplemod.technique.Technique;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MODID)
public final class SpiritBeasts {
    private static final String CLAIM = "DreamBeastClaim", UNTIL = "DreamBeastUntil", GROWTH = "DreamBeastGrowth";

    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !event.getEntity().isShiftKeyDown()
                || !(event.getTarget() instanceof Wolf wolf)) return;
        var stack = event.getItemStack();
        if (!(stack.is(Items.LEAD) || stack.is(Arts.mineral("wood_jade")) || stack.is(Items.SWEET_BERRIES))) return;
        if (event.getEntity() instanceof ServerPlayer p) handle(p, wolf);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    static boolean handle(ServerPlayer owner, Wolf wolf) {
        if (!owner.isAlive() || owner.isSpectator() || !wolf.isAlive() || wolf.isBaby()) return false;
        var data = wolf.getPersistentData();
        var stack = owner.getMainHandItem();
        long now = owner.level().getGameTime();
        boolean claimed = data.hasUUID(CLAIM) && now < data.getLong(UNTIL);
        if (wolf.isTame()) {
            if (!wolf.isOwnedBy(owner) || !data.contains(GROWTH) || !stack.is(Items.SWEET_BERRIES)) return false;
            int points = data.getInt(GROWTH);
            int cap = Math.min(20, 4 + 3 * Cultivation.get(owner).rank().realm().ordinal());
            if (points >= cap) return Arts.tell(owner, "已达当前境界的培养上限。");
            points = Math.min(cap, points + 1 + Arts.affinity(owner, Technique.Category.BODY));
            stack.consume(1, owner);
            wolf.heal(2);
            data.putInt(GROWTH, points);
            Arts.tell(owner, "灵狼成长 " + points + "/" + cap + "，对敌攻击加成 +" + (1 + points / 2));
            return true;
        }
        if (claimed && !owner.getUUID().equals(data.getUUID(CLAIM))) return Arts.tell(owner, "这头狼正与另一位修士结契。");
        if (stack.is(Items.LEAD)) {
            if (wolf.isLeashed() && wolf.getLeashHolder() != owner) return Arts.tell(owner, "这头狼已有牵引者。");
            if (!wolf.isLeashed()) {
                stack.consume(1, owner);
                wolf.setLeashedTo(owner, true);
            }
            data.putUUID(CLAIM, owner.getUUID());
            data.putLong(UNTIL, now + 1200);
            wolf.setPersistenceRequired();
            Arts.tell(owner, "已捕获野狼，请在一分钟内持青木灵晶潜行右击结契。");
            return true;
        }
        if (!claimed || !stack.is(Arts.mineral("wood_jade"))) return Arts.tell(owner, "请先用拴绳捕捉成年野狼。");
        if (wolf.isLeashed() && wolf.getLeashHolder() != owner) return false;
        if (!Cultivation.spendQi(owner, 4)) return Arts.tell(owner, "结契需要四点灵气。");
        stack.consume(1, owner);
        if (wolf.isLeashed()) wolf.dropLeash(true, true);
        wolf.tame(owner);
        wolf.setTarget(null);
        wolf.setOrderedToSit(false);
        wolf.setCustomName(Component.literal("灵狼"));
        data.remove(CLAIM);
        data.remove(UNTIL);
        data.putInt(GROWTH, 0);
        ArtCommission.BEAST.complete(owner);
        return true;
    }

    @SubscribeEvent public static void strike(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Enemy && event.getSource().getDirectEntity() instanceof Wolf wolf
                && wolf.isTame() && wolf.getPersistentData().contains(GROWTH))
            event.setAmount(event.getAmount() + 1 + wolf.getPersistentData().getInt(GROWTH) / 2);
    }
}
