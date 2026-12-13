package com.samtche.lastonthemoon.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Custom client sky effects for the Moon: pitch-black space sky, permanent stars,
 * no clouds, and no atmospheric horizon fog.
 */
public class LunarSkyEffects extends DimensionSpecialEffects {
    private static final ResourceLocation SUN_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
    private static final ResourceLocation EARTH_LOCATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/environment/earth.png");

    @Nullable
    private VertexBuffer starBuffer;

    public LunarSkyEffects() {
        super(Float.NaN, false, SkyType.NORMAL, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return Vec3.ZERO;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    @Override
    public float @Nullable [] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack,
                                double camX, double camY, double camZ, Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
        return true;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix,
                             Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        FogRenderer.levelFogColor();

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(modelViewMatrix);

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // Rotate starfield and sun with lunar time of day
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(level.getTimeOfDay(partialTick) * 360.0F));

        // 1. Render permanent starfield
        ensureStarBuffer();
        if (starBuffer != null) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            starBuffer.bind();
            starBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, GameRenderer.getPositionColorShader());
            VertexBuffer.unbind();
        }

        // 2. Render crisp sun in space
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SUN_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 0.95F, 1.0F);
        Matrix4f sunMatrix = poseStack.last().pose();
        float sunSize = 4.0F;
        BufferBuilder sunBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        sunBuilder.addVertex(sunMatrix, -sunSize, 100.0F, -sunSize).setUv(0.0F, 0.0F);
        sunBuilder.addVertex(sunMatrix, sunSize, 100.0F, -sunSize).setUv(1.0F, 0.0F);
        sunBuilder.addVertex(sunMatrix, sunSize, 100.0F, sunSize).setUv(1.0F, 1.0F);
        sunBuilder.addVertex(sunMatrix, -sunSize, 100.0F, sunSize).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(sunBuilder.buildOrThrow());

        poseStack.popPose();

        // 3. Render tidally-locked Earth on the horizon line with thin atmospheric rim
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(18.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-82.0F));
        Matrix4f earthMatrix = poseStack.last().pose();

        float earthSize = 14.5F;
        float glowRadius = earthSize * 1.055F;

        // Razor-thin additive blue atmospheric rim behind Earth
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferBuilder glowBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        glowBuilder.addVertex(earthMatrix, 0.0F, 100.4F, 0.0F).setColor(80, 175, 255, 65);
        int segments = 36;
        for (int i = 0; i <= segments; i++) {
            double ang = (2.0 * Math.PI * i) / segments;
            float gx = (float) (Math.cos(ang) * glowRadius);
            float gz = (float) (Math.sin(ang) * glowRadius);
            glowBuilder.addVertex(earthMatrix, gx, 100.4F, gz).setColor(32, 120, 255, 0);
        }
        BufferUploader.drawWithShader(glowBuilder.buildOrThrow());

        // Crisp Earth disk on top
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, EARTH_LOCATION);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferBuilder earthBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        earthBuilder.addVertex(earthMatrix, -earthSize, 100.0F, -earthSize).setUv(0.0F, 0.0F);
        earthBuilder.addVertex(earthMatrix, earthSize, 100.0F, -earthSize).setUv(1.0F, 0.0F);
        earthBuilder.addVertex(earthMatrix, earthSize, 100.0F, earthSize).setUv(1.0F, 1.0F);
        earthBuilder.addVertex(earthMatrix, -earthSize, 100.0F, earthSize).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(earthBuilder.buildOrThrow());
        poseStack.popPose();

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        return true;
    }

    private void ensureStarBuffer() {
        if (starBuffer != null) {
            return;
        }
        starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        RandomSource random = RandomSource.create(10842L);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < 1600; i++) {
            float x = random.nextFloat() * 2.0F - 1.0F;
            float y = random.nextFloat() * 2.0F - 1.0F;
            float z = random.nextFloat() * 2.0F - 1.0F;
            double distSq = x * x + y * y + z * z;
            if (distSq >= 1.0 || distSq < 0.01) {
                continue;
            }
            double invLen = 1.0 / Math.sqrt(distSq);
            double sx = x * invLen * 100.0;
            double sy = y * invLen * 100.0;
            double sz = z * invLen * 100.0;

            double size = 0.14 + random.nextDouble() * 0.12;
            int brightness = 185 + random.nextInt(70);
            int blueTint = Math.min(255, brightness + random.nextInt(20));

            double rotY = Math.atan2(x, z);
            double sinY = Math.sin(rotY);
            double cosY = Math.cos(rotY);
            double rotX = Math.atan2(Math.sqrt(x * x + z * z), y);
            double sinX = Math.sin(rotX);
            double cosX = Math.cos(rotX);

            for (int corner = 0; corner < 4; corner++) {
                double cx = ((corner & 2) - 1) * size;
                double cy = (((corner + 1) & 2) - 1) * size;
                double py = cy * sinX;
                double pz = -cy * cosX;
                double px = cx * cosY - pz * sinY;
                double fz = pz * cosY + cx * sinY;
                builder.addVertex((float) (sx + px), (float) (sy + py), (float) (sz + fz))
                        .setColor(brightness, brightness, blueTint, 255);
            }
        }

        starBuffer.bind();
        starBuffer.upload(builder.buildOrThrow());
        VertexBuffer.unbind();
    }
}
