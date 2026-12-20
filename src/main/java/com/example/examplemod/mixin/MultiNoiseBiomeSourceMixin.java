package com.example.examplemod.mixin;

import com.example.examplemod.worldgen.QingyuanWorldgen;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultiNoiseBiomeSource.class, remap = false)
public abstract class MultiNoiseBiomeSourceMixin {
    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("RETURN"), cancellable = true, remap = false)
    private void dreamrecords$addQingyuanToOverworld(int quartX, int quartY, int quartZ,
            Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object)this;
        if (!source.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) return;
        Holder<Biome> original = cir.getReturnValue();
        if (original.is(BiomeTags.IS_OCEAN) || original.is(BiomeTags.IS_BEACH)) return;
        var qingyuan = QingyuanWorldgen.biomeHolder();
        if (qingyuan != null && QingyuanWorldgen.isSelectedRegion(quartX, quartZ)) cir.setReturnValue(qingyuan);
    }
}
