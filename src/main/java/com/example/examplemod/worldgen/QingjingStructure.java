package com.example.examplemod.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class QingjingStructure extends Structure {
    private static final SiteScale SCALE = SiteScale.QINGJING;
    private static final MapCodec<QingjingStructure> CODEC = simpleCodec(QingjingStructure::new);
    private static DeferredHolder<StructureType<?>, StructureType<QingjingStructure>> type;
    static DeferredHolder<StructurePieceType, StructurePieceType> piece;

    static void register(DeferredRegister<StructureType<?>> types, DeferredRegister<StructurePieceType> pieces) {
        type = types.register("qingjing_mosque", () -> () -> CODEC);
        piece = pieces.register("qingjing_precinct", () -> (context, tag) -> new QingjingPiece(tag));
    }

    private QingjingStructure(StructureSettings settings) { super(settings); }
    @Override public StructureType<?> type() { return type.get(); }

    private static final TagKey<StructureSet> AVOIDS = TagKey.create(Registries.STRUCTURE_SET,
            ResourceLocation.fromNamespaceAndPath("dreamrecords", "qingjing_avoids"));

    // Predict nearby starts with their own biome tests and seed. No neighbor chunks are loaded.
    private static boolean overlapsBuilding(GenerationContext c, BoundingBox site) {
        int margin = 8; // Vanilla structure references reach eight chunks from the start.
        int minX = (site.minX() >> 4) - margin, maxX = (site.maxX() >> 4) + margin;
        int minZ = (site.minZ() >> 4) - margin, maxZ = (site.maxZ() >> 4) + margin;
        for (var holder : c.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).getTagOrEmpty(AVOIDS)) {
            var set = holder.value();
            if (!(set.placement() instanceof RandomSpreadStructurePlacement spread)) continue;
            int spacing = spread.spacing();
            for (int gx = Math.floorDiv(minX, spacing); gx <= Math.floorDiv(maxX, spacing); gx++) {
                for (int gz = Math.floorDiv(minZ, spacing); gz <= Math.floorDiv(maxZ, spacing); gz++) {
                    var candidate = spread.getPotentialStructureChunk(c.seed(), gx * spacing, gz * spacing);
                    if (candidate.x < minX || candidate.x > maxX || candidate.z < minZ || candidate.z > maxZ) continue;
                    for (var entry : set.structures()) {
                        var other = entry.structure().value();
                        if (other instanceof QingjingStructure) continue;
                        var start = other.generate(c.registryAccess(), c.chunkGenerator(), c.biomeSource(), c.randomState(),
                                c.structureTemplateManager(), c.seed(), candidate, 0, c.heightAccessor(), other.biomes()::contains);
                        if (start.isValid() && start.getBoundingBox().intersects(site)) return true;
                    }
                }
            }
        }
        return false;
    }

    private static int ground(GenerationContext c, int x, int z) {
        return c.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState()) - 1;
    }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        int x = c.chunkPos().getMinBlockX() - 64, z = c.chunkPos().getMinBlockZ() - 32;
        int cx = x + SCALE.cell(120), cz = z + SCALE.cell(72), center = ground(c, cx, cz);
        if (!c.validBiome().test(c.biomeSource().getNoiseBiome(QuartPos.fromBlock(cx), QuartPos.fromBlock(center),
                QuartPos.fromBlock(cz), c.randomState().sampler()))) return Optional.empty();
        int[] samples = new int[25];
        int i = 0;
        for (int dz = 16; dz <= 136; dz += 30) {
            for (int dx = 16; dx <= 240; dx += 56) {
                int h = ground(c, x + SCALE.cell(dx), z + SCALE.cell(dz));
                if (h < c.chunkGenerator().getSeaLevel() || h + SCALE.length(51) + 1 >= c.heightAccessor().getMaxBuildHeight()) return Optional.empty();
                samples[i++] = h;
            }
        }
        Arrays.sort(samples);
        int grade = samples[12];
        if (grade - samples[0] > 24 || samples[24] - grade > 28 || Math.abs(ground(c, x + SCALE.cell(104), z + SCALE.cell(137)) - grade) > 10) return Optional.empty();
        int pathEnd = ground(c, x + SCALE.cell(105), z + SCALE.cell(159));
        if (Math.abs(pathEnd - grade) > SCALE.length(18)) return Optional.empty();
        // Include the whole apron, cut/fill and clearance between buildings.
        var site = new BoundingBox(x, samples[0] - 4, z, x + SCALE.cell(255), Math.max(samples[24], grade + SCALE.length(51)), z + SCALE.cell(159)).inflatedBy(6);
        if (overlapsBuilding(c, site)) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(cx, center, cz), b -> b.addPiece(new QingjingPiece(x, grade, z, pathEnd))));
    }
}
