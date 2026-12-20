package com.example.examplemod.exploration;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class MedicinePatch extends BushBlock {
    public static final BooleanProperty RIPE = BooleanProperty.create("ripe");
    private static final MapCodec<MedicinePatch> CODEC = simpleCodec(MedicinePatch::new);

    public MedicinePatch(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(RIPE, false));
    }
    @Override public MapCodec<MedicinePatch> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(RIPE); }
    @Override protected boolean mayPlaceOn(BlockState floor, BlockGetter level, BlockPos pos) {
        return floor.is(Blocks.FARMLAND) || floor.isFaceSturdy(level, pos, Direction.UP);
    }
    @Override protected boolean isRandomlyTicking(BlockState state) { return !state.getValue(RIPE); }
    @Override protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(RIPE)) return;
        if (random.nextInt(4) != 0) {
            int bonus = com.example.examplemod.arts.VeinFields.growthPercent(level, pos, this);
            if (bonus == 0 || random.nextInt(100) >= bonus) return;
        }
        level.setBlockAndUpdate(pos, state.setValue(RIPE, true));
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(RIPE)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlockAndUpdate(pos, state.setValue(RIPE, false));
            int yield = 1;
            if (player instanceof net.minecraft.server.level.ServerPlayer p && level.getBlockState(pos.below()).is(Blocks.FARMLAND)) {
                int realm = com.example.examplemod.cultivation.Cultivation.get(p).rank().realm().ordinal();
                yield += Math.min(3, realm + com.example.examplemod.arts.Arts.affinity(p,
                        com.example.examplemod.technique.Technique.Category.HEART));
            }
            popResource(level, pos, new ItemStack(this, yield));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
