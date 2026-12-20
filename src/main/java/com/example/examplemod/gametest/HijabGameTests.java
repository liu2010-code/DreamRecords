package com.example.examplemod.gametest;

import com.example.examplemod.DreamRecords;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import top.theillusivec4.curios.api.CuriosApi;

@GameTestHolder(DreamRecords.MODID)
@PrefixGameTestTemplate(false)
public final class HijabGameTests {
    @GameTest(batch = "hijab", templateNamespace = "minecraft", template = "ling_grove")
    public static void helmetRangeAndRecovery(GameTestHelper helper) {
        var player = GameTestPlayers.join(helper);
        var origin = helper.absoluteVec(new Vec3(4.5, 9, 4.5));
        player.setPos(origin);
        player.setNoGravity(true);
        var edge = helper.spawnWithNoFreeWill(EntityType.HUSK, 10.5F, 9, 12.5F);
        var outside = helper.spawnWithNoFreeWill(EntityType.HUSK, 12.5F, 9, 12.5F);
        var disabled = helper.spawnWithNoFreeWill(EntityType.HUSK, 5.5F, 9, 5.5F);
        var passive = helper.spawnWithNoFreeWill(EntityType.COW, 7.5F, 9, 5.5F);
        for (var mob : java.util.List.of(edge, outside, disabled, passive)) mob.setNoGravity(true);
        disabled.setNoAi(true);
        var hijab = DreamRecords.TEAL_HIJAB.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, hijab);
        helper.startSequence().thenIdle(3).thenExecute(() -> {
            helper.assertTrue(!edge.isNoAi(), "Holding a hijab must not activate it");
            hijab.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(DreamRecords.TEAL_HIJAB.get()), "Use must equip the head slot");
        }).thenIdle(3).thenExecute(() -> {
            helper.assertTrue(edge.isNoAi() && !outside.isNoAi() && !passive.isNoAi(), "Only enemies within the ten-block sphere should lose AI");
            player.setPos(origin.add(-2, 0, 0));
        }).thenIdle(3).thenExecute(() -> {
            helper.assertTrue(!edge.isNoAi(), "An enemy outside the sphere should regain AI");
            player.setPos(origin);
        }).thenIdle(3).thenExecute(() -> {
            helper.assertTrue(edge.isNoAi(), "An enemy returning to range should lose AI again");
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }).thenIdle(3).thenExecute(() -> {
            helper.assertTrue(!edge.isNoAi() && disabled.isNoAi(), "Removing the hijab must restore only AI it suppressed");
            helper.getLevel().getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }

    @GameTest(batch = "hijab_curios", templateNamespace = "minecraft", template = "ling_grove")
    public static void curiosHeadSlot(GameTestHelper helper) {
        if (ModList.get().isLoaded("curios")) CuriosTest.run(helper);
        else helper.succeed();
    }

    private static final class CuriosTest {
        static void run(GameTestHelper helper) {
            var player = GameTestPlayers.join(helper);
            player.setPos(helper.absoluteVec(new Vec3(5.5, 9, 5.5)));
            player.setNoGravity(true);
            var mob = helper.spawnWithNoFreeWill(EntityType.HUSK, 7.5F, 9, 5.5F);
            mob.setNoGravity(true);
            var head = CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler("head")).orElseThrow().getStacks();
            var hijab = DreamRecords.TEAL_HIJAB.toStack();
            helper.assertTrue(head.isItemValid(0, hijab) && head.insertItem(0, hijab, false).isEmpty(), "Curios head slot must accept the hijab");
            helper.startSequence().thenIdle(3).thenExecute(() -> {
                helper.assertTrue(mob.isNoAi(), "Curios head slot must activate the aura");
                head.extractItem(0, 1, false);
            }).thenIdle(3).thenExecute(() -> {
                helper.assertTrue(!mob.isNoAi(), "Removing a Curios hijab must restore AI");
                helper.getLevel().getServer().getPlayerList().remove(player);
            }).thenSucceed();
        }
    }
}
