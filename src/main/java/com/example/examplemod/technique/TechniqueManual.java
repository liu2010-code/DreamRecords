package com.example.examplemod.technique;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

public final class TechniqueManual extends Item {
    public TechniqueManual() { super(new Properties().stacksTo(16)); }

    static ResourceLocation technique(ItemStack stack) {
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return data.contains("technique") ? ResourceLocation.tryParse(data.getString("technique")) : null;
    }

    public static ItemStack stack(Item item, ResourceLocation id, Technique technique) {
        var stack = new ItemStack(item);
        var tag = new CompoundTag();
        tag.putString("technique", id.toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (technique.bookModel() > 0) stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(technique.bookModel()));
        return stack;
    }

    @Override public Component getName(ItemStack stack) {
        var id = technique(stack);
        return id == null ? super.getName(stack) : Component.translatable("technique.manual", Technique.name(id));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);
        var id = technique(stack);
        if (!com.example.examplemod.cultivation.Cultivation.inDream(serverPlayer)) {
            serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.literal("功法须入梦后才能研习。"), true);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        var result = id == null ? Techniques.Result.UNKNOWN : Techniques.learn(serverPlayer, id);
        TechniqueCommands.feedback(serverPlayer, id, result);
        if (result != Techniques.Result.LEARNED) return InteractionResultHolder.fail(stack);
        stack.consume(1, player);
        return InteractionResultHolder.consume(stack);
    }
}
