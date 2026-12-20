package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import com.example.examplemod.LaojunyanBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class LaojunyanGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void placeFacingPlayerAndRecoverOneItem(GameTestHelper helper) {
        var level = helper.getLevel();
        var block = DreamRecords.LAOJUNYAN.get();
        var item = DreamRecords.LAOJUNYAN_ITEM.get();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var root = helper.absolutePos(new BlockPos(7, 2, 7));
        var floor = root.below();
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0,.5,0), Direction.UP, floor, false);
        for (Direction look : Direction.Plane.HORIZONTAL) {
            var stack = new ItemStack(item, 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.setYRot(look.toYRot() + 28);
            var use = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            var head = root.relative(look, 3).above(6);
            level.setBlockAndUpdate(head, Blocks.GLASS.defaultBlockState());
            helper.assertTrue(!item.useOn(use).consumesAction() && stack.getCount() == 2 && level.isEmptyBlock(root), "Obstruction must cancel the whole placement");
            level.removeBlock(head, false);
            helper.assertTrue(item.useOn(use).consumesAction() && stack.getCount() == 1,"Placement must consume exactly one item");
            var state = level.getBlockState(root);
            helper.assertTrue(state.is(block) && state.getValue(LaojunyanBlock.FACING) == look.getOpposite(),"Incorrect facing for " + look);
            helper.assertTrue(level.getBlockState(head).is(block) && level.isEmptyBlock(head.above()),"Statue must reach exactly seven blocks");
            for (int[] part : LaojunyanBlock.layout(state.getValue(LaojunyanBlock.FACING))) {
                var piece = root.offset(part[0], part[1], part[2]);
                var pieceState = level.getBlockState(piece);
                helper.assertTrue(pieceState.is(block), "Missing statue part at " + piece);
                helper.assertTrue(pieceState.getDestroySpeed(level, piece) < 0.0F,
                        "Laojunyan part can be mined at " + piece);
                helper.assertTrue(pieceState.getPistonPushReaction() == net.minecraft.world.level.material.PushReaction.BLOCK,
                        "Laojunyan part can be moved by a piston at " + piece);
            }
            level.setBlock(root, Blocks.AIR.defaultBlockState(), 3);
            for (BlockPos pos : BlockPos.betweenClosed(root.offset(-7,0,-7),root.offset(7,6,7))) {
                helper.assertTrue(!level.getBlockState(pos).is(block), "Orphan statue part at " + pos);
            }

        }
        helper.succeed();
    }
}
