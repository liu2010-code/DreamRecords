package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.example.examplemod.DreamRecords.*;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class EssenceWaterGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void essenceWaterRecipes(GameTestHelper helper) {
        BlockPos pool = new BlockPos(7, 4, 7);
        helper.setBlock(pool.below(), Blocks.STONE);
        for (Direction side : Direction.Plane.HORIZONTAL) helper.setBlock(pool.relative(side), Blocks.STONE);
        helper.setBlock(pool, Blocks.WATER);
        drop(helper, pool, KAIYUAN_PRAYER_BEAD.toStack());
        drop(helper, pool, WISP_TORCH.toStack(3));
        drop(helper, pool, TEAL_HIJAB.toStack());
        drop(helper, pool, LING_TREE_LOG_ITEM.toStack(6));
        var dryRedstone = drop(helper, pool.east().above(), new ItemStack(Items.REDSTONE, 8));
        helper.startSequence().thenIdle(15).thenExecute(() -> {
            helper.assertTrue(count(helper, pool, LING_TREE_LOG_ITEM.get()) == 6 && dryRedstone.getItem().getCount() == 8,
                    "Nearby dry redstone must not activate the recipes");
            drop(helper, pool, new ItemStack(Items.REDSTONE, 5));
        }).thenIdle(20).thenExecute(() -> {
            helper.assertTrue(count(helper, pool, PRAYER_BEAD_ESSENCE.get()) == 1
                    && count(helper, pool, TORCH_ESSENCE.get()) == 3 && count(helper, pool, HIJAB_ESSENCE.get()) == 1,
                    "Expected one essence for each relic, including all three torches");
            helper.assertTrue(count(helper, pool, LING_TREE_LOG_ITEM.get()) == 1 && count(helper, pool, Items.REDSTONE) == 8
                    && count(helper, pool, KAIYUAN_PRAYER_BEAD.get()) == 0 && count(helper, pool, WISP_TORCH.get()) == 0
                    && count(helper, pool, TEAL_HIJAB.get()) == 0, "Each recipe must consume exactly one of each ingredient");
        }).thenSucceed();
    }

    private static ItemEntity drop(GameTestHelper helper, BlockPos pos, ItemStack stack) {
        BlockPos actual = helper.absolutePos(pos);
        var entity = new ItemEntity(helper.getLevel(), actual.getX() + 0.5, actual.getY() + 0.2, actual.getZ() + 0.5,
                stack, 0, 0, 0);
        helper.getLevel().addFreshEntity(entity);
        return entity;
    }

    private static int count(GameTestHelper helper, BlockPos pool, Item item) {
        var area = new AABB(helper.absolutePos(pool)).inflate(2);
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && e.getItem().is(item))
                .stream().mapToInt(e -> e.getItem().getCount()).sum();
    }
}
