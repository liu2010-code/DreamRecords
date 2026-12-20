package com.example.examplemod;

import com.example.examplemod.cultivation.RealmRules;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@net.neoforged.fml.common.EventBusSubscriber(modid = DreamRecords.MODID)
public class QinglongBladeItem extends CrystalWeaponItem {
    private static final int WEAKNESS_TICKS = 60;
    private static final int ARMOR_REND_TICKS = 100;
    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DreamRecords.MODID);
    public static final DeferredHolder<MobEffect, MobEffect> ARMOR_REND = EFFECTS.register("armor_rend", () ->
            new MobEffect(MobEffectCategory.HARMFUL, 0xB96649) {}.addAttributeModifier(Attributes.ARMOR,
                    ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "armor_rend"),
                    -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public QinglongBladeItem() {
        // Player base (1) and netherite (4) bring the equipped total to 30.
        super(createToolProperties(), 25);
    }

    private static void weaken(Player player) {
        if (!player.level().isClientSide()) player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WEAKNESS_TICKS));
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        if (entity instanceof Player player && hand == InteractionHand.MAIN_HAND) weaken(player);
        return false;
    }

    private static boolean isCrystalWeaponAttack(DamageSource source) {
        return source.getDirectEntity() instanceof LivingEntity wielder && wielder == source.getEntity()
                && wielder.getMainHandItem().getItem() instanceof CrystalWeaponItem
                && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
    }

    @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void blockedStrike(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (isCrystalWeaponAttack(event.getSource()) && RealmRules.tier(event.getEntity()) > 0)
            event.setCanceled(true);
    }

    public static void rendBeforeArmor(LivingEntity target, DamageSource source, float amount) {
        if (amount > 0 && isCrystalWeaponAttack(source) && RealmRules.tier(target) == 0) {
            target.addEffect(new MobEffectInstance(ARMOR_REND, ARMOR_REND_TICKS), source.getEntity());
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player) weaken(player);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.dreamrecords.blade_damage").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.dreamrecords.blade_sweep").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.dreamrecords.blade_cost").withStyle(ChatFormatting.GRAY));
    }
}
