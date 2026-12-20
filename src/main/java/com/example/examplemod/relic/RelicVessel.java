package com.example.examplemod.relic;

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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import java.util.List;

public final class RelicVessel extends Item {
    public RelicVessel() { super(new Properties().stacksTo(1)); }

    static ResourceLocation id(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains("relic") ? ResourceLocation.tryParse(tag.getString("relic")) : null;
    }

    public static ItemStack stack(Item item, ResourceLocation id, Relic relic) {
        var stack = new ItemStack(item);
        var tag = new CompoundTag();
        tag.putString("relic", id.toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(relic.model()));
        return stack;
    }

    @Override public Component getName(ItemStack stack) {
        var id = id(stack);
        return id == null ? super.getName(stack) : Relic.name(id);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        var key = id(stack);
        if (key != null && context.registries() != null) {
            context.registries().lookup(Relics.KEY)
                    .flatMap(registry -> registry.get(net.minecraft.resources.ResourceKey.create(Relics.KEY, key)))
                    .ifPresent(holder -> lines.add(Component.translatable("dreamrecords.required_rank", holder.value().rank().name())));
        }
        lines.add(Component.translatable("relic.bind_hint"));
    }

    static ItemStack findCarried(Player player, ResourceLocation wanted) {
        for (var stack : player.getInventory().items) {
            if (stack.getItem() instanceof RelicVessel && wanted.equals(id(stack))) return stack;
        }
        var offhand = player.getOffhandItem();
        return offhand.getItem() instanceof RelicVessel && wanted.equals(id(offhand)) ? offhand : ItemStack.EMPTY;
    }

    static Relics.Result bindStack(ServerPlayer player, ItemStack stack) {
        var id = id(stack);
        var result = id == null ? Relics.Result.UNKNOWN : Relics.bind(player, id, stack);
        if (result == Relics.Result.BOUND) stack.consume(1, player);
        return result;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        var stack = p.getItemInHand(hand);
        if (!(p instanceof ServerPlayer player)) return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        var result = bindStack(player, stack);
        RelicCommands.feedback(player, result);
        if (result != Relics.Result.BOUND) return InteractionResultHolder.fail(stack);
        return InteractionResultHolder.consume(stack);
    }
}
