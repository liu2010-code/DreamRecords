package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class WispTorchGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void heldTorchLightsAndBurns(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = GameTestPlayers.join(helper);
        BlockPos center = helper.absolutePos(new BlockPos(7, 9, 7));
        player.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
        player.setNoGravity(true);
        var edge = helper.spawnWithNoFreeWill(EntityType.COW, 13.5F, 9, 15.5F);
        var outside = helper.spawnWithNoFreeWill(EntityType.COW, 14.5F, 9, 15.5F);
        edge.setNoGravity(true);
        outside.setNoGravity(true);
        BlockPos eye = BlockPos.containing(player.getEyePosition());
        int baseline = level.getBrightness(LightLayer.BLOCK, eye);
        var torch = DreamRecords.WISP_TORCH.toStack();
        player.setItemInHand(InteractionHand.OFF_HAND, torch);
        helper.startSequence().thenIdle(7).thenExecute(() -> {
            helper.assertTrue(edge.isOnFire() && !outside.isOnFire() && !player.isOnFire(), "Ten-block spherical aura must exclude its holder");
            helper.assertTrue(level.getBrightness(LightLayer.BLOCK, eye.east(5)) == 15 && level.getBrightness(LightLayer.BLOCK, eye.east(6)) == 14, "Expected strength 20 with vanilla saturation");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, torch);
            edge.clearFire();
        }).thenIdle(7).thenExecute(() -> {
            helper.assertTrue(edge.isOnFire(), "Main-hand aura must also ignite mobs");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(10, torch);
            edge.clearFire();
        }).thenIdle(7).thenExecute(() -> {
            helper.assertTrue(!edge.isOnFire() && level.getBrightness(LightLayer.BLOCK, eye) == baseline, "Inventory must not emit light or ignite mobs");
            level.getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }
}
