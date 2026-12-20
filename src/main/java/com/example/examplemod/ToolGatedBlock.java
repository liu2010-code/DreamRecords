package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

final class ToolGatedBlock extends Block {
    private final float auraChance;
    private static final java.util.Map<ServerPlayer, Integer> LAST_HINT = new java.util.WeakHashMap<>();

    ToolGatedBlock(Properties properties) {
        this(properties, 0.0F);
    }

    ToolGatedBlock(Properties properties, float auraChance) {
        super(properties);
        this.auraChance = auraChance;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        LingAuraParticles.animate(level, pos, random, auraChance);
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        super.attack(state, level, pos, player);
        if (!(player instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()
                || p.getMainHandItem().isCorrectToolForDrops(state)) return;
        Integer last = LAST_HINT.get(p);
        if (last != null && p.tickCount - last < 60) return;
        LAST_HINT.put(p, p.tickCount);
        p.displayClientMessage(Component.translatable(state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                ? "ling.tool.shovel" : "ling.tool.pickaxe"), true);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.getMainHandItem().isCorrectToolForDrops(state)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }
}
