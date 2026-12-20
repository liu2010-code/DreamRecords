package com.example.examplemod.gametest;

import com.example.examplemod.GoldenBell;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.example.examplemod.DreamRecords.*;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class CrystalSmithingGameTests {
    private static ItemStack forge(GameTestHelper helper, Player player, ItemStack weapon, Item crystal) {
        var menu = new SmithingMenu(1, player.getInventory());
        var base = menu.getSlot(1);
        var addition = menu.getSlot(2);
        var result = menu.getSlot(3);
        helper.assertTrue(base.mayPlace(weapon) && addition.mayPlace(new ItemStack(crystal)), "Smithing input slot rejected ingredient");
        base.set(weapon.copy());
        addition.set(new ItemStack(crystal, 2));
        helper.assertTrue(result.hasItem() && result.mayPickup(player), "No smithing result for " + crystal);
        var forged = result.remove(1);
        result.onTake(player, forged);
        helper.assertTrue(!base.hasItem() && addition.getItem().getCount() == 1 && !result.hasItem(), "Incorrect smithing consumption");
        return forged;
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void sixSmithingOrders(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var crystals = List.of(PRAYER_BEAD_ESSENCE.get(), TORCH_ESSENCE.get(), HIJAB_ESSENCE.get());
        var name = Component.literal("Named heirloom");
        for (Item first : crystals) for (Item second : crystals) {
            if (first == second) continue;
            var blade = QINGLONG_YANYUEDAO.toStack();
            blade.setDamageValue(19);
            blade.set(DataComponents.CUSTOM_NAME, name);
            var one = forge(helper, player, blade, first);
            var two = forge(helper, player, one, second);
            var registries = helper.getLevel().registryAccess();
            two = ItemStack.parse(registries, two.save(registries)).orElseThrow();
            helper.assertTrue(one.is(QINGLONG_YANYUEDAO.get()) && two.is(QINGLONG_YANYUEDAO.get()), "Early transformation");
            var menu = new SmithingMenu(2, player.getInventory());
            menu.getSlot(1).set(two.copy());
            for (var duplicate : List.of(first, second)) {
                menu.getSlot(2).set(new ItemStack(duplicate));
                helper.assertTrue(!menu.getSlot(3).hasItem(), "Duplicate crystal accepted after reload");
            }
            var last = crystals.stream().filter(item -> item != first && item != second).findFirst().orElseThrow();
            menu.getSlot(0).set(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE));
            menu.getSlot(2).set(new ItemStack(last));
            helper.assertTrue(!menu.getSlot(3).hasItem(), "Occupied template slot accepted");
            var axe = forge(helper, player, two, last);
            helper.assertTrue(axe.is(KAITIAN_AXE.get()) && axe.getDamageValue() == 19 && name.equals(axe.get(DataComponents.CUSTOM_NAME)), "Final axe lost identity or components");
        }
        helper.succeed();
    }

    @GameTest(batch = "crystal_powers", templateNamespace = "minecraft", template = "ling_grove")
    public static void powersFollowHeldWeapon(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = GameTestPlayers.join(helper);
        var center = helper.absolutePos(new BlockPos(6, 9, 6));
        player.moveTo(center.getX()+0.5, center.getY(), center.getZ()+0.5);
        player.setNoGravity(true);
        var enemy = helper.spawnWithNoFreeWill(EntityType.HUSK, 13.5F, 9, 6.5F);
        enemy.setNoGravity(true);
        var eye = BlockPos.containing(player.getEyePosition());
        int baseline = level.getBrightness(LightLayer.BLOCK, eye);
        var guardian = com.example.examplemod.cultivation.RealmCombat.GUARDIAN.get().create(level);
        guardian.moveTo(player.getX() + 2, player.getY(), player.getZ());
        guardian.setNoGravity(true);
        level.addFreshEntity(guardian);
        var green = forge(helper, player, QINGLONG_YANYUEDAO.toStack(), HIJAB_ESSENCE.get());
        var redGreen = forge(helper, player, green, TORCH_ESSENCE.get());
        var axe = forge(helper, player, redGreen, PRAYER_BEAD_ESSENCE.get());
        player.setItemInHand(InteractionHand.OFF_HAND, green);
        helper.startSequence().thenIdle(7).thenExecute(() -> {
            helper.assertTrue(enemy.isNoAi() && !enemy.isOnFire() && !GoldenBell.active(player), "Green-only weapon must grant only revelation");
            player.setItemInHand(InteractionHand.OFF_HAND, redGreen);
        }).thenIdle(7).thenExecute(() -> {
            helper.assertTrue(enemy.isNoAi() && enemy.isOnFire() && level.getBrightness(LightLayer.BLOCK, eye) == 15 && !GoldenBell.active(player), "Two crystals must combine their powers");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, axe);
            enemy.clearFire();
        }).thenIdle(7).thenExecute(() -> {
            helper.assertTrue(!guardian.isOnFire() && !guardian.isNoAi(), "Axe suppressed a higher realm");
            guardian.discard();
            helper.assertTrue(!GoldenBell.active(player) && enemy.isOnFire() && enemy.isNoAi(), "A fresh axe must start with shield off and both passive powers active");
            player.gameMode.useItem(player, level, axe, InteractionHand.MAIN_HAND);
            helper.assertTrue(GoldenBell.active(player) && enemy.isOnFire() && enemy.isNoAi() && level.getBrightness(LightLayer.BLOCK, eye) == 15, "Final axe must grant all powers");
            player.gameMode.useItem(player, level, axe, InteractionHand.MAIN_HAND);
            helper.assertTrue(!GoldenBell.active(player), "Second use must lower the shield");
            player.gameMode.useItem(player, level, axe, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(10, axe);
            enemy.clearFire();
        }).thenIdle(7).thenExecute(() -> {
            helper.assertTrue(!GoldenBell.active(player) && !enemy.isNoAi() && !enemy.isOnFire() && level.getBrightness(LightLayer.BLOCK, eye) == baseline, "Inventory must release all three powers");
            level.getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }
}
