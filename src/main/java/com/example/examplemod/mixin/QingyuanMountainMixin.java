package com.example.examplemod.mixin;

import com.example.examplemod.worldgen.QingyuanMountains;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NoiseBasedChunkGenerator.class, remap = false)
public abstract class QingyuanMountainMixin {
    @Unique
    private QingyuanMountains.Patch dreamrecords$patch(int x, int z, RandomState random) {
        var source = ((NoiseBasedChunkGenerator)(Object)this).getBiomeSource();
        if (!(source instanceof MultiNoiseBiomeSource multi) || !multi.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) return null;
        return QingyuanMountains.patch(source, random, x, z);
    }

    @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V", at = @At("RETURN"))
    private void dreamrecords$raiseSurface(WorldGenRegion level, StructureManager structures, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        var patch = dreamrecords$patch(chunk.getPos().getMinBlockX(), chunk.getPos().getMinBlockZ(), random);
        if (patch != null) QingyuanMountains.raiseSurface(chunk, patch);
    }

    @Inject(method = "getBaseHeight", at = @At("RETURN"), cancellable = true)
    private void dreamrecords$mountainHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random, CallbackInfoReturnable<Integer> cir) {
        var patch = dreamrecords$patch(x, z, random);
        if (patch == null || patch.outside()) return;
        int top = patch.column(x, z).top(type.isOpaque().test(Blocks.WATER.defaultBlockState()));
        cir.setReturnValue(Math.max(cir.getReturnValue(), Math.min(top + 1, level.getMaxBuildHeight())));
    }

    @Inject(method = "getBaseColumn", at = @At("RETURN"))
    private void dreamrecords$mountainColumn(int x, int z, LevelHeightAccessor level, RandomState random, CallbackInfoReturnable<NoiseColumn> cir) {
        var patch = dreamrecords$patch(x, z, random);
        if (patch == null || patch.outside()) return;
        var shape = patch.column(x, z);
        var column = cir.getReturnValue();
        for (int y = Math.min(shape.top(true), level.getMaxBuildHeight() - 1); y >= level.getMinBuildHeight(); y--) {
            if (column.getBlock(y).blocksMotion()) break;
            column.setBlock(y, (y > shape.ground() ? Blocks.WATER : Blocks.STONE).defaultBlockState());
        }
    }
}
