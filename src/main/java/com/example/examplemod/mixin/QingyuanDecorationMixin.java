package com.example.examplemod.mixin;

import com.example.examplemod.worldgen.QingyuanWorldgen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.StructureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.example.examplemod.DreamRecords.MODID;

// applyBiomeDecoration is declared on ChunkGenerator in 1.21.1 and inherited
// by NoiseBasedChunkGenerator.  Targeting the subclass makes Mixin search for a
// method that does not exist and aborts bootstrap before the title screen.
@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class QingyuanDecorationMixin {
    private static final ResourceKey<PlacedFeature> LAOJUNYAN = key("qingyuan_laojunyan");
    private static final ResourceKey<PlacedFeature> TERRAIN = key("qingyuan_terrain_replace");
    private static final ResourceKey<PlacedFeature> LING_TREE = key("qingyuan_ling_tree");

    private static ResourceKey<PlacedFeature> key(String path) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(MODID, path));
    }

    @Inject(method = "applyBiomeDecoration", at = @At("RETURN"), remap = false)
    private void dreamrecords$decorateQingyuan(WorldGenLevel level, ChunkAccess chunk,
                                                                StructureManager structures, CallbackInfo ci) {
        if (level.getLevel().dimension() != Level.OVERWORLD
                || !(((ChunkGenerator)(Object)this).getBiomeSource() instanceof MultiNoiseBiomeSource source)
                || !source.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)
                || !QingyuanWorldgen.isSelectedRegion(chunk.getPos().getMiddleBlockX() >> 2,
                                                       chunk.getPos().getMiddleBlockZ() >> 2)) return;
        System.out.println("QINGYUAN DECOR chunk=" + chunk.getPos());
        var registry = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        var random = RandomSource.create(level.getSeed() ^ chunk.getPos().toLong());
        place(registry, LAOJUNYAN, level, chunk, random);
        place(registry, TERRAIN, level, chunk, random);
        place(registry, LING_TREE, level, chunk, random);
    }

    private void place(Registry<PlacedFeature> registry, ResourceKey<PlacedFeature> key,
                       WorldGenLevel level, ChunkAccess chunk, RandomSource random) {
        Holder<PlacedFeature> holder = registry.getHolderOrThrow(key);
        holder.value().place(level, (ChunkGenerator)(Object)this, random,
                new net.minecraft.core.BlockPos(chunk.getPos().getMinBlockX(), level.getMinBuildHeight(),
                        chunk.getPos().getMinBlockZ()));
    }
}





