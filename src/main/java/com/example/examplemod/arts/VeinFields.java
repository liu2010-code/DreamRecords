package com.example.examplemod.arts;

import com.example.examplemod.DreamGate;
import com.example.examplemod.exploration.ExpeditionItems;
import com.example.examplemod.exploration.MedicinePatch;
import com.example.examplemod.exploration.Sanctuary;
import com.example.examplemod.worldgen.dream.SpiritVein;
import com.example.examplemod.worldgen.dream.SpiritVein.Node;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

import static com.example.examplemod.DreamRecords.MODID;

/** Transient spatial index. Never request a chunk ticket or treat an unloaded block as a source. */
@EventBusSubscriber(modid = MODID)
public final class VeinFields {
    private static final Map<ServerLevel, VeinFields> LEVELS = new HashMap<>();
    private final Map<Long, List<Node>> chunks = new HashMap<>();
    private int maxRadius;

    @SubscribeEvent public static void load(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimension().equals(DreamGate.DREAM)) return;
        var index = LEVELS.computeIfAbsent(level, ignored -> new VeinFields());
        var chunk = event.getChunk();
        long key = chunk.getPos().toLong();
        index.chunks.remove(key);
        chunk.findBlocks(s -> s.is(SpiritVein.CORE.get()), (pos, state) -> {
            var node = SpiritVein.readCore(level.registryAccess(), pos, state);
            index.chunks.computeIfAbsent(key, ignored -> new ArrayList<>()).add(node);
            index.maxRadius = Math.max(index.maxRadius, node.radius());
        });
    }

    @SubscribeEvent public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var index = LEVELS.get(level);
            if (index != null) index.chunks.remove(event.getChunk().getPos().toLong());
        }
    }

    @SubscribeEvent public static void close(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) LEVELS.remove(level);
    }

    @SubscribeEvent public static void piston(PistonEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimension().equals(DreamGate.DREAM)) return;
        var resolver = event.getStructureHelper();
        if (resolver != null && resolver.resolve() && resolver.getToPush().stream()
                .anyMatch(p -> level.getBlockState(p).is(SpiritVein.CORE.get()))) event.setCanceled(true);
    }

    private static boolean intact(ServerLevel level, Node node) {
        var pos = node.center();
        if (!level.hasChunkAt(pos)) return false;
        var core = level.getBlockState(pos);
        if (!core.is(SpiritVein.CORE.get()) || core.getValue(SpiritVein.GRADE) != node.grade()
                || core.getValue(SpiritVein.ELEMENT) != node.element()) return false;
        for (var direction : Direction.Plane.HORIZONTAL) {
            var adjacent = pos.relative(direction);
            if (!level.hasChunkAt(adjacent)) continue;
            var trace = level.getBlockState(adjacent);
            if (trace.is(SpiritVein.TRACE.get()) && trace.getValue(SpiritVein.ELEMENT) == node.element()) return true;
        }
        return false;
    }

    static Node at(ServerLevel level, BlockPos pos) {
        var index = LEVELS.get(level);
        if (index == null) return null;
        for (var node : index.chunks.getOrDefault(new ChunkPos(pos).toLong(), List.of()))
            if (node.center().equals(pos) && intact(level, node)) return node;
        return null;
    }

    record Field(Node node, int strength) {
        // 10,000 units per concentration level. No rounding to whole XP until the player's payout.
        static int strength(Node n, BlockPos pos) {
            if (!n.contains(pos)) return 0;
            return (int)Math.round(10000 * (n.grade().ordinal() + 1) * (1 - Math.sqrt(n.center().distSqr(pos)) / n.radius()));
        }
    }

    // Only inspect already-loaded, intact fields. Maturity is a single step and consumes no reserve.
    public static int growthPercent(ServerLevel level, BlockPos plot, MedicinePatch plant) {
        var field = strongest(level, plot, null);
        if (field == null) return 0;
        var site = switch (field.node().element()) {
            case NEUTRAL -> Sanctuary.CLOUD;
            case WOOD -> Sanctuary.GROVE;
            case COLD -> Sanctuary.SNOW;
            case FIRE -> Sanctuary.RUINS;
            case LIGHTNING, STELLAR -> Sanctuary.SKY;
            case CHAOS -> Sanctuary.ABYSS;
        };
        return ExpeditionItems.plant(site) == plant ? Math.min(20, (field.node().grade().ordinal() + 1) * 5) : 0;
    }

    // A hand-held shard can pick up a distant signal without tickets or access to unloaded terrain.
    static Node nearestSignal(ServerLevel level, BlockPos from) {
        var index = LEVELS.get(level);
        if (index == null) return null;
        final int reach = 96;
        Node closest = null;
        double limit = reach * reach;
        for (int x = (from.getX()-reach)>>4; x <= (from.getX()+reach)>>4; x++) {
            for (int z = (from.getZ()-reach)>>4; z <= (from.getZ()+reach)>>4; z++) {
                var nodes = index.chunks.get(ChunkPos.asLong(x,z));
                if (nodes == null) continue;
                for (var node : nodes) {
                    double distance = from.distSqr(node.center());
                    if (distance > limit || !intact(level, node)) continue;
                    if (closest != null && distance == limit && node.center().compareTo(closest.center()) >= 0) continue;
                    closest = node;
                    limit = distance;
                }
            }
        }
        return closest;
    }

    static Field strongest(ServerLevel level, BlockPos player, BlockPos anchor) {
        var index = LEVELS.get(level);
        if (index == null) return null;
        int r = index.maxRadius;
        Field best = null;
        for (int x = (player.getX()-r)>>4; x <= (player.getX()+r)>>4; x++) {
            for (int z = (player.getZ()-r)>>4; z <= (player.getZ()+r)>>4; z++) {
                var nodes = index.chunks.get(ChunkPos.asLong(x,z));
                if (nodes == null) continue;
                for (var node : nodes) {
                    int strength = Field.strength(node, player);
                    if (anchor != null) strength = Math.min(strength, Field.strength(node, anchor));
                    if (strength > 0 && (best == null || strength > best.strength()) && intact(level,node))
                        best = new Field(node, strength);
                }
            }
        }
        return best;
    }
}
