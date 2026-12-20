package com.example.examplemod.mineral;

import static com.example.examplemod.DreamRecords.*;
import com.example.examplemod.worldgen.ModFeatures;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import java.util.function.BiConsumer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class DreamMinerals {
    private static final List<Supplier<? extends Item>> catalogue = new ArrayList<>();
    public static final Supplier<Item> HOLDFAST_RING = ITEMS.register("holdfast_ring", HoldfastRing::new);

    private static final class MineralOre extends Block {
        MineralOre(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(OreQuality.PURITY, 0).setValue(OreQuality.IDENTIFIED, false));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> states) {
            states.add(OreQuality.PURITY, OreQuality.IDENTIFIED);
        }

        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            var stack = context.getItemInHand();
            return defaultBlockState().setValue(OreQuality.PURITY, OreQuality.grade(stack))
                    .setValue(OreQuality.IDENTIFIED, OreQuality.known(stack));
        }

        @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
            var stacks = super.getDrops(state, params);
            for (var stack : stacks) if (stack.is(OreQuality.MINERALS))
                OreQuality.mark(stack, state.getValue(OreQuality.PURITY), state.getValue(OreQuality.IDENTIFIED));
            return stacks;
        }

        @Override public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return OreQuality.mark(new ItemStack(this), state.getValue(OreQuality.PURITY), state.getValue(OreQuality.IDENTIFIED));
        }

        // A neighbouring tree may root above a surface outcrop without turning the ore into soil.
        @Override public boolean onTreeGrow(BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> place,
                                            RandomSource random, BlockPos pos, TreeConfiguration tree) {
            return true;
        }
    }

    public static void register() {
        for (String id : List.of("cloudstone", "wood_jade", "frost_marrow", "ruin_iron", "star_sand", "abyss_core",
                "ember_crystal", "thunderstone", "moon_jade", "voidstone", "stellar_iron", "yin_stone")) {
            var ore = BLOCKS.registerBlock(id + "_ore", MineralOre::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE));
            catalogue.add(ITEMS.registerSimpleBlockItem(id + "_ore",ore));
            catalogue.add(ITEMS.registerSimpleItem("raw_" + id));
            catalogue.add(ITEMS.registerSimpleItem(id));
        }
        var binder = ITEMS.registerSimpleItem("elixir_binder");
        catalogue.add(binder);
        ModFeatures.FEATURES.register("dream_deposit", DreamDeposit::new);
        catalogue.add(HOLDFAST_RING);
        for (var use : MineralTalisman.Use.values()) {
            var product = ITEMS.register(use.id, () -> new MineralTalisman(use));
            catalogue.add(product);
            if (use == MineralTalisman.Use.ELIXIR) {
                NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent event) ->
                        event.getBuilder().addRecipe(new IBrewingRecipe() {
                            public boolean isInput(ItemStack stack) { return stack.is(Items.HONEY_BOTTLE); }
                            public boolean isIngredient(ItemStack stack) { return stack.is(binder.get()); }
                            public ItemStack getOutput(ItemStack bottle, ItemStack powder) {
                                return isInput(bottle) && isIngredient(powder)
                                        ? OreQuality.brew(powder, new ItemStack(product.get())) : ItemStack.EMPTY;
                            }
                        }));
            }
        }
    }

    public static void display(CreativeModeTab.Output output) { catalogue.forEach(item -> output.accept(item.get())); }
}
