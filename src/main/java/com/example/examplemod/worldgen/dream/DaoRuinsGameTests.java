package com.example.examplemod.worldgen.dream;

import com.example.examplemod.exploration.Sanctuary;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(com.example.examplemod.DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class DaoRuinsGameTests {
    @GameTest(templateNamespace="minecraft", template="ling_grove", batch="dao_ruin")
    public static void court(GameTestHelper h) {
        var world = h.getLevel();
        var center = h.absolutePos(new BlockPos(7,6,7));
        int[][] heights = new int[13][13];
        for (var row : heights) java.util.Arrays.fill(row, center.getY()-2);
        DaoRuins.build(world, center, Sanctuary.SKY, heights, RandomSource.create(42));
        h.assertTrue(world.getBlockState(center).is(Blocks.CHISELED_STONE_BRICKS), "Missing ritual stone");
        h.assertTrue(world.getBlockState(center.offset(0,-1,6)).is(Blocks.STONE_BRICK_STAIRS), "Broken approach");
        for (int z = -2; z <= 5; z++) {
            var floor = center.offset(0,0,z);
            h.assertTrue(world.getBlockState(floor).isSolid() && world.isEmptyBlock(floor.above())
                    && world.isEmptyBlock(floor.above(2)), "Blocked aisle at " + z);
        }
        var pos = center.offset(0,1,-3);
        h.assertTrue(world.isEmptyBlock(pos.above()) && world.getBlockEntity(pos) instanceof ChestBlockEntity chest
                && chest.getLootTable() != null && chest.getLootTable().location().getPath().equals("chests/expeditions/sky"),
                "Missing regional cache");
        h.succeed();
    }
}
