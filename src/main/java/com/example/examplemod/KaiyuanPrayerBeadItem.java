package com.example.examplemod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class KaiyuanPrayerBeadItem extends Item {
    public KaiyuanPrayerBeadItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            if (GoldenBell.broken(player)) {
                player.displayClientMessage(Component.translatable("dreamrecords.bell_broken"), true);
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }
            boolean enabled = !player.getData(GoldenBell.ACTIVE);
            player.setData(GoldenBell.ACTIVE, enabled);
            if (enabled) {
                GoldenBell.clearHarmfulEffects(player);
                GoldenBell.repel(player);
            }
            player.displayClientMessage(Component.translatable(enabled ? "message.dreamrecords.bell_on"
                    : "message.dreamrecords.bell_off"), true);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
