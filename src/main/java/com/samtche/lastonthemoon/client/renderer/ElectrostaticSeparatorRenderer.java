package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.ElectrostaticSeparatorBlockEntity;
import com.samtche.lastonthemoon.client.ElectrostaticSeparatorVisuals;
import com.samtche.lastonthemoon.client.model.ElectrostaticSeparatorModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GeckoLib BlockEntityRenderer for the HD Electrostatic Separator, with active/off glowmask layers.
 */
public class ElectrostaticSeparatorRenderer extends GeoBlockRenderer<ElectrostaticSeparatorBlockEntity> {
    public ElectrostaticSeparatorRenderer(BlockEntityRendererProvider.Context context) {
        super(new ElectrostaticSeparatorModel());
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, ElectrostaticSeparatorBlockEntity animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                boolean powered = animatable.getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                        && animatable.getBlockState().getValue(SimpleMachineBlock.POWERED);
                ResourceLocation glow = powered
                        ? ElectrostaticSeparatorVisuals.ACTIVE_GLOWMASK
                        : ElectrostaticSeparatorVisuals.OFF_GLOWMASK;
                RenderType emissiveType = RenderType.entityTranslucentEmissive(glow);
                VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                        emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public void render(ElectrostaticSeparatorBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        int finalLight = packedLight;
        if (animatable.getLevel() != null && animatable.getBlockState().hasProperty(SimpleMachineBlock.FACING)) {
            Direction facing = animatable.getBlockState().getValue(SimpleMachineBlock.FACING);
            int frontLight = LevelRenderer.getLightColor(animatable.getLevel(), animatable.getBlockPos().relative(facing));
            int blockL = Math.max(packedLight & 0xFFFF, frontLight & 0xFFFF);
            int skyL = Math.max((packedLight >>> 16) & 0xFFFF, (frontLight >>> 16) & 0xFFFF);
            finalLight = (skyL << 16) | blockL;
        }
        super.render(animatable, partialTick, poseStack, bufferSource, finalLight, packedOverlay);
    }
}
