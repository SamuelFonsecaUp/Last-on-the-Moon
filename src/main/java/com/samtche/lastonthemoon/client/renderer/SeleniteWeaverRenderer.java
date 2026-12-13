package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.client.model.SeleniteWeaverModel;
import com.samtche.lastonthemoon.entity.SeleniteWeaverEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer for the Selenite Weaver with emissive EyesLayer for eyes, leg crystals, and abdomen spikes.
 */
public class SeleniteWeaverRenderer extends MobRenderer<SeleniteWeaverEntity, SeleniteWeaverModel<SeleniteWeaverEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/selenite_weaver.png");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/selenite_weaver_glow.png");

    public SeleniteWeaverRenderer(EntityRendererProvider.Context context) {
        super(context, new SeleniteWeaverModel<>(context.bakeLayer(SeleniteWeaverModel.LAYER_LOCATION)), 0.85F);
        this.addLayer(new EyesLayer<>(this) {
            private static final RenderType GLOW = RenderType.eyes(GLOW_TEXTURE);

            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(SeleniteWeaverEntity entity) {
        return TEXTURE;
    }
}
