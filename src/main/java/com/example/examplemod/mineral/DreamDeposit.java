package com.example.examplemod.mineral;

import com.example.examplemod.worldgen.dream.SpiritVein;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.levelgen.RandomSupport;
import com.example.examplemod.DreamGate;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Deposits live entirely inside the biome/host masks, even when a walk crosses a border. */
public final class DreamDeposit extends Feature<DreamDeposit.Settings> {
    public enum Shape implements StringRepresentable {
        VEIN, OUTCROP, CHAMBER;
        public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    public record Settings(Shape shape, TagKey<Biome> biomes, TagKey<Block> hosts, BlockState ore,
                           BlockState lining, int minY, int maxY, int size, int radius,
                           boolean replaceBaseOres, int oreChance) implements FeatureConfiguration {
        static final Codec<Settings> CODEC = RecordCodecBuilder.<Settings>create(i -> i.group(
                StringRepresentable.fromEnum(Shape::values).fieldOf("shape").forGetter(Settings::shape),
                TagKey.codec(Registries.BIOME).fieldOf("biomes").forGetter(Settings::biomes),
                TagKey.codec(Registries.BLOCK).fieldOf("hosts").forGetter(Settings::hosts),
                BlockState.CODEC.fieldOf("ore").forGetter(Settings::ore),
                BlockState.CODEC.optionalFieldOf("lining", Blocks.CALCITE.defaultBlockState()).forGetter(Settings::lining),
                Codec.intRange(-64,319).fieldOf("min_y").forGetter(Settings::minY),
                Codec.intRange(-64,319).fieldOf("max_y").forGetter(Settings::maxY),
                Codec.intRange(1,64).fieldOf("size").forGetter(Settings::size),
                Codec.intRange(2,7).optionalFieldOf("radius",3).forGetter(Settings::radius),
                Codec.BOOL.optionalFieldOf("replace_base_ores",true).forGetter(Settings::replaceBaseOres),
                Codec.intRange(1,256).optionalFieldOf("chamber_ore_chance",1).forGetter(Settings::oreChance)
        ).apply(i,Settings::new)).validate(s -> s.minY <= s.maxY ? DataResult.success(s) : DataResult.error(() -> "min_y exceeds max_y"));
    }

    public DreamDeposit() { super(Settings.CODEC); }

    @Override public boolean place(FeaturePlaceContext<Settings> context) {
        var level = context.level();
        if (!level.getLevel().dimension().equals(DreamGate.DREAM)) return false;
        var config = context.config();
        var random = context.random();
        var origin = context.origin();
        int y = config.shape == Shape.OUTCROP ? terrainSurface(level, origin)
                : random.nextIntBetweenInclusive(config.minY, config.maxY);
        var center = origin.atY(y);
        if (y < config.minY || y > config.maxY || !level.getBiome(center).is(config.biomes)) return false;
        var registry = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        // The vanilla placement path passes an empty topFeature. Resolve by config identity,
        // since two named deposits may use equal settings or produce the same block.
        var featureId = context.topFeature().filter(f -> f.config() == config).map(registry::getKey);
        var feature = featureId.or(() -> registry.entrySet().stream()
                .filter(e -> e.getValue().config() == config).map(e -> e.getKey().location()).findFirst());
        String deposit = feature.map(Object::toString).orElseGet(() -> config.biomes.location() + "/" + config.shape
                + "/" + BuiltInRegistries.BLOCK.getKey(config.ore.getBlock()));
        var source = new Origin(deposit, BuiltInRegistries.BLOCK.getKey(config.ore.getBlock()), config.shape == Shape.CHAMBER);
        return source.chamber ? chamber(level,center,config,random,source) : vein(level,center,config,random,source);
    }

    // Neighboring chunks may already have decorated their trees. Sample the geological surface below the canopy.
    private static int terrainSurface(WorldGenLevel level, BlockPos pos) {
        var chunks = level.getLevel().getChunkSource();
        return chunks.getGenerator().getBaseHeight(pos.getX(), pos.getZ(), Heightmap.Types.OCEAN_FLOOR_WG,
                level, chunks.randomState()) - 1;
    }

    // Resolve intersecting walks by registry name, never by the arrival order of adjacent chunks.
    // Chamber-only ores are not in this tag. The original host and biome are still checked below.
    private static final TagKey<Block> WALK_ORES = TagKey.create(Registries.BLOCK, OreQuality.id("minerals/walk_ores"));

