package com.example.examplemod.cloudcompass;

import static com.example.examplemod.DreamRecords.*;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.Util;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = MODID)
public final class CompassSearch {
    // Region tickets use FULL minus radius. Request only structure starts, never full chunks.
    private static final int START_RADIUS = ChunkLevel.byStatus(FullChunkStatus.FULL)
            - ChunkLevel.byStatus(ChunkStatus.STRUCTURE_STARTS);
    private static final TicketType<ChunkPos> SEARCH = TicketType.create(
            MODID + ":compass", Comparator.comparingLong(ChunkPos::toLong), 600);

    private record Candidate(ChunkPos pos, RandomSpreadStructurePlacement placement) {}

    private static final int WINDOW = 3;
    private record Probe(ChunkPos pos, CompletableFuture<Boolean> possible) {}
    private record Key(CompassSite site, long pos) {}

    // A failed M09 lookup offers another band around the original point, for this session only.
    private record Band(ChunkPos origin, int inner, int outer) {}
    private final Map<ServerPlayer, Band> extensions = new WeakHashMap<>();

    private static final class Job {
        final UUID owner;
        final net.minecraft.server.network.ServerGamePacketListenerImpl connection;
        final CompassSite site;
        final boolean walking;
        final Band band;
        final Iterator<Candidate> candidates;
        int scanned, polls;
        ChunkPos fallback;
        final ArrayDeque<Probe> probes = new ArrayDeque<>();
        CompletableFuture<ChunkResult<ChunkAccess>> pending;

        Job(ServerPlayer player, CompassSite site, List<Candidate> candidates, boolean walking, Band band) {
            this.band = band;
            this.owner = player.getUUID();
            this.connection = player.connection;
            this.site = site;
            this.walking = walking;
            this.candidates = candidates.iterator();
        }
    }

