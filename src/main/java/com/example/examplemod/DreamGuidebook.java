package com.example.examplemod;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = DreamRecords.MODID)
public final class DreamGuidebook {
    static final ResourceLocation BOOK = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "mengyi");
    static final String GIVEN = "DreamRecordsMengyiGuideV2";
    private static final String PENDING = GIVEN + "Pending";
    private DreamGuidebook() {}

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) deliver(player);
    }

    @SubscribeEvent
    public static void retry(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 40 == 0
                && player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(PENDING)) {
            deliver(player);
        }
    }

    // Patchouli 1.21 registers its own ResourceLocation component. Keep the dependency optional.
    @SuppressWarnings("unchecked")
    static void deliver(ServerPlayer player) {
        var data = player.getPersistentData();
        var persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GIVEN)) return;
        var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("patchouli:guide_book"));
        var component = (DataComponentType<ResourceLocation>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(
                ResourceLocation.parse("patchouli:book"));
        persisted.remove(PENDING);
        if (item.isEmpty() || component == null) return;

        // The old login flag could refer to a broken book. Repair that copy in place.
        var inventory = player.getInventory();
        ItemStack legacy = ItemStack.EMPTY;
        boolean found = false;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var stack = inventory.getItem(i);
            if (!stack.is(item.get())) continue;
            if (BOOK.equals(stack.get(component))) {
                found = true;
                break;
            }
            if (!stack.has(component) && BOOK.toString().equals(stack.getOrDefault(
                    DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString("patchouli:book"))) {
                legacy = stack;
            }
        }
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        if (!found) {
            if (legacy.isEmpty() && inventory.getFreeSlot() < 0) {
                persisted.putBoolean(PENDING, true);
                return;
            }
            var guide = legacy.isEmpty() ? new ItemStack(item.get()) : legacy;
            guide.set(component, BOOK);
            if (legacy.isEmpty()) {
                if (!inventory.add(guide)) {
                    persisted.putBoolean(PENDING, true);
                    return;
                }
            } else {
                CustomData.update(DataComponents.CUSTOM_DATA, guide, tag -> tag.remove("patchouli:book"));
                inventory.setChanged();
            }
        }
        persisted.putBoolean(GIVEN, true);
        data.remove("DreamRecordsMengyiGuideGiven");
    }
}
