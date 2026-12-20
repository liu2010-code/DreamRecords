package com.example.examplemod.cloudcompass;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public final class CloudCompassItem extends Item {
    public CloudCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            server.openMenu(
                    new SimpleMenuProvider(
                            (id, inventory, owner) -> new CompassMenu(id, inventory),
                            getDescription()));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    public static Component text(String key, Object... args) {
        return Component.translatable("compass.dreamrecords." + key, args);
    }
}
