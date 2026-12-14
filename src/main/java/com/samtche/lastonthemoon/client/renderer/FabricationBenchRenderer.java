package com.samtche.lastonthemoon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.FabricationBenchBlock;
import com.samtche.lastonthemoon.block.entity.FabricationBenchBlockEntity;
import com.samtche.lastonthemoon.client.model.FabricationBenchModel;
import com.samtche.lastonthemoon.menu.FabricationBlueprints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Renders the 3x2x1 GeckoLib {@code fabrication_bench} from its center-lower master block
 * ({@code HALF == LOWER && PART_X == 1}), with emissive cyan/amber details and a
 * floating, rotating translucent cyan 3D blueprint hologram of the selected recipe.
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

        // Render floating 3D blueprint hologram of the selected recipe above the bench
        String bpId = animatable.getSelectedBlueprintId();
        if (bpId != null && !bpId.isEmpty() && animatable.getLevel() != null) {
            FabricationBlueprints.Blueprint bp = FabricationBlueprints.byId(bpId);
            if (bp != null) {
                renderBlueprintHologram(animatable, bp.createOutput(), partialTick, poseStack, bufferSource);
            }
        }
    }

    private static void renderBlueprintHologram(FabricationBenchBlockEntity animatable, ItemStack stack,
                                                float partialTick, PoseStack poseStack, MultiBufferSource bufferSource) {
        if (stack.isEmpty() || animatable.getLevel() == null) {
            return;
        }
        float time = animatable.getLevel().getGameTime() + partialTick;
        float bob = Mth.sin(time * 0.08F) * 0.045F;

        poseStack.pushPose();
        poseStack.translate(0.5, 1.42 + bob, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 1.8F));
        poseStack.scale(0.85F, 0.85F, 0.85F);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        MultiBufferSource holoBuffer = renderType -> new BlueprintTintConsumer(
                bufferSource.getBuffer(Sheets.translucentItemSheet()),
                0.36F, 0.90F, 1.00F, 0.46F);

        itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, poseStack, holoBuffer, animatable.getLevel(), 0);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FabricationBenchBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(2.0, 2.0, 2.0);
    }

    private static final class BlueprintTintConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float rMul;
        private final float gMul;
        private final float bMul;
        private final float aMul;

        BlueprintTintConsumer(VertexConsumer delegate, float rMul, float gMul, float bMul, float aMul) {
            this.delegate = delegate;
            this.rMul = rMul;
            this.gMul = gMul;
            this.bMul = bMul;
            this.aMul = aMul;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(
                    Math.round(r * rMul),
                    Math.round(g * gMul),
                    Math.round(b * bMul),
                    Math.round(a * aMul)
            );
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}
