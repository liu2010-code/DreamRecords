package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.Set;

final class CompassTravel {
    static double distance(double x, double z, double destX, double destZ) {
        return Math.hypot(destX - x, destZ - z);
    }

    static boolean safe(ServerLevel level, ServerPlayer player, BlockPos p) {
        if (!level.hasChunkAt(p)
                || level.isOutsideBuildHeight(p.below())
                || level.isOutsideBuildHeight(p.above())) return false;
        AABB body =
                new AABB(
                        p.getX() + .19,
                        p.getY(),
                        p.getZ() + .19,
                        p.getX() + .81,
                        p.getY() + 1.8,
                        p.getZ() + .81);
        if (!level.getWorldBorder().isWithinBounds(body)
                || !level.noCollision(player, body)
                || level.containsAnyLiquid(body)) return false;
        for (var d : Direction.Plane.HORIZONTAL) {
            var neighbor = p.relative(d);
            if (!level.hasChunkAt(neighbor) || hazard(level.getBlockState(neighbor))) return false;
            if (level.getBlockState(neighbor.below()).isAir()
                    && level.getBlockState(neighbor.below(2)).isAir()
                    && level.getBlockState(neighbor.below(3)).isAir()) return false;
        }
        var floor = level.getBlockState(p.below());
        return floor.isFaceSturdy(level, p.below(), Direction.UP)
                && floor.getFluidState().isEmpty()
                && !hazard(floor)
                && !hazard(level.getBlockState(p))
                && !hazard(level.getBlockState(p.above()));
    }

