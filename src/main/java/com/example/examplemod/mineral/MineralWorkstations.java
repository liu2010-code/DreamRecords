package com.example.examplemod.mineral;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import static com.example.examplemod.DreamRecords.MODID;

@EventBusSubscriber(modid = MODID)
public final class MineralWorkstations {
    static final TagKey<Item> REFINED = tag("refinable_minerals");
    private static final TagKey<Item> PAPER = tag("assay_supplies");
    private static final TagKey<Item> CATALYST = tag("refining_catalysts");
    private static TagKey<Item> tag(String name) { return TagKey.create(Registries.ITEM, OreQuality.id(name)); }

    @SubscribeEvent public static void work(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || player.isSpectator()
                || !player.isAlive() || !player.getMainHandItem().is(OreQuality.MINERALS)) return;
        var state = event.getLevel().getBlockState(event.getPos());
        boolean assay = state.is(Blocks.CARTOGRAPHY_TABLE);
        if (!assay && !state.is(Blocks.SMITHING_TABLE)) return;
        if (player instanceof ServerPlayer serverPlayer) process(serverPlayer, assay);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    private static void process(ServerPlayer player, boolean assay) {
        var material = player.getMainHandItem();
        var supply = player.getOffhandItem();
        int grade = OreQuality.grade(material);
        if (assay && OreQuality.known(material)) {
            player.displayClientMessage(Component.translatable("ore_quality.grade." + grade), true);
            return;
        }
        if (assay ? !supply.is(PAPER) : !material.is(REFINED) || !OreQuality.known(material)
                || material.getCount() < 3 || grade >= 2 || !supply.is(CATALYST)) {
            player.displayClientMessage(Component.translatable(assay ? "ore_quality.assay_hint" : "ore_quality.refine_hint"), true);
            return;
        }
        if (!assay && !OreQuality.canRefine(player, material)) return;
        int outputGrade = assay ? grade : grade + 1;
        var output = OreQuality.mark(material.copyWithCount(1), outputGrade, true);
        material.shrink(assay ? 1 : 3);
        supply.shrink(1);
        if (material.isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, output);
        else if (!player.getInventory().add(output)) player.drop(output, false);
        player.displayClientMessage(Component.translatable("ore_quality.grade." + outputGrade), true);
    }
}
