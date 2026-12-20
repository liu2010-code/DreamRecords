package com.example.examplemod.mineral;

import com.example.examplemod.cultivation.RealmRules;

import com.example.examplemod.heritage.Journal;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

final class MineralTalisman extends Item {
    enum Use {
        MANUAL("cloudstep_manual", MobEffects.JUMP, 200, 160),
        ELIXIR("spring_elixir", MobEffects.REGENERATION, 160, 60),
        ARRAY("ward_array", MobEffects.DAMAGE_RESISTANCE, 240, 480),
        STAR("sidereal_seal", MobEffects.SLOW_FALLING, 600, 240),
        ASCENSION("ascension_seal", MobEffects.LEVITATION, 60, 600);
        final String id;
        final Holder<MobEffect> effect;
        final int duration, cooldown;
        Use(String id, Holder<MobEffect> effect, int duration, int cooldown) {
            this.id=id; this.effect=effect; this.duration=duration; this.cooldown=cooldown;
        }
    }
    private int tier() {
        return switch (use) {
            case MANUAL, ARRAY, ELIXIR -> 0;
            case STAR -> 4;
            case ASCENSION -> 5;
        };
    }

    private final Use use;
    MineralTalisman(Use use) { super(new Properties().stacksTo(use == Use.ELIXIR ? 16 : 1)); this.use=use; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer owner) {
            if (!RealmRules.require(owner, tier())) return InteractionResultHolder.fail(stack);
            if (use == Use.ARRAY) {
                for (var ally : owner.serverLevel().getPlayers(p -> p.distanceToSqr(owner) <= 36 && (p == owner || p.isAlliedTo(owner))))
                    RealmRules.guard(ally, use.duration, tier());
                for (int i=0; i<24; i++) {
                    double angle = Math.PI*i/12;
                    owner.serverLevel().sendParticles(ParticleTypes.END_ROD,owner.getX()+6*Math.cos(angle),owner.getY()+.2,owner.getZ()+6*Math.sin(angle),1,0,0,0,0);
                }
            } else if (use == Use.ELIXIR) com.example.examplemod.arts.Alchemy.consume(owner, stack);
            else grant(owner);
            if (use == Use.ASCENSION) {
                owner.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING,400));
                if (!Journal.pages(owner).getBoolean("FirstAscension")) {
                    Journal.pages(owner).putBoolean("FirstAscension",true);
                    owner.displayClientMessage(Component.translatable("mineral.ascension.first"),false);
                }
            }
            if (use == Use.ELIXIR && !owner.getAbilities().instabuild) stack.shrink(1);
            owner.getCooldowns().addCooldown(this,use.cooldown);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    private void grant(Player player) { player.addEffect(new MobEffectInstance(use.effect,use.duration)); }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (use == Use.ELIXIR) {
            var tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
            if (tag.contains("ElixirGrade")) {
                int grade = net.minecraft.util.Mth.clamp(tag.getInt("ElixirGrade"), 1, 3);
                if (tag.getBoolean("QiElixir")) lines.add(Component.literal("恢复 " + 8 * grade + " 点灵气"));
                else lines.add(Component.literal("生命恢复 " + OreQuality.effective(stack, 160 * grade) / 20.0 + " 秒"));
                return;
            }
        }
        if (use != Use.ELIXIR) lines.add(RealmRules.minimum(tier()));
        lines.add(Component.translatable("mineral.use."+use.id));
    }
}
