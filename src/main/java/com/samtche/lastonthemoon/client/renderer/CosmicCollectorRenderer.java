package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SimpleMachineBlock;
import com.samtche.lastonthemoon.block.entity.CosmicCollectorBlockEntity;
import com.samtche.lastonthemoon.client.model.CosmicCollectorModel;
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
 * GeckoLib BlockEntityRenderer for the HD Cosmic Collector, with active/off glowmasks.
 */
public class CosmicCollectorRenderer extends GeoBlockRenderer<CosmicCollectorBlockEntity> {
    private static final ResourceLocation ACTIVE_GLOW =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/cosmic_collector_glowmask.png");
    private static final ResourceLocation OFF_GLOW =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/cosmic_collector_off_glowmask.png");

    public CosmicCollectorRenderer(BlockEntityRendererProvider.Context context) {
        super(new CosmicCollectorModel());
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, CosmicCollectorBlockEntity animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                boolean powered = animatable.getBlockState().hasProperty(SimpleMachineBlock.POWERED)
                        && animatable.getBlockState().getValue(SimpleMachineBlock.POWERED);
                ResourceLocation glow = powered ? ACTIVE_GLOW : OFF_GLOW;
                RenderType emissiveType = RenderType.entityTranslucentEmissive(glow);
                VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                        emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public void render(CosmicCollectorBlockEntity animatable, float partialTick, PoseStack poseStack,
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
