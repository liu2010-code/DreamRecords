package com.example.examplemod;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

final class GoldenBellRenderer extends RenderType {
    private static final RenderType SHELL = create("kaiyuan_golden_bell", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, 32768, false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).setOutputState(PARTICLES_TARGET)
                    .createCompositeState(false));
    private static final int SLICES = 48;
    private static final int RINGS = 24;
    private static final Vec3[][] VERTICES = sphere();
    private static final int[][] ALPHAS = new int[RINGS + 1][SLICES + 1];
    private static final List<Vec3> TRIM = trim();

    private GoldenBellRenderer(String name, VertexFormat format, VertexFormat.Mode mode, int size,
            boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sort, setup, clear);
    }

    private static Vec3[][] sphere() {
        Vec3[][] points = new Vec3[RINGS + 1][SLICES + 1];
        for (int row = 0; row <= RINGS; row++) {
            double latitude = Math.PI * row / RINGS - Math.PI / 2;
            for (int col = 0; col <= SLICES; col++) {
                double angle = 2 * Math.PI * col / SLICES;
                points[row][col] = point(latitude, angle);
            }
        }
        return points;
    }

    // Narrow gold arcs make the curvature visible even when the camera is inside the sphere.
    private static List<Vec3> trim() {
        var points = new ArrayList<Vec3>();
        double width = .005;
        for (int band = -2; band <= 2; band++) {
            double lat = band * Math.PI / 6;
            for (int i = 0; i < SLICES; i++) {
                addPatch(points, lat - width, lat + width, i * Math.TAU / SLICES, (i + 1) * Math.TAU / SLICES);
            }
        }
        for (int rib = 0; rib < 12; rib++) {
            double lon = rib * Math.TAU / 12;
            for (int row = 0; row < RINGS; row++) {
                addPatch(points, Math.PI * row / RINGS - Math.PI / 2, Math.PI * (row + 1) / RINGS - Math.PI / 2, lon - width, lon + width);
            }
        }
        return List.copyOf(points);
    }

    private static void addPatch(List<Vec3> points, double south, double north, double west, double east) {
        points.add(point(south, west));
        points.add(point(north, west));
        points.add(point(north, east));
        points.add(point(south, east));
    }

    private static Vec3 point(double latitude, double longitude) {
        return new Vec3(Math.cos(latitude) * Math.cos(longitude), Math.sin(latitude), Math.cos(latitude) * Math.sin(longitude));
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 camera = event.getCamera().getPosition();
        var stack = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (var player : mc.level.players()) {
            if (!GoldenBell.active(player)) continue;
            float radius = (float) GoldenBell.radius(player);
            if (radius <= 0 || !event.getFrustum().isVisible(player.getBoundingBox().inflate(radius))) continue;
            Vec3 center = player.getEyePosition(partial);
            stack.pushPose();
            stack.translate(center.x-camera.x, center.y-camera.y, center.z-camera.z);
            stack.scale(radius, radius, radius);
            var vertices = buffers.getBuffer(SHELL);
            var matrix = stack.last().pose();
            updateAlphas(camera.subtract(center).scale(1.0 / radius));
            for (int row = 0; row < RINGS; row++) {
                for (int col = 0; col < SLICES; col++) {
                    vertex(vertices, matrix, row, col);
                    vertex(vertices, matrix, row + 1, col);
                    vertex(vertices, matrix, row + 1, col + 1);
                    vertex(vertices, matrix, row, col + 1);
                }
            }
            for (Vec3 point : TRIM) {
                vertices.addVertex(matrix, (float)point.x, (float)point.y, (float)point.z).setColor(255, 216, 104, 96);
            }
            stack.popPose();
        }
        buffers.endBatch(SHELL);
    }

    // Adjacent quads share vertices. Compute their rim alpha once per visible bell.
    private static void updateAlphas(Vec3 eye) {
        for (int row = 0; row <= RINGS; row++) {
            for (int col = 0; col <= SLICES; col++) {
                Vec3 normal = VERTICES[row][col];
                double x = eye.x - normal.x;
                double y = eye.y - normal.y;
                double z = eye.z - normal.z;
                double length = Math.sqrt(x * x + y * y + z * z);
                double facing = length < 1e-4 ? 0 : normal.x * (x / length) + normal.y * (y / length) + normal.z * (z / length);
                double rim = 1 - Math.min(1, Math.abs(facing));
                ALPHAS[row][col] = 18 + (int) (65 * rim * rim);
            }
        }
    }

    private static void vertex(VertexConsumer vertices, Matrix4f matrix, int row, int col) {
        Vec3 normal = VERTICES[row][col];
        vertices.addVertex(matrix, (float)normal.x, (float)normal.y, (float)normal.z).setColor(255, 201, 77, ALPHAS[row][col]);
    }
}
