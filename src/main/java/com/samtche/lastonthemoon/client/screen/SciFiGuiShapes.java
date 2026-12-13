package com.samtche.lastonthemoon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Shared vector-polygon drawing primitives for sci-fi screens and HUD overlays.
 */
public final class SciFiGuiShapes {
    private SciFiGuiShapes() {
    }

    public static void fillChamferedRect(GuiGraphics graphics, float x, float y, float w, float h,
                                         float bevel, int color) {
        float b = Math.min(bevel, Math.min(w * 0.45F, h * 0.45F));
        float[] xs = {x + b, x + w - b, x + w, x + w, x + w - b, x + b, x, x};
        float[] ys = {y, y, y + b, y + h - b, y + h, y + h, y + h - b, y + b};
        fillPolygon(graphics, xs, ys, color);
    }

    public static void strokeChamferedRect(GuiGraphics graphics, float x, float y, float w, float h,
                                           float bevel, float thickness, int color) {
        float b = Math.min(bevel, Math.min(w * 0.45F, h * 0.45F));
        float[] xs = {x + b, x + w - b, x + w, x + w, x + w - b, x + b, x, x};
        float[] ys = {y, y, y + b, y + h - b, y + h, y + h, y + h - b, y + b};
        strokePolygon(graphics, xs, ys, thickness, color);
    }

    public static void fillRegularPolygon(GuiGraphics graphics, float cx, float cy, float radius, int sides, int color) {
        float[] xs = new float[sides];
        float[] ys = new float[sides];
        for (int i = 0; i < sides; i++) {
            double angle = (2.0 * Math.PI * i) / sides - Math.PI / 2.0;
            xs[i] = cx + (float) (Math.cos(angle) * radius);
            ys[i] = cy + (float) (Math.sin(angle) * radius);
        }
        fillPolygon(graphics, xs, ys, color);
    }

    public static void strokeRegularPolygon(GuiGraphics graphics, float cx, float cy, float radius, int sides,
                                            float thickness, int color) {
        float[] xs = new float[sides];
        float[] ys = new float[sides];
        for (int i = 0; i < sides; i++) {
            double angle = (2.0 * Math.PI * i) / sides - Math.PI / 2.0;
            xs[i] = cx + (float) (Math.cos(angle) * radius);
            ys[i] = cy + (float) (Math.sin(angle) * radius);
        }
        strokePolygon(graphics, xs, ys, thickness, color);
    }

    public static void fillPolygon(GuiGraphics graphics, float[] xs, float[] ys, int color) {
        if (xs.length < 3 || xs.length != ys.length) {
            return;
        }
        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < xs.length; i++) {
            buffer.addVertex(matrix, xs[i], ys[i], 0.0F).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    public static void strokePolygon(GuiGraphics graphics, float[] xs, float[] ys, float thickness, int color) {
        if (xs.length < 2 || xs.length != ys.length) {
            return;
        }
        for (int i = 0; i < xs.length; i++) {
            int next = (i + 1) % xs.length;
            drawThickSegment(graphics, xs[i], ys[i], xs[next], ys[next], thickness, color);
        }
    }

    public static void drawThickSegment(GuiGraphics graphics, float x1, float y1, float x2, float y2,
                                        float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = Mth.sqrt(dx * dx + dy * dy);
        if (len < 0.001F) {
            return;
        }
        float halfT = thickness * 0.5F;
        float nx = (-dy / len) * halfT;
        float ny = (dx / len) * halfT;

        int a = (color >>> 24) & 0xFF;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(matrix, x1 + nx, y1 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 + nx, y2 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 - nx, y2 - ny, 0.0F).setColor(r, g, b, a);

        buffer.addVertex(matrix, x1 + nx, y1 + ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x2 - nx, y2 - ny, 0.0F).setColor(r, g, b, a);
        buffer.addVertex(matrix, x1 - nx, y1 - ny, 0.0F).setColor(r, g, b, a);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }
}
