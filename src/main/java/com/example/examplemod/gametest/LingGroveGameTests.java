package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SaplingBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class LingGroveGameTests {
    private static final BlockPos ROOT = new BlockPos(7, 1, 7);

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void saplingsGrowOnBothSoils(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(ROOT);
        helper.setDayTime(6000);
        RandomSource random = RandomSource.create(42);
        var sequence = helper.startSequence();
        helper.setBlock(ROOT.below().east(), Blocks.GLOWSTONE);
        for (var soil : List.of(DreamRecords.LING_SOIL.get(), DreamRecords.LING_GRASS_BLOCK.get())) {
            for (Block plant : List.of(Blocks.OAK_SAPLING, Blocks.SPRUCE_SAPLING, Blocks.BIRCH_SAPLING, Blocks.JUNGLE_SAPLING,
                    Blocks.ACACIA_SAPLING, Blocks.DARK_OAK_SAPLING, Blocks.CHERRY_SAPLING, Blocks.MANGROVE_PROPAGULE,
                    Blocks.AZALEA, Blocks.FLOWERING_AZALEA)) {
                sequence.thenWaitUntil(() -> helper.assertTrue(level.getMaxLocalRawBrightness(pos.above()) >= 9,
                        "Waiting for the previous canopy lighting to update")).thenExecute(() -> {
                    helper.setBlock(ROOT.below(), soil);
                    var state = plant.defaultBlockState();
                    helper.assertTrue(state.canSurvive(level, pos), plant + " cannot be planted on " + soil);
                    helper.setBlock(ROOT, state);
                    ItemStack meal = new ItemStack(Items.BONE_MEAL, 2);
                    helper.assertTrue(!BoneMealItem.applyBonemeal(meal, level, pos, null), "Ling sapling accepted bone meal");
                    helper.assertTrue(meal.getCount() == 2 && level.getBlockState(pos) == state, "Bone meal changed the stack or plant");
                    helper.assertTrue(state.isRandomlyTicking(), plant + " must receive natural growth ticks");
                    for (int i = 0; i < 256 && level.getBlockState(pos).is(plant); i++) {
                        level.getBlockState(pos).randomTick(level, pos, random);
                    }
                    helper.assertTrue(level.getBlockState(pos).is(DreamRecords.LING_TREE_LOG.get()),
                            plant + " did not grow; state=" + level.getBlockState(pos) + ", light=" + level.getMaxLocalRawBrightness(pos.above()));
                    helper.assertBlockPresent(DreamRecords.LING_TREE_LEAVES.get(), ROOT.above(23));
                    helper.assertBlockPresent(soil, ROOT.below());
                    for (var p : BlockPos.betweenClosed(pos.offset(-6, 0, -6), pos.offset(6, 23, 6))) {
                        if (!level.isEmptyBlock(p)) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                });
            }
        }
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void lingTreeHurtsEnemiesEverySecond(GameTestHelper helper) {
        var level = helper.getLevel();
        var root = helper.absolutePos(ROOT);
        helper.setBlock(ROOT.below(), DreamRecords.LING_SOIL.get());
        var sapling = Blocks.OAK_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        helper.setBlock(ROOT, sapling);
        ((SaplingBlock) Blocks.OAK_SAPLING).advanceTree(level, root, sapling, level.random);
        helper.assertBlockPresent(DreamRecords.LING_TREE_LOG.get(), ROOT);
        var inside = helper.spawnWithNoFreeWill(EntityType.HUSK, ROOT.east(5));
        var outside = helper.spawnWithNoFreeWill(EntityType.HUSK, ROOT.north(5));
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, ROOT.south(5));
        var center = Vec3.atBottomCenterOf(root);
        var boundary = center.add(0, 8, 6); // exactly ten blocks
        inside.setPos(boundary);
        outside.setPos(center.add(0, 8, -6.1));
        inside.setNoGravity(true);
        outside.setNoGravity(true);
        float start = inside.getHealth();
        for (int i : new int[]{1, 19, 20, 21, 39, 40}) {
            final int tick = i;
            helper.runAfterDelay(tick, () -> {
                helper.assertTrue(inside.position().distanceToSqr(boundary) < 1.0E-10, "Aura displaced the boundary target on tick " + tick);
                helper.assertTrue(inside.getHealth() == start - (tick / 20) * 6, "Wrong boundary damage on tick " + tick + ": " + inside.getHealth());
                helper.assertTrue(outside.getHealth() == outside.getMaxHealth(), "Enemy beyond radius was hurt: " + outside.getHealth() + " at distance squared " + outside.distanceToSqr(center) + ", source " + outside.getLastDamageSource());
                helper.assertTrue(cow.getHealth() == cow.getMaxHealth(), "Cow was hurt");
                if (tick == 40) helper.setBlock(ROOT, Blocks.AIR);
            });
        }
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(inside.getHealth() == start - 12, "Damage continued after root removal");
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void blockedSaplingCanRetryOnRandomTick(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(ROOT);
        var mature = Blocks.DARK_OAK_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        helper.setBlock(ROOT.below(), Blocks.DIRT);
        helper.setBlock(ROOT, mature);
        ((SaplingBlock) Blocks.DARK_OAK_SAPLING).advanceTree(level, pos, mature, level.random);
        helper.assertTrue(level.getBlockState(pos) == mature, "A lone dark oak on dirt must keep vanilla behavior");
        helper.setBlock(ROOT.below(), DreamRecords.LING_SOIL.get());
        helper.setBlock(ROOT.above(4), Blocks.STONE);
        ((SaplingBlock) Blocks.DARK_OAK_SAPLING).advanceTree(level, pos, mature, level.random);
        helper.assertBlockPresent(Blocks.STONE, ROOT.above(4));
        helper.assertTrue(level.getBlockState(pos) == mature, "Blocked growth must restore the sapling and its stage");
        helper.setBlock(ROOT.above(4), Blocks.AIR);
        helper.setDayTime(6000);
        helper.runAfterDelay(5, () -> {
            var random = net.minecraft.util.RandomSource.create(42);
            for (int i = 0; i < 128 && level.getBlockState(pos) == mature; i++) mature.randomTick(level, pos, random);
            helper.assertBlockPresent(DreamRecords.LING_TREE_LOG.get(), ROOT);
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void animalsCanSpawnOnLingGrass(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(ROOT);
        helper.setBlock(ROOT.below(), DreamRecords.LING_GRASS_BLOCK.get());
        helper.setDayTime(6000);
        helper.runAfterDelay(5, () -> {
            for (var type : List.of(EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN)) {
                helper.assertTrue(Animal.checkAnimalSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.random),
                        type + " should be able to spawn on sunlit Ling grass");
            }
            helper.setBlock(ROOT.below(), DreamRecords.LING_SOIL.get());
            helper.assertTrue(!level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON), "Bare Ling soil is not grass");
            helper.succeed();
        });
    }
}
