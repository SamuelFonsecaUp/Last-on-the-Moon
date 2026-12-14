package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.CrimsonRtgBlock;
import com.samtche.lastonthemoon.block.entity.CrimsonRtgGeneratorBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Crimson RTG Reactor, switching between active (LIT) and off textures.
 */
public class CrimsonRtgModel extends GeoModel<CrimsonRtgGeneratorBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/crimson_rtg.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/crimson_rtg.animation.json");
    private static final ResourceLocation ACTIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/crimson_rtg.png");
    private static final ResourceLocation OFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/crimson_rtg_off.png");

    @Override
    public ResourceLocation getModelResource(CrimsonRtgGeneratorBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CrimsonRtgGeneratorBlockEntity animatable) {
        boolean lit = animatable.getBlockState().hasProperty(CrimsonRtgBlock.LIT)
                && animatable.getBlockState().getValue(CrimsonRtgBlock.LIT);
        return lit ? ACTIVE_TEXTURE : OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CrimsonRtgGeneratorBlockEntity animatable) {
        return ANIMATION;
    }
}
