package com.example.examplemod;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.IOException;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

final class GoldenGateRenderer extends EntityRenderer<DreamGate> {
    private static ShaderInstance shader;
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(DreamRecords.MODID, "golden_gate");
    GoldenGateRenderer(EntityRendererProvider.Context context) { super(context); }
    static void register(EntityRenderersEvent.RegisterRenderers event) { event.registerEntityRenderer(DreamGate.TYPE.get(), GoldenGateRenderer::new); }
    static void shaders(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), ID, DefaultVertexFormat.POSITION_TEX), instance -> shader = instance);
        } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    @Override public ResourceLocation getTextureLocation(DreamGate entity) { return TheEndPortalRenderer.END_PORTAL_LOCATION; }

    private static final class Surface extends RenderType {
        private Surface(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
            super(name, format, mode, size, crumbling, sort, setup, clear);
        }
        static final RenderType TYPE = create("citong_golden_gate", DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256,
                false, false, CompositeState.builder().setShaderState(new ShaderStateShard(() -> shader)).setCullState(NO_CULL)
                .setTextureState(MultiTextureStateShard.builder().add(TheEndPortalRenderer.END_SKY_LOCATION, false, false)
                        .add(TheEndPortalRenderer.END_PORTAL_LOCATION, false, false).build()).createCompositeState(false));
    }

    // Paired fracture edges, from the lower tip to the point where the axe strikes.
    // Short, sharp shelves alternate with longer facets at different heights on each side.
    private record Cut(float height, float left, float right) {}
    private static final Cut[] CUT = {
            new Cut(0F, -.36F, -.36F), new Cut(.09F, -.43F, -.12F),
            new Cut(.17F, -.70F, .22F), new Cut(.19F, -.51F, .17F),
            new Cut(.29F, -.81F, .53F), new Cut(.35F, -.94F, .44F),
            new Cut(.37F, -.72F, .57F), new Cut(.49F, -.87F, .95F),
            new Cut(.52F, -.79F, .67F), new Cut(.58F, -.98F, .72F),
            new Cut(.60F, -.66F, .77F), new Cut(.69F, -.49F, .93F),
            new Cut(.72F, -.60F, .65F), new Cut(.81F, -.16F, .75F),
            new Cut(.84F, -.27F, .55F), new Cut(.93F, .23F, .60F),
            new Cut(1F, .48F, .48F)
    };

    // The main channel and its two forks meet at shared knots. All heights are above the portal floor.
    private static final Vec3[] CHANNEL = {
            new Vec3(0, .18, 0), new Vec3(.16, .94, -.04), new Vec3(-.11, 1.27, .02),
            new Vec3(.23, 1.90, -.06), new Vec3(.03, 2.26, -.04), new Vec3(.44, 3.04, .10),
            new Vec3(.24, 3.31, .18), new Vec3(1.14, 4.8, .35), new Vec3(.72, 5.32, .17),
            new Vec3(2.36, 8.4, .6), new Vec3(1.64, 9.62, .65), new Vec3(4.9, 16, 1.7),
            new Vec3(3.8, 18.9, 1.4), new Vec3(7.2, 31, 3.2), new Vec3(6.4, 34.6, 3.3), new Vec3(12, 54, 5)
    };
    private static final Vec3[] LOWER_FORK = { new Vec3(-.83, .96, .04), new Vec3(-.47, 1.66, -.14),
            new Vec3(-.62, 1.92, -.11), CHANNEL[5] };
    private static final Vec3[] UPPER_FORK = { new Vec3(2.98, 2.7, -.35), new Vec3(2.1, 4.55, .08),
            new Vec3(2.42, 4.92, .04), CHANNEL[9] };

    private static void channel(VertexConsumer out, Matrix4f matrix, Vec3[] points, float radius, float floor, int color) {
        for (int i = 1; i < points.length; i++) {
            Vec3 a = points[i - 1], b = points[i];
            if (b.y <= floor) continue;
            if (a.y < floor) a = a.lerp(b, (floor - a.y) / (b.y - a.y));
            // A square cross-section keeps the lightning visible from either side of the gate.
            for (int face = 0; face < 4; face++) {
                int next = (face + 1) % 4;
                corner(out, matrix, a, radius, face, color);
                corner(out, matrix, b, radius, face, color);
                corner(out, matrix, b, radius, next, color);
                corner(out, matrix, a, radius, next, color);
            }
        }
    }

    private static void corner(VertexConsumer out, Matrix4f matrix, Vec3 p, float radius, int corner, int color) {
        float x = corner < 2 ? -radius : radius;
        float z = corner == 0 || corner == 3 ? -radius : radius;
        out.addVertex(matrix, (float)p.x + x, (float)p.y, (float)p.z + z).setColor(color);
    }

    private static void thunderbolt(float age, PoseStack pose, MultiBufferSource buffers) {
        float t = age - DreamGate.IMPACT;
        if (t < -2 || t >= 6) return;
        float floor = t < 0 ? 54 * t * t / 4 : 0;
        float strength = t < 0 ? .55F : 1F - t / 6F;
        var out = buffers.getBuffer(RenderType.lightning());
        var matrix = pose.last().pose();
        int glow = ((int)(95 * strength) << 24) | 0xFFB742;
        int core = ((int)(248 * strength) << 24) | 0xFFFFE5;
        channel(out, matrix, CHANNEL, .084F, floor, glow);
        channel(out, matrix, CHANNEL, .030F, floor, core);
        channel(out, matrix, LOWER_FORK, .014F, floor, core);
        channel(out, matrix, UPPER_FORK, .020F, floor, core);
    }

    @Override public void render(DreamGate gate, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = gate.age() + partial;
        float progress = Mth.clamp((age - DreamGate.IMPACT) / (DreamGate.OPENING - DreamGate.IMPACT), 0F, 1F);
        float remaining = Mth.clamp((DreamGate.OPENING + DreamGate.OPEN_TIME - age) / 5F, 0F, 1F);
        pose.pushPose();
        if (gate.normalX()) pose.mulPose(Axis.YP.rotationDegrees(90));
        var matrix = pose.last().pose();
        var out = buffers.getBuffer(Surface.TYPE);
        float prevLeft = 0, prevRight = 0, prevY = 0;
        for (int i = 0; i < CUT.length; i++) {
            Cut cut = CUT[i];
            float center = (cut.left + cut.right) * DreamGate.WIDTH / 4F;
            // The narrow cut runs down the stone first. Its two banks then spring apart.
            float local = Mth.clamp((progress - .43F * (1F - cut.height)) / .57F, 0F, 1F);
            float halfWidth = (cut.right - cut.left) * DreamGate.WIDTH / 4F * (float) Mth.smoothstep(local) * remaining;
            float left = center - halfWidth, right = center + halfWidth, y = cut.height * DreamGate.HEIGHT;
            if (i > 0) {
                out.addVertex(matrix, prevLeft, prevY, 0).setUv(0, prevY);
                out.addVertex(matrix, prevRight, prevY, 0).setUv(1, prevY);
                out.addVertex(matrix, right, y, 0).setUv(1, y);
                out.addVertex(matrix, left, y, 0).setUv(0, y);
            }
            prevLeft = left;
            prevRight = right;
            prevY = y;
        }
        thunderbolt(age, pose, buffers);
        pose.popPose();
    }
}
