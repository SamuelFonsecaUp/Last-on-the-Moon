package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.samtche.lastonthemoon.entity.PlasmaBoltEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Fullbright emissive 3D renderer for PlasmaBoltEntity.
 * Draws a cyan plasma bolt for standard shots and a wider, brighter amber-cyan
 * beam bolt for armor-piercing shots.
 */
public class PlasmaBoltRenderer extends EntityRenderer<PlasmaBoltEntity> {
    public PlasmaBoltRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public void render(PlasmaBoltEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        Vec3 vel = entity.getDeltaMovement();
        if (vel.lengthSqr() > 1.0E-5) {
            double horiz = Math.sqrt(vel.x * vel.x + vel.z * vel.z);
            float yaw = (float) (Mth.atan2(vel.x, vel.z) * Mth.RAD_TO_DEG);
            float pitch = (float) (Mth.atan2(vel.y, horiz) * Mth.RAD_TO_DEG);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
        }

        Matrix4f matrix = poseStack.last().pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lightning());
        boolean piercing = entity.isPiercing();

        if (piercing) {
            // Piercing overload bolt: wider amber-gold sheath + bright white-cyan core
            drawBoltPrism(consumer, matrix, 0.090F, 0.68F, 1.00F, 0.70F, 0.18F, 0.72F);
            drawBoltPrism(consumer, matrix, 0.038F, 0.60F, 0.92F, 1.00F, 1.00F, 0.98F);
        } else {
            // Standard cyan plasma bolt
            drawBoltPrism(consumer, matrix, 0.055F, 0.42F, 0.16F, 0.90F, 1.00F, 0.65F);
            drawBoltPrism(consumer, matrix, 0.024F, 0.36F, 0.88F, 1.00F, 1.00F, 0.98F);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
    }

    private static void drawBoltPrism(VertexConsumer consumer, Matrix4f matrix,
                                      float radius, float halfLen,
                                      float r, float g, float b, float a) {
        // Horizontal quad
        consumer.addVertex(matrix, -radius, 0.0F, -halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, radius, 0.0F, -halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, radius, 0.0F, halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, -radius, 0.0F, halfLen).setColor(r, g, b, a);
        // Vertical quad
        consumer.addVertex(matrix, 0.0F, -radius, -halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, 0.0F, radius, -halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, 0.0F, radius, halfLen).setColor(r, g, b, a);
        consumer.addVertex(matrix, 0.0F, -radius, halfLen).setColor(r, g, b, a);
    }

    @Override
    public ResourceLocation getTextureLocation(PlasmaBoltEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
