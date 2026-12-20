package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;

import com.example.examplemod.gametest.GameTestPlayers;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class GuideGameTests {
    @GameTest(templateNamespace = "minecraft", template = "ling_grove")
    public static void guideTransactions(GameTestHelper h) {
        var level = h.getLevel();
        var p = GameTestPlayers.join(h);
        var site = Landmark.GUANDI;
        var guide = SiteGuide.GUIDES.get(site).get().create(level);
        var at = h.absolutePos(new BlockPos(5, 5, 5));
        guide.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5);
        level.addFreshEntity(guide);
        p.moveTo(guide.getX() + 1, guide.getY(), guide.getZ());
        guide.interact(p, InteractionHand.MAIN_HAND);
        var menu = (GuideMenu) p.containerMenu;
        menu.clickMenuButton(p, 2);
        menu.clickMenuButton(p, 4);
        menu.clickMenuButton(p, 4);
        h.assertTrue(!Journal.has(p, site, "rewarded"), "An accepted patrol still needs evidence");
        Journal.explore(p, site);
        Journal.mark(p, site, "hidden");
        menu.clickMenuButton(p, 4);
        menu.clickMenuButton(p, 4);
        h.assertTrue(
                p.getInventory().countItem(Items.DIAMOND) == 3,
                "A repeated button packet must not duplicate a quest reward");
        menu.clickMenuButton(p, 3);
        menu.clickMenuButton(p, 5);
        h.assertTrue(
                p.getInventory().countItem(Items.EXPERIENCE_BOTTLE) == 0, "Trade requires payment");
        p.getInventory().add(new ItemStack(Items.IRON_INGOT, 8));
        menu.clickMenuButton(p, 5);
        h.assertTrue(
                p.getInventory().countItem(Items.IRON_INGOT) == 0
                        && p.getInventory().countItem(Items.EXPERIENCE_BOTTLE) == 3,
                "Trade must debit and credit together");
        p.moveTo(guide.getX() + 10, guide.getY(), guide.getZ());
        h.assertTrue(!menu.clickMenuButton(p, 5), "Out-of-range menu packet accepted");
        h.succeed();
    }
}
