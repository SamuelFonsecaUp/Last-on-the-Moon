package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Renders the 3D extraction laser beam from the held Extraction Claw (Tier 1..6)
 * to the targeted block or max beam range, anchored to the camera in first-person
 * to avoid view-bobbing jitter.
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
            start = cam.add(camLook.scale(0.55)).add(camRight.scale(0.24)).add(camUp.scale(-0.17));
        } else {
            Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
            Vec3 right = look.cross(worldUp);
            right = right.lengthSqr() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : right.normalize();
            Vec3 up = right.cross(look).normalize();
            start = eyePos.add(look.scale(0.45)).add(right.scale(0.32)).add(up.scale(-0.28));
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
}
