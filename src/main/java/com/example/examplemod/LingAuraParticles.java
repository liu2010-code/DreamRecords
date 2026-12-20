package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class LingAuraParticles {
    private static final Direction[] FACES = Direction.values();

    private static final int EMISSION_INTERVAL = 4;
    private static long lastEmissionTick = Long.MIN_VALUE;

    private LingAuraParticles() {}

    static void animate(Level level, BlockPos pos, RandomSource random, float chance) {
        long tick = level.getGameTime();
        if (chance <= 0 || tick % EMISSION_INTERVAL != 0 || tick == lastEmissionTick) return;

        var client = Minecraft.getInstance();
        var camera = client.gameRenderer.getMainCamera();
        var frustum = client.levelRenderer.getFrustum();
        if (client.level != level || !camera.isInitialized() || frustum == null || !frustum.isVisible(new AABB(pos))) return;
        if (random.nextFloat() >= chance * 0.25F) return;

        // Pick one exposed face, even when only the top of a meadow is visible.
        Direction face = null;
        int exposed = 0;
        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
        for (Direction candidate : FACES) {
            if (level.isEmptyBlock(neighbor.setWithOffset(pos, candidate)) && random.nextInt(++exposed) == 0) {
                face = candidate;
            }
        }
        if (face == null) return;

        int dx = face.getStepX(), dy = face.getStepY(), dz = face.getStepZ();
        double x = pos.getX() + faceOffset(dx, random);
        double y = pos.getY() + faceOffset(dy, random);
        double z = pos.getZ() + faceOffset(dz, random);
        if (!frustum.isVisible(new AABB(x, y, z, x, y, z))) return;
        var sightLine = new ClipContext(camera.getPosition(), new Vec3(x, y, z),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, camera.getEntity());
        if (level.clip(sightLine).getType() != HitResult.Type.MISS) return;

        lastEmissionTick = tick;
        double spread = 1.0 + random.nextDouble() * 0.75;
        level.addParticle(ParticleTypes.WAX_ON, x, y, z, dx * spread, 0.3 + random.nextDouble() * 0.25 + dy * 0.625, dz * spread);
    }

    private static double faceOffset(int normal, RandomSource random) {
        return normal == 0 ? 0.12 + random.nextDouble() * 0.76 : 0.5 + normal * 0.54;
    }
}
