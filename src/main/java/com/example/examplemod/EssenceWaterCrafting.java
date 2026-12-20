package com.example.examplemod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import static com.example.examplemod.DreamRecords.*;

@EventBusSubscriber(modid = MODID)
public final class EssenceWaterCrafting {
    private static final double RANGE = 2.0;

    @SubscribeEvent
    public static void onItemTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity relic) || !(relic.level() instanceof ServerLevel level)
                || !relic.isAlive() || relic.tickCount % 5 != 0 || !relic.isInWater()) return;

        ItemStack stack = relic.getItem();
        Item essence;
        if (stack.is(KAIYUAN_PRAYER_BEAD.get())) essence = PRAYER_BEAD_ESSENCE.get();
        else if (stack.is(WISP_TORCH.get())) essence = TORCH_ESSENCE.get();
        else if (stack.is(TEAL_HIJAB.get())) essence = HIJAB_ESSENCE.get();
        else return;

        ItemEntity log = null;
        ItemEntity redstone = null;
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, relic.getBoundingBox().inflate(RANGE),
                e -> e.isAlive() && e.isInWater() && relic.distanceToSqr(e) <= RANGE * RANGE
                        && (e.getItem().is(LING_TREE_LOG_ITEM.get()) || e.getItem().is(Items.REDSTONE)))) {
            var hit = level.clip(new ClipContext(relic.getBoundingBox().getCenter(), drop.getBoundingBox().getCenter(),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, relic));
            if (hit.getType() != HitResult.Type.MISS) continue;
            if (drop.getItem().is(Items.REDSTONE)) redstone = drop;
            else log = drop;
            if (log != null && redstone != null) break;
        }
        if (log == null || redstone == null) return;

        int count = Math.min(stack.getCount(), Math.min(log.getItem().getCount(), redstone.getItem().getCount()));
        var result = new ItemEntity(level, relic.getX(), relic.getY(), relic.getZ(), new ItemStack(essence, count), 0, 0, 0);
        result.setDefaultPickUpDelay();
        if (level.addFreshEntity(result)) {
            consume(relic, count);
            consume(log, count);
            consume(redstone, count);
        }
    }

    private static void consume(ItemEntity drop, int count) {
        int remaining = drop.getItem().getCount() - count;
        if (remaining == 0) drop.discard();
        else drop.setItem(drop.getItem().copyWithCount(remaining));
    }
}
