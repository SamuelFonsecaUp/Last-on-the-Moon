package com.samtche.lastonthemoon.client.renderer;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.client.model.SeleneMothModel;
import com.samtche.lastonthemoon.entity.SeleneMothEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Renderer for the Selene Moth with an emissive EyesLayer for its cyan eyes and crystalline wing veins.
 */
public class SeleneMothRenderer extends MobRenderer<SeleneMothEntity, SeleneMothModel<SeleneMothEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/selene_moth.png");
    private static final ResourceLocation GLOW_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/entity/selene_moth_glow.png");

    public SeleneMothRenderer(EntityRendererProvider.Context context) {
        super(context, new SeleneMothModel<>(context.bakeLayer(SeleneMothModel.LAYER_LOCATION)), 0.25F);
        this.addLayer(new EyesLayer<>(this) {
            private static final RenderType GLOW = RenderType.eyes(GLOW_TEXTURE);

            @Override
            public RenderType renderType() {
                return GLOW;
            }
        });
    }

    @Nullable
    @Override
    protected RenderType getRenderType(SeleneMothEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityCutoutNoCull(TEXTURE);
    }

    @Override
    public ResourceLocation getTextureLocation(SeleneMothEntity entity) {
        return TEXTURE;
    }
}
