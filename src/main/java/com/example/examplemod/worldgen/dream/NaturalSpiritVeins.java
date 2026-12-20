package com.example.examplemod.worldgen.dream;

import com.example.examplemod.DreamGate;
import com.example.examplemod.exploration.Sanctuary;
import com.example.examplemod.sect.SectSites;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.RandomSupport;

import static com.example.examplemod.DreamRecords.LING_STONE;
import static com.example.examplemod.DreamRecords.MODID;
import static com.example.examplemod.worldgen.dream.SpiritVein.*;

/** One owner per signed grid cell, including the negative side of both axes. */
final class NaturalSpiritVeins {
    private static final long SALT = 0x5645494e5f434954L;

    // SPAWN runs once for new terrain, after LIGHT has required FEATURES in the surrounding ring.
    // Only replace opaque rock with equally opaque rock in the current protochunk. No remote writes.
    static void finishChunk(WorldGenRegion level) {
        if (!level.getLevel().dimension().equals(DreamGate.DREAM)) return;
        var halo = generate(level);
        com.example.examplemod.mineral.DreamDeposit.finish(level, halo == null ? null : halo.node, halo == null ? 0 : halo.length);
    }

    private record Halo(Node node, int length) {}

    private static Halo generate(WorldGenRegion level) {
        ChunkPos chunk = level.getCenter();
        var settings = SpiritVeinSettings.get(level.registryAccess());
        if (!settings.enabled()) return null;
        int span = settings.spacing();
        int gx = Math.floorDiv(chunk.x, span), gz = Math.floorDiv(chunk.z, span);
        long seed = RandomSupport.mixStafford13(level.getSeed() ^ SALT ^ RandomSupport.mixStafford13(ChunkPos.asLong(gx, gz)));
        var rng = RandomSource.create(seed);
        // Leave one chunk on all four sides. Even maximum-length arms stay in their cell.
        ChunkPos owner = new ChunkPos(gx * span + 1 + rng.nextInt(span - 2), gz * span + 1 + rng.nextInt(span - 2));
        if (chunk.getChessboardDistance(owner) > 1) return null;
        var target = level.getChunk(chunk.x, chunk.z);
        var source = level.getChunk(owner.x, owner.z);
        for (int attempt = 0; attempt < settings.attempts(); attempt++) {
            int x = owner.getBlockX(rng.nextInt(16)), z = owner.getBlockZ(rng.nextInt(16));
            var site = locate(level, settings, rng, x, z);
            if (site == null) continue;
            // Every intersecting chunk reconstructs the same first valid center, even if already placed.
            var shape = RandomSource.create(RandomSupport.mixStafford13(seed));
            int index = settings.grade(shape.nextInt(settings.totalWeight()));
            var tier = settings.tiers().get(index);
            var core = CORE.get().defaultBlockState().setValue(GRADE, Grade.values()[index]).setValue(ELEMENT, site.element);
            if (chunk.equals(owner)) target.setBlockState(site.pos, core, false);
            else if (source.getPersistedStatus().isOrAfter(ChunkStatus.SPAWN) && !source.getBlockState(site.pos).equals(core))
                return null; // An old or mined-out owner must not acquire new orphan arms.
            trace(level, target, site, tier, shape);
            return new Halo(new Node(site.pos, Grade.values()[index], site.element, tier.radius()), tier.length());
        }
        return null;
    }

    private record Site(BlockPos pos, Element element) {}

