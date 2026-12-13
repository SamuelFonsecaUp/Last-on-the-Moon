package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.SpaceshipAirlockDoorBlock;
import com.samtche.lastonthemoon.block.entity.SpaceshipAirlockDoorBlockEntity;
import com.samtche.lastonthemoon.client.model.SpaceshipAirlockDoorModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Renders the 2-block-tall GeckoLib sliding airlock door from its LOWER half only,
 * with emissive cyan LEDs and seam strip via {@code entityTranslucentEmissive}.
 */
public class SpaceshipAirlockDoorRenderer extends GeoBlockRenderer<SpaceshipAirlockDoorBlockEntity> {
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/spaceship_airlock_door_glowmask.png");

    public SpaceshipAirlockDoorRenderer(BlockEntityRendererProvider.Context context) {
        super(new SpaceshipAirlockDoorModel());
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, SpaceshipAirlockDoorBlockEntity animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                RenderType emissiveType = RenderType.entityTranslucentEmissive(GLOW_TEXTURE);
                VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                        emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public void render(SpaceshipAirlockDoorBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (animatable.getBlockState().getValue(SpaceshipAirlockDoorBlock.HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        int finalLight = packedLight;
        if (animatable.getLevel() != null) {
            Direction facing = animatable.getBlockState().getValue(SpaceshipAirlockDoorBlock.FACING);
            int frontLight = LevelRenderer.getLightColor(animatable.getLevel(), animatable.getBlockPos().relative(facing));
            int blockL = Math.max(packedLight & 0xFFFF, frontLight & 0xFFFF);
            int skyL = Math.max((packedLight >>> 16) & 0xFFFF, (frontLight >>> 16) & 0xFFFF);
            finalLight = (skyL << 16) | blockL;
        }
        super.render(animatable, partialTick, poseStack, bufferSource, finalLight, packedOverlay);
    }
}