    private static boolean hazard(BlockState state) {
        return !state.getFluidState().isEmpty()
                || state.is(BlockTags.FIRE)
                || state.is(BlockTags.CAMPFIRES)
                || state.is(Blocks.BEDROCK)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.CACTUS)
                || state.is(Blocks.SWEET_BERRY_BUSH)
                || state.is(Blocks.POWDER_SNOW)
                || state.is(Blocks.WITHER_ROSE)
                || state.is(Blocks.POINTED_DRIPSTONE)
                || state.is(Blocks.NETHER_PORTAL)
                || state.is(Blocks.END_PORTAL)
                || state.is(Blocks.END_GATEWAY);
    }

    record Trip(BlockPos endpoint, BlockPos target, double length, int price, boolean recall) {}

    static int energy(ServerPlayer p) {
        return p.getInventory().countItem(SPATIAL_SPIRIT_STONE.get());
    }

    static int cost(double length, boolean recall) {
        return Math.max(
                1,
                (int)
                        Math.ceil(
                                length
                                        / (recall
                                                ? CompassConfig.RECALL_RATE.get()
                                                : CompassConfig.LEAP_RATE.get())));
    }

    static Trip plan(ServerPlayer p, CompassData data, CompassSite site, boolean recall) {
        if (recall) {
            var anchor = data.nearestAnchor(p.getUUID(), site, p.blockPosition());
            if (anchor == null) return null;
            double dist = distance(p.getX(), p.getZ(), anchor.getX() + .5, anchor.getZ() + .5);
            return new Trip(anchor, anchor, dist, cost(dist, true), true);
        }
        var candidate = data.target(p.getUUID(), site);
        if (candidate == null) return null;
        var target = candidate.getMiddleBlockPosition(0);
        double dx = target.getX() - p.getX(),
                dz = target.getZ() - p.getZ(),
                dist = Math.hypot(dx, dz);
        double length = Math.min(CompassConfig.STEP.get(), dist - CompassConfig.KEEP.get());
        if (length < 8) return null;
        // Leave enough room to move one block inward on both axes of the landing chunk.
        // At its edge the safety check would need an adjacent chunk that has not been loaded.
        double approach = length - 2.25;
        var end =
                BlockPos.containing(
                        p.getX() + approach * dx / dist,
                        p.getY(),
                        p.getZ() + approach * dz / dist);
        return new Trip(end, target, length, cost(length, false), false);
    }

    static void request(CompassMenu menu, ServerPlayer p, CompassSite site, boolean recall) {
        var level = p.serverLevel();
        var data = CompassData.get(level);
        var id = p.getUUID();
        String action = recall ? "Recall" : "Leap";
        if (p.isPassenger() || p.isSleeping() || p.isSpectator() || p.isFallFlying()) {
            menu.notice("stance");
            return;
        }
        if (data.seconds(id, action, level.getGameTime()) > 0) {
            menu.notice("cooling");
            return;
        }
        var trip = plan(p, data, site, recall);
        if (trip == null) {
            menu.notice(recall ? "locked" : data.target(id, site) == null ? "unscanned" : "walk");
            return;
        }
        if (energy(p) < trip.price) {
            menu.notice("poor");
            return;
        }
        if (!level.getWorldBorder().isWithinBounds(trip.endpoint)) {
            menu.notice("unsafe");
            return;
        }
        if (!data.pendingTravel.add(id)) {
            menu.notice("loading");
            return;
        }
        menu.loading = true;
        menu.notice("loading");
        var origin = p.position();
        var chunk = new ChunkPos(trip.endpoint);
        // Vanilla's temporary chunk ticket expires automatically. No path chunks are requested.
        try {
            level.getChunkSource()
                    .getChunkFuture(chunk.x, chunk.z, ChunkStatus.FULL, true)
                    .copy()
                    .orTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .whenCompleteAsync(
                            (result, error) -> {
                                data.pendingTravel.remove(id);
                                menu.loading = false;
                                if (p.containerMenu != menu
                                        || !menu.stillValid(p)
                                        || p.hasDisconnected()) return;
                                if (error != null || result.orElse(null) == null) {
                                    menu.notice("unsafe");
                                    return;
                                }
                                arrive(menu, p, site, trip, origin);
                            },
                            level.getServer());
        } catch (RuntimeException failure) {
            data.pendingTravel.remove(id);
            menu.loading = false;
            LOGGER.warn("Could not request cloud compass landing chunk {}", chunk, failure);
            menu.notice("unsafe");
        }
    }

    private static void arrive(
            CompassMenu menu,
            ServerPlayer p,
            CompassSite site,
            Trip trip,
            net.minecraft.world.phys.Vec3 origin) {
        var level = p.serverLevel();
        var data = CompassData.get(level);
        var id = p.getUUID();
        boolean recall = trip.recall;
        String action = recall ? "Recall" : "Leap";
        var chunk = new ChunkPos(trip.endpoint);
        if (origin.distanceToSqr(p.position()) > 1
                || data.selected(id) != site
                || p.isPassenger()
                || p.isSleeping()
                || p.isSpectator()
                || p.isFallFlying()) {
            menu.notice("cancelled");
            return;
        }
        var current = plan(p, data, site, recall);
        if (current == null
                || !current.target.equals(trip.target)
                || data.seconds(id, action, level.getGameTime()) > 0) {
            menu.notice("cancelled");
            return;
        }
        var landing = landing(level, p, site, trip, chunk);
        if (landing == null) {
            menu.notice("unsafe");
            return;
        }
        double actual = distance(p.getX(), p.getZ(), landing.getX() + .5, landing.getZ() + .5);
        int price = cost(actual, recall);
        if (price > trip.price || energy(p) < price) {
            menu.notice("poor");
            return;
        }
        var from = p.position();
        if (!p.teleportTo(
                level,
                landing.getX() + .5,
                landing.getY(),
                landing.getZ() + .5,
                Set.of(),
                p.getYRot(),
                p.getXRot())) {
            menu.notice("cancelled");
            return;
        }
        p.setDeltaMovement(0, 0, 0);
        p.fallDistance = 0;
        var inv = p.getInventory();
        for (int i = 0, left = price; i < inv.getContainerSize() && left > 0; i++) {
            var stack = inv.getItem(i);
            if (stack.is(SPATIAL_SPIRIT_STONE.get())) {
                int n = Math.min(left, stack.getCount());
                stack.shrink(n);
                left -= n;
            }
        }
        inv.setChanged();
        data.cooldown(
                id,
                action,
                level.getGameTime(),
                recall ? CompassConfig.RECALL.get() : CompassConfig.LEAP.get());
        CompassEffects.rings(level, from, 2);
        CompassEffects.rings(level, p.position(), recall ? 5 : 2);
        p.closeContainer();
        p.displayClientMessage(CloudCompassItem.text("arrived", price), true);
    }

    private static final int[] HEIGHT_OFFSETS = {0, 1, -1, 2, -2};

    private static BlockPos landing(
            ServerLevel level, ServerPlayer p, CompassSite site, Trip trip, ChunkPos chunk) {
        for (var cursor :
                BlockPos.spiralAround(trip.endpoint, 8, Direction.EAST, Direction.SOUTH)) {
            int x = cursor.getX(), z = cursor.getZ();
            if ((x >> 4) != chunk.x || (z >> 4) != chunk.z) continue;
            double length = distance(p.getX(), p.getZ(), x + .5, z + .5);
            if (trip.recall) {
                if (cost(length, true) > trip.price) continue;
                for (int dy : HEIGHT_OFFSETS) {
                    var foot = new BlockPos(x, trip.endpoint.getY() + dy, z);
                    if (!safe(level, p, foot)) continue;
                    var start = CompassExploration.at(level, site, foot);
                    if (start.isValid()
                            && CompassData.get(level)
                                    .visited(p.getUUID(), site, start.getChunkPos())) return foot;
                }
                continue;
            }
            if (length > trip.length
                    || distance(x + .5, z + .5, trip.target.getX(), trip.target.getZ())
                            < CompassConfig.KEEP.get()) continue;
            var surface =
                    new BlockPos(
                            x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (safe(level, p, surface) && !insideSite(level, surface)) return surface;
        }
        return null;
    }

    private static boolean insideSite(ServerLevel level, BlockPos foot) {
        for (var site : CompassSite.ALL)
            if (CompassExploration.at(level, site, foot).isValid()) return true;
        return false;
    }
}
