package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.samtche.lastonthemoon.item.AnimatedBlockItem;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Renders AnimatedBlockItem instances in GUI/hotbar/hand using their HD GeckoLib model
 * and emissive glowmask, with isometric framing in inventory slots.
 */
public class AnimatedBlockItemRenderer extends GeoItemRenderer<AnimatedBlockItem> {
    public AnimatedBlockItemRenderer() {
        super(new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(AnimatedBlockItem animatable) {
                return animatable.getModelLocation();
            }

            @Override
            public ResourceLocation getTextureResource(AnimatedBlockItem animatable) {
                return animatable.getTextureLocation();
            }

            @Override
            public ResourceLocation getAnimationResource(AnimatedBlockItem animatable) {
                return animatable.getAnimationLocation();
            }
        });

        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, AnimatedBlockItem animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                ResourceLocation glow = animatable.getGlowLocation();
                if (glow == null) {
                    return;
                }
                RenderType emissiveType = RenderType.entityTranslucentEmissive(glow);
                VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                        emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public void preRender(PoseStack poseStack, AnimatedBlockItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, colour);
        if (!isReRender) {
            // GeoItemRenderer.preRender translates (0.5, 0.51, 0.5), which puts Y=0 at the vertical center.
            // Shift down by 0.51 for 1-block-tall models (Y=0..1), or 1.01 for 2-block-tall models (Y=0..2).
            float yOffset = animatable.getGuiScale() < 0.85F ? -1.01F : -0.51F;
            poseStack.translate(0.0F, yOffset, 0.0F);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof AnimatedBlockItem item)) {
            super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
            return;
        }
        poseStack.pushPose();
        if (displayContext == ItemDisplayContext.GUI) {
            float s = item.getGuiScale();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.XP.rotationDegrees(30.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(225.0F));
            poseStack.scale(0.625F * s, 0.625F * s, 0.625F * s);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
        } else if (displayContext == ItemDisplayContext.GROUND) {
            float s = Math.min(0.5F, 0.35F * item.getGuiScale());
            poseStack.translate(0.5F, 0.25F, 0.5F);
            poseStack.scale(s, s, s);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
        } else if (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                || displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            float s = 0.375F * item.getGuiScale();
            poseStack.translate(0.5F, 0.5F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
            poseStack.scale(s, s, s);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
        }
        super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
