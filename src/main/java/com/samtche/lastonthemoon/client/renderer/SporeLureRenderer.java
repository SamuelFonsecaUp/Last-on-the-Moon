package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.client.model.SporeLureModel;
import com.samtche.lastonthemoon.entity.SporeLureEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for the Spore Lure with emissive EyesLayer for its glowing cyan lure spots.
 */
public class SporeLureRenderer extends MobRenderer<SporeLureEntity, SporeLureModel<SporeLureEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/spore_lure.png");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/spore_lure_glow.png");

    public SporeLureRenderer(EntityRendererProvider.Context context) {
        super(context, new SporeLureModel<>(context.bakeLayer(SporeLureModel.LAYER_LOCATION)), 0.4F);
        this.addLayer(new EyesLayer<>(this) {
            private static final RenderType GLOW = RenderType.eyes(GLOW_TEXTURE);

            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(SporeLureEntity entity) {
        return TEXTURE;
    }
}
