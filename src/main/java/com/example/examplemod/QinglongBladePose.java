package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class QinglongBladePose implements IClientItemExtensions {
    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new QinglongBladePose(), DreamRecords.QINGLONG_YANYUEDAO.get());
    }

    private static float ease(float progress, float start, float end) {
        float t = Mth.clamp((progress - start) / (end - start), 0F, 1F);
        return t * t * (3F - 2F * t);
    }

    // Both views follow the player's interpolated swing clock, including remote players.
    private static float lift(float swing) {
        return ease(swing, 0F, 0.25F) * (1F - ease(swing, 0.62F, 1F));
    }

    private static float cut(float swing) {
        return ease(swing, 0.23F, 0.60F);
    }

    public static void posePlayer(HumanoidModel<?> model, Player player, float limbSwing, float stride, float age) {
        if (player.isUsingItem() || player.isFallFlying() || player.isVisuallySwimming() || player.isSleeping()) return;
        InteractionHand hand;
        if (player.getMainHandItem().is(DreamRecords.QINGLONG_YANYUEDAO.get())) hand = InteractionHand.MAIN_HAND;
        else if (player.getOffhandItem().is(DreamRecords.QINGLONG_YANYUEDAO.get())) hand = InteractionHand.OFF_HAND;
        else return;
        if (model.attackTime > 0F && player.swingingArm != hand) return;

        boolean right = (player.getMainArm() == HumanoidArm.RIGHT) == (hand == InteractionHand.MAIN_HAND);
        int side = right ? 1 : -1;
        var grip = right ? model.rightArm : model.leftArm;
        var free = right ? model.leftArm : model.rightArm;
        float raised = lift(model.attackTime);
        float across = cut(model.attackTime);
        float turn = raised * Mth.lerp(across, 1.05F, -1.20F) * side;
        float walk = Mth.cos(limbSwing * 0.6662F) * stride * 0.07F * side;
        grip.xRot = -0.56F + walk - raised * Mth.lerp(across, 0.94F, 1.16F) - (model.crouching ? 0.35F : 0F);
        grip.yRot = turn;
        grip.zRot = side * (0.18F + 0.025F * Mth.cos(age * 0.09F) + raised * 0.20F);
        if (player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND).isEmpty()) {
            free.xRot = -1.05F - raised * 0.16F;
            free.yRot = side * (0.58F + 0.18F * raised);
            free.zRot = side * 0.32F;
        }
        model.body.yRot = turn * 0.40F;
        model.rightArm.x = -5F * Mth.cos(model.body.yRot);
        model.leftArm.x = -model.rightArm.x;
        model.rightArm.z = 5F * Mth.sin(model.body.yRot);
        model.leftArm.z = -model.rightArm.z;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                          float partialTick, float equip, float swing) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float raised = lift(swing);
        float across = cut(swing);
        pose.translate(side * (0.34F - 0.48F * raised * across), -0.35F - 0.6F * equip + 0.16F * raised, -0.98F);
        pose.mulPose(Axis.YP.rotationDegrees(side * raised * Mth.lerp(across, -28F, 45F)));
        pose.mulPose(Axis.ZP.rotationDegrees(side * raised * Mth.lerp(across, -44F, 76F)));
        return true;
    }
}
