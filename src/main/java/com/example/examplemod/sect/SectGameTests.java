package com.example.examplemod.sect;

import static com.example.examplemod.DreamRecords.MODID;
import com.example.examplemod.gametest.GameTestPlayers;
import com.example.examplemod.technique.Techniques;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class SectGameTests {
    private static SectMenu visit(GameTestHelper h, ServerPlayer p, Sect sect, Sect.Office office) {
        var npc = SectResident.RESIDENTS.get(sect).get(office).get().create(h.getLevel());
        var pos = h.absolutePos(new BlockPos(2, 3, 2));
        npc.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
        h.getLevel().addFreshEntity(npc);
        p.moveTo(npc.getX() + 1, npc.getY(), npc.getZ());
        npc.interact(p, InteractionHand.MAIN_HAND);
        return (SectMenu)p.containerMenu;
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "sect_relations")
    public static void independentSchoolsAndPlayers(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var bystander = GameTestPlayers.join(h);
        try {
            SectRecords.join(p, Sect.TAIXU);
            for (var sect : Sect.values()) {
                SectRecords.changeStanding(p, sect, 20);
                var master = visit(h, p, sect, Sect.Office.MASTER);
                act(h, p, master, SectMenu.Action.LEARN);
                h.assertTrue(Techniques.data(p).learned().containsKey(sect.technique()), "Missing cross-school art " + sect);
                if (sect.joinable()) act(h, p, master, SectMenu.Action.JOIN);
                else h.assertTrue(!master.clickMenuButton(p, SectMenu.Action.JOIN.ordinal()), "Ancient sect admitted a member");
            }
            h.assertTrue(SectRecords.school(p).equals(Sect.TAIXU.id), "Changed primary school");
            var sect = Sect.DANXIA;
            var npc = SectResident.RESIDENTS.get(sect).get(Sect.Office.DISCIPLE).get().create(h.getLevel());
            npc.moveTo(p.getX() + 1, p.getY(), p.getZ());
            h.getLevel().addFreshEntity(npc);
            npc.interact(p, InteractionHand.MAIN_HAND);
            var menu = (SectMenu)p.containerMenu;
            h.assertTrue(!SectRecords.hostile(p, sect) && npc.getTarget() == null, "Initially hostile");
            npc.hurt(p.damageSources().playerAttack(p), 1);
            h.assertTrue(SectRecords.hostile(p, sect) && SectRecords.reputation(p, sect) == 15
                    && !menu.stillValid(p), "Assault failed to close services");
            h.assertTrue(!SectRecords.hostile(bystander, sect) && !SectRecords.hostile(p, Sect.TAIXU)
                    && SectRecords.reputation(bystander, sect) == 0, "Collective punishment");
            var profile = p.getGameProfile();
            p.server.getPlayerList().remove(p);
            p = GameTestPlayers.join(h, profile);
            h.assertTrue(SectRecords.school(p).equals("taixu") && SectRecords.reputation(p, sect) == 15
                    && SectRecords.hostile(p, sect), "Lost sect records on reconnect");
            h.succeed();
        } finally {
            p.server.getPlayerList().remove(p);
            bystander.server.getPlayerList().remove(bystander);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "ling_grove", batch = "sect_guard", timeoutTicks = 160)
    public static void defendersStandDown(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(5, 5, 5));
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
        p.setNoGravity(true);
        var guard = SectResident.RESIDENTS.get(Sect.TAIXU).get(Sect.Office.ELDER).get().create(level);
        guard.moveTo(p.getX() + 2, p.getY(), p.getZ());
        guard.setNoGravity(true);
        level.addFreshEntity(guard);
        SectRecords.assault(p, Sect.TAIXU);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(guard.getTarget() == p, "Fellow resident failed to defend"))
                .thenExecute(() -> {
                    var ledger = com.example.examplemod.heritage.Journal.pages(p).getCompound("sect_taixu");
                    h.assertTrue(ledger.getLong("truce") - p.server.overworld().getGameTime() > 1100, "Truce ended early");
                    ledger.putLong("truce", p.server.overworld().getGameTime());
                }).thenWaitUntil(() -> h.assertTrue(guard.getTarget() == null, "Target retained after truce"))
                .thenExecute(() -> p.server.getPlayerList().remove(p)).thenSucceed();
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="arts")
    public static void medicinalPlantTrade(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        try {
            var herb = com.example.examplemod.arts.Arts.mineral("seven_leaf");
            p.getInventory().add(new ItemStack(herb, 3));
            var counter = visit(h,p,Sect.DANXIA,Sect.Office.ALCHEMIST);
            act(h,p,counter,SectMenu.Action.SELL_HERB);
            h.assertTrue(p.getInventory().countItem(herb)==3 && p.getInventory().countItem(Items.EMERALD)==0, "Partial sale");
            p.getInventory().add(new ItemStack(herb));
            act(h,p,counter,SectMenu.Action.SELL_HERB);
            h.assertTrue(p.getInventory().countItem(herb)==0 && p.getInventory().countItem(Items.EMERALD)==1, "Incorrect sale");
            p.getInventory().add(new ItemStack(Items.EMERALD,3));
            act(h,p,counter,SectMenu.Action.BUY_HERB);
            h.assertTrue(p.getInventory().countItem(herb)==1 && p.getInventory().countItem(Items.EMERALD)==0, "Incorrect purchase");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }

    private static void act(GameTestHelper h, ServerPlayer p, SectMenu menu, SectMenu.Action action) {
        h.assertTrue(menu.clickMenuButton(p, action.ordinal()), "Rejected " + action);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "sects")
    public static void swordSchoolApprenticeship(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var sect = Sect.TAIXU;
        try {
            var master = visit(h, p, sect, Sect.Office.MASTER);
            act(h, p, master, SectMenu.Action.JOIN);
            h.assertTrue(SectRecords.school(p).isEmpty(), "Joined without standing");
            for (int i = 0; i < 2; i++) {
                var yard = visit(h, p, sect, Sect.Office.DISCIPLE);
                act(h, p, yard, SectMenu.Action.ACCEPT);
                act(h, p, yard, SectMenu.Action.DELIVER);
                h.assertTrue(SectRecords.stage(p, sect) == 1, "Skipped the archive");
                act(h, p, visit(h, p, sect, Sect.Office.ELDER), SectMenu.Action.READ);
                yard = visit(h, p, sect, Sect.Office.DISCIPLE);
                act(h, p, yard, SectMenu.Action.DELIVER);
                h.assertTrue(SectRecords.stage(p, sect) == 2, "Turned in without supplies");
                p.getInventory().add(new ItemStack(sect.supply, 4));
                act(h, p, yard, SectMenu.Action.DELIVER);
                h.assertTrue(!yard.clickMenuButton(p, SectMenu.Action.DELIVER.ordinal()), "Replayed turn-in");
            }
            master = visit(h, p, sect, Sect.Office.MASTER);
            act(h, p, master, SectMenu.Action.JOIN);
            act(h, p, master, SectMenu.Action.LEARN);
            h.assertTrue(SectRecords.school(p).equals(sect.id) && Techniques.data(p).learned().containsKey(sect.technique()), "Missing apprenticeship");
            var shop = visit(h, p, sect, Sect.Office.KEEPER);
            act(h, p, shop, SectMenu.Action.TRADE);
            h.assertTrue(p.getInventory().countItem(Items.EMERALD) == 1 && p.getInventory().countItem(sect.goods) == 1, "Member price wrong");
            p.getInventory().add(new ItemStack(Items.SWEET_BERRIES, 3));
            act(h, p, visit(h, p, sect, Sect.Office.ALCHEMIST), SectMenu.Action.BREW);
            h.assertTrue(p.getInventory().countItem(Items.POTION) == 1, "Missing medicine");
            var inventory = p.getInventory();
            for (int slot = 0; slot < inventory.items.size(); slot++)
                inventory.setItem(slot, new ItemStack(Items.BRICK, 64));
            inventory.setItem(0, new ItemStack(Items.EMERALD, 63));
            SectRecords.give(p, new ItemStack(Items.EMERALD, 2));
            var overflow = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    p.getBoundingBox().inflate(2), entity -> entity.getItem().is(Items.EMERALD));
            h.assertTrue(inventory.countItem(Items.EMERALD) == 64
                    && overflow.stream().mapToInt(entity -> entity.getItem().getCount()).sum() == 1,
                    "Partial inventory insertion lost a reward");
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }
}
