package com.example.examplemod;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

@EventBusSubscriber(modid = DreamRecords.MODID)
public final class KaitianAxeItem extends CrystalWeaponItem {
    public KaitianAxeItem() {
        // 1 base player damage + 4 from netherite + 15 from the axe.
        super(Tiers.NETHERITE.createToolProperties(BlockTags.MINEABLE_WITH_AXE), 15);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable("tooltip.dreamrecords.axe_damage").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.dreamrecords.axe_sweep").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ItemAbilities.DEFAULT_AXE_ACTIONS.contains(ability) || super.canPerformAction(stack, ability);
    }

    @SubscribeEvent
    public static void strikeStatue(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        var pos = event.getPos();
        Level level = event.getLevel();
        if (!event.getItemStack().is(DreamRecords.KAITIAN_AXE.get()) || player.isSpectator()
                || !player.canInteractWithBlock(pos, 0) || !level.getBlockState(pos).is(DreamRecords.LAOJUNYAN.get())) return;
        event.setCanceled(true);
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && player instanceof ServerPlayer serverPlayer
                && level.mayInteract(player, pos) && level.getWorldBorder().isWithinBounds(pos)) {
            Vec3 hit = Vec3.atCenterOf(pos);
            if (event.getFace() != null) hit = hit.relative(event.getFace(), .5);
            DreamGate.open(serverPlayer, pos, hit);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack axe = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (GoldenBell.broken(player)) {
                player.displayClientMessage(Component.translatable("dreamrecords.bell_broken"), true);
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }
            boolean enabled = !axe.getOrDefault(WeaponCrystal.AXE_SHIELD.get(), false);
            axe.set(WeaponCrystal.AXE_SHIELD.get(), enabled);
            if (enabled) {
                GoldenBell.clearHarmfulEffects(player);
                GoldenBell.repel(player);
            }
            player.displayClientMessage(Component.translatable(enabled ? "message.dreamrecords.bell_on"
                    : "message.dreamrecords.bell_off"), true);
        }
        return InteractionResultHolder.sidedSuccess(axe, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        return player == null ? InteractionResult.PASS : use(context.getLevel(), player, context.getHand()).getResult();
    }

    @SubscribeEvent
    public static void useOnEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getItemStack().getItem() instanceof KaitianAxeItem axe && !event.getEntity().isSpectator()) {
            event.setCancellationResult(axe.use(event.getLevel(), event.getEntity(), event.getHand()).getResult());
            event.setCanceled(true);
        }
    }
}
