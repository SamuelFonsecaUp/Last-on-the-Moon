package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.item.ExtractionClawItem;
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

/**
 * Renders the 3D cyan/selenite extraction laser beam from the Tier 1 Extraction Claw
 * to the targeted block or max beam range.
 */
public final class ClawLaserRenderer {
    private ClawLaserRenderer() {
    }

    public static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 eyePos = mc.player.getEyePosition(partialTick);
        Vec3 look = mc.player.getViewVector(partialTick).normalize();
        Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 right = look.cross(worldUp);
        if (right.lengthSqr() < 1.0E-4) {
            right = new Vec3(1.0, 0.0, 0.0);
        } else {
            right = right.normalize();
        }
        Vec3 up = right.cross(look).normalize();

        boolean firstPerson = mc.options.getCameraType().isFirstPerson();
        Vec3 start = firstPerson
                ? eyePos.add(look.scale(0.55)).add(right.scale(0.24)).add(up.scale(-0.16))
                : eyePos.add(look.scale(0.45)).add(right.scale(0.32)).add(up.scale(-0.28));

        Vec3 maxEnd = eyePos.add(look.scale(ExtractionClawItem.LASER_RANGE));
        BlockHitResult hit = mc.level.clip(new ClipContext(
                eyePos, maxEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        Vec3 end = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : maxEnd;

        Vec3 cam = event.getCamera().getPosition();
        Vec3 s = start.subtract(cam);
        Vec3 e = end.subtract(cam);

        Vec3 beamDir = e.subtract(s);
        if (beamDir.lengthSqr() < 1.0E-5) {
            return;
        }
        beamDir = beamDir.normalize();

        Vec3 perp1 = beamDir.cross(worldUp);
        if (perp1.lengthSqr() < 1.0E-4) {
            perp1 = beamDir.cross(new Vec3(1.0, 0.0, 0.0));
        }
        perp1 = perp1.normalize();
        Vec3 perp2 = beamDir.cross(perp1).normalize();

        float pulse = 0.85F + 0.15F * Mth.sin((mc.level.getGameTime() + partialTick) * 0.65F);

        PoseStack poseStack = event.getPoseStack();
        Matrix4f matrix = poseStack.last().pose();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lightning());

        // Outer cyan glow
        drawCrossBeam(consumer, matrix, s, e, perp1, perp2, 0.030F * pulse,
                0.15F, 0.90F, 1.00F, 0.42F);
        // Inner bright white-cyan core
        drawCrossBeam(consumer, matrix, s, e, perp1, perp2, 0.011F,
                0.85F, 1.00F, 1.00F, 0.95F);

        if (hit.getType() == HitResult.Type.BLOCK) {
            drawImpactGlow(consumer, matrix, e, perp1, perp2, beamDir, 0.075F * pulse);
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
                                       Vec3 e, Vec3 perp1, Vec3 perp2, Vec3 beamDir, float size) {
        Vec3 back = e.subtract(beamDir.scale(0.02));
        Vec3 u = perp1.scale(size);
        Vec3 v = perp2.scale(size);
        consumer.addVertex(matrix, (float) (back.x - u.x), (float) (back.y - u.y), (float) (back.z - u.z))
                .setColor(0.30F, 0.95F, 1.00F, 0.70F);
        consumer.addVertex(matrix, (float) (back.x + v.x), (float) (back.y + v.y), (float) (back.z + v.z))
                .setColor(0.30F, 0.95F, 1.00F, 0.70F);
        consumer.addVertex(matrix, (float) (back.x + u.x), (float) (back.y + u.y), (float) (back.z + u.z))
                .setColor(0.30F, 0.95F, 1.00F, 0.70F);
        consumer.addVertex(matrix, (float) (back.x - v.x), (float) (back.y - v.y), (float) (back.z - v.z))
                .setColor(0.30F, 0.95F, 1.00F, 0.70F);
    }
}
