package com.example.examplemod.mixin;

import com.example.examplemod.worldgen.LingTreeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AzaleaBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = AzaleaBlock.class, remap = false)
public abstract class AzaleaBlockMixin extends BushBlock {
    protected AzaleaBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.below()).is(LingTreeFeature.SOILS)
                && level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0) {
            TreeGrower.AZALEA.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
        }
    }
}
