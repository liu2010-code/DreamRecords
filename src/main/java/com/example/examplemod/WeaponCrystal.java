package com.example.examplemod;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.example.examplemod.DreamRecords.*;

enum WeaponCrystal {
    GOLD(1, PRAYER_BEAD_ESSENCE, ChatFormatting.GOLD),
    RED(2, TORCH_ESSENCE, ChatFormatting.RED),
    GREEN(4, HIJAB_ESSENCE, ChatFormatting.GREEN);

    static final int ALL = 7;
    static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    static final Supplier<DataComponentType<Integer>> INFUSIONS = COMPONENTS.register("crystal_infusions", () ->
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0, ALL)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    static final Supplier<DataComponentType<Boolean>> AXE_SHIELD = COMPONENTS.register("axe_shield_enabled", () ->
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    final int bit;
    final Supplier<Item> essence;
    final ChatFormatting color;

    WeaponCrystal(int bit, Supplier<Item> essence, ChatFormatting color) {
        this.bit = bit;
        this.essence = essence;
        this.color = color;
    }

    static int mask(ItemStack weapon) {
        if (weapon.is(KAITIAN_AXE.get())) return ALL;
        return weapon.is(QINGLONG_YANYUEDAO.get()) ? weapon.getOrDefault(INFUSIONS.get(), 0) : 0;
    }

    boolean heldBy(Player player) {
        return suppliesPower(player.getMainHandItem()) || suppliesPower(player.getOffhandItem());
    }

    private boolean suppliesPower(ItemStack stack) {
        if (this == GOLD && stack.is(KAITIAN_AXE.get())) return stack.getOrDefault(AXE_SHIELD.get(), false);
        return (mask(stack) & bit) != 0;
    }

    static int ingredientBit(ItemStack ingredient) {
        for (var crystal : values()) {
            if (ingredient.is(crystal.essence.get())) return crystal.bit;
        }
        return 0;
    }
}
