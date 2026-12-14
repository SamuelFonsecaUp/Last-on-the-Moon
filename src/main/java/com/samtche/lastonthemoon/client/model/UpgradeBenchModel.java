package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.UpgradeBenchBlock;
import com.samtche.lastonthemoon.block.entity.UpgradeBenchBlockEntity;
import com.samtche.lastonthemoon.client.UpgradeBenchVisuals;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Upgrade Bench, switching between active (LIT) and off textures.
 */
public class UpgradeBenchModel extends GeoModel<UpgradeBenchBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/upgrade_bench.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/upgrade_bench.animation.json");

    @Override
    public ResourceLocation getModelResource(UpgradeBenchBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(UpgradeBenchBlockEntity animatable) {
        boolean lit = animatable.getBlockState().hasProperty(UpgradeBenchBlock.LIT)
                && animatable.getBlockState().getValue(UpgradeBenchBlock.LIT);
        return lit ? UpgradeBenchVisuals.ACTIVE_TEXTURE : UpgradeBenchVisuals.OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(UpgradeBenchBlockEntity animatable) {
        return ANIMATION;
    }
}
