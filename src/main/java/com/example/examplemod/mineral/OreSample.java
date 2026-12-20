package com.example.examplemod.mineral;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredRegister;
import static com.example.examplemod.DreamRecords.MODID;

public record OreSample() implements LootItemFunction {
    static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, MODID);
    private static final Supplier<LootItemFunctionType<OreSample>> TYPE = FUNCTIONS.register("regional_ore_sample",
            () -> new LootItemFunctionType<>(MapCodec.unit(new OreSample())));

    @Override public ItemStack apply(ItemStack stack, LootContext context) {
        int grade = OreQuality.sample(context.getLevel().registryAccess(), "regional_cache", context.getRandom().nextInt(1000));
        return OreQuality.mark(stack, grade, false);
    }

    @Override public LootItemFunctionType<?> getType() { return TYPE.get(); }
}
