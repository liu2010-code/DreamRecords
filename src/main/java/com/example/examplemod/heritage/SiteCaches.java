package com.example.examplemod.heritage;

import static com.example.examplemod.DreamRecords.MODID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.registries.*;

import java.util.Locale;
import java.util.function.Supplier;

@EventBusSubscriber(modid = MODID)
public final class SiteCaches {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);
    private static final Supplier<AttachmentType<CompoundTag>> INSTALLED =
            ATTACHMENTS.register(
                    "precinct_fixtures",
                    () ->
                            AttachmentType.builder(() -> new CompoundTag())
                                    .serialize(CompoundTag.CODEC)
                                    .build());

    public static void prepare(ServerLevel level, StructureStart start) {
        for (var piece : start.getPieces()) {
            if (!(piece instanceof Precinct site)) continue;
            var home = site.point(0);
            var homeChunk = level.getChunkSource().getChunkNow(home.getX() >> 4, home.getZ() >> 4);
            String guideKey = "guide/" + home.asLong();
            if (homeChunk != null && SiteGuide.place(level, site)) {
                var installed = homeChunk.getData(INSTALLED);
                if (!installed.contains(guideKey)) {
                    installed.putBoolean(guideKey, true);
                    homeChunk.setUnsaved(true);
                }
            }
            for (int i = 1; i < site.landmark().size(); i++) {
                BlockPos pos = site.point(i);
                LevelChunk chunk =
                        level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
                if (chunk == null) continue;
                String key = Long.toString(pos.asLong());
                if (chunk.getData(INSTALLED).contains(key) || !clear(level, pos)) continue;
                if (!level.setBlock(pos, Blocks.CHEST.defaultBlockState(), 3)
                        || !(level.getBlockEntity(pos) instanceof ChestBlockEntity chest)) continue;
                String tier =
                        i == site.landmark().size() - 1
                                ? "treasury"
                                : i == site.landmark().size() - 2 ? "hidden" : "ordinary";
                String path =
                        "chests/" + site.landmark().name().toLowerCase(Locale.ROOT) + "/" + tier;
                chest.setLootTable(
                        ResourceKey.create(
                                Registries.LOOT_TABLE,
                                ResourceLocation.fromNamespaceAndPath(MODID, path)),
                        level.random.nextLong());
                chest.setChanged();
                chunk.getData(INSTALLED).putString(key, tier);
                chunk.setUnsaved(true);
            }
        }
    }

    static boolean clear(ServerLevel level, BlockPos pos) {
        return (level.isEmptyBlock(pos) || level.getBlockState(pos).is(Blocks.SNOW))
                && level.isEmptyBlock(pos.above())
                && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @SubscribeEvent
    public static void open(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer p)
                || p.isSpectator()
                || p.serverLevel().dimension() != Level.OVERWORLD
                || !(event.getContainer() instanceof net.minecraft.world.inventory.ChestMenu menu))
            return;
        var inventory = menu.getContainer();
        if (inventory instanceof ChestBlockEntity chest) opened(p, chest.getBlockPos());
        else if (inventory instanceof net.minecraft.world.CompoundContainer pair) {
            // A player can extend a generated cache with a second chest. Identify its original
            // half.
            var level = p.serverLevel();
            for (var site : Landmark.values()) {
                var structure =
                        level.registryAccess()
                                .registryOrThrow(Registries.STRUCTURE)
                                .get(site.site().key);
                if (structure == null) continue;
                var start =
                        level.structureManager()
                                .getStructureWithPieceAt(p.blockPosition(), structure);
                for (var piece : start.getPieces()) {
                    if (!(piece instanceof Precinct precinct)) continue;
                    for (int index = site.size() - 2; index < site.size(); index++) {
                        var pos = precinct.point(index);
                        if (level.hasChunkAt(pos)
                                && level.getBlockEntity(pos) instanceof ChestBlockEntity chest
                                && pair.contains(chest)) opened(p, pos);
                    }
                }
            }
        }
    }

    private static void opened(ServerPlayer p, BlockPos pos) {
        var level = p.serverLevel();
        String tier =
                level.getChunkAt(pos).getData(INSTALLED).getString(Long.toString(pos.asLong()));
        if (!tier.equals("treasury") && !tier.equals("hidden")) return;
        for (Landmark landmark : Landmark.values()) {
            var structure =
                    level.registryAccess()
                            .registryOrThrow(Registries.STRUCTURE)
                            .get(landmark.site().key);
            if (structure == null) continue;
            var start = level.structureManager().getStructureWithPieceAt(pos, structure);
            for (var piece : start.getPieces()) {
                if (!(piece instanceof Precinct site)
                        || !site.point(landmark.size() - (tier.equals("hidden") ? 2 : 1))
                                .equals(pos)) continue;
                if (tier.equals("treasury")) RelicClaims.claim(p, landmark);
                else if (Journal.mark(p, landmark, "hidden"))
                    p.displayClientMessage(Component.translatable("heritage.hidden"), true);
                return;
            }
        }
    }
}
