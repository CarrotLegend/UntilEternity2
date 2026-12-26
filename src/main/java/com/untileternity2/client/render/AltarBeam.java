package com.untileternity2.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;

final class AltarBeam {
    private static final int SIDES = 16;
    private static final float[] X = new float[SIDES];
    private static final float[] Z = new float[SIDES];

    static {
        for (int i = 0; i < SIDES; i++) {
            double angle = 2.0 * Math.PI * i / SIDES;
            X[i] = (float) Math.cos(angle);
            Z[i] = (float) Math.sin(angle);
        }
    }

    private AltarBeam() {
    }

    static void render(PoseStack pose, MultiBufferSource buffers, float strength, float base, float height,
                       float radius, int color) {
        if (strength <= 0.0F) {
            return;
        }

        Matrix4f matrix = pose.last().pose();
        VertexConsumer vertices = buffers.getBuffer(RenderType.lightning());
        float top = base + height * strength;
        float width = radius * (0.55F + 0.45F * strength);
        float start = base + 0.001F;
        float shoulder = base + (top - base) * 0.72F;
        int core = 0xEFFFFF;
        for (int i = 0; i < SIDES; i++) {
            int next = (i + 1) % SIDES;
            band(vertices, matrix, i, next, width * 0.42F, base, shoulder, core, strength, 0.9F * strength);
            band(vertices, matrix, i, next, width * 0.42F, shoulder, top, core, 0.9F * strength, 0.0F);
            band(vertices, matrix, i, next, width, base, shoulder, color, 0.57F * strength, 0.36F * strength);
            band(vertices, matrix, i, next, width, shoulder, top, color, 0.36F * strength, 0.0F);
            band(vertices, matrix, i, next, width * 1.9F, base, top, color, 0.21F * strength, 0.0F);
            vertex(vertices, matrix, i, width * 2.3F, start, color, 0.0F);
            vertex(vertices, matrix, i, 0.0F, start, core, strength);
            vertex(vertices, matrix, next, 0.0F, start, core, strength);
            vertex(vertices, matrix, next, width * 2.3F, start, color, 0.0F);
        }
    }

    private static void band(VertexConsumer vertices, Matrix4f matrix, int i, int next, float radius,
                             float bottom, float top, int rgb, float lowerAlpha, float upperAlpha) {
        vertex(vertices, matrix, i, radius, bottom, rgb, lowerAlpha);
        vertex(vertices, matrix, i, radius, top, rgb, upperAlpha);
        vertex(vertices, matrix, next, radius, top, rgb, upperAlpha);
        vertex(vertices, matrix, next, radius, bottom, rgb, lowerAlpha);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f matrix, int index, float radius,
                               float y, int rgb, float alpha) {
        vertices.vertex(matrix, 0.5F + radius * X[index], y, 0.5F + radius * Z[index])
                .color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Math.round(255.0F * alpha))
                .endVertex();
    }
}
