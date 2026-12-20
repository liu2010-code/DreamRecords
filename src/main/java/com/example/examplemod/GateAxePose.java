package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class GateAxePose implements IClientItemExtensions {
    private static final int RECOVERED = DreamGate.OPENING + 5;

    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new GateAxePose(), DreamRecords.KAITIAN_AXE.get());
    }

    private record Stroke(float lift, float chop) {}

    private static Stroke stroke(Player player, float partial) {
        if (!player.getMainHandItem().is(DreamRecords.KAITIAN_AXE.get()) || !player.hasData(DreamGate.AXE_STRIKE)) return null;
        float age = (player.level().getGameTime() - player.getData(DreamGate.AXE_STRIKE)) + partial;
        if (age < 0 || age >= RECOVERED) return null;
        float windup = (float) Mth.smoothstep(Mth.clamp(age / (DreamGate.DOWNSWING - 1), 0F, 1F));
        float cut = Mth.clamp((age - DreamGate.DOWNSWING) / (DreamGate.IMPACT - DreamGate.DOWNSWING), 0F, 1F);
        cut *= cut;
        float release = (float) Mth.smoothstep(Mth.clamp((age - DreamGate.IMPACT - 2) / (RECOVERED - DreamGate.IMPACT - 2), 0F, 1F));
        return new Stroke(windup * (1 - cut), cut * (1 - release));
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                          float partial, float equip, float swing) {
        if (arm != player.getMainArm()) return false;
        Stroke stroke = stroke(player, partial);
        if (stroke == null) return false;
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float lift = stroke.lift, chop = stroke.chop;
        pose.translate(side * (.56F - .60F * lift - .46F * chop), -.52F - .6F * equip + .25F * lift - .04F * chop,
                -.72F - .23F * lift - .32F * chop);
        pose.mulPose(Axis.YP.rotationDegrees(side * (14F * lift + 6F * chop)));
        pose.mulPose(Axis.ZP.rotationDegrees(side * (-26F * lift + 29F * chop)));
        pose.mulPose(Axis.XP.rotationDegrees(42F * lift - 66F * chop));
        return true;
    }

    public static boolean posePlayer(HumanoidModel<?> model, Player player, float partial) {
        Stroke stroke = stroke(player, partial);
        if (stroke == null) return false;
        int side = player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        var arm = side == 1 ? model.rightArm : model.leftArm;
        float lift = stroke.lift, chop = stroke.chop;
        arm.xRot = arm.xRot * (1 - lift - chop) - 2.95F * lift - 1.15F * chop;
        arm.zRot += side * (.35F * lift - .30F * chop);
        arm.yRot += side * (.28F * lift - .48F * chop);
        model.body.yRot += side * (.38F * lift - .45F * chop);
        model.rightArm.x = -5F * Mth.cos(model.body.yRot);
        model.rightArm.z = 5F * Mth.sin(model.body.yRot);
        model.leftArm.x = -model.rightArm.x;
        model.leftArm.z = -model.rightArm.z;
        return true;
    }
}
