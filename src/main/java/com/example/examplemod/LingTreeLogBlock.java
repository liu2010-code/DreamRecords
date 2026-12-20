package com.example.examplemod;

import com.example.examplemod.worldgen.LingTreeFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** 灵树原木只允许下界合金斧开采。 */
@EventBusSubscriber(modid = DreamRecords.MODID)
public class LingTreeLogBlock extends RotatedPillarBlock {
    public static final int AURA_INTERVAL_TICKS = 20;
    private static final int RADIUS = 10;
    private static final ResourceKey<DamageType> AURA = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "ling_tree"));

    @SubscribeEvent
    public static void onBonemeal(BonemealEvent event) {
        BlockState plant = event.getState();
        if ((plant.is(BlockTags.SAPLINGS) || plant.getBlock() instanceof SaplingBlock)
                && !plant.getOptionalValue(MangrovePropaguleBlock.HANGING).orElse(false)
                && event.getLevel().getBlockState(event.getPos().below()).is(LingTreeFeature.SOILS)) {
            event.setSuccessful(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void resumeExistingTrees(ChunkEvent.Load event) {
        if (event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level)) return;
        var chunk = event.getChunk();
        var log = DreamRecords.LING_TREE_LOG.get();
        // Old saves have no scheduled aura ticks. Only inspect this chunk during loading.
        chunk.findBlocks(state -> state.is(log), (pos, state) -> {
            if (isTreeBase(chunk, pos)) level.scheduleTick(pos.immutable(), log, AURA_INTERVAL_TICKS);
        });
    }

    // Both tree features generate a 22-block central trunk with leaves directly above it.
    private static boolean isTreeBase(BlockGetter blocks, BlockPos pos) {
        var log = DreamRecords.LING_TREE_LOG.get();
        if (blocks.getBlockState(pos.below()).is(log)) return false;
        var leaves = DreamRecords.LING_TREE_LEAVES.get();
        if (!blocks.getBlockState(pos.above(22)).is(leaves) && !blocks.getBlockState(pos.above(23)).is(leaves)) return false;
        for (int y = 1; y < 22; y++) {
            if (!blocks.getBlockState(pos.above(y)).is(log)) return false;
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        LingAuraParticles.animate(level, pos, random, 0.35F);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!isTreeBase(level, pos)) return;
        Vec3 center = Vec3.atBottomCenterOf(pos);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(RADIUS),
                entity -> entity instanceof Enemy && entity.isAlive() && entity.distanceToSqr(center) <= RADIUS * RADIUS)) {
            target.hurt(level.damageSources().source(AURA), 6.0F);
        }
        level.scheduleTick(pos, this, AURA_INTERVAL_TICKS);
    }

    public LingTreeLogBlock(Properties properties) {
        super(properties);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.getMainHandItem().is(Items.NETHERITE_AXE)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }
}
