package com.example.examplemod.boss;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Mob;

/** Low-poly, vanilla-compatible silhouettes for the four artifact spirits. */
public final class SpiritBossModel<T extends Mob> extends HumanoidModel<T> {
    public enum Profile { QING_SHI, LIAN_HUA, QING_HUI, MING_JI }
    private final Profile profile;
    private final ModelPart ornament;

    public SpiritBossModel(ModelPart root, Profile profile) {
        super(root);
        this.profile = profile;
        this.ornament = root.getChild("body").getChild("spirit_ornament");
    }

    public static LayerDefinition create(Profile profile) {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        CubeListBuilder ornament = CubeListBuilder.create();
        switch (profile) {
            case QING_SHI -> {
                ornament.texOffs(0, 64).addBox(-5.5f, -1, -3.5f, 11, 3, 7)
                        .texOffs(0, 74).addBox(-5, 2, 1.8f, 10, 8, 2);
                rightArm.addOrReplaceChild("yanyue_guard", CubeListBuilder.create().texOffs(32, 64)
                        .addBox(-2, -2, -2, 4, 14, 4).texOffs(48, 64).addBox(-5, -5, -1, 10, 3, 2), PartPose.offset(0, 2, 0));
                head.addOrReplaceChild("qing_crown", CubeListBuilder.create().texOffs(64, 64)
                        .addBox(-4, -10, -4, 8, 3, 8).texOffs(64, 75).addBox(-1, -13, -1, 2, 3, 2), PartPose.ZERO);
            }
            case LIAN_HUA -> {
                ornament.texOffs(0, 64).addBox(-5.5f, 0, -3.5f, 11, 3, 7)
                        .texOffs(0, 74).addBox(-5, 3, 1.8f, 10, 8, 2);
                head.addOrReplaceChild("lotus_crown", CubeListBuilder.create().texOffs(32, 64)
                        .addBox(-5, -11, -5, 10, 2, 10).texOffs(32, 76).addBox(-3, -13, -3, 6, 2, 6), PartPose.ZERO);
                rightArm.addOrReplaceChild("prayer_beads", CubeListBuilder.create().texOffs(52, 64)
                        .addBox(-2, 5, -3, 4, 8, 1).texOffs(60, 64).addBox(-3, 8, -3, 6, 1, 1), PartPose.ZERO);
            }
            case QING_HUI -> {
                ornament.texOffs(0, 64).addBox(-5.5f, 0, -3.5f, 11, 3, 7)
                        .texOffs(0, 74).addBox(-5, 3, 1.8f, 10, 8, 2);
                head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(32, 64)
                        .addBox(-5, -10, -5, 10, 5, 10).texOffs(32, 75).addBox(-4, -5, 3, 8, 8, 2), PartPose.ZERO);
                body.addOrReplaceChild("mirror_ring", CubeListBuilder.create().texOffs(56, 64)
                        .addBox(-7, 2, -1, 14, 1, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, .35f));
            }
            case MING_JI -> {
                ornament.texOffs(0, 64).addBox(-5.5f, 0, -3.5f, 11, 3, 7)
                        .texOffs(0, 74).addBox(-5, 3, 1.8f, 10, 8, 2);
                head.addOrReplaceChild("lamp_crown", CubeListBuilder.create().texOffs(32, 64)
                        .addBox(-3, -12, -3, 6, 2, 6).texOffs(32, 72).addBox(-1, -15, -1, 2, 3, 2), PartPose.ZERO);
                rightArm.addOrReplaceChild("torch", CubeListBuilder.create().texOffs(52, 64)
                        .addBox(-1, -2, -1, 2, 13, 2).texOffs(56, 80).addBox(-2, -5, -2, 4, 4, 4), PartPose.offset(0, 3, 0));
            }
        }
        body.addOrReplaceChild("spirit_ornament", ornament, PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        head.y = 0;
        body.xRot = 0;
        ornament.xRot = 0;
        ornament.y = 0;
        float sway = (float) Math.sin(ageInTicks * .09f) * .04f;
        ornament.zRot = sway;
        String state = state(entity);
        if (state.contains("attack") || state.contains("combo") || state.contains("shockwave") || state.contains("pulse") || state.contains("flame")) {
            rightArm.xRot = -1.65f + (float) Math.sin(ageInTicks * .45f) * .35f;
            ornament.y = 1.5f;
        } else if (state.contains("lotus") || state.contains("mirror") || state.contains("seal") || state.contains("revelation") || state.contains("resonance")) {
            head.y = 0.5f + (float) Math.sin(ageInTicks * .18f);
            ornament.y = (float) Math.sin(ageInTicks * .18f) * .5f;
            leftArm.xRot = -.35f + (float) Math.sin(ageInTicks * .18f) * .15f;
            rightArm.xRot = -.35f - (float) Math.sin(ageInTicks * .18f) * .15f;
        } else {
            ornament.y = 0;
        }
        if (entity.hurtTime > 0) ornament.xRot = .18f;
        if (entity.deathTime > 0) { body.xRot = Math.min(1.45f, entity.deathTime * .08f); ornament.y += entity.deathTime * .05f; }
    }

    private static String state(Mob entity) {
        if (entity instanceof QingShiBoss b) return b.animationState();
        if (entity instanceof KaiyuanBoss b) return b.animationState();
        if (entity instanceof QingHuiBoss b) return b.animationState();
        if (entity instanceof MingJiBoss b) return b.animationState();
        return "idle";
    }
}
