package com.example.examplemod.worldgen;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CaoanStructure extends Structure {
    private static final SiteScale SCALE = SiteScale.CAOAN;
    private static final MapCodec<CaoanStructure> CODEC = simpleCodec(CaoanStructure::new);
    private static DeferredHolder<StructureType<?>, StructureType<CaoanStructure>> type;
    static DeferredHolder<StructurePieceType, StructurePieceType> piece;

    static void register(DeferredRegister<StructureType<?>> types, DeferredRegister<StructurePieceType> pieces) {
        type = types.register("caoan", () -> () -> CODEC);
        piece = pieces.register("caoan_sanctuary", () -> (context, tag) -> new CaoanPiece(tag));
    }

    private CaoanStructure(StructureSettings settings) { super(settings); }
    @Override public StructureType<?> type() { return type.get(); }

    private static int ground(GenerationContext c, int x, int z) {
        return c.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState()) - 1;
    }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        int x = c.chunkPos().getMinBlockX() - 48, z = c.chunkPos().getMinBlockZ() - 48;
        int cx = x + SCALE.cell(88), cz = z + SCALE.cell(72), center = ground(c, cx, cz);
        var biome = c.biomeSource().getNoiseBiome(QuartPos.fromBlock(cx), QuartPos.fromBlock(center),
                QuartPos.fromBlock(cz), c.randomState().sampler());
        if (!c.validBiome().test(biome)) return Optional.empty();
        int[] front = new int[3];
        for (int i = 0; i < 3; i++) front[i] = ground(c, x + SCALE.cell(20 + 58*i), z + SCALE.cell(132));
        Arrays.sort(front);
        int grade = front[1] - SCALE.length(4);
        if (front[0] <= c.chunkGenerator().getSeaLevel() || front[2] - front[0] > 32
                || grade + SCALE.length(73) + 1 >= c.heightAccessor().getMaxBuildHeight()) return Optional.empty();
        // A spur can fall away on one side. Keep two raised shoulders and a continuous back slope.
        int shoulders = 0;
        for (int dx : new int[]{20, 78, 136}) {
            int ridge = ground(c, x + SCALE.cell(dx), z - SCALE.length(16)) - grade;
            if (ridge < 0 || ridge > SCALE.length(82)) return Optional.empty();
            if (ridge >= SCALE.length(18)) shoulders++;
        }
        if (shoulders < 2 || ground(c, x + SCALE.cell(78), z - SCALE.length(32)) < grade + SCALE.length(24)
                || Math.abs(center - grade - SCALE.length(12)) > 30) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(cx, center, cz), b -> b.addPiece(new CaoanPiece(x, grade, z, c.heightAccessor()))));
    }
}