    // Shared only within this overworld. Disconnected jobs never cancel vanilla chunk tasks.
    private final Map<Key, CompletableFuture<Boolean>> screens = new HashMap<>();
    private final Map<ChunkPos, CompletableFuture<ChunkResult<ChunkAccess>>> loads = new HashMap<>();
    private final ArrayDeque<Job> queue = new ArrayDeque<>();
    private final Map<Key, Boolean> cache =
            new LinkedHashMap<>(256, .75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Key, Boolean> entry) {
                    return size() > 4096;
                }
            };

    void invalidate(CompassSite site, ChunkPos target) {
        cache.put(new Key(site, target.toLong()), false);
    }

    boolean busy(ServerPlayer player) {
        // A reconnect can happen before the next round-robin poll of the old job.
        return queue.stream().anyMatch(j -> j.owner.equals(player.getUUID()) && j.connection == player.connection);
    }

    boolean begin(ServerPlayer player, CompassSite site) {
        return begin(player, site, false);
    }

    public static boolean walkingClue(ServerPlayer player, CompassSite site) {
        if (player.level().dimension() != Level.OVERWORLD) return false;
        return CompassData.get(player.serverLevel()).search.begin(player, site, true);
    }

    public static boolean caoanClue(ServerPlayer player, boolean extend) {
        if (player.level().dimension() != Level.OVERWORLD || !player.isAlive() || player.isSpectator()) return false;
        var search = CompassData.get(player.serverLevel()).search;
        var band = extend ? search.extensions.get(player) : new Band(player.chunkPosition(), -1, CompassConfig.RANGE.get());
        if (band == null || !search.begin(player, CompassSite.CAOAN, true, band)) return false;
        if (!extend) search.extensions.remove(player);
        return true;
    }

    public static boolean cancelWalking(ServerPlayer player) {
        var search = CompassData.get(player.serverLevel().getServer().overworld()).search;
        return search.queue.removeIf(j -> j.walking && j.owner.equals(player.getUUID()) && j.connection == player.connection);
    }

    private boolean begin(ServerPlayer player, CompassSite site, boolean walking) {
        return begin(player, site, walking, null);
    }

    private boolean begin(ServerPlayer player, CompassSite site, boolean walking, Band band) {
        var level = player.serverLevel();
        var holder =
                level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(site.key);
        if (holder.isEmpty()
                || !level.getServer().getWorldData().worldGenOptions().generateStructures()
                || busy(player)) return false;
        var state = level.getChunkSource().getGeneratorState();
        var origin = band == null ? player.chunkPosition() : band.origin;
        List<Candidate> candidates = new ArrayList<>();
        int rings = band == null ? CompassConfig.RANGE.get() : band.outer;
        for (var placement : state.getPlacementsForStructure(holder.get())) {
            if (!(placement instanceof RandomSpreadStructurePlacement spread)) continue;
            int spacing = spread.spacing();
            for (int dx = -rings; dx <= rings; dx++)
                for (int dz = -rings; dz <= rings; dz++) {
                    if (band != null && Math.max(Math.abs(dx), Math.abs(dz)) <= band.inner) continue;
                    var pos =
                            spread.getPotentialStructureChunk(
                                    level.getSeed(),
                                    origin.x + dx * spacing,
                                    origin.z + dz * spacing);
                    if (level.getWorldBorder().isWithinBounds(pos.getMiddleBlockPosition(0)))
                        candidates.add(new Candidate(pos, spread));
                }
        }
        candidates.sort(
                Comparator.comparingDouble(
                        c ->
                                CompassTravel.distance(
                                        player.getX(),
                                        player.getZ(),
                                        c.pos.getMiddleBlockX(),
                                        c.pos.getMiddleBlockZ())));
        if (candidates.isEmpty()) return false;
        queue.add(new Job(player, site, candidates, walking, band));
        return true;
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
            var data = CompassData.get(level);
            data.search.advance(level, data);
        }
    }

    /** Release speculative search work before the server tears down its chunk source. */
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() == Level.OVERWORLD) {
                CompassData.get(level).search.shutdown(level);
            }
        }
    }

    private void shutdown(ServerLevel level) {
        for (var entry : loads.entrySet()) {
            level.getChunkSource().removeRegionTicket(SEARCH, entry.getKey(), START_RADIUS, entry.getKey());
            entry.getValue().cancel(false);
        }
        for (var probe : screens.values()) probe.cancel(false);
        loads.clear();
        screens.clear();
        queue.clear();
        extensions.clear();
        cache.clear();
    }

    private void advance(ServerLevel level, CompassData data) {
        screens.values().removeIf(CompletableFuture::isDone);
        loads.entrySet().removeIf(entry -> {
            if (!entry.getValue().isDone()) return false;
            var pos = entry.getKey();
            level.getChunkSource().removeRegionTicket(SEARCH, pos, START_RADIUS, pos);
            return true;
        });
        Job job = queue.poll();
        if (job == null) return;
        var player = level.getServer().getPlayerList().getPlayer(job.owner);
        if (player == null
                || player.connection != job.connection
                || player.serverLevel() != level
                || !player.isAlive()
                || !job.walking && !player.isHolding(CLOUD_COMPASS.get())) return;
        try {
            // Skip a bounded batch of cached misses, never wait on an unfinished load.
            for (int i = 0; i < 32; i++) {
                int scanned = job.scanned;
                if (step(level, data, job, player)) return;
                if (job.scanned == scanned) break;
            }
            if (job.walking && ++job.polls % 200 == 0)
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("正在寻址，已核对 " + job.scanned + " 处候选。"), true);
            queue.add(job);
        } catch (RuntimeException ex) {
            LOGGER.warn("Cloud compass search failed for {}", job.site.path, ex);
            failed(player, job);
        }
    }

    private static void failed(ServerPlayer player, Job job) {
        if (job.walking) player.sendSystemMessage(net.minecraft.network.chat.Component.literal("寻址中断，请稍后重新查询。"));
        else report(player, "search_failed");
    }

    private static void report(ServerPlayer player, String key) {
        if (player.containerMenu instanceof CompassMenu menu) menu.notice(key);
        else player.displayClientMessage(CloudCompassItem.text(key), true);
    }

    // Match vanilla StructureCheck's generation-point test only for untouched terrain.
    // Existing or loaded chunks always go through their real start (including legacy saves).
    private static CompletableFuture<Boolean> screen(ServerLevel level, ChunkPos pos, Structure structure) {
        var source = level.getChunkSource();
        if (source.chunkMap.getVisibleChunkIfPresent(pos.toLong()) != null)
            return CompletableFuture.completedFuture(true);
        var generator = source.getGenerator();
        var context = new Structure.GenerationContext(level.registryAccess(), generator, generator.getBiomeSource(),
                source.randomState(), level.getStructureManager(), level.getSeed(), pos,
                LevelHeightAccessor.create(level.getMinBuildHeight(), level.getHeight()), structure.biomes()::contains);
        // This search is overworld-only. Opening a missing Anvil region through scanChunk
        // creates an empty .mca. Unknown storage state must fall back to the actual chunk.
        var region = level.getServer().getWorldPath(LevelResource.ROOT).resolve("region")
                .resolve("r." + pos.getRegionX() + "." + pos.getRegionZ() + ".mca");
        return CompletableFuture.supplyAsync(() -> !java.nio.file.Files.notExists(region)
                || structure.findValidGenerationPoint(context).isPresent(), Util.backgroundExecutor())
                .orTimeout(30, java.util.concurrent.TimeUnit.SECONDS);
    }

    // Only speculative terrain checks run in parallel. Consume results strictly nearest-first.
    private void fill(ServerLevel level, Job job, Structure structure) {
        while (job.probes.size() < WINDOW && job.candidates.hasNext() && screens.size() < WINDOW) {
            var c = job.candidates.next();
            var key = new Key(job.site, c.pos.toLong());
            Boolean known = cache.get(key);
            if (known == null && !c.placement.isStructureChunk(
                    level.getChunkSource().getGeneratorState(), c.pos.x, c.pos.z)) {
                cache.put(key, false);
                known = false;
            }
            var possible = known != null ? CompletableFuture.completedFuture(known)
                    : screens.computeIfAbsent(key, ignored -> screen(level, c.pos, structure));
            job.probes.add(new Probe(c.pos, possible));
        }
    }

    private static CompletableFuture<ChunkResult<ChunkAccess>> requestStart(ServerChunkCache source, ChunkPos pos) {
        // 1.21.1: getChunkFuture on the server thread calls managedBlock. Its off-thread
        // entry point posts to the chunk executor. Read the result only on a later server tick.
        source.addRegionTicket(SEARCH, pos, START_RADIUS, pos);
        return CompletableFuture.supplyAsync(() ->
                        source.getChunkFuture(pos.x, pos.z, ChunkStatus.STRUCTURE_STARTS, true), Util.backgroundExecutor())
                .thenCompose(future -> future).orTimeout(30, java.util.concurrent.TimeUnit.SECONDS);
    }

    private boolean step(ServerLevel level, CompassData data, Job job, ServerPlayer player) {
        var structure =
                level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(job.site.key);
        if (structure == null) { failed(player, job); return true; }
        fill(level, job, structure);
        if (job.probes.isEmpty()) {
            if (job.candidates.hasNext()) return false;
            if (job.walking) {
                if (job.band != null && job.band.outer < CompassConfig.CAOAN_RANGE.get()) {
                    int next = Math.min(job.band.outer + 12, CompassConfig.CAOAN_RANGE.get());
                    extensions.put(player, new Band(job.band.origin, job.band.outer, next));
                    player.sendSystemMessage(Component.literal("前 " + job.band.outer + " 圈未找到草庵。")
                            .append(Component.literal("〔从原处扩查至 " + next + " 圈〕").withStyle(s -> s.withColor(ChatFormatting.AQUA)
                                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mengxu locate farther")))));
                } else {
                    if (job.band != null) extensions.remove(player);
                    player.sendSystemMessage(Component.literal("附近没有查到此类古迹。可在远行后更新步行线索。"));
                }
                return true;
            }
            data.target(job.owner, job.site, job.fallback);
            report(player, job.fallback == null ? "search_failed" : "located");
            return true;
        }
        var probe = job.probes.getFirst();
        var pos = probe.pos;
        var key = new Key(job.site, pos.toLong());
        Boolean known = cache.get(key);
        boolean exists;
        if (job.pending != null) {
            if (!job.pending.isDone()) return false;
            var chunk = job.pending.join().orElse(null);
            job.pending = null;
            if (chunk == null) {
                failed(player, job);
                return true;
            }
            var start = chunk.getStartForStructure(structure);
            exists = start != null && start.isValid();
        } else if (known != null) {
            exists = known;
        } else {
            if (!probe.possible.isDone()) return false;
            if (probe.possible.join()) {
                if (loads.size() >= 2) return false;
                job.pending = loads.computeIfAbsent(pos, target -> requestStart(level.getChunkSource(), target));
                return false;
            }
            exists = false;
        }
        job.scanned++;
        job.probes.removeFirst();
        cache.put(key, exists);
        if (!exists) return false;
        if (job.walking) {
            if (job.band != null) extensions.remove(player);
            player.sendSystemMessage(Component.translatable(job.site.nameKey()).append(
                    " · X " + pos.getMiddleBlockX() + "  Z " + pos.getMiddleBlockZ() + "。到外庭寻找讲述者。"));
            return true;
        }
        if (data.visited(job.owner, job.site, pos)) {
            if (job.fallback == null) job.fallback = pos;
            return false;
        }
        data.target(job.owner, job.site, pos);
        report(player, "located");
        return true;
    }
}
