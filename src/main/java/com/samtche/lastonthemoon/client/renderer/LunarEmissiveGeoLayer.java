package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.LunaDesolate;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Fullbright emissive GeckoLib render layer using entityTranslucentEmissive
 * so glowing crimson eyes, crystals, and plasma thrusters shine under Iris Shaders.
 */
public class LunarEmissiveGeoLayer<T extends GeoEntity> extends GeoRenderLayer<T> {
    private final ResourceLocation glowTexture;

    public LunarEmissiveGeoLayer(GeoRenderer<T> renderer, String entityId) {
        super(renderer);
        this.glowTexture = ResourceLocation.fromNamespaceAndPath(
                LunaDesolate.MODID, "textures/entity/" + entityId + "_glow.png");
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        RenderType emissiveType = RenderType.entityTranslucentEmissive(glowTexture);
        VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
        getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
    }
}
