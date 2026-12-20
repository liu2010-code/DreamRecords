package com.example.examplemod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Gives the Patchouli guide once per player when Patchouli is installed. */
@EventBusSubscriber(modid = DreamRecords.MODID)
public final class DreamGuidebook {
    private static final String GIVEN = "DreamRecordsMengyiGuideGiven";
    private DreamGuidebook() {}

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || player.getPersistentData().getBoolean(GIVEN)) return;
        ItemStack guide = create();
        if (guide.isEmpty()) return;
        if (!player.getInventory().add(guide)) player.drop(guide, false);
        player.getPersistentData().putBoolean(GIVEN, true);
    }

    private static ItemStack create() {
        var patchouli = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("patchouli", "guide_book"));
        if (patchouli == net.minecraft.world.item.Items.AIR) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(patchouli);
        CompoundTag tag = new CompoundTag();
        tag.putString("patchouli:book", DreamRecords.MODID + ":mengyi");
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }
}
