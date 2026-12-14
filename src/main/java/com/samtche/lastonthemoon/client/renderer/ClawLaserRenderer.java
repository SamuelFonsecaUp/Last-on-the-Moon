package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.client.ClientEvents;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Renders the 3D extraction laser beam from the center of the held Extraction Claw
 * (both first-person and F5 third-person) and a progressive blue breaking overlay
 * on the targeted block until it shatters.
 */
public final class ClawLaserRenderer {
    private ClawLaserRenderer() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!(mc.player.getMainHandItem().getItem() instanceof ExtractionClawItem clawItem)) {
            return;
        }

        ExtractionClawItem.ClawTier tier = clawItem.getClawTier();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();

        Vec3 eyePos = mc.player.getEyePosition(partialTick);
        Vec3 look = mc.player.getViewVector(partialTick).normalize();

        Vec3 start;
        if (mc.options.getCameraType().isFirstPerson()) {
            Vector3f camLookF = camera.getLookVector();
            Vector3f camLeftF = camera.getLeftVector();
            Vector3f camUpF = camera.getUpVector();
            Vec3 camLook = new Vec3(camLookF.x(), camLookF.y(), camLookF.z());
            Vec3 camRight = new Vec3(-camLeftF.x(), -camLeftF.y(), -camLeftF.z());
            Vec3 camUp = new Vec3(camUpF.x(), camUpF.y(), camUpF.z());
            // Positioned right in the center between the upper and lower jaws of the raised claw
            start = cam.add(camLook.scale(0.68)).add(camRight.scale(0.32)).add(camUp.scale(-0.18));
        } else {
            // Third-person (F5): anchored to the raised right arm tip (BOW_AND_ARROW pose)
            Vec3 playerPos = mc.player.getPosition(partialTick);
            float bodyYawRad = Mth.lerp(partialTick, mc.player.yBodyRotO, mc.player.yBodyRot) * Mth.DEG_TO_RAD;
            Vec3 bodyRight = new Vec3(-Mth.cos(bodyYawRad), 0.0, -Mth.sin(bodyYawRad));
            double shoulderY = mc.player.isCrouching() ? 1.12 : 1.38;
            start = playerPos.add(0.0, shoulderY, 0.0)
                    .add(bodyRight.scale(0.31))
                    .add(look.scale(0.82));
        }

        Vec3 maxEnd = eyePos.add(look.scale(tier.laserRange()));
        BlockHitResult hit = mc.level.clip(new ClipContext(
                eyePos, maxEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        Vec3 end = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : maxEnd;

        Vec3 s = start.subtract(cam);
        Vec3 e = end.subtract(cam);

        Vec3 beamDir = e.subtract(s);
        if (beamDir.lengthSqr() < 1.0E-5) {
            return;
        }
        beamDir = beamDir.normalize();

        Vec3 perp1 = beamDir.cross(new Vec3(0.0, 1.0, 0.0));
        if (perp1.lengthSqr() < 1.0E-4) {
            perp1 = beamDir.cross(new Vec3(1.0, 0.0, 0.0));
        }
        perp1 = perp1.normalize();
        Vec3 perp2 = beamDir.cross(perp1).normalize();

        float pulse = 0.88F + 0.12F * Mth.sin((mc.level.getGameTime() + partialTick) * 0.70F);
        float r = tier.laserR();
        float g = tier.laserG();
        float b = tier.laserB();

        PoseStack poseStack = event.getPoseStack();
        Matrix4f matrix = poseStack.last().pose();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lightning());

        // Outer tier-colored glow
        drawCrossBeam(consumer, matrix, s, e, perp1, perp2, 0.028F * pulse, r, g, b, 0.45F);
        // Inner bright core
        drawCrossBeam(consumer, matrix, s, e, perp1, perp2, 0.010F,
                Math.min(1.0F, r * 0.35F + 0.65F),
                Math.min(1.0F, g * 0.35F + 0.65F),
                Math.min(1.0F, b * 0.35F + 0.65F),
                0.95F);

        if (hit.getType() == HitResult.Type.BLOCK) {
            drawImpactGlow(consumer, matrix, e, perp1, perp2, beamDir, 0.070F * pulse, r, g, b);

            BlockPos targetPos = hit.getBlockPos();
            float progress = ClientEvents.getClientMiningProgress(targetPos, partialTick);
            if (progress > 0.0F) {
                BlockState targetState = mc.level.getBlockState(targetPos);
                AABB shapeBox = targetState.getShape(mc.level, targetPos).isEmpty()
                        ? new AABB(targetPos)
                        : targetState.getShape(mc.level, targetPos).bounds().move(targetPos);
                AABB relBox = shapeBox.move(-cam.x, -cam.y, -cam.z).inflate(0.004);
                // Expand from the center of the block outward to all edges (including the top face)
                double cx = (relBox.minX + relBox.maxX) * 0.5;
                double cy = (relBox.minY + relBox.maxY) * 0.5;
                double cz = (relBox.minZ + relBox.maxZ) * 0.5;
                AABB progressBox = new AABB(
                        Mth.lerp(progress, cx, relBox.minX),
                        Mth.lerp(progress, cy, relBox.minY),
                        Mth.lerp(progress, cz, relBox.minZ),
                        Mth.lerp(progress, cx, relBox.maxX),
                        Mth.lerp(progress, cy, relBox.maxY),
                        Mth.lerp(progress, cz, relBox.maxZ)
                );
                float fillAlpha = 0.20F + 0.40F * progress;
                drawFilledBox(consumer, matrix, progressBox, 0.16F, 0.72F, 1.00F, fillAlpha);

                // Top face expanding from center to edges so it's clearly visible from above
                float topMinX = (float) Mth.lerp(progress, cx, relBox.minX);
                float topMaxX = (float) Mth.lerp(progress, cx, relBox.maxX);
                float topMinZ = (float) Mth.lerp(progress, cz, relBox.minZ);
                float topMaxZ = (float) Mth.lerp(progress, cz, relBox.maxZ);
                float topY = (float) (relBox.maxY + 0.003);
                float topAlpha = 0.30F + 0.45F * progress;
                consumer.addVertex(matrix, topMinX, topY, topMinZ).setColor(0.22F, 0.84F, 1.00F, topAlpha);
                consumer.addVertex(matrix, topMinX, topY, topMaxZ).setColor(0.22F, 0.84F, 1.00F, topAlpha);
                consumer.addVertex(matrix, topMaxX, topY, topMaxZ).setColor(0.22F, 0.84F, 1.00F, topAlpha);
                consumer.addVertex(matrix, topMaxX, topY, topMinZ).setColor(0.22F, 0.84F, 1.00F, topAlpha);

                bufferSource.endBatch(RenderType.lightning());

                // Crisp glowing blue wireframe around the block
                VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());
                LevelRenderer.renderLineBox(poseStack, lineConsumer, relBox,
                        0.25F, 0.85F, 1.00F, 0.45F + 0.50F * progress);
                bufferSource.endBatch(RenderType.lines());
                return;
            }
        }

        bufferSource.endBatch(RenderType.lightning());
    }

    private static void drawCrossBeam(VertexConsumer consumer, Matrix4f matrix,
                                      Vec3 s, Vec3 e, Vec3 perp1, Vec3 perp2, float radius,
                                      float r, float g, float b, float a) {
        drawBeamQuad(consumer, matrix, s, e, perp1.scale(radius), r, g, b, a);
        drawBeamQuad(consumer, matrix, s, e, perp2.scale(radius), r, g, b, a);
    }

    private static void drawBeamQuad(VertexConsumer consumer, Matrix4f matrix,
                                     Vec3 s, Vec3 e, Vec3 offset,
                                     float r, float g, float b, float a) {
        consumer.addVertex(matrix, (float) (s.x - offset.x), (float) (s.y - offset.y), (float) (s.z - offset.z))
                .setColor(r, g, b, a);
        consumer.addVertex(matrix, (float) (s.x + offset.x), (float) (s.y + offset.y), (float) (s.z + offset.z))
                .setColor(r, g, b, a);
        consumer.addVertex(matrix, (float) (e.x + offset.x), (float) (e.y + offset.y), (float) (e.z + offset.z))
                .setColor(r, g, b, a);
        consumer.addVertex(matrix, (float) (e.x - offset.x), (float) (e.y - offset.y), (float) (e.z - offset.z))
                .setColor(r, g, b, a);
    }

    private static void drawImpactGlow(VertexConsumer consumer, Matrix4f matrix,
                                       Vec3 e, Vec3 perp1, Vec3 perp2, Vec3 beamDir, float size,
                                       float r, float g, float b) {
        Vec3 back = e.subtract(beamDir.scale(0.02));
        Vec3 u = perp1.scale(size);
        Vec3 v = perp2.scale(size);
        consumer.addVertex(matrix, (float) (back.x - u.x), (float) (back.y - u.y), (float) (back.z - u.z))
                .setColor(r, g, b, 0.72F);
        consumer.addVertex(matrix, (float) (back.x + v.x), (float) (back.y + v.y), (float) (back.z + v.z))
                .setColor(r, g, b, 0.72F);
        consumer.addVertex(matrix, (float) (back.x + u.x), (float) (back.y + u.y), (float) (back.z + u.z))
                .setColor(r, g, b, 0.72F);
        consumer.addVertex(matrix, (float) (back.x - v.x), (float) (back.y - v.y), (float) (back.z - v.z))
                .setColor(r, g, b, 0.72F);
    }

    private static void drawFilledBox(VertexConsumer consumer, Matrix4f matrix, AABB box,
                                      float r, float g, float b, float a) {
        float x0 = (float) box.minX;
        float y0 = (float) box.minY;
        float z0 = (float) box.minZ;
        float x1 = (float) box.maxX;
        float y1 = (float) box.maxY;
        float z1 = (float) box.maxZ;

        // North (-Z)
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y0, z0).setColor(r, g, b, a);
        // South (+Z)
        consumer.addVertex(matrix, x1, y0, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y0, z1).setColor(r, g, b, a);
        // West (-X)
        consumer.addVertex(matrix, x0, y0, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
        // East (+X)
        consumer.addVertex(matrix, x1, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y0, z1).setColor(r, g, b, a);
        // Top (+Y)
        consumer.addVertex(matrix, x0, y1, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y1, z0).setColor(r, g, b, a);
        // Bottom (-Y)
        consumer.addVertex(matrix, x0, y0, z1).setColor(r, g, b, a);
        consumer.addVertex(matrix, x0, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y0, z0).setColor(r, g, b, a);
        consumer.addVertex(matrix, x1, y0, z1).setColor(r, g, b, a);
    }
}
