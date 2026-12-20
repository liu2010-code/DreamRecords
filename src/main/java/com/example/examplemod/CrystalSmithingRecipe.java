package com.example.examplemod;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.example.examplemod.DreamRecords.*;

public final class CrystalSmithingRecipe implements SmithingRecipe {
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    private static final CrystalSmithingRecipe INSTANCE = new CrystalSmithingRecipe();
    private static final Supplier<RecipeSerializer<CrystalSmithingRecipe>> SERIALIZER = SERIALIZERS.register("crystal_smithing", () -> new RecipeSerializer<CrystalSmithingRecipe>() {
        @Override public MapCodec<CrystalSmithingRecipe> codec() { return MapCodec.unit(INSTANCE); }
        @Override public StreamCodec<RegistryFriendlyByteBuf, CrystalSmithingRecipe> streamCodec() { return StreamCodec.unit(INSTANCE); }
    });

    @Override public boolean isTemplateIngredient(ItemStack stack) { return stack.isEmpty(); }
    @Override public boolean isBaseIngredient(ItemStack stack) { return stack.is(QINGLONG_YANYUEDAO.get()); }
    @Override public boolean isAdditionIngredient(ItemStack stack) { return WeaponCrystal.ingredientBit(stack) != 0; }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        int bit = WeaponCrystal.ingredientBit(input.addition());
        return input.template().isEmpty() && isBaseIngredient(input.base()) && bit != 0 && (WeaponCrystal.mask(input.base()) & bit) == 0;
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        int mask = WeaponCrystal.mask(input.base()) | WeaponCrystal.ingredientBit(input.addition());
        if (mask == WeaponCrystal.ALL) {
            var axe = input.base().transmuteCopy(KAITIAN_AXE.get(), 1);
            axe.remove(WeaponCrystal.INFUSIONS.get());
            return axe;
        }
        var blade = input.base().copyWithCount(1);
        blade.set(WeaponCrystal.INFUSIONS.get(), mask);
        return blade;
    }

    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return KAITIAN_AXE.toStack(); }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER.get(); }
    @Override public boolean isIncomplete() { return false; }
    @Override public boolean isSpecial() { return true; }
}