    private static Site locate(WorldGenRegion level, SpiritVeinSettings s, RandomSource rng, int x, int z) {
        var column = new DreamColumn(x, z, level.getLevel().getChunkSource().randomState());
        var atlas = DreamAtlas.at(x, z);
        int low = Math.max(-54, column.bed + 6), high = column.ground - s.cover();
        boolean shelf = column.islandRock == Blocks.CALCITE && column.islandBase <= column.islandTop;
        if (shelf) {
            low = Math.max(150, column.islandBase + 4);
            high = column.islandTop - s.cover();
        } else if (atlas.abyss() > .16) {
            high = Math.min(high, 10);
        } else if (atlas.ruins() > .15) {
            if (column.water >= column.ground || rng.nextInt(100) < s.fireChance()) high = Math.min(high, -12);
            else low = 12;
        } else if (atlas.snow() > .23) {
            low = 96;
        } else {
            low = 4;
            high = Math.min(136, high);
        }
        if (high < low) return null;
        var center = new BlockPos(x, rng.nextIntBetweenInclusive(low, high), z);
        if (!host(level, center, true)) return null;
        // The biome zoom may sample a quart just beyond the local 3x3 region. Resolve it from
        // the same seeded dream biome source without loading any additional chunks.
        var biome = level.getBiomeManager().withDifferentSource(level::getUncachedNoiseBiome).getBiome(center).unwrapKey().orElseThrow().location();
        if (!biome.getNamespace().equals(MODID)) return null;
        Element element = switch (biome.getPath()) {
            case "cloud_peaks", "mist_meadow", "pine_ridge" -> Element.NEUTRAL;
            case "jade_bamboo", "herbal_creek", "spirit_forest" -> Element.WOOD;
            case "glacial_grotto" -> Element.COLD;
            case "ancient_snowpeaks" -> column.ground >= 200 && center.getY() >= 164
                    && rng.nextInt(100) < s.lightningChance() ? Element.LIGHTNING : Element.COLD;
            case "sunken_port", "withered_woods", "deep_necropolis" -> center.getY() <= -12 ? Element.FIRE
                    : column.water < column.ground ? Element.NEUTRAL : null;
            case "star_tarn" -> shelf ? Element.STELLAR : null;
            case "celestial_terrace" -> !shelf ? null : atlas.tarn() > 1.6
                    && rng.nextInt(100) < s.lightningChance() ? Element.LIGHTNING : Element.STELLAR;
            case "last_tide", "chaos_rift" -> Element.CHAOS;
            default -> null;
        };
        return element == null ? null : new Site(center, element);
    }

    private static boolean host(WorldGenRegion level, BlockPos pos, boolean center) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var chunk = level.getChunk(pos);
        if (!chunk.getAllReferences().isEmpty()) return false;
        int x = pos.getX(), z = pos.getZ();
        if (UndergroundFixtures.reserved(pos) || Sanctuary.nearby(x, z, 16) != null || SectSites.nearby(x, z) != null
                || com.example.examplemod.quest.VoyageSites.reserved(x, z)) return false;
        var state = level.getBlockState(pos);
        if (state.is(center ? CORE.get() : TRACE.get())) return true;
        if (!state.is(LING_STONE.get()) && !state.is(Blocks.DEEPSLATE) && !state.is(Blocks.CALCITE)) return false;
        // Exclude artificial paving, gallery walls, exposed ledges and the underside of floating islands.
        var column = new DreamColumn(x, z, level.getLevel().getChunkSource().randomState());
        int y = pos.getY();
        return column.at(y).equals(state) && column.at(y + 3).is(state.getBlock()) && column.at(y - 2).is(state.getBlock());
    }

    private static void trace(WorldGenRegion level, ChunkAccess target, Site site, SpiritVeinSettings.Tier tier, RandomSource rng) {
        var trace = TRACE.get().defaultBlockState().setValue(ELEMENT, site.element);
        Direction axis = Direction.Plane.HORIZONTAL.getRandomDirection(rng);
        Direction[] directions = {axis, axis.getOpposite(), axis.getClockWise(), axis.getCounterClockWise()};
        for (int arm = 0; arm < tier.arms(); arm++) {
            Direction forward = directions[arm];
            BlockPos pos = site.pos;
            var path = new ArrayList<BlockPos>(tier.length());
            int end = 0;
            for (int i = 0; i < tier.length(); i++) {
                // Insert occasional one-block bends, keeping all traces face-connected to the core.
                Direction step = i % 3 == 2 ? switch (rng.nextInt(5)) {
                    case 0 -> Direction.UP;
                    case 1 -> Direction.DOWN;
                    case 2 -> forward.getClockWise();
                    case 3 -> forward.getCounterClockWise();
                    default -> forward;
                } : forward;
                pos = pos.relative(step);
                path.add(pos);
                if (target.getPos().equals(new ChunkPos(pos))) end = path.size();
            }
            // Draw all bends before clipping. A prefix reaching this chunk can never be more
            // than 15 blocks away. Stop the entire arm at the first obstruction in that prefix.
            for (int i = 0; i < end; i++) {
                var p = path.get(i);
                if (!host(level, p, false)) break;
                if (target.getPos().equals(new ChunkPos(p))) target.setBlockState(p, trace, false);
                else if (level.getChunk(p).getPersistedStatus().isOrAfter(ChunkStatus.SPAWN)
                        && !level.getBlockState(p).equals(trace)) break;
            }
        }
    }
}
