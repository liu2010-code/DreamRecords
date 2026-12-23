package com.example.examplemod.gametest;

import com.example.examplemod.cultivation.Cultivation;
import java.util.ArrayList;
import java.util.List;
import com.example.examplemod.heritage.Journal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.example.examplemod.DreamRecords.MODID;

@GameTestHolder(MODID)
@PrefixGameTestTemplate(false)
public final class DreamMineralGameTests {
    private static Item item(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(MODID,path));
    }

    private static ItemStack craft(GameTestHelper helper, String result, String... ingredients) {
        var slots = new ArrayList<ItemStack>();
        for (String ingredient : ingredients) slots.add(new ItemStack(item(ingredient)));
        while (slots.size() < 9) slots.add(ItemStack.EMPTY);
        var input = CraftingInput.of(3,3,slots);
        var level = helper.getLevel();
        var output = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,level).orElseThrow().value().assemble(input,level.registryAccess());
        helper.assertTrue(output.is(item(result)),"Unexpected result for " + result);
        return output;
    }

    @GameTest(templateNamespace="minecraft", template="empty")
    public static void dreamOreHarvestAndProcessing(GameTestHelper helper) {
        var level = helper.getLevel();
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        var silk = pick.copy();
        silk.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),1);
        for (String name : List.of("cloudstone","wood_jade","frost_marrow","ruin_iron","star_sand","abyss_core","ember_crystal","thunderstone","moon_jade","voidstone","stellar_iron","yin_stone")) {
            var ore = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(MODID,name+"_ore"));
            var pos = helper.absolutePos(net.minecraft.core.BlockPos.ZERO);
            var raw = Block.getDrops(ore.defaultBlockState(),level,pos,null,null,pick).getFirst();
            helper.assertTrue(raw.is(item("raw_"+name)),"Wrong ore drop: " + name);
            helper.assertTrue(Block.getDrops(ore.defaultBlockState(),level,pos,null,null,silk).getFirst().is(ore.asItem()),"Silk touch: " + name);
            var input = new SingleRecipeInput(raw);
            var recipes = level.getRecipeManager();
            helper.assertTrue(recipes.getRecipeFor(RecipeType.SMELTING,input,level).orElseThrow().value().assemble(input, level.registryAccess()).is(item(name)),"Smelting: " + name);
            helper.assertTrue(recipes.getRecipeFor(RecipeType.BLASTING,input,level).orElseThrow().value().assemble(input, level.registryAccess()).is(item(name)),"Blasting: " + name);
        }
        com.example.examplemod.DreamRecords.LOGGER.info("Verified all twelve mineral drops, silk touch and furnace recipes");
        helper.succeed();
    }

    @GameTest(templateNamespace="minecraft", template="empty")
    public static void dreamRingAndAscension(GameTestHelper helper) {
        var p = GameTestPlayers.dreamFixture(helper);
        try {
            var powder = craft(helper,"elixir_binder","wood_jade","frost_marrow","ember_crystal");
            var medicine = p.level().potionBrewing().mix(powder,new ItemStack(Items.HONEY_BOTTLE));
            helper.assertTrue(medicine.is(item("spring_elixir")), "Brewing stand powder recipe");
            p.setItemInHand(InteractionHand.MAIN_HAND,medicine);
            medicine.use(p.level(),p,InteractionHand.MAIN_HAND);
            helper.assertTrue(p.hasEffect(MobEffects.REGENERATION), "Elixir should heal");
            for (String tool : List.of("cloudstep_manual","ward_array")) {
                var stack=new ItemStack(item(tool));
                p.setItemInHand(InteractionHand.MAIN_HAND,stack);
                stack.use(p.level(),p,InteractionHand.MAIN_HAND);
            }
            helper.assertTrue(p.hasEffect(MobEffects.JUMP) && p.hasEffect(MobEffects.DAMAGE_RESISTANCE),"Manual and array effects");
            var ring = craft(helper,"holdfast_ring","voidstone","voidstone","moon_jade","ruin_iron");
            p.setItemInHand(InteractionHand.MAIN_HAND,ring);
            ring.use(p.level(),p,InteractionHand.MAIN_HAND);
            helper.assertTrue(p.containerMenu.slots.size()==45,"Expected nine hold slots");
            helper.assertTrue(!p.containerMenu.getSlot(0).mayPlace(ring),"Nested hold");
            p.containerMenu.getSlot(7).set(new ItemStack(Items.EMERALD,3));
            p.closeContainer();
            ring.use(p.level(),p,InteractionHand.MAIN_HAND);
            var stored=p.containerMenu.getSlot(7).getItem();
            helper.assertTrue(stored.is(Items.EMERALD) && stored.getCount()==3,"Hold slot lost after reopen");
            p.closeContainer();
            craft(helper,"sidereal_seal","star_sand","star_sand","stellar_iron","moon_jade");
            var seal=craft(helper,"ascension_seal","sidereal_seal","abyss_core","abyss_core","thunderstone","yin_stone");
            p.setItemInHand(InteractionHand.MAIN_HAND,seal);
            seal.use(p.level(),p,InteractionHand.MAIN_HAND);
            helper.assertTrue(!p.hasEffect(MobEffects.LEVITATION) && !Journal.pages(p).getBoolean("FirstAscension"),
                    "Low realm activated the ascension seal");
            Cultivation.awardExperience(p, Long.MAX_VALUE);
            for (int i = 0; i < 15; i++) {
                Cultivation.restoreQi(p, 99999);
                helper.assertTrue(Cultivation.breakthrough(p) == Cultivation.Result.SUCCESS, "Seal rank fixture");
            }
            seal.use(p.level(),p,InteractionHand.MAIN_HAND);
            helper.assertTrue(p.hasEffect(MobEffects.LEVITATION) && Journal.pages(p).getBoolean("FirstAscension"),"Missing ascension mark");
            com.example.examplemod.DreamRecords.LOGGER.info("Verified ring slots, brewing, manual, array, star seal recipe and ascension");
        } finally { helper.getLevel().getServer().getPlayerList().remove(p); }
        helper.succeed();
    }
}
