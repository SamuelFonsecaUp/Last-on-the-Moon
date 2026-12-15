package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.client.model.LunarGeoModel;
import com.samtche.lastonthemoon.entity.VermilionEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for Vermilion with fullbright crimson glowmask and submerged invisibility.
 */
public class VermilionRenderer extends GeoEntityRenderer<VermilionEntity> {
    public VermilionRenderer(EntityRendererProvider.Context context) {
        super(context, new LunarGeoModel<>("vermilion", false));
        this.shadowRadius = 1.4F;
        addRenderLayer(new LunarEmissiveGeoLayer<>(this, "vermilion"));
    }

    @Override
    public void preRender(PoseStack poseStack, VermilionEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        if (animatable.isSubmerged()) {
            poseStack.scale(0.001F, 0.001F, 0.001F);
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }

    @Override
    protected int getBlockLightLevel(VermilionEntity entity, BlockPos pos) {
        return Math.max(super.getBlockLightLevel(entity, pos), 10);
    }
}
