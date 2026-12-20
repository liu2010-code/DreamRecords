package com.example.examplemod.mineral;

import com.example.examplemod.arts.Arts;
import com.example.examplemod.gametest.GameTestPlayers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import java.util.List;
import static com.example.examplemod.DreamRecords.MODID;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class OreQualityGameTests {
    private static ItemStack mineral(String name, int grade, boolean known) {
        return OreQuality.mark(new ItemStack(Arts.mineral(name)), grade, known);
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void recipesAndFurnaceSlots(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos.below(), Blocks.HOPPER.defaultBlockState());
        var hopper = (HopperBlockEntity) level.getBlockEntity(pos.below());
        for (var block : List.of(Blocks.FURNACE, Blocks.BLAST_FURNACE)) {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            var furnace = (AbstractFurnaceBlockEntity) level.getBlockEntity(pos);
            furnace.setItem(1, new ItemStack(Items.COAL, 10));
            for (int grade = 0; grade < 4; grade++) {
                var input = mineral("raw_voidstone", grade, true).copyWithCount(2);
                furnace.setItem(0, input);
                furnace.setItem(2, mineral("voidstone", (grade + 1) % 4, true));
                tickFurnace(h, pos, furnace, 205);
                h.assertTrue(input.getCount() == 2 && furnace.getItem(2).getCount() == 1, "Mixed output merged");
                furnace.removeItemNoUpdate(2);
                tickFurnace(h, pos, furnace, 405);
                var output = furnace.getItem(2);
                h.assertTrue(input.isEmpty() && output.getCount() == 2 && OreQuality.grade(output) == grade
                        && OreQuality.known(output), "Furnace lost quality or batch");
                hopper.clearContent();
                h.assertTrue(HopperBlockEntity.suckInItems(level, hopper), "Hopper failed extraction");
                h.assertTrue(ItemStack.isSameItemSameComponents(output, hopper.getItem(0)), "Hopper changed components");
            }
        }
        h.succeed();
    }

    private static void tickFurnace(GameTestHelper h, BlockPos pos, AbstractFurnaceBlockEntity furnace, int ticks) {
        var level = h.getLevel();
        for (int i = 0; i < ticks; i++) AbstractFurnaceBlockEntity.serverTick(level, pos, level.getBlockState(pos), furnace);
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void weightsDropsAndReplacement(GameTestHelper h) {
        var level = h.getLevel();
        var weights = java.util.Map.of("deposit", new int[]{840,140,19,1}, "chamber", new int[]{650,280,65,5},
                "rich_core", new int[]{420,400,160,20}, "regional_cache", new int[]{550,340,100,10});
        weights.forEach((source, expected) -> {
            var counts = new int[4];
            for (int roll = 0; roll < 1000; roll++) counts[OreQuality.sample(level.registryAccess(), source, roll)]++;
            h.assertTrue(java.util.Arrays.equals(counts, expected), "Source weights " + source);
        });
        var player = GameTestPlayers.join(h);
        try {
            var silk = new ItemStack(Items.DIAMOND_PICKAXE);
            var fortune = silk.copy();
            var enchants = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            silk.enchant(enchants.getOrThrow(Enchantments.SILK_TOUCH), 1);
            fortune.enchant(enchants.getOrThrow(Enchantments.FORTUNE), 3);
            var pos = h.absolutePos(new BlockPos(1, 2, 1));
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            for (var entry : level.registryAccess().registryOrThrow(Registries.ITEM).getTagOrEmpty(MineralWorkstations.REFINED)) {
                String id = entry.unwrapKey().orElseThrow().location().getPath();
                var ore = ((BlockItem) Arts.mineral(id + "_ore")).getBlock();
                for (int grade = 0; grade < 4; grade++) {
                    var state = ore.defaultBlockState().setValue(OreQuality.PURITY, grade).setValue(OreQuality.IDENTIFIED, true);
                    var raw = Block.getDrops(state, level, pos, null, player, fortune).getFirst();
                    h.assertTrue(raw.is(Arts.mineral("raw_" + id)) && OreQuality.grade(raw) == grade && OreQuality.known(raw), "Fortune " + id);
                    var stack = Block.getDrops(state, level, pos, null, player, silk).getFirst();
                    h.assertTrue(stack.is(ore.asItem()) && OreQuality.grade(stack) == grade && OreQuality.known(stack), "Silk " + id);
                    level.removeBlock(pos, false);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);
                    stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                    h.assertTrue(level.getBlockState(pos).equals(state), "Replaced ore changed: " + id);
                    for (var type : List.of(RecipeType.SMELTING, RecipeType.BLASTING)) {
                        var input = new SingleRecipeInput(raw);
                        var output = level.getRecipeManager().getRecipeFor(type, input, level).orElseThrow().value().assemble(input, level.registryAccess());
                        h.assertTrue(output.is(entry.value()) && OreQuality.grade(output) == grade && OreQuality.known(output), "Cooking " + id);
                    }
                }
            }
            h.succeed();
        } finally { player.server.getPlayerList().remove(player); }
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void refiningInventoryAndRelog(GameTestHelper h) {
        var p = GameTestPlayers.join(h);
        var players = p.server.getPlayerList();
        try {
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND, mineral("abyss_core", 1, true).copyWithCount(3));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.QUARTZ));
            useStation(h, p, Blocks.SMITHING_TABLE);
            h.assertTrue(p.getMainHandItem().getCount() == 3 && OreQuality.grade(p.getMainHandItem()) == 1
                    && p.getOffhandItem().getCount() == 1, "Cross-realm refinement consumed materials");
            p.setItemInHand(InteractionHand.MAIN_HAND, mineral("wood_jade", 0, false).copyWithCount(9));
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.PAPER, 9));
            for (int i = 0; i < 9; i++) useStation(h, p, Blocks.CARTOGRAPHY_TABLE);
            var material = p.getMainHandItem();
            var rest = p.getInventory().items.stream().filter(s -> s != material && s.is(material.getItem())).findFirst().orElseThrow();
            h.assertTrue(material.getCount() == 1 && rest.getCount() == 8 && OreQuality.known(rest) && p.getOffhandItem().isEmpty(), "Assay cost/stacking");
            material.grow(rest.getCount());
            rest.setCount(0);
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.QUARTZ, 5));
            for (int i = 0; i < 3; i++) useStation(h, p, Blocks.SMITHING_TABLE);
            var pure = p.getMainHandItem();
            var remainder = p.getInventory().items.stream().filter(s -> s != pure && s.is(pure.getItem())).findFirst().orElseThrow();
            pure.grow(remainder.getCount());
            remainder.setCount(0);
            useStation(h, p, Blocks.SMITHING_TABLE);
            h.assertTrue(OreQuality.grade(p.getMainHandItem()) == 2 && p.getOffhandItem().getCount() == 1, "Refining mass balance");
            p.getMainHandItem().setCount(3);
            useStation(h, p, Blocks.SMITHING_TABLE);
            h.assertTrue(p.getMainHandItem().getCount() == 3 && p.getOffhandItem().getCount() == 1, "Crafted exceptional materials");
            for (int i = 0; i < 4; i++) p.getInventory().setItem(10 + i, mineral("raw_cloudstone", i, true));
            h.assertFalse(ItemStack.isSameItemSameComponents(p.getInventory().getItem(10), p.getInventory().getItem(11)), "Mixed stacks");
            h.assertFalse(ItemStack.isSameItemSameComponents(p.getInventory().getItem(10), new ItemStack(Arts.mineral("raw_cloudstone"))), "Assay state merged");
            h.assertTrue(ItemStack.isSameItemSameComponents(new ItemStack(Arts.mineral("raw_cloudstone")), mineral("raw_cloudstone", 0, false)), "Legacy stack failed to merge");
            var profile = p.getGameProfile();
            players.remove(p);
            p = GameTestPlayers.join(h, profile);
            for (int i = 0; i < 4; i++) h.assertTrue(OreQuality.grade(p.getInventory().getItem(10+i)) == i
                    && OreQuality.known(p.getInventory().getItem(10+i)), "Player file lost grade");
            h.succeed();
        } finally { players.remove(p); }
    }

    private static void useStation(GameTestHelper h, ServerPlayer player, Block station) {
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        var level = h.getLevel();
        level.setBlockAndUpdate(pos, station.defaultBlockState());
        player.setShiftKeyDown(true);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void cacheSamplesAndStorage(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        var chest = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(pos);
        var table = level.getServer().reloadableRegistries().getLootTable(
                net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, OreQuality.id("chests/underground/cloud")));
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        var found = new java.util.HashSet<Integer>();
        for (int seed = 1; seed <= 4096 && found.size() < 4; seed++) {
            var sample = table.getRandomItems(params, seed).stream().filter(s -> s.is(Arts.mineral("raw_cloudstone"))).findFirst().orElseThrow();
            int grade = OreQuality.grade(sample);
            if (found.add(grade)) chest.setItem(grade, sample);
        }
        h.assertTrue(found.size() == 4, "Seeded regional loot failed to produce all grades");
        var saved = chest.saveWithFullMetadata(level.registryAccess());
        var restored = (net.minecraft.world.level.block.entity.ChestBlockEntity) net.minecraft.world.level.block.entity.BlockEntity.loadStatic(
                pos, level.getBlockState(pos), saved, level.registryAccess());
        for (int i = 0; i < 4; i++) h.assertTrue(ItemStack.matches(chest.getItem(i), restored.getItem(i))
                && OreQuality.grade(restored.removeItem(i, 1)) == i, "Chest extraction after restore");
        h.succeed();
    }

    @GameTest(templateNamespace="minecraft", template="empty", batch="ore_quality")
    public static void brewMixedGrades(GameTestHelper h) {
        var level = h.getLevel();
        var p = GameTestPlayers.join(h);
        try {
            for (int grade = 0; grade < 4; grade++) {
                var input = CraftingInput.of(3, 1, List.of(mineral("wood_jade", 3, true),
                        mineral("frost_marrow", grade, true), mineral("ember_crystal", 3, true)));
                var powder = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow()
                        .value().assemble(input, level.registryAccess());
                var pill = level.potionBrewing().mix(powder, new ItemStack(Items.HONEY_BOTTLE));
                h.assertTrue(OreQuality.grade(pill) == grade && OreQuality.known(pill), "Lost minimum grade");
                p.removeEffect(MobEffects.REGENERATION);
                p.setItemInHand(InteractionHand.MAIN_HAND, pill);
                pill.use(level, p, InteractionHand.MAIN_HAND);
                h.assertTrue(p.getEffect(MobEffects.REGENERATION).getDuration() == new int[]{160,173,186,200}[grade], "Actual elixir duration");
            }
            h.succeed();
        } finally { p.server.getPlayerList().remove(p); }
    }
}
