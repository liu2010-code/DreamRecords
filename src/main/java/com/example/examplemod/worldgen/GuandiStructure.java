package com.example.examplemod.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A separate, terrain-checked precinct beside an actual village or outpost start. */
public final class GuandiStructure extends Structure {
    private static final SiteScale SCALE = SiteScale.GUANDI;
    private static final MapCodec<GuandiStructure> CODEC = simpleCodec(GuandiStructure::new);
    private static DeferredHolder<StructureType<?>, StructureType<GuandiStructure>> type;
    static DeferredHolder<StructurePieceType, StructurePieceType> piece;

    static void register(DeferredRegister<StructureType<?>> types, DeferredRegister<StructurePieceType> pieces) {
        type = types.register("guandi_temple", () -> () -> CODEC);
        piece = pieces.register("guandi_precinct", () -> (context, tag) -> new GuandiPiece(tag));
    }

    private GuandiStructure(StructureSettings settings) { super(settings); }
    @Override public StructureType<?> type() { return type.get(); }

    private static int ground(GenerationContext c, int x, int z) {
        return c.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState()) - 1;
    }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        // Keep the tile origin chunk-aligned and the full precinct within reference range.
        int x = c.chunkPos().getMinBlockX() - 80, z = c.chunkPos().getMinBlockZ() - 80;
        int center = ground(c, x + SCALE.cell(136), z + SCALE.cell(136));
        if (!c.validBiome().test(c.biomeSource().getNoiseBiome(QuartPos.fromBlock(x + SCALE.cell(136)),
                QuartPos.fromBlock(center), QuartPos.fromBlock(z + SCALE.cell(136)), c.randomState().sampler()))) return Optional.empty();
        var registry = c.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        var state = ChunkGeneratorStructureState.createForNormal(c.randomState(), c.seed(), c.biomeSource(), registry.asLookup());
        var site = new BoundingBox(x, c.heightAccessor().getMinBuildHeight(), z,
                x + SCALE.cell(271), c.heightAccessor().getMaxBuildHeight() - 1, z + SCALE.cell(271));
        // First check anchors, so distant candidates do not incur a full terrain survey.
        boolean anchored = false;
        for (var holder : state.possibleStructureSets()) {
            var key = holder.unwrapKey().orElseThrow().location();
            if (!key.getNamespace().equals("minecraft")
                    || !(key.getPath().equals("villages") || key.getPath().equals("pillager_outposts"))) continue;
            if (checkSet(c, state, holder.value(), site, true) > 0) anchored = true;
        }
        if (!anchored) return Optional.empty();

        // Set the terrace from the entrance, rather than lifting it onto a mountain summit.
        int[] entrance = {ground(c, x + SCALE.cell(101), z + SCALE.cell(271)), ground(c, x + SCALE.cell(117), z + SCALE.cell(271)), ground(c, x + SCALE.cell(133), z + SCALE.cell(271))};
        Arrays.sort(entrance);
        int grade = Math.max(c.chunkGenerator().getSeaLevel() + 1, entrance[1]);
        if (grade + SCALE.length(90) >= c.heightAccessor().getMaxBuildHeight()) return Optional.empty();
        // Slopes and mountains are deliberately accepted. Only large water bodies are excluded.
        int wet = 0;
        for (int dz = 0; dz <= 270; dz += 54) for (int dx = 0; dx <= 270; dx += 54) {
            int h = ground(c, x + SCALE.cell(dx), z + SCALE.cell(dz));
            int surface = c.chunkGenerator().getBaseHeight(x + SCALE.cell(dx), z + SCALE.cell(dz), Heightmap.Types.WORLD_SURFACE_WG,
                    c.heightAccessor(), c.randomState()) - 1;
            var biome = c.biomeSource().getNoiseBiome(QuartPos.fromBlock(x + SCALE.cell(dx)), QuartPos.fromBlock(h),
                    QuartPos.fromBlock(z + SCALE.cell(dz)), c.randomState().sampler());
            if (biome.is(BiomeTags.IS_OCEAN)) return Optional.empty();
            if (surface > h && ++wet > 8) return Optional.empty();
        }

        // Predict other starts using their actual frequency/exclusion settings and biome tests.
        // Guandi is lowest priority; Qingjing's protection list does not include Guandi,
        // so this dependency cannot recurse. Test horizontal bounds, including earthworks.
        var construction = new BoundingBox(x, c.heightAccessor().getMinBuildHeight(), z, x + SCALE.cell(271), grade + SCALE.length(90), z + SCALE.cell(271));
        for (var holder : state.possibleStructureSets()) {
            if (checkSet(c, state, holder.value(), construction, false) < 0) return Optional.empty();
        }
        return Optional.of(new GenerationStub(new BlockPos(x + SCALE.cell(136), grade, z + SCALE.cell(136)),
                b -> b.addPiece(new GuandiPiece(x, grade, z, c.heightAccessor()))));
    }

    private static int checkSet(GenerationContext c, ChunkGeneratorStructureState state, StructureSet set, BoundingBox site, boolean anchor) {
        if (!(set.placement() instanceof RandomSpreadStructurePlacement spread)) return 0;
        if (set.structures().stream().allMatch(e -> e.structure().value() instanceof GuandiStructure)) return 0;
        int margin = anchor ? 24 : 16, spacing = spread.spacing();
        int minX = (site.minX() >> 4) - margin, maxX = (site.maxX() >> 4) + margin;
        int minZ = (site.minZ() >> 4) - margin, maxZ = (site.maxZ() >> 4) + margin;
        for (int gx = Math.floorDiv(minX, spacing); gx <= Math.floorDiv(maxX, spacing); gx++) {
            for (int gz = Math.floorDiv(minZ, spacing); gz <= Math.floorDiv(maxZ, spacing); gz++) {
                ChunkPos candidate = spread.getPotentialStructureChunk(c.seed(), gx * spacing, gz * spacing);
                if (candidate.x < minX || candidate.x > maxX || candidate.z < minZ || candidate.z > maxZ
                        || !spread.isStructureChunk(state, candidate.x, candidate.z)) continue;
                for (var entry : set.structures()) {
                    var other = entry.structure().value();
                    if (other instanceof GuandiStructure) continue;
                    var start = other.generate(c.registryAccess(), c.chunkGenerator(), c.biomeSource(), c.randomState(),
                            c.structureTemplateManager(), c.seed(), candidate, 0, c.heightAccessor(), other.biomes()::contains);
                    if (!start.isValid()) continue;
                    var box = start.getBoundingBox();
                    if (!anchor && (box.maxY() < site.minY() || box.minY() > site.maxY())) continue;
                    int dx = Math.max(0, Math.max(site.minX() - box.maxX(), box.minX() - site.maxX()));
                    int dz = Math.max(0, Math.max(site.minZ() - box.maxZ(), box.minZ() - site.maxZ()));
                    int gap = Math.max(dx, dz);
                    if (!anchor && gap < 24) return -1;
                    if (anchor && gap >= 24 && Math.hypot(dx, dz) <= 144) return 1;
                }
            }
        }
        return 0;
    }
}
