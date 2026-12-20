package com.example.examplemod;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

final class ManiTorchParticles {
    private ManiTorchParticles() {}

    static void registerProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(DreamRecords.MANI_SPARK.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Ember(level, x, y, z, vx, vy, vz, sprites, false));
        event.registerSpriteSet(DreamRecords.MANI_FLAME.get(), sprites ->
                (type, level, x, y, z, vx, vy, vz) -> new Ember(level, x, y, z, vx, vy, vz, sprites, true));
    }

    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.isPaused() || !level.tickRateManager().runsNormally()) return;
        Camera camera = mc.gameRenderer.getMainCamera();
        for (Player player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || player.isInvisibleTo(mc.player)
                    || player.distanceToSqr(camera.getPosition()) > 32 * 32) continue;
            if (player.getMainHandItem().is(DreamRecords.WISP_TORCH.get())) {
                emit(level, player, player.getMainArm(), InteractionHand.MAIN_HAND, camera);
            }
            if (player.getOffhandItem().is(DreamRecords.WISP_TORCH.get())) {
                emit(level, player, player.getMainArm().getOpposite(), InteractionHand.OFF_HAND, camera);
            }
        }
    }

    private static void emit(ClientLevel level, Player player, HumanoidArm arm, InteractionHand hand, Camera camera) {
        RandomSource random = level.random;
        boolean spark = random.nextFloat() < 0.34F;
        Vec3 tip = torchTip(player, arm, hand, camera);
        if (spark) {
            double angle = random.nextDouble() * Math.PI * 2;
            double speed = 0.014 + random.nextDouble() * 0.023;
            level.addParticle(DreamRecords.MANI_SPARK.get(), tip.x, tip.y, tip.z,
                    Math.cos(angle) * speed, 0.018 + random.nextDouble() * 0.025, Math.sin(angle) * speed);
        }

        // Keep a continuous flame at the wick; the small, rapidly rising particles
        // overlap into a dancing flame instead of appearing as occasional fireflies.
        int flameCount = random.nextFloat() < 0.28F ? 2 : 1;
        for (int i = 0; i < flameCount; i++) {
            double spread = i == 0 ? 0.008 : 0.018;
            level.addParticle(DreamRecords.MANI_FLAME.get(),
                    tip.x + (random.nextDouble() - 0.5) * spread, tip.y + random.nextDouble() * 0.025,
                    tip.z + (random.nextDouble() - 0.5) * spread,
                    (random.nextDouble() - 0.5) * 0.012, 0.018 + random.nextDouble() * 0.018,
                    (random.nextDouble() - 0.5) * 0.012);
        }
    }

    private static Vec3 torchTip(Player player, HumanoidArm arm, InteractionHand hand, Camera camera) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float swing = player.swingingArm == hand ? player.getAttackAnim(1.0F) : 0;
        float arc = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        if (player == camera.getEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            // Follow the view plane so looking up or down keeps the emitter beside the held item.
            Vec3 offset = camera.getNearPlane().getPointOnPlane(side * (0.61F - 0.22F * arc), -0.22F + 0.18F * arc);
            return camera.getPosition().add(offset.scale(11));
        }
        Vec3 offset = new Vec3(-side * 0.36, -0.54 + 0.2 * arc, 0.29 + 0.2 * arc)
                .scale(player.getScale()).yRot(-player.yBodyRot * Mth.DEG_TO_RAD);
        return player.getEyePosition().add(offset);
    }

    private static final class Ember extends TextureSheetParticle {
        private final boolean flame;
        private final float phase;

        Ember(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites, boolean flame) {
            super(level, x, y, z);
            this.flame = flame;
            pickSprite(sprites);
            xd = vx;
            yd = vy;
            zd = vz;
            phase = random.nextFloat() * Mth.TWO_PI;
            friction = flame ? 0.96F : 0.93F;
            lifetime = flame ? 7 + random.nextInt(5) : 14 + random.nextInt(12);
            quadSize = flame ? 0.075F + random.nextFloat() * 0.045F : 0.012F + random.nextFloat() * 0.012F;
            setSize(quadSize, quadSize);
        }

        @Override
        public void tick() {
            if (flame) {
                float angle = phase + age * 0.36F;
                xd += Mth.cos(angle) * 0.0017;
                zd += Mth.sin(angle) * 0.0017;
            }
            super.tick();
            float remaining = 1.0F - (float) age / lifetime;
            setAlpha(Math.min(1.0F, remaining * 1.8F));
            setColor(0.70F + 0.30F * remaining, 0.45F + 0.55F * remaining, 0.48F + 0.52F * remaining);
        }

        @Override
        public float getQuadSize(float partialTick) {
            float progress = Mth.clamp((age + partialTick) / lifetime, 0, 1);
            return quadSize * (1.0F - 0.55F * progress);
        }

        @Override public int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }
}
