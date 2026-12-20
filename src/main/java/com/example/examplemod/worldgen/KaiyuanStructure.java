package com.example.examplemod.worldgen;

import com.example.examplemod.DreamRecords;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class KaiyuanStructure extends Structure {
    private static final SiteScale SCALE = SiteScale.KAIYUAN;
    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, DreamRecords.MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, DreamRecords.MODID);
    private static final MapCodec<KaiyuanStructure> CODEC = simpleCodec(KaiyuanStructure::new);
    private static final DeferredHolder<StructureType<?>, StructureType<KaiyuanStructure>> TYPE = TYPES.register("kaiyuan_temple", () -> () -> CODEC);
    static final DeferredHolder<StructurePieceType, StructurePieceType> PIECE = PIECES.register("kaiyuan_precinct", () -> (context, tag) -> new KaiyuanPiece(tag));

    public static void register(IEventBus bus) {
        CaoanStructure.register(TYPES, PIECES);
        QingjingStructure.register(TYPES, PIECES);
        GuandiStructure.register(TYPES, PIECES);
        TYPES.register(bus);
        PIECES.register(bus);
    }

    private KaiyuanStructure(StructureSettings settings) { super(settings); }

    @Override public StructureType<?> type() { return TYPE.get(); }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        var generator = context.chunkGenerator();
        int ox = context.chunkPos().getMinBlockX() - 80, oz = context.chunkPos().getMinBlockZ() - 64;
        int cx = ox + SCALE.cell(136), cz = oz + SCALE.cell(120);
        int sea = generator.getSeaLevel();
        // Reject unsuitable center biomes before querying terrain for this large footprint.
        var centerBiome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(cx), QuartPos.fromBlock(sea + 4),
                QuartPos.fromBlock(cz), context.randomState().sampler());
        if (!context.validBiome().test(centerBiome)) return Optional.empty();
        int[] heights = new int[25];
        int count = 0, wet = 0;
        for (int dz = -112; dz <= 112; dz += 56) {
            for (int dx = -128; dx <= 128; dx += 64) {
                int x = ox + SCALE.cell(136 + dx), z = oz + SCALE.cell(120 + dz);
                int height = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                        context.heightAccessor(), context.randomState()) - 1;
                if (height < sea - 5 || height + SCALE.length(75) + 1 >= context.heightAccessor().getMaxBuildHeight()) return Optional.empty();
                var biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(height),
                        QuartPos.fromBlock(z), context.randomState().sampler());
                if (biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return Optional.empty();
                if ((height < sea || biome.is(net.minecraft.tags.BiomeTags.IS_RIVER)) && ++wet > 2) return Optional.empty();
                heights[count++] = height;
            }
        }
        Arrays.sort(heights);
        int grade = heights[heights.length / 2];
        if (grade < sea || heights[22] - heights[2] > 20 || Math.max(heights[24] - grade, grade - heights[0]) > 23) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(cx, grade, cz), pieces -> pieces.addPiece(
                new KaiyuanPiece(ox, grade, oz))));
    }
}


