package com.example.examplemod;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.AABB;

abstract class CrystalWeaponItem extends SwordItem {
    protected CrystalWeaponItem(Tool tool, int attackBonus) {
        super(Tiers.NETHERITE, new Properties().attributes(createAttributes(Tiers.NETHERITE, attackBonus, -2.0F)
                .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(
                        ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "qinglong_reach"),
                        1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .withTooltip(false)), tool);
    }

    @Override
    public AABB getSweepHitBox(ItemStack stack, Player player, Entity target) {
        return target.getBoundingBox().inflate(1.65D, 0.35D, 1.65D);
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int level = super.getEnchantmentLevel(stack, enchantment);
        return enchantment.is(Enchantments.UNBREAKING) ? Math.max(3, level) : level;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        var enchantments = new ItemEnchantments.Mutable(stack.getTagEnchantments());
        enchantments.upgrade(lookup.getOrThrow(Enchantments.UNBREAKING), 3);
        return enchantments.toImmutable();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int infusions = WeaponCrystal.mask(stack);
        for (var crystal : WeaponCrystal.values()) {
            if ((infusions & crystal.bit) != 0) lines.add(crystal.essence.get().getDescription().copy().withStyle(crystal.color));
        }
        if (context.registries() != null) {
            var unbreaking = context.registries().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
            if (stack.getTagEnchantments().getLevel(unbreaking) < 3) lines.add(Enchantment.getFullname(unbreaking, 3));
        }
    }
}
