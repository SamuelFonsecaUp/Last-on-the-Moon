package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.FabricationBenchBlock;
import com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity;
import com.samtche.lastonthemoon.client.model.FabricationBenchModel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Renders the 3x2x1 GeckoLib {@code fabrication_bench} from its center-lower master block
 * ({@code HALF == LOWER && PART_X == 1}), with emissive cyan/amber details.
 */
public class FabricationBenchRenderer extends GeoBlockRenderer<FabricationBenchBlockEntity> {
    private static final ResourceLocation EMISSIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/fabrication_bench_model_emissive.png");

    public FabricationBenchRenderer(BlockEntityRendererProvider.Context context) {
        super(new FabricationBenchModel());
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack poseStack, FabricationBenchBlockEntity animatable, BakedGeoModel bakedModel,
                               RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer,
                               float partialTick, int packedLight, int packedOverlay) {
                RenderType emissiveType = RenderType.entityTranslucentEmissive(EMISSIVE_TEXTURE);
                VertexConsumer emissiveBuffer = bufferSource.getBuffer(emissiveType);
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, emissiveType,
                        emissiveBuffer, partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        });
    }

    @Override
    public void render(FabricationBenchBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        var state = animatable.getBlockState();
        if (state.getValue(FabricationBenchBlock.HALF) != DoubleBlockHalf.LOWER
                || state.getValue(FabricationBenchBlock.PART_X) != 1) {
            return;
        }
        int finalLight = packedLight;
        if (animatable.getLevel() != null) {
            Direction facing = state.getValue(FabricationBenchBlock.FACING);
            int frontLight = LevelRenderer.getLightColor(animatable.getLevel(), animatable.getBlockPos().relative(facing));
            int blockL = Math.max(packedLight & 0xFFFF, frontLight & 0xFFFF);
            int skyL = Math.max((packedLight >>> 16) & 0xFFFF, (frontLight >>> 16) & 0xFFFF);
            finalLight = (skyL << 16) | blockL;
        }
        super.render(animatable, partialTick, poseStack, bufferSource, finalLight, packedOverlay);
    }

    @Override
    public AABB getRenderBoundingBox(FabricationBenchBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(2.0, 1.5, 2.0);
    }
}