    private static boolean winsOverlap(WorldGenLevel level, BlockPos pos, Settings s, BlockState existing) {
        if (!existing.is(WALK_ORES) || !existing.hasProperty(OreQuality.IDENTIFIED)
                || existing.getValue(OreQuality.IDENTIFIED)
                || level.getChunk(pos).getPersistedStatus().isOrAfter(ChunkStatus.SPAWN)) return false;
        // A complete chamber takes precedence over a walk. Respect the opt-out on protected chambers.
        if (s.shape == Shape.CHAMBER) return s.replaceBaseOres;
        if (!s.ore.is(WALK_ORES) || existing.is(s.ore.getBlock())) return false;
        return BuiltInRegistries.BLOCK.getKey(s.ore.getBlock()).compareTo(BuiltInRegistries.BLOCK.getKey(existing.getBlock())) < 0;
    }

    private static boolean accepts(WorldGenLevel level, BlockPos pos, Settings s) {
        if (pos.getY() < s.minY || pos.getY() > s.maxY || !level.ensureCanWrite(pos)) return false;
        if (com.example.examplemod.quest.VoyageSites.insideStation(level, pos)) return false;
        BlockState existing = level.getBlockState(pos);
        if (!existing.is(s.hosts)) {
            // Cross-chunk base-metal veins and dream deposits may decorate in either order.
            // Give the regional deposit precedence only if the original rock is an eligible host.
            boolean baseOre = existing.is(net.minecraft.tags.BlockTags.COPPER_ORES)
                    || existing.is(net.minecraft.tags.BlockTags.IRON_ORES) || existing.is(net.minecraft.tags.BlockTags.COAL_ORES);
            if (!(s.replaceBaseOres && baseOre) && !winsOverlap(level, pos, s, existing)) return false;
            var chunks = level.getLevel().getChunkSource();
            var original = chunks.getGenerator().getBaseColumn(pos.getX(), pos.getZ(), level, chunks.randomState());
            if (!original.getBlock(pos.getY()).is(s.hosts)) return false;
        }
        return level.getBiome(pos).is(s.biomes);
    }

