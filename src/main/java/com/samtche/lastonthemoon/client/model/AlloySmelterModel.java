package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.AlloySmelterBlock;
import com.samtche.lastonthemoon.block.entity.AlloySmelterBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Alloy Smelter, switching between active (LIT) and off textures.
 */
public class AlloySmelterModel extends GeoModel<AlloySmelterBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/alloy_smelter.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/alloy_smelter.animation.json");
    private static final ResourceLocation ACTIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/alloy_smelter.png");
    private static final ResourceLocation OFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/alloy_smelter_off.png");

    @Override
    public ResourceLocation getModelResource(AlloySmelterBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(AlloySmelterBlockEntity animatable) {
        boolean lit = animatable.getBlockState().hasProperty(AlloySmelterBlock.LIT)
                && animatable.getBlockState().getValue(AlloySmelterBlock.LIT);
        return lit ? ACTIVE_TEXTURE : OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(AlloySmelterBlockEntity animatable) {
        return ANIMATION;
    }
}
