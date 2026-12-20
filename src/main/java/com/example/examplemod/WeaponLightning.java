package com.example.examplemod;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.joml.Matrix4f;

/** Draws the infused lightning in the transformed item's local space in either hand. */
public final class WeaponLightning {
    private static final ModelResourceLocation BLADE = model("qinglong_handheld");
    private static final ModelResourceLocation AXE = model("kaitian_held");
    private static final int[] COLORS = {0xFFC033, 0xFC493A, 0x46F494};
    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "item/" + name));
    }
    static void register(ModelEvent.RegisterAdditional event) { event.register(BLADE); event.register(AXE); }
    private static boolean held(ItemDisplayContext context) {
        return context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }
    public static BakedModel heldModel(BakedModel original, ItemStack stack, ItemDisplayContext context) {
        if (!held(context) || WeaponCrystal.mask(stack) == 0) return original;
        return Minecraft.getInstance().getModelManager().getModel(stack.is(DreamRecords.KAITIAN_AXE.get()) ? AXE : BLADE);
    }
    public static void render(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers) {
        int mask = WeaponCrystal.mask(stack);
        var mc = Minecraft.getInstance();
        if (mask == 0 || !held(context) || mc.level == null) return;
        double time = mc.level.getGameTime() % 1200 + mc.getTimer().getGameTimeDeltaPartialTick(false);
        var out = buffers.getBuffer(ArcLayer.TYPE);
        var matrix = pose.last().pose();
        for (int color = 0; color < COLORS.length; color++) {
            if ((mask & (1 << color)) == 0) continue;
            double phase = time * Math.TAU / 48 + color * Math.TAU / 3;
            Vec3 last = point(0, phase, time, color);
            for (int i = 1; i <= 22; i++) {
                Vec3 next = point(i, phase, time, color);
                ribbon(out, matrix, last, next, .008F, COLORS[color], 110);
                ribbon(out, matrix, last, next, .0035F, COLORS[color], 255);
                ribbon(out, matrix, last, next, .0013F, 0xFFFFDF, 245);
                if (i % 7 == 3) ribbon(out, matrix, next, next.add(-.026, .041, .015), .0021F, COLORS[color], 220);
                last = next;
            }
        }
    }
    private static Vec3 point(int step, double phase, double time, int color) {
        double t = step / 22.0, angle = phase + t * Math.TAU * 1.18;
        double jag = .013 * Math.sin(step * 7.23 + color * 2.61 + time * .32);
        double radius = (.034 + .165 * t) + jag;
        double shaft = .10 + .79 * t;
        double side = radius * Math.cos(angle);
        return new Vec3(shaft - side, shaft + side, .5 + radius * Math.sin(angle));
    }
    private static void ribbon(VertexConsumer out, Matrix4f matrix, Vec3 a, Vec3 b, float width, int rgb, int alpha) {
        Vec3 side = new Vec3(a.y-b.y, b.x-a.x, 0).normalize().scale(width);
        vertex(out,matrix,a,side,1,rgb,alpha); vertex(out,matrix,b,side,1,rgb,alpha);
        vertex(out,matrix,b,side,-1,rgb,alpha); vertex(out,matrix,a,side,-1,rgb,alpha);
    }
    private static void vertex(VertexConsumer out, Matrix4f m, Vec3 p, Vec3 side, int sign, int rgb, int alpha) {
        out.addVertex(m, (float)(p.x+sign*side.x), (float)(p.y+sign*side.y), (float)p.z)
                .setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha);
    }
    private static final class ArcLayer extends RenderType {
        private ArcLayer(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
            super(name, format, mode, size, crumbling, sort, setup, clear);
        }
        static final RenderType TYPE = create("infused_weapon_lightning", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 8192, false, false,
                CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }
}