    // Stored only on unfinished terrain. A protochunk may be saved between FEATURES and SPAWN.
    private record Origin(String deposit, ResourceLocation ore, boolean chamber) {
        static final Codec<Origin> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("deposit").forGetter(Origin::deposit),
                ResourceLocation.CODEC.fieldOf("ore").forGetter(Origin::ore),
                Codec.BOOL.fieldOf("chamber").forGetter(Origin::chamber)).apply(i, Origin::new));
    }
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES, com.example.examplemod.DreamRecords.MODID);
    private static final Supplier<AttachmentType<Map<BlockPos, Origin>>> PENDING = ATTACHMENTS.register("pending_deposits", () ->
            AttachmentType.<Map<BlockPos, Origin>>builder(() -> new HashMap<>())
                    .serialize(Codec.unboundedMap(Codec.STRING, Origin.CODEC).xmap(entries -> {
                        Map<BlockPos, Origin> result = new HashMap<>();
                        entries.forEach((key, value) -> result.put(BlockPos.of(Long.parseLong(key)), value));
                        return result;
                    }, entries -> {
                        Map<String, Origin> result = new HashMap<>();
                        entries.forEach((key, value) -> result.put(Long.toString(key.asLong()), value));
                        return result;
                    })).build());

    private static boolean matches(SpiritVein.Node node, ResourceLocation id) {
        if (!id.getNamespace().equals(com.example.examplemod.DreamRecords.MODID)) return false;
        return switch (node.element()) {
            case NEUTRAL -> id.getPath().equals("cloudstone_ore");
            case WOOD -> id.getPath().equals("wood_jade_ore");
            case COLD -> id.getPath().equals("frost_marrow_ore");
            case FIRE -> id.getPath().equals("ember_crystal_ore");
            case LIGHTNING -> id.getPath().equals("thunderstone_ore");
            case STELLAR -> id.getPath().equals("star_sand_ore") || id.getPath().equals("stellar_iron_ore");
            case CHAOS -> id.getPath().equals("yin_stone_ore") || id.getPath().equals("abyss_core_ore");
        };
    }

    private static int grade(WorldGenLevel level, BlockPos pos, Origin origin, SpiritVein.Node node, int armLength) {
        String source = origin.chamber ? "chamber" : "deposit";
        if (node != null && node.grade() != SpiritVein.Grade.COMMON && matches(node, origin.ore)) {
            int radius = Math.min(16, node.radius());
            double distance = node.center().distSqr(pos);
            if (distance <= radius * radius) {
                boolean core = node.grade().ordinal() >= SpiritVein.Grade.LARGE.ordinal() && distance <= armLength * armLength;
                source = core ? "rich_core" : "chamber";
            }
        }
        long salt = level.getSeed() ^ RandomSupport.mixStafford13(origin.deposit.hashCode());
        int roll = Math.floorMod(RandomSupport.mixStafford13(salt ^ pos.asLong()), 1000);
        return OreQuality.sample(level.registryAccess(), source, roll);
    }

    public static void finish(WorldGenRegion level, SpiritVein.Node node, int armLength) {
        var target = level.getChunk(level.getCenter().x, level.getCenter().z);
        if (target.getPersistedStatus().isOrAfter(ChunkStatus.SPAWN)) return;
        var pending = target.getExistingDataOrNull(PENDING.get());
        if (pending == null) return;
        pending.forEach((pos, origin) -> {
            if (!target.getPos().equals(new net.minecraft.world.level.ChunkPos(pos))) return;
            var state = target.getBlockState(pos);
            if (!state.hasProperty(OreQuality.PURITY) || !state.hasProperty(OreQuality.IDENTIFIED) || state.getValue(OreQuality.IDENTIFIED)
                    || !BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(origin.ore)) return;
            int value = grade(level, pos, origin, node, armLength);
            if (value != state.getValue(OreQuality.PURITY)) target.setBlockState(pos, state.setValue(OreQuality.PURITY, value), false);
        });
        target.removeData(PENDING.get());
    }

    private static boolean placeOre(WorldGenLevel level, BlockPos pos, Settings settings, Origin origin) {
        BlockState state = settings.ore;
        if (!state.hasProperty(OreQuality.PURITY)) return level.setBlock(pos, state, 2);
        var target = level.getChunk(pos);
        if (level instanceof WorldGenRegion && !target.isUpgrading() && !target.getPersistedStatus().isOrAfter(ChunkStatus.SPAWN)
                && level.getLevel().getChunkSource().getGenerator() instanceof com.example.examplemod.worldgen.dream.DreamChunkGenerator) {
            if (!level.setBlock(pos, state, 2)) return false;
            target.getData(PENDING.get()).put(pos.immutable(), origin);
            return true;
        }
        return level.setBlock(pos, state.setValue(OreQuality.PURITY, grade(level,pos,origin,null,0)), 2);
    }

    private static boolean vein(WorldGenLevel level, BlockPos center, Settings s, RandomSource rng, Origin origin) {
        boolean exposed = s.shape == Shape.OUTCROP;
        var pos = center;
        boolean placed = false;
        for (int i = 0; i < s.size; i++) {
            if (exposed) pos = pos.atY(terrainSurface(level, pos));
            if (accepts(level,pos,s) && (!exposed || level.getFluidState(pos.above()).isEmpty())) {
                placed |= placeOre(level, pos, s, origin);
            }
            Direction dir = exposed ? Direction.Plane.HORIZONTAL.getRandomDirection(rng) : Direction.getRandom(rng);
            var next = pos.relative(dir);
            // Vanilla's feature stage permits writes at most one chunk outside the center.
            pos = Math.abs(next.getX()-center.getX()) <= 8 && Math.abs(next.getZ()-center.getZ()) <= 8 ? next : center;
        }
        return placed;
    }

    private static boolean chamber(WorldGenLevel level, BlockPos center, Settings s, RandomSource rng, Origin origin) {
        if (!accepts(level,center,s)) return false;
        int r = s.radius, inner = (r-1)*(r-1);
        var shell = new ArrayList<BlockPos>();
        var hollow = new ArrayList<BlockPos>();
        for (int x=-r; x<=r; x++) for (int y=-r; y<=r; y++) for (int z=-r; z<=r; z++) {
            int distance = x*x + y*y + z*z;
            if (distance > r*r) continue;
            BlockPos p = center.offset(x,y,z);
            if (!accepts(level,p,s) || com.example.examplemod.worldgen.dream.UndergroundFixtures.reserved(p)) return false;
            (distance <= inner ? hollow : shell).add(p);
        }
        for (var p : hollow) level.setBlock(p, Blocks.CAVE_AIR.defaultBlockState(),2);
        // Sample without replacement. Only exposed shell faces carry collectible crystals.
        var faces = new ArrayList<BlockPos>();
        for (var p : shell) {
            level.setBlock(p,s.lining,2);
            for (var direction : Direction.values()) {
                if (p.relative(direction).distSqr(center) <= inner) { faces.add(p); break; }
            }
        }
        // A barren chamber keeps the original geological footprint and only omits its crystals.
        if (s.oreChance == 1 || rng.nextInt(s.oreChance) == 0) {
            for (int i=0; i<s.size && !faces.isEmpty(); i++) placeOre(level, faces.remove(rng.nextInt(faces.size())), s, origin);
        }
        return true;
    }
}
