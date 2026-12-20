package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;

import com.example.examplemod.heritage.*;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = MODID)
public final class CompassExploration {
    static StructureStart at(ServerLevel level, CompassSite site, BlockPos p) {
        var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(site.key);
        if (structure != null
                && level.structureManager().getAllStructuresAt(p).containsKey(structure)) {
            var start = level.structureManager().getStructureWithPieceAt(p, structure);
            if (start.isValid()
                    && start.getPieces().stream()
                            .anyMatch(
                                    piece ->
                                            piece instanceof CompassFootprint f
                                                    && f.containsCompassVisitor(p))) return start;
        }
        return StructureStart.INVALID_START;
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;
        for (var player : level.getServer().getPlayerList().getPlayers()) {
            if (player.serverLevel() == level
                    && (level.getGameTime() + player.getId()) % 20 == 0
                    && player.isAlive()
                    && !player.isSpectator()) inspect(player);
        }
    }

    private static void inspect(ServerPlayer player) {
        var level = player.serverLevel();
        var data = CompassData.get(level);
        if (player.isHolding(CLOUD_COMPASS.get())) CompassGuidance.update(player, data);
        if (!player.onGround() || player.isPassenger() || player.getAbilities().flying) return;
        var foot = player.blockPosition();
        if (!level.hasChunkAt(foot) || !level.structureManager().hasAnyStructureAt(foot)) return;
        for (var site : CompassSite.ALL) {
            var start = at(level, site, foot);
            if (!start.isValid()) continue;
            SiteCaches.prepare(level, start);
            var landmark = Landmark.valueOf(site.name());
            Journal.mark(player, landmark, "arrived");
            if (start.getPieces().stream()
                            .anyMatch(piece -> piece instanceof Precinct f && f.interior(foot))
                    && CompassTravel.safe(level, player, foot)) {
                Journal.explore(player, landmark);
                if (data.visited(player.getUUID(), site, start.getChunkPos())) continue;
                data.visit(player.getUUID(), site, start.getChunkPos(), foot);
                player.displayClientMessage(
                        CloudCompassItem.text("unlocked", CloudCompassItem.text(site.path)), false);
            }
        }
    }
}
