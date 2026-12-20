package com.example.examplemod.exploration;

import static com.example.examplemod.DreamRecords.*;
import static net.minecraft.commands.Commands.literal;
import com.example.examplemod.DreamGate;
import com.example.examplemod.cultivation.Cultivation;
import com.example.examplemod.heritage.Journal;
import com.example.examplemod.quest.SpecialQuests;
import com.example.examplemod.relic.*;
import com.example.examplemod.storage.StorageRings;
import com.example.examplemod.technique.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = MODID)
public final class Expeditions {
    public static boolean cleared(ServerPlayer player, Sanctuary site) {
        return Journal.pages(player).getBoolean("expedition.seal." + site.id);
    }

    static boolean eligible(ServerPlayer player, Sanctuary site) {
        if (Cultivation.get(player).rank().index() < site.rank) return false;
        if (site == Sanctuary.ABYSS)
            for (var earlier : Sanctuary.values()) if (earlier != site && !cleared(player, earlier)) return false;
        return true;
    }

    @SubscribeEvent public static void guide(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal("expeditions").executes(ctx -> {
            var p = ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.translatable("expedition.guide"));
            for (var site : Sanctuary.values()) {
                var center = site.center(p.blockPosition().getX(), p.blockPosition().getZ());
                p.sendSystemMessage(Component.translatable("expedition.entry", site.label("name"),
                        site.requiredRank().name(), center.getX(), center.getZ(), cleared(p, site) ? "◆" : "◇"));
            }
            return 1;
        }));
    }

    @SubscribeEvent public static void arrival(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo().equals(DreamGate.DREAM)) event.getEntity().sendSystemMessage(Component.translatable("expedition.arrival"));
    }

    @SubscribeEvent public static void altar(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getLevel().dimension() != DreamGate.DREAM) return;
        var pos = event.getPos();
        var site = Sanctuary.nearby(pos.getX(), pos.getZ(), 0);
        if (site == null || pos.getY() != site.floor + 1 || !event.getLevel().getBlockState(pos).is(Blocks.LODESTONE)) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.isAlive()) return;
        if (site == Sanctuary.ABYSS && SpecialQuests.interact(p, pos)) return;
        if (!eligible(p, site)) p.sendSystemMessage(Component.translatable("expedition.lock", site.requiredRank().name()));
        else if (!event.getItemStack().is(ExpeditionItems.plant(site).asItem()))
            p.sendSystemMessage(Component.translatable("expedition.offering", ExpeditionItems.plant(site).getName()));
        else if (SanctuaryBattle.start(p, site, pos)) event.getItemStack().consume(1, p);
    }

    @SubscribeEvent public static void feed(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob beast) || event.getHand() != InteractionHand.MAIN_HAND
                || event.getLevel().dimension() != DreamGate.DREAM || event.getEntity().isSpectator()) return;
        var id = beast.getPersistentData().getString("ExpeditionBeast");
        if (id.isEmpty()) return;
        for (var site : Sanctuary.values()) {
            if (!site.id.equals(id) || !event.getItemStack().is(ExpeditionItems.plant(site).asItem())) continue;
            if (event.getEntity() instanceof ServerPlayer p) {
                var center = site.center(beast.blockPosition().getX(), beast.blockPosition().getZ());
                var pos = center.offset(6, -2, -6);
                p.sendSystemMessage(Component.translatable("expedition.cache", pos.getX(), pos.getY(), pos.getZ()));
                beast.heal(4);
                event.getItemStack().consume(1, p);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
    }

    static void reward(ServerPlayer player, Sanctuary site) {
        if (!eligible(player, site)) return;
        boolean first = !cleared(player, site);
        Journal.pages(player).putBoolean("expedition.seal." + site.id, true);
        give(player, new ItemStack(BuiltInRegistries.ITEM.get(Techniques.id(site.mineral)), first ? 2 : 1));
        Cultivation.awardExperience(player, (site.rank + 1) * (first ? 30 : 6));
        if (first) {
            String manual = switch (site) {
                case CLOUD -> "jade_breath";
                case GROVE -> "restoring_circle";
                case SNOW -> "glacier_ward";
                case RUINS -> "echo_record";
                case SKY -> "star_lance";
                case ABYSS -> "returning_tide";
            };
            var id = Techniques.id(manual);
            var art = Techniques.find(player, id);
            if (art != null) give(player, TechniqueManual.stack(TECHNIQUE_MANUAL.get(), id, art));
            if (site == Sanctuary.SKY || site == Sanctuary.ABYSS) {
                var relicId = Techniques.id(site == Sanctuary.SKY ? "armillary_sphere" : "crane_crown");
                var relic = player.registryAccess().registryOrThrow(Relics.KEY).get(relicId);
                if (relic != null) give(player, RelicVessel.stack(RELIC_VESSEL.get(), relicId, relic));
            }
            if (site == Sanctuary.ABYSS) {
                give(player, StorageRings.TIDE_RING.toStack());
                player.sendSystemMessage(Component.literal("前班守潮者在磁石上留下了交班记录。持镇潮阵盘右击磁石，或用 /specialquest 查看终阵图与羽化献核。"));
            }
        }
        player.sendSystemMessage(Component.translatable(first ? "expedition.first" : "expedition.repeat", site.label("name")));
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}

