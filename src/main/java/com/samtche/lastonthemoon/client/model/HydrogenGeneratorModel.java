package com.samtche.lastonthemoon.client.model;

import com.samtche.lastonthemoon.LunaDesolate;
import com.samtche.lastonthemoon.block.HydrogenGeneratorBlock;
import com.samtche.lastonthemoon.block.entity.HydrogenGeneratorBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * GeckoLib model for the HD Hydrogen Generator, switching between active (LIT) and off textures.
 */
public class HydrogenGeneratorModel extends GeoModel<HydrogenGeneratorBlockEntity> {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "geo/block/hydrogen_generator.geo.json");
    private static final ResourceLocation ANIMATION =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "animations/block/hydrogen_generator.animation.json");
    private static final ResourceLocation ACTIVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/hydrogen_generator.png");
    private static final ResourceLocation OFF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LunaDesolate.MODID, "textures/block/hydrogen_generator_off.png");

    @Override
    public ResourceLocation getModelResource(HydrogenGeneratorBlockEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(HydrogenGeneratorBlockEntity animatable) {
        boolean lit = animatable.getBlockState().hasProperty(HydrogenGeneratorBlock.LIT)
                && animatable.getBlockState().getValue(HydrogenGeneratorBlock.LIT);
        return lit ? ACTIVE_TEXTURE : OFF_TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(HydrogenGeneratorBlockEntity animatable) {
        return ANIMATION;
    }
}
