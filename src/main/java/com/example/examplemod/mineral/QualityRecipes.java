package com.example.examplemod.mineral;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import static com.example.examplemod.DreamRecords.MODID;

final class QualityRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> TYPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    private static final Supplier<RecipeSerializer<Smelt>> SMELTING = TYPES.register("quality_smelting",
            () -> new SimpleCookingSerializer<>(Smelt::new, 200));
    private static final Supplier<RecipeSerializer<Blast>> BLASTING = TYPES.register("quality_blasting",
            () -> new SimpleCookingSerializer<>(Blast::new, 100));

    static final class Smelt extends SmeltingRecipe {
        Smelt(String group, CookingBookCategory category, Ingredient input, ItemStack result, float xp, int time) {
            super(group, category, input, result, xp, time);
        }
        @Override public RecipeSerializer<?> getSerializer() { return SMELTING.get(); }
        @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
            return OreQuality.transfer(input.item(), super.assemble(input, registries));
        }
    }

    static final class Blast extends BlastingRecipe {
        Blast(String group, CookingBookCategory category, Ingredient input, ItemStack result, float xp, int time) {
            super(group, category, input, result, xp, time);
        }
        @Override public RecipeSerializer<?> getSerializer() { return BLASTING.get(); }
        @Override public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
            return OreQuality.transfer(input.item(), super.assemble(input, registries));
        }
    }

    private static final Supplier<RecipeSerializer<Craft>> CRAFTING = TYPES.register("quality_crafting",
            () -> new RecipeSerializer<Craft>() {
                public MapCodec<Craft> codec() {
                    return RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(Craft::new, Craft::recipe);
                }
                public StreamCodec<RegistryFriendlyByteBuf, Craft> streamCodec() {
                    return RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(Craft::new, Craft::recipe);
                }
            });

    record Craft(ShapelessRecipe recipe) implements CraftingRecipe {
        public RecipeSerializer<?> getSerializer() { return CRAFTING.get(); }
        public String getGroup() { return recipe.getGroup(); }
        public CraftingBookCategory category() { return recipe.category(); }
        public NonNullList<Ingredient> getIngredients() { return recipe.getIngredients(); }
        public ItemStack getResultItem(HolderLookup.Provider access) { return recipe.getResultItem(access); }
        public boolean matches(CraftingInput input, Level level) { return recipe.matches(input, level); }
        public boolean canCraftInDimensions(int width, int height) { return recipe.canCraftInDimensions(width, height); }

        public ItemStack assemble(CraftingInput input, HolderLookup.Provider access) {
            var output = recipe.assemble(input, access);
            int minimum = 4;
            boolean identified = true;
            for (var stack : input.items()) {
                if (stack.is(OreQuality.MINERALS)) {
                    minimum = Math.min(minimum, OreQuality.grade(stack));
                    identified &= OreQuality.known(stack);
                }
            }
            if (minimum == 4) return output;
            OreQuality.mark(output, minimum, identified);
            if (output.getItem() instanceof com.example.examplemod.relic.RelicVessel)
                return OreQuality.finish(access, "relic_capacity", output);
            if (output.is(com.example.examplemod.arts.Arts.mineral("ward_array")))
                return OreQuality.finish(access, "formation_duration", output);
            if (output.is(com.example.examplemod.arts.Arts.mineral("elixir_binder")))
                return OreQuality.finish(access, "elixir_duration", output);
            return output;
        }
    }

    static void register(IEventBus bus) { TYPES.register(bus); }
}
